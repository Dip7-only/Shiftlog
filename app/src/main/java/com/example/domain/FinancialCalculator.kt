package com.example.domain

import com.example.data.local.PaymentRecordEntity
import com.example.data.local.WorkRecordEntity
import com.example.data.local.WorkWithPayments

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    PARTIALLY_PAID("Partially paid"),
    PENDING("Pending"),
}

enum class HistorySortOrder(val label: String) {
    NEWEST_FIRST("Newest first"),
    OLDEST_FIRST("Oldest first"),
}

data class FinancialSummary(
    /** Sum of regular agreed work payments (excluding tips). */
    val totalWorkPaymentMinor: Long = 0L,
    /** Sum of optional tips received. */
    val totalTipsMinor: Long = 0L,
    /** Gross Earnings = Work Payments + Tips Received. */
    val totalGrossEarningsMinor: Long = 0L,
    /** Sum of optional personal expenses. */
    val totalPersonalExpensesMinor: Long = 0L,
    /** Sum of optional going travel expenses. */
    val totalGoingExpenseMinor: Long = 0L,
    /** Sum of optional returning travel expenses. */
    val totalReturningExpenseMinor: Long = 0L,
    /** Total Travel Expenses = Going + Returning. */
    val totalTravelExpensesMinor: Long = 0L,
    /** Total Expenses = Personal + Going + Returning. */
    val totalExpensesMinor: Long = 0L,
    /** Net Earnings = Work Payment + Tips - Personal - Going - Returning. */
    val totalNetEarningsMinor: Long = 0L,
    /** Sum of all recorded payments received for work. */
    val totalReceivedMinor: Long = 0L,
    /** Sum of max(0, agreed - received) per work record. */
    val totalPendingMinor: Long = 0L,
    /** Distinct calendar dates worked. */
    val workDaysCount: Int = 0,
    /** Total number of jobs/shifts completed. */
    val shiftsCount: Int = 0,
    /** Average net earnings per distinct work day. */
    val averageEarningsPerWorkDayMinor: Long = 0L,
) {
    /** Backward-compatible alias for regular work payments sum. */
    val totalEarningsMinor: Long
        get() = totalWorkPaymentMinor
}

data class ChartBucket(
    val label: String,
    val fullLabel: String,
    val jobsCount: Int,
    val workPaymentMinor: Long,
    val tipsMinor: Long,
    val grossEarningsMinor: Long,
    val personalExpensesMinor: Long,
    val goingExpenseMinor: Long,
    val returningExpenseMinor: Long,
    val totalTravelExpensesMinor: Long,
    val totalExpensesMinor: Long,
    val netEarningsMinor: Long,
    val receivedMinor: Long,
    val pendingMinor: Long,
) {
    val earningsMinor: Long
        get() = workPaymentMinor
}

data class MonthlyAndYearlyReportData(
    val monthYear: Int,
    val month1Based: Int,
    val monthLabel: String,
    val monthSummary: FinancialSummary,
    val weeklyBuckets: List<ChartBucket>,
    val allTimeSummary: FinancialSummary,
    val allPaidCount: Int,
    val allPartiallyPaidCount: Int,
    val allPendingCount: Int,
    val reportYear: Int,
    val yearlySummary: FinancialSummary,
    val monthlyBuckets: List<ChartBucket>,
    val worksInSelectedMonth: List<WorkWithPayments>,
)

data class PaymentHistoryRow(
    val payment: PaymentRecordEntity,
    val work: WorkRecordEntity,
)

object FinancialCalculator {

    fun calculateStatus(agreedMinor: Long, receivedMinor: Long): PaymentStatus {
        return when {
            agreedMinor <= 0L -> PaymentStatus.PAID
            receivedMinor <= 0L -> PaymentStatus.PENDING
            receivedMinor >= agreedMinor -> PaymentStatus.PAID
            else -> PaymentStatus.PARTIALLY_PAID
        }
    }

    /**
     * Authoritative SHIFTLOG earnings & expense aggregation:
     * - Gross Earnings = Work Payment + Tips Received
     * - Total Travel Expense = Going Expense + Returning Expense
     * - Total Expenses = Personal Expenses + Going Expense + Returning Expense
     * - Net Earnings = Work Payment + Tips Received - Personal Expenses - Going Expense - Returning Expense
     * - Total Pending = sum of max(0, agreed - received) per work record (keeps payment records intact)
     */
    fun calculateSummary(works: List<WorkWithPayments>): FinancialSummary {
        if (works.isEmpty()) return FinancialSummary()
        val totalWorkPayment = works.sumOf { it.work.agreedAmountMinor }
        val totalTips = works.sumOf { it.tipsMinor }
        val totalGross = works.sumOf { it.grossEarningsMinor }
        val totalPersonal = works.sumOf { it.personalExpensesMinor }
        val totalGoing = works.sumOf { it.goingExpenseMinor }
        val totalReturning = works.sumOf { it.returningExpenseMinor }
        val totalTravel = works.sumOf { it.totalTravelExpenseMinor }
        val totalExpenses = works.sumOf { it.totalExpensesMinor }
        val totalNet = works.sumOf { it.netEarningsMinor }
        val totalReceived = works.sumOf { it.totalReceivedMinor }
        val totalPending = works.sumOf { it.pendingMinor }
        val distinctDays = works.map { it.work.workDate }.distinct().size
        val averagePerDay = if (distinctDays > 0) totalNet / distinctDays else 0L

        return FinancialSummary(
            totalWorkPaymentMinor = totalWorkPayment,
            totalTipsMinor = totalTips,
            totalGrossEarningsMinor = totalGross,
            totalPersonalExpensesMinor = totalPersonal,
            totalGoingExpenseMinor = totalGoing,
            totalReturningExpenseMinor = totalReturning,
            totalTravelExpensesMinor = totalTravel,
            totalExpensesMinor = totalExpenses,
            totalNetEarningsMinor = totalNet,
            totalReceivedMinor = totalReceived,
            totalPendingMinor = totalPending,
            workDaysCount = distinctDays,
            shiftsCount = works.size,
            averageEarningsPerWorkDayMinor = averagePerDay,
        )
    }

    /** Distinct previously used work locations ordered by most recently used (case-insensitive deduplication). */
    fun recentLocations(works: List<WorkWithPayments>, limit: Int = 10): List<String> {
        val seen = LinkedHashSet<String>()
        val result = mutableListOf<String>()
        val sorted = works.sortedWith(
            compareByDescending<WorkWithPayments> { it.work.workDate }
                .thenByDescending { it.work.createdAt }
        )
        for (item in sorted) {
            val loc = item.work.location.trim()
            if (loc.isNotEmpty() && seen.add(loc.lowercase())) {
                result.add(loc)
                if (result.size >= limit) break
            }
        }
        return result
    }

    fun filterHistoryWorks(
        works: List<WorkWithPayments>,
        query: String,
        fromDateIso: String?,
        toDateIso: String?,
        statusFilter: PaymentStatus?,
        sortOrder: HistorySortOrder,
    ): List<WorkWithPayments> {
        val q = query.trim().lowercase()
        val filtered = works.filter { item ->
            val w = item.work
            val matchesDate = DateUtils.isDateInRange(w.workDate, fromDateIso, toDateIso)
            val matchesStatus = statusFilter == null || item.paymentStatus == statusFilter
            val matchesQuery = q.isEmpty() ||
                w.location.lowercase().contains(q) ||
                w.takenByPerson.lowercase().contains(q) ||
                w.paymentResponsiblePerson.lowercase().contains(q) ||
                w.description.lowercase().contains(q) ||
                w.notes.lowercase().contains(q) ||
                w.workDate.contains(q) ||
                DateUtils.formatDisplayDate(w.workDate).lowercase().contains(q) ||
                item.payments.any { it.paidByPerson.lowercase().contains(q) }
            matchesDate && matchesStatus && matchesQuery
        }
        return when (sortOrder) {
            HistorySortOrder.NEWEST_FIRST -> filtered.sortedWith(
                compareByDescending<WorkWithPayments> { it.work.workDate }
                    .thenByDescending { it.work.createdAt }
            )
            HistorySortOrder.OLDEST_FIRST -> filtered.sortedWith(
                compareBy<WorkWithPayments> { it.work.workDate }
                    .thenBy { it.work.createdAt }
            )
        }
    }

    fun buildWeeklyBucketsForMonth(
        allWorks: List<WorkWithPayments>,
        year: Int,
        month1Based: Int,
    ): List<ChartBucket> {
        val monthPrefix = DateUtils.monthPrefix(year, month1Based)
        val monthWorks = allWorks.filter { it.work.workDate.startsWith(monthPrefix) }
        val weekLabels = listOf("W1", "W2", "W3", "W4", "W5")
        val weekFullLabels = listOf("Days 1–7", "Days 8–14", "Days 15–21", "Days 22–28", "Days 29+")
        val groupedByWeek = monthWorks.groupBy { DateUtils.weekOfMonthFiveBucket(it.work.workDate) }
        return weekLabels.mapIndexed { idx, lbl ->
            val list = groupedByWeek[idx].orEmpty()
            val agg = calculateSummary(list)
            ChartBucket(
                label = lbl,
                fullLabel = weekFullLabels[idx],
                jobsCount = agg.shiftsCount,
                workPaymentMinor = agg.totalWorkPaymentMinor,
                tipsMinor = agg.totalTipsMinor,
                grossEarningsMinor = agg.totalGrossEarningsMinor,
                personalExpensesMinor = agg.totalPersonalExpensesMinor,
                goingExpenseMinor = agg.totalGoingExpenseMinor,
                returningExpenseMinor = agg.totalReturningExpenseMinor,
                totalTravelExpensesMinor = agg.totalTravelExpensesMinor,
                totalExpensesMinor = agg.totalExpensesMinor,
                netEarningsMinor = agg.totalNetEarningsMinor,
                receivedMinor = agg.totalReceivedMinor,
                pendingMinor = agg.totalPendingMinor,
            )
        }
    }

    fun buildCombinedReport(
        allWorks: List<WorkWithPayments>,
        monthYear: Int,
        month1Based: Int,
        reportYear: Int,
    ): MonthlyAndYearlyReportData {
        val monthPrefix = DateUtils.monthPrefix(monthYear, month1Based)
        val monthWorks = allWorks.filter { it.work.workDate.startsWith(monthPrefix) }
        val monthSummary = calculateSummary(monthWorks)
        val weeklyBuckets = buildWeeklyBucketsForMonth(allWorks, monthYear, month1Based)

        val allTimeSummary = calculateSummary(allWorks)
        val allPaid = allWorks.count { it.paymentStatus == PaymentStatus.PAID }
        val allPart = allWorks.count { it.paymentStatus == PaymentStatus.PARTIALLY_PAID }
        val allPend = allWorks.count { it.paymentStatus == PaymentStatus.PENDING }

        val yearPrefix = "$reportYear-"
        val yearWorks = allWorks.filter { it.work.workDate.startsWith(yearPrefix) }
        val yearlySummary = calculateSummary(yearWorks)
        val groupedByMonth = yearWorks.groupBy { DateUtils.parseIsoParts(it.work.workDate)?.second ?: 1 }
        val monthlyBuckets = (1..12).map { m ->
            val list = groupedByMonth[m].orEmpty()
            val agg = calculateSummary(list)
            val shortName = DateUtils.shortMonthName(m)
            ChartBucket(
                label = shortName.take(1),
                fullLabel = shortName,
                jobsCount = agg.shiftsCount,
                workPaymentMinor = agg.totalWorkPaymentMinor,
                tipsMinor = agg.totalTipsMinor,
                grossEarningsMinor = agg.totalGrossEarningsMinor,
                personalExpensesMinor = agg.totalPersonalExpensesMinor,
                goingExpenseMinor = agg.totalGoingExpenseMinor,
                returningExpenseMinor = agg.totalReturningExpenseMinor,
                totalTravelExpensesMinor = agg.totalTravelExpensesMinor,
                totalExpensesMinor = agg.totalExpensesMinor,
                netEarningsMinor = agg.totalNetEarningsMinor,
                receivedMinor = agg.totalReceivedMinor,
                pendingMinor = agg.totalPendingMinor,
            )
        }

        return MonthlyAndYearlyReportData(
            monthYear = monthYear,
            month1Based = month1Based,
            monthLabel = DateUtils.formatMonthYear(monthYear, month1Based),
            monthSummary = monthSummary,
            weeklyBuckets = weeklyBuckets,
            allTimeSummary = allTimeSummary,
            allPaidCount = allPaid,
            allPartiallyPaidCount = allPart,
            allPendingCount = allPend,
            reportYear = reportYear,
            yearlySummary = yearlySummary,
            monthlyBuckets = monthlyBuckets,
            worksInSelectedMonth = monthWorks,
        )
    }
}
