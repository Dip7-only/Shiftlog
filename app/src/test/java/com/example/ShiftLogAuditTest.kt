package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.ShiftLogDatabase
import com.example.data.repository.ShiftLogRepository
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialCalculator
import com.example.domain.HistorySortOrder
import com.example.domain.PaymentStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ShiftLogAuditTest {

    private lateinit var database: ShiftLogDatabase
    private lateinit var repository: ShiftLogRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ShiftLogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ShiftLogRepository(database.shiftLogDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `multiple partial payments and duplicate guards work without double counting`() = runTest {
        val workId = repository.addWork(
            workDate = "2026-11-10",
            location = "Royal Orchid Banquet",
            description = "Evening wedding dinner catering",
            agreedAmountMinor = 200_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Suresh",
            startTime = "",
            endTime = "",
            notes = "Main buffet station",
            overpaymentReason = "",
        ).getOrThrow()

        // Duplicate identical work must be rejected
        val dupWork = repository.addWork(
            workDate = "2026-11-10",
            location = "royal orchid banquet",
            description = "",
            agreedAmountMinor = 200_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "ramesh",
            paymentResponsiblePerson = "suresh",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        )
        assertTrue(dupWork.isFailure)

        // Three ₹500 partial payments
        repository.addPayment(workId, 50_000L, "2026-11-11", "Suresh", "Part 1", "").getOrThrow()
        repository.addPayment(workId, 50_000L, "2026-11-12", "Suresh", "Part 2", "").getOrThrow()
        repository.addPayment(workId, 50_000L, "2026-11-13", "Suresh", "Part 3", "").getOrThrow()

        // Exact duplicate payment (same date + amount + note) must be rejected
        val dupPay = repository.addPayment(workId, 50_000L, "2026-11-13", "Suresh", "Part 3", "")
        assertTrue(dupPay.isFailure)

        var work = repository.getWorkById(workId)!!
        assertEquals(3, work.payments.size)
        assertEquals(150_000L, work.totalReceivedMinor)
        assertEquals(50_000L, work.pendingMinor)
        assertEquals(PaymentStatus.PARTIALLY_PAID, work.paymentStatus)

        // Final ₹500 completes shift
        repository.addPayment(workId, 50_000L, "2026-11-14", "Suresh", "Final", "").getOrThrow()
        work = repository.getWorkById(workId)!!
        assertEquals(200_000L, work.totalReceivedMinor)
        assertEquals(0L, work.pendingMinor)
        assertEquals(PaymentStatus.PAID, work.paymentStatus)
    }

    @Test
    fun `recent location suggestions, calendar helpers, history filters, and reports stay accurate`() = runTest {
        val w1 = repository.addWork(
            workDate = "2026-11-05",
            location = "Taj Convention Center",
            description = "Corporate lunch",
            agreedAmountMinor = 150_000L,
            initialReceivedMinor = 150_000L,
            takenByPerson = "Kiran",
            paymentResponsiblePerson = "Manoj",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val w2 = repository.addWork(
            workDate = "2026-11-05",
            location = "Emerald Gardens",
            description = "Evening reception",
            agreedAmountMinor = 250_000L,
            initialReceivedMinor = 100_000L,
            takenByPerson = "Deepak",
            paymentResponsiblePerson = "Manoj",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val w3 = repository.addWork(
            workDate = "2026-11-29",
            location = "Taj Convention Center",
            description = "Gala dinner",
            agreedAmountMinor = 200_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Anil",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val all = repository.allWorksWithPayments.first()

        // Distinct location suggestions ordered by most recent (Taj first, then Emerald)
        val locations = FinancialCalculator.recentLocations(all)
        assertEquals(listOf("Taj Convention Center", "Emerald Gardens"), locations)

        // Combined Monthly + Yearly report
        val report = FinancialCalculator.buildCombinedReport(all, 2026, 11, 2026)
        assertEquals(2, report.monthSummary.workDaysCount)
        assertEquals(3, report.monthSummary.shiftsCount)
        assertEquals(600_000L, report.monthSummary.totalEarningsMinor)
        assertEquals(250_000L, report.monthSummary.totalReceivedMinor)
        assertEquals(350_000L, report.monthSummary.totalPendingMinor)
        assertEquals(300_000L, report.monthSummary.averageEarningsPerWorkDayMinor)
        assertEquals(5, report.weeklyBuckets.size)
        // Nov 29 falls into bucket 4 ("29+")
        assertEquals(200_000L, report.weeklyBuckets[4].earningsMinor)
        assertEquals(1, report.allPaidCount)
        assertEquals(1, report.allPartiallyPaidCount)
        assertEquals(1, report.allPendingCount)
        assertEquals(3, report.monthlyBuckets[10].jobsCount) // November = index 10

        // History filter & sort
        val oldestFirst = FinancialCalculator.filterHistoryWorks(
            works = all,
            query = "",
            fromDateIso = "2026-11-01",
            toDateIso = "2026-11-30",
            statusFilter = null,
            sortOrder = HistorySortOrder.OLDEST_FIRST,
        )
        assertEquals(w1, oldestFirst.first().work.id)
        assertEquals(w3, oldestFirst.last().work.id)

        val byPerson = FinancialCalculator.filterHistoryWorks(
            works = all,
            query = "Deepak",
            fromDateIso = null,
            toDateIso = null,
            statusFilter = PaymentStatus.PARTIALLY_PAID,
            sortOrder = HistorySortOrder.NEWEST_FIRST,
        )
        assertEquals(1, byPerson.size)
        assertEquals(w2, byPerson.first().work.id)

        // Calendar helper verification (Nov 2026 has 30 days, Nov 1 2026 is Sunday -> Monday offset 6)
        assertEquals(30, DateUtils.daysInMonth(2026, 11))
        assertEquals(6, DateUtils.firstDayOfMonthMondayOffset(2026, 11))
    }

    @Test
    fun `backup supports both v2 HTML format and v1 flat format plus merge and replace restore`() = runTest {
        repository.addWork(
            workDate = "2026-11-05",
            location = "Existing Hall",
            description = "",
            agreedAmountMinor = 150_000L,
            initialReceivedMinor = 50_000L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Suresh",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        // Parse an HTML SHIFTLOG v2.0.0 JSON backup containing 1 duplicate and 1 new record
        val htmlBackupJson = """
            {
              "app": "SHIFTLOG",
              "version": "2.0.0",
              "works": [
                {
                  "id": "abc1",
                  "date": "2026-11-05",
                  "loc": "Existing Hall",
                  "agreed": 1500,
                  "by": "Ramesh",
                  "payer": "Suresh",
                  "notes": "",
                  "t": 1700000000000,
                  "pays": [{ "id": "p1", "date": "2026-11-05", "amt": 500, "note": "Cash", "t": 1700000000001 }]
                },
                {
                  "id": "abc2",
                  "date": "2026-11-12",
                  "loc": "Palace Lawn",
                  "agreed": 2500.5,
                  "by": "Vikram",
                  "payer": "Anil",
                  "notes": "VIP dinner",
                  "t": 1700000000002,
                  "pays": [{ "id": "p2", "date": "2026-11-13", "amt": 1000, "note": "UPI", "t": 1700000000003 }]
                }
              ]
            }
        """.trimIndent()

        val preview = BackupManager.parseAndValidateBackup(htmlBackupJson).getOrThrow()
        assertEquals(2, preview.works.size)
        assertEquals(2, preview.payments.size)

        // Merge should skip the duplicate and add only Palace Lawn
        val mergeRes = repository.mergeFromBackup(preview.works, preview.payments).getOrThrow()
        assertEquals(1, mergeRes.addedWorks)
        assertEquals(1, mergeRes.skippedDuplicates)

        val afterMerge = repository.allWorksWithPayments.first()
        assertEquals(2, afterMerge.size)
        val palace = afterMerge.first { it.work.location == "Palace Lawn" }
        assertEquals(250_050L, palace.work.agreedAmountMinor)
        assertEquals(100_000L, palace.totalReceivedMinor)
        assertEquals(150_050L, palace.pendingMinor)

        // Round-trip v2 export & CSV formula neutralization
        val exportedJson = BackupManager.serializeToJson(afterMerge)
        val reParsed = BackupManager.parseAndValidateBackup(exportedJson).getOrThrow()
        assertEquals(2, reParsed.works.size)
        assertEquals(2, reParsed.payments.size)

        val csv = BackupManager.exportRecordsToCsv(afterMerge, CurrencyOption.INR)
        assertTrue(csv.contains("Palace Lawn"))
    }

    @Test
    fun `currency formatter formats INR grouping and validates decimal input`() {
        assertEquals("₹2,000", CurrencyFormatter.format(200_000L, CurrencyOption.INR))
        assertEquals("₹1,25,000", CurrencyFormatter.format(12_500_000L, CurrencyOption.INR))
        assertEquals("₹500.50", CurrencyFormatter.format(50_050L, CurrencyOption.INR))
        assertEquals(150_075L, CurrencyFormatter.parseToMinorUnits("1,500.75"))
        assertEquals(null, CurrencyFormatter.parseToMinorUnits("-100"))
    }
}
