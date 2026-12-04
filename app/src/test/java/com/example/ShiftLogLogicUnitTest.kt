package com.example

import com.example.data.backup.BackupManager
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.ShiftLogDao
import com.example.data.local.WorkRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.data.repository.ShiftLogRepository
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsFilterState
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialCalculator
import com.example.domain.HistorySortOrder
import com.example.domain.PaymentStatus
import com.example.domain.ReportPeriodType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeShiftLogDao : ShiftLogDao {
    private val works = mutableListOf<WorkRecordEntity>()
    private val payments = mutableListOf<PaymentRecordEntity>()
    private var nextWorkId = 1L
    private var nextPaymentId = 1L
    private val state = MutableStateFlow<List<WorkWithPayments>>(emptyList())

    private fun emit() {
        val grouped = payments.groupBy { it.workId }
        state.value = works
            .sortedWith(compareByDescending<WorkRecordEntity> { it.workDate }.thenByDescending { it.createdAt })
            .map { w -> WorkWithPayments(w, grouped[w.id].orEmpty()) }
    }

    override fun observeAllWorksWithPayments(): Flow<List<WorkWithPayments>> = state

    override fun observeWorkWithPaymentsById(workId: Long): Flow<WorkWithPayments?> =
        state.map { list -> list.firstOrNull { it.work.id == workId } }

    override suspend fun getWorkWithPaymentsById(workId: Long): WorkWithPayments? =
        state.value.firstOrNull { it.work.id == workId }

    override suspend fun getAllWorksWithPaymentsOnce(): List<WorkWithPayments> = state.value

    override suspend fun insertWork(work: WorkRecordEntity): Long {
        val id = if (work.id > 0L) work.id else nextWorkId++
        nextWorkId = maxOf(nextWorkId, id + 1L)
        works.add(work.copy(id = id))
        emit()
        return id
    }

    override suspend fun updateWork(work: WorkRecordEntity) {
        val idx = works.indexOfFirst { it.id == work.id }
        if (idx >= 0) works[idx] = work
        emit()
    }

    override suspend fun deleteWorkById(workId: Long) {
        works.removeAll { it.id == workId }
        payments.removeAll { it.workId == workId }
        emit()
    }

    override suspend fun insertPayment(payment: PaymentRecordEntity): Long {
        val id = if (payment.id > 0L) payment.id else nextPaymentId++
        nextPaymentId = maxOf(nextPaymentId, id + 1L)
        payments.add(payment.copy(id = id))
        emit()
        return id
    }

    override suspend fun updatePayment(payment: PaymentRecordEntity) {
        val idx = payments.indexOfFirst { it.id == payment.id }
        if (idx >= 0) payments[idx] = payment
        emit()
    }

    override suspend fun deletePaymentById(paymentId: Long) {
        payments.removeAll { it.id == paymentId }
        emit()
    }

    override suspend fun getPaymentById(paymentId: Long): PaymentRecordEntity? =
        payments.firstOrNull { it.id == paymentId }

    override suspend fun deleteAllPayments() {
        payments.clear()
        emit()
    }

    override suspend fun deleteAllWorks() {
        works.clear()
        emit()
    }

    override suspend fun insertWorksRaw(works: List<WorkRecordEntity>) {
        works.forEach { w ->
            this.works.removeAll { it.id == w.id }
            this.works.add(w)
            nextWorkId = maxOf(nextWorkId, w.id + 1L)
        }
        emit()
    }

    override suspend fun insertPaymentsRaw(payments: List<PaymentRecordEntity>) {
        payments.forEach { p ->
            this.payments.removeAll { it.id == p.id }
            this.payments.add(p)
            nextPaymentId = maxOf(nextPaymentId, p.id + 1L)
        }
        emit()
    }
}

class ShiftLogLogicUnitTest {

    @Test
    fun `net earnings, tips, personal expenses, and going returning travel calculate accurately`() = runTest {
        val repo = ShiftLogRepository(FakeShiftLogDao())

        // Exact example from specification:
        // Work Payment: ₹1,500, Tips: ₹100, Personal: ₹50, Going: ₹30, Returning: ₹30 -> Net: ₹1,490
        val wid = repo.addWork(
            workDate = "2026-12-03",
            location = "Grand Horizon Banquet",
            description = "Evening reception",
            agreedAmountMinor = 150_000L,
            initialReceivedMinor = 100_000L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Suresh",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
            tipsMinor = 10_000L,
            personalExpensesMinor = 5_000L,
            goingExpenseMinor = 3_000L,
            returningExpenseMinor = 3_000L,
        ).getOrThrow()

        val item = repo.getWorkById(wid)!!
        assertEquals(150_000L, item.work.agreedAmountMinor)
        assertEquals(10_000L, item.tipsMinor)
        assertEquals(160_000L, item.grossEarningsMinor)
        assertEquals(5_000L, item.personalExpensesMinor)
        assertEquals(3_000L, item.goingExpenseMinor)
        assertEquals(3_000L, item.returningExpenseMinor)
        assertEquals(6_000L, item.totalTravelExpenseMinor)
        assertEquals(11_000L, item.totalExpensesMinor)
        assertEquals(149_000L, item.netEarningsMinor)
        // Pending tracks regular work payment only (1500 - 1000 = 500)
        assertEquals(100_000L, item.totalReceivedMinor)
        assertEquals(50_000L, item.pendingMinor)
        assertEquals(PaymentStatus.PARTIALLY_PAID, item.paymentStatus)

        // Legacy/empty optional fields default to 0 and work seamlessly
        val legacyId = repo.addWork(
            workDate = "2026-12-04",
            location = "Emerald Lawn",
            description = "",
            agreedAmountMinor = 200_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "Kiran",
            paymentResponsiblePerson = "Manoj",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val legacy = repo.getWorkById(legacyId)!!
        assertEquals(0L, legacy.tipsMinor)
        assertEquals(0L, legacy.personalExpensesMinor)
        assertEquals(0L, legacy.goingExpenseMinor)
        assertEquals(0L, legacy.returningExpenseMinor)
        assertEquals(0L, legacy.totalTravelExpenseMinor)
        assertEquals(200_000L, legacy.grossEarningsMinor)
        assertEquals(200_000L, legacy.netEarningsMinor)
        assertEquals(200_000L, legacy.pendingMinor)

        // Negative optional expenses/tips are rejected
        assertTrue(
            repo.addWork(
                "2026-12-05", "Hall", "", 100_000L, 0L, "", "", "", "", "", "",
                tipsMinor = -100L,
            ).isFailure
        )
        assertTrue(
            repo.addWork(
                "2026-12-05", "Hall", "", 100_000L, 0L, "", "", "", "", "", "",
                goingExpenseMinor = -50L,
            ).isFailure
        )

        // Editing tips/expenses preserves existing payments with zero double counting
        repo.updateWork(
            workId = wid,
            workDate = "2026-12-03",
            location = "Grand Horizon Banquet",
            description = "Evening reception",
            agreedAmountMinor = 150_000L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Suresh",
            startTime = "",
            endTime = "",
            notes = "Updated",
            overpaymentReason = "",
            tipsMinor = 20_000L,
            personalExpensesMinor = 5_000L,
            goingExpenseMinor = 4_000L,
            returningExpenseMinor = 4_000L,
        ).getOrThrow()

        val edited = repo.getWorkById(wid)!!
        assertEquals(1, edited.payments.size)
        assertEquals(100_000L, edited.totalReceivedMinor)
        assertEquals(170_000L, edited.grossEarningsMinor)
        assertEquals(8_000L, edited.totalTravelExpenseMinor)
        assertEquals(157_000L, edited.netEarningsMinor)
    }

    @Test
    fun `partial payments, duplicate guards, edits, and deletes compute accurately`() = runTest {
        val repo = ShiftLogRepository(FakeShiftLogDao())

        val wid = repo.addWork(
            workDate = "2026-11-10",
            location = "Royal Orchid Banquet",
            description = "Wedding dinner",
            agreedAmountMinor = 200_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "Ramesh",
            paymentResponsiblePerson = "Suresh",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        assertTrue(
            repo.addWork(
                "2026-11-10", "royal orchid banquet", "", 200_000L, 0L,
                "ramesh", "suresh", "", "", "", ""
            ).isFailure
        )

        repo.addPayment(wid, 50_000L, "2026-11-11", "Suresh", "Part 1", "").getOrThrow()
        repo.addPayment(wid, 50_000L, "2026-11-12", "Suresh", "Part 2", "").getOrThrow()
        repo.addPayment(wid, 50_000L, "2026-11-13", "Suresh", "Part 3", "").getOrThrow()

        assertTrue(repo.addPayment(wid, 50_000L, "2026-11-13", "Suresh", "Part 3", "").isFailure)

        var w = repo.getWorkById(wid)!!
        assertEquals(150_000L, w.totalReceivedMinor)
        assertEquals(50_000L, w.pendingMinor)
        assertEquals(PaymentStatus.PARTIALLY_PAID, w.paymentStatus)

        repo.addPayment(wid, 50_000L, "2026-11-14", "Suresh", "Final", "").getOrThrow()
        w = repo.getWorkById(wid)!!
        assertEquals(200_000L, w.totalReceivedMinor)
        assertEquals(0L, w.pendingMinor)
        assertEquals(PaymentStatus.PAID, w.paymentStatus)

        repo.deleteWork(wid).getOrThrow()
        assertTrue(repo.allWorksWithPayments.first().isEmpty())
    }

    @Test
    fun `monthly and yearly reports aggregate tips, personal, travel, gross, net, and pending accurately`() = runTest {
        val repo = ShiftLogRepository(FakeShiftLogDao())

        repo.addWork(
            "2026-11-05", "Taj Hall", "", 150_000L, 150_000L, "Kiran", "Manoj", "", "", "", "",
            tipsMinor = 10_000L, personalExpensesMinor = 5_000L, goingExpenseMinor = 3_000L, returningExpenseMinor = 3_000L,
        ).getOrThrow()
        repo.addWork(
            "2026-11-05", "Emerald Lawn", "", 250_000L, 100_000L, "Deepak", "Manoj", "", "", "", "",
            tipsMinor = 15_000L, personalExpensesMinor = 0L, goingExpenseMinor = 5_000L, returningExpenseMinor = 4_000L,
        ).getOrThrow()
        repo.addWork(
            "2026-11-29", "Taj Hall", "", 200_000L, 0L, "Ramesh", "Anil", "", "", "", "",
        ).getOrThrow()

        val all = repo.allWorksWithPayments.first()
        assertEquals(listOf("Taj Hall", "Emerald Lawn"), FinancialCalculator.recentLocations(all))

        val report = FinancialCalculator.buildCombinedReport(all, 2026, 11, 2026)
        val ms = report.monthSummary
        assertEquals(2, ms.workDaysCount)
        assertEquals(3, ms.shiftsCount)
        assertEquals(600_000L, ms.totalWorkPaymentMinor)
        assertEquals(25_000L, ms.totalTipsMinor)
        assertEquals(625_000L, ms.totalGrossEarningsMinor)
        assertEquals(5_000L, ms.totalPersonalExpensesMinor)
        assertEquals(8_000L, ms.totalGoingExpenseMinor)
        assertEquals(7_000L, ms.totalReturningExpenseMinor)
        assertEquals(15_000L, ms.totalTravelExpensesMinor)
        assertEquals(20_000L, ms.totalExpensesMinor)
        assertEquals(605_000L, ms.totalNetEarningsMinor)
        assertEquals(250_000L, ms.totalReceivedMinor)
        assertEquals(350_000L, ms.totalPendingMinor)
        assertEquals(200_000L, report.weeklyBuckets[4].netEarningsMinor)
        assertEquals(1, report.allPaidCount)
        assertEquals(1, report.allPartiallyPaidCount)
        assertEquals(1, report.allPendingCount)
        assertEquals(3, report.monthlyBuckets[10].jobsCount)
        assertEquals(605_000L, report.yearlySummary.totalNetEarningsMinor)

        val filtered = FinancialCalculator.filterHistoryWorks(
            works = all,
            query = "Deepak",
            fromDateIso = "2026-11-01",
            toDateIso = "2026-11-10",
            statusFilter = PaymentStatus.PARTIALLY_PAID,
            sortOrder = HistorySortOrder.OLDEST_FIRST,
        )
        assertEquals(1, filtered.size)
        assertEquals("Emerald Lawn", filtered.first().work.location)

        val mergeRes = repo.mergeFromBackup(
            works = listOf(
                WorkRecordEntity(id = 10L, workDate = "2026-11-05", location = "Taj Hall", description = "", agreedAmountMinor = 150_000L, takenByPerson = "Kiran", paymentResponsiblePerson = "Manoj"),
                WorkRecordEntity(id = 11L, workDate = "2026-11-18", location = "Palace Garden", description = "", agreedAmountMinor = 180_000L, takenByPerson = "Ajay", paymentResponsiblePerson = "Manoj", tipsMinor = 5_000L, goingExpenseMinor = 2_000L, returningExpenseMinor = 2_000L),
            ),
            payments = listOf(
                PaymentRecordEntity(id = 20L, workId = 11L, amountMinor = 80_000L, paymentDate = "2026-11-19", paidByPerson = "Manoj", notes = "UPI")
            ),
        ).getOrThrow()
        assertEquals(1, mergeRes.addedWorks)
        assertEquals(1, mergeRes.skippedDuplicates)

        val afterMerge = repo.allWorksWithPayments.first()
        assertEquals(4, afterMerge.size)
        val palace = afterMerge.first { it.work.location == "Palace Garden" }
        assertEquals(80_000L, palace.totalReceivedMinor)
        assertEquals(100_000L, palace.pendingMinor)
        assertEquals(181_000L, palace.netEarningsMinor)

        assertEquals(30, DateUtils.daysInMonth(2026, 11))
        assertEquals(6, DateUtils.firstDayOfMonthMondayOffset(2026, 11))
        assertEquals("₹1,25,000", CurrencyFormatter.format(12_500_000L, CurrencyOption.INR))
    }

    @Test
    fun `advanced analytics supports daily, weekly, monthly, yearly, custom filters and monthly comparison`() = runTest {
        val repo = ShiftLogRepository(FakeShiftLogDao())

        // October 2026 shifts
        repo.addWork(
            "2026-10-12", "Lotus Ballroom", "", 180_000L, 180_000L, "Ramesh", "Suresh", "", "", "", "",
            tipsMinor = 10_000L, personalExpensesMinor = 5_000L, goingExpenseMinor = 3_000L, returningExpenseMinor = 2_000L,
        ).getOrThrow()

        // November 2026 shifts (higher earnings, higher tips, 2 jobs)
        repo.addWork(
            "2026-11-16", "Grand Palace", "", 200_000L, 200_000L, "Kiran", "Manoj", "", "", "", "",
            tipsMinor = 25_000L, personalExpensesMinor = 4_000L, goingExpenseMinor = 3_000L, returningExpenseMinor = 3_000L,
        ).getOrThrow()
        repo.addWork(
            "2026-11-18", "Crown Gardens", "", 150_000L, 50_000L, "Kiran", "Manoj", "", "", "", "",
            tipsMinor = 5_000L, personalExpensesMinor = 2_000L, goingExpenseMinor = 2_000L, returningExpenseMinor = 2_000L,
        ).getOrThrow()

        val all = repo.allWorksWithPayments.first()

        // 1. Daily Filter (2026-11-16)
        val daily = AnalyticsEngine.buildReport(
            allWorks = all,
            filter = AnalyticsFilterState(
                periodType = ReportPeriodType.DAILY,
                selectedDateIso = "2026-11-16",
            ),
            todayIso = "2026-11-18",
        )
        assertEquals(1, daily.summary.shiftsCount)
        assertEquals(225_000L, daily.summary.totalGrossEarningsMinor)
        assertEquals(10_000L, daily.summary.totalExpensesMinor)
        assertEquals(215_000L, daily.summary.totalNetEarningsMinor)
        assertEquals(7, daily.primaryChartBuckets.size)

        // 2. Weekly Filter (Mon 2026-11-16 .. Sun 2026-11-22)
        val weekly = AnalyticsEngine.buildReport(
            allWorks = all,
            filter = AnalyticsFilterState(
                periodType = ReportPeriodType.WEEKLY,
                weekAnchorIso = "2026-11-18",
            ),
            todayIso = "2026-11-18",
        )
        assertEquals("2026-11-16", weekly.rangeStartIso)
        assertEquals("2026-11-22", weekly.rangeEndIso)
        assertEquals(2, weekly.summary.shiftsCount)
        assertEquals(30_000L, weekly.tipsAnalytics.totalTipsMinor)
        assertEquals(25_000L, weekly.tipsAnalytics.highestTipJob?.tipsMinor)
        assertEquals(15_000L, weekly.tipsAnalytics.averageTipsPerJobMinor)
        assertEquals(250_000L, weekly.paymentAnalytics.totalReceivedMinor)
        assertEquals(100_000L, weekly.paymentAnalytics.totalPendingMinor)
        assertEquals(1, weekly.paymentAnalytics.fullyPaidJobsCount)
        assertEquals(1, weekly.paymentAnalytics.partiallyPaidJobsCount)
        assertEquals(0, weekly.paymentAnalytics.unpaidJobsCount)

        // 3. Monthly Filter + Monthly Comparison (Nov 2026 vs Oct 2026)
        val monthly = AnalyticsEngine.buildReport(
            allWorks = all,
            filter = AnalyticsFilterState(
                periodType = ReportPeriodType.MONTHLY,
                monthYear = 2026,
                month1Based = 11,
                compareMonthAYear = 2026,
                compareMonthA = 11,
                compareMonthBYear = 2026,
                compareMonthB = 10,
            ),
            todayIso = "2026-11-18",
        )
        assertEquals(364_000L, monthly.summary.totalNetEarningsMinor) // (2250-100) + (1550-60) = 2150 + 1490 = 3640
        assertEquals(10_000L, monthly.expenseAnalytics.totalTravelExpenseMinor)
        assertEquals(6_000L, monthly.expenseAnalytics.personalExpensesMinor)
        assertEquals(16_000L, monthly.expenseAnalytics.totalExpensesMinor)
        assertEquals(184_000L, monthly.monthlyComparison.netDelta.diff) // 3640 - 1800 = +1840
        assertEquals(1L, monthly.monthlyComparison.jobsDelta.diff)       // 2 - 1 = +1
        assertEquals(20_000L, monthly.monthlyComparison.tipsDelta.diff)  // 300 - 100 = +200
        assertEquals("November 2026", monthly.bestPerformance.bestEarningMonth?.label)
        assertEquals("Grand Palace", monthly.bestPerformance.highestEarningJob?.location)
        assertEquals("November 2026", monthly.workStatistics.mostActiveMonth?.label)

        // 4. Custom Date Range & CSV export verification
        val custom = AnalyticsEngine.buildReport(
            allWorks = all,
            filter = AnalyticsFilterState(
                periodType = ReportPeriodType.CUSTOM,
                customStartIso = "2026-10-01",
                customEndIso = "2026-11-30",
            ),
            todayIso = "2026-11-18",
        )
        assertEquals(3, custom.summary.shiftsCount)
        assertEquals(544_000L, custom.summary.totalNetEarningsMinor)

        val csv = BackupManager.exportAnalyticsReportToCsv(custom, CurrencyOption.INR)
        assertTrue(csv.contains("SHIFTLOG Advanced Analytics Report"))
        assertTrue(csv.contains("Grand Palace"))
        assertTrue(csv.contains("Lotus Ballroom"))
        assertTrue(csv.contains("5440.00"))

        // 5. Honest empty state when no records exist
        val emptyReport = AnalyticsEngine.buildReport(emptyList(), AnalyticsFilterState())
        assertEquals(0, emptyReport.summary.shiftsCount)
        assertNull(emptyReport.bestPerformance.bestEarningMonth)
        assertNull(emptyReport.bestPerformance.highestEarningDay)
        assertNull(emptyReport.bestPerformance.highestEarningJob)
        assertNull(emptyReport.tipsAnalytics.highestTipJob)
    }
}
