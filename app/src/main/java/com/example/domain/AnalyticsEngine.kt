package com.example.domain

import com.example.data.local.WorkWithPayments
import kotlin.math.max
import kotlin.math.roundToLong

enum class ReportPeriodType(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly"),
    CUSTOM("Custom"),
}

data class AnalyticsFilterState(
    val periodType: ReportPeriodType = ReportPeriodType.MONTHLY,
    val selectedDateIso: String = DateUtils.todayIso(),
    val weekAnchorIso: String = DateUtils.todayIso(),
    val monthYear: Int = DateUtils.currentYear(),
    val month1Based: Int = DateUtils.currentMonth(),
    val reportYear: Int = DateUtils.currentYear(),
    val customStartIso: String = DateUtils.monthRange(DateUtils.currentYear(), DateUtils.currentMonth()).first,
    val customEndIso: String = DateUtils.todayIso(),
    val compareMonthAYear: Int = DateUtils.currentYear(),
    val compareMonthA: Int = DateUtils.currentMonth(),
    val compareMonthBYear: Int = DateUtils.shiftYearMonth(DateUtils.currentYear(), DateUtils.currentMonth(), -1).first,
    val compareMonthB: Int = DateUtils.shiftYearMonth(DateUtils.currentYear(), DateUtils.currentMonth(), -1).second,
)

data class HighlightedMonthInsight(
    val year: Int,
    val month1Based: Int,
    val label: String,
    val netEarningsMinor: Long,
    val grossEarningsMinor: Long,
    val jobsCount: Int,
)

data class HighlightedDayInsight(
    val dateIso: String,
    val formattedDate: String,
    val netEarningsMinor: Long,
    val grossEarningsMinor: Long,
    val jobsCount: Int,
)

data class HighlightedJobInsight(
    val workId: Long,
    val dateIso: String,
    val location: String,
    val grossEarningsMinor: Long,
    val netEarningsMinor: Long,
    val tipsMinor: Long,
)

data class TipsByDateRow(
    val workId: Long,
    val dateIso: String,
    val location: String,
    val tipsMinor: Long,
    val grossEarningsMinor: Long,
)

data class TipsAnalyticsData(
    val totalTipsMinor: Long = 0L,
    val averageTipsPerJobMinor: Long = 0L,
    val tippedJobsCount: Int = 0,
    val highestTipJob: HighlightedJobInsight? = null,
    val tipsByMonthBuckets: List<ChartBucket> = emptyList(),
    val tipsByDate: List<TipsByDateRow> = emptyList(),
)

data class ExpenseAnalyticsData(
    val personalExpensesMinor: Long = 0L,
    val goingExpenseMinor: Long = 0L,
    val returningExpenseMinor: Long = 0L,
    val totalTravelExpenseMinor: Long = 0L,
    val totalExpensesMinor: Long = 0L,
    val averageExpensePerJobMinor: Long = 0L,
    val monthlyExpenseBuckets: List<ChartBucket> = emptyList(),
)

data class WorkStatisticsData(
    val totalJobsInPeriod: Int = 0,
    val workDaysInPeriod: Int = 0,
    val jobsTodayCount: Int = 0,
    val jobsThisWeekCount: Int = 0,
    val jobsThisMonthCount: Int = 0,
    val jobsThisYearCount: Int = 0,
    val averageJobsPerWeek: Double = 0.0,
    val mostActiveMonth: HighlightedMonthInsight? = null,
    val heatmapYear: Int = DateUtils.currentYear(),
    val heatmapMonth1Based: Int = DateUtils.currentMonth(),
    val heatmapJobCountsByDate: Map<String, Int> = emptyMap(),
    val heatmapNetByDate: Map<String, Long> = emptyMap(),
)

data class PaymentAnalyticsData(
    val totalReceivedMinor: Long = 0L,
    val totalPendingMinor: Long = 0L,
    val fullyPaidJobsCount: Int = 0,
    val partiallyPaidJobsCount: Int = 0,
    val unpaidJobsCount: Int = 0,
    val collectionRatePercent: Int = 0,
    val paymentCollectionHistory: List<PaymentHistoryRow> = emptyList(),
)

data class ComparisonDelta(
    val monthAMinorOrCount: Long,
    val monthBMinorOrCount: Long,
    val diff: Long,
    val percentChange: Int?,
)

data class MonthlyComparisonData(
    val monthALabel: String,
    val monthBLabel: String,
    val monthAYear: Int,
    val monthA: Int,
    val monthBYear: Int,
    val monthB: Int,
    val monthASummary: FinancialSummary,
    val monthBSummary: FinancialSummary,
    val grossDelta: ComparisonDelta,
    val netDelta: ComparisonDelta,
    val expensesDelta: ComparisonDelta,
    val tipsDelta: ComparisonDelta,
    val jobsDelta: ComparisonDelta,
    val receivedDelta: ComparisonDelta,
)

data class BestPerformanceInsights(
    val bestEarningMonth: HighlightedMonthInsight? = null,
    val highestEarningDay: HighlightedDayInsight? = null,
    val highestEarningJob: HighlightedJobInsight? = null,
    val averageNetPerJobMinor: Long = 0L,
    val averageGrossPerJobMinor: Long = 0L,
    val mostActiveMonth: HighlightedMonthInsight? = null,
    val totalJobsCompleted: Int = 0,
    val totalTipsReceivedMinor: Long = 0L,
)

data class AdvancedAnalyticsReport(
    val periodType: ReportPeriodType,
    val periodLabel: String,
    val rangeStartIso: String,
    val rangeEndIso: String,
    val summary: FinancialSummary,
    val worksInPeriod: List<WorkWithPayments>,
    val primaryChartTitle: String,
    val primaryChartBuckets: List<ChartBucket>,
    val yearlyMonthlyBuckets: List<ChartBucket>,
    val trendYear: Int,
    val expenseAnalytics: ExpenseAnalyticsData,
    val tipsAnalytics: TipsAnalyticsData,
    val workStatistics: WorkStatisticsData,
    val paymentAnalytics: PaymentAnalyticsData,
    val monthlyComparison: MonthlyComparisonData,
    val bestPerformance: BestPerformanceInsights,
)

/**
 * Pure-Kotlin analytics engine driving all SHIFTLOG v4.0.0 reports, charts, comparisons,
 * insights, PDF generation, and CSV exports solely from real saved Room records.
 */
object AnalyticsEngine {

    fun buildReport(
        allWorks: List<WorkWithPayments>,
        filter: AnalyticsFilterState,
        todayIso: String = DateUtils.todayIso(),
    ): AdvancedAnalyticsReport {
        val (rangeStart, rangeEnd, periodLabel) = resolvePeriodBounds(filter)
        val periodWorks = allWorks
            .filter { DateUtils.isDateInRange(it.work.workDate, rangeStart, rangeEnd) }
            .sortedWith(
                compareByDescending<WorkWithPayments> { it.work.workDate }
                    .thenByDescending { it.work.createdAt }
            )

        val summary = FinancialCalculator.calculateSummary(periodWorks)

        // Primary Gross vs Net trend buckets tailored to the active filter
        val (primaryChartTitle, primaryChartBuckets) = buildPrimaryBuckets(
            allWorks = allWorks,
            periodWorks = periodWorks,
            filter = filter,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
        )

        // 12-month buckets for the active trend year (supports Monthly Earnings Comparison,
        // Tips by Month, Monthly Expense Trends, and Personal Expense Trends)
        val trendYear = resolveTrendYear(filter)
        val yearlyMonthlyBuckets = buildTwelveMonthBuckets(allWorks, trendYear)

        val expenseAnalytics = buildExpenseAnalytics(
            summary = summary,
            yearlyMonthlyBuckets = yearlyMonthlyBuckets,
        )

        val tipsAnalytics = buildTipsAnalytics(
            periodWorks = periodWorks,
            yearlyMonthlyBuckets = yearlyMonthlyBuckets,
        )

        val workStatistics = buildWorkStatistics(
            allWorks = allWorks,
            periodWorks = periodWorks,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
            filter = filter,
            todayIso = todayIso,
        )

        val paymentAnalytics = buildPaymentAnalytics(
            allWorks = allWorks,
            periodWorks = periodWorks,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd,
        )

        val monthlyComparison = buildMonthlyComparison(
            allWorks = allWorks,
            yearA = filter.compareMonthAYear,
            monthA = filter.compareMonthA,
            yearB = filter.compareMonthBYear,
            monthB = filter.compareMonthB,
        )

        val bestPerformance = buildBestPerformanceInsights(
            periodWorks = periodWorks,
            allWorks = allWorks,
            summary = summary,
        )

        return AdvancedAnalyticsReport(
            periodType = filter.periodType,
            periodLabel = periodLabel,
            rangeStartIso = rangeStart,
            rangeEndIso = rangeEnd,
            summary = summary,
            worksInPeriod = periodWorks,
            primaryChartTitle = primaryChartTitle,
            primaryChartBuckets = primaryChartBuckets,
            yearlyMonthlyBuckets = yearlyMonthlyBuckets,
            trendYear = trendYear,
            expenseAnalytics = expenseAnalytics,
            tipsAnalytics = tipsAnalytics,
            workStatistics = workStatistics,
            paymentAnalytics = paymentAnalytics,
            monthlyComparison = monthlyComparison,
            bestPerformance = bestPerformance,
        )
    }

    private fun resolvePeriodBounds(filter: AnalyticsFilterState): Triple<String, String, String> {
        return when (filter.periodType) {
            ReportPeriodType.DAILY -> {
                val d = filter.selectedDateIso
                Triple(d, d, DateUtils.formatDisplayDate(d))
            }
            ReportPeriodType.WEEKLY -> {
                val (start, end) = DateUtils.weekRangeContaining(filter.weekAnchorIso)
                val label = "${DateUtils.formatShortDate(start)} – ${DateUtils.formatDisplayDate(end)}"
                Triple(start, end, label)
            }
            ReportPeriodType.MONTHLY -> {
                val (start, end) = DateUtils.monthRange(filter.monthYear, filter.month1Based)
                Triple(start, end, DateUtils.formatMonthYear(filter.monthYear, filter.month1Based))
            }
            ReportPeriodType.YEARLY -> {
                val (start, end) = DateUtils.yearRange(filter.reportYear)
                Triple(start, end, "Year ${filter.reportYear}")
            }
            ReportPeriodType.CUSTOM -> {
                val start = if (filter.customStartIso <= filter.customEndIso) filter.customStartIso else filter.customEndIso
                val end = if (filter.customStartIso <= filter.customEndIso) filter.customEndIso else filter.customStartIso
                val label = "${DateUtils.formatShortDate(start)} – ${DateUtils.formatDisplayDate(end)}"
                Triple(start, end, label)
            }
        }
    }

    private fun resolveTrendYear(filter: AnalyticsFilterState): Int {
        return when (filter.periodType) {
            ReportPeriodType.DAILY -> DateUtils.parseIsoParts(filter.selectedDateIso)?.first ?: DateUtils.currentYear()
            ReportPeriodType.WEEKLY -> DateUtils.parseIsoParts(filter.weekAnchorIso)?.first ?: DateUtils.currentYear()
            ReportPeriodType.MONTHLY -> filter.monthYear
            ReportPeriodType.YEARLY -> filter.reportYear
            ReportPeriodType.CUSTOM -> DateUtils.parseIsoParts(filter.customEndIso)?.first ?: DateUtils.currentYear()
        }
    }

    private fun buildPrimaryBuckets(
        allWorks: List<WorkWithPayments>,
        periodWorks: List<WorkWithPayments>,
        filter: AnalyticsFilterState,
        rangeStart: String,
        rangeEnd: String,
    ): Pair<String, List<ChartBucket>> {
        return when (filter.periodType) {
            ReportPeriodType.DAILY -> {
                // Show 7-day rolling window ending on selectedDateIso so daily earnings can be compared visually
                val days = (-6..0).map { DateUtils.addDays(filter.selectedDateIso, it) }
                val grouped = allWorks.filter { it.work.workDate in days.first()..days.last() }
                    .groupBy { it.work.workDate }
                val buckets = days.map { dayIso ->
                    val list = grouped[dayIso].orEmpty()
                    val shortDay = DateUtils.shortDayOfWeek(dayIso)
                    val dayNum = DateUtils.parseIsoParts(dayIso)?.third?.toString() ?: ""
                    toBucket(
                        label = "$shortDay\n$dayNum",
                        fullLabel = DateUtils.formatDisplayDate(dayIso),
                        works = list,
                    )
                }
                "7-Day Daily Trend" to buckets
            }
            ReportPeriodType.WEEKLY -> {
                val days = DateUtils.enumerateDaysInRange(rangeStart, rangeEnd, maxDays = 7)
                val grouped = periodWorks.groupBy { it.work.workDate }
                val buckets = days.map { dayIso ->
                    val shortDay = DateUtils.shortDayOfWeek(dayIso)
                    toBucket(
                        label = shortDay,
                        fullLabel = "$shortDay, ${DateUtils.formatShortDate(dayIso)}",
                        works = grouped[dayIso].orEmpty(),
                    )
                }
                "Daily Earnings (Mon – Sun)" to buckets
            }
            ReportPeriodType.MONTHLY -> {
                val buckets = FinancialCalculator.buildWeeklyBucketsForMonth(
                    allWorks = allWorks,
                    year = filter.monthYear,
                    month1Based = filter.month1Based,
                )
                "Weekly Gross vs Net (${DateUtils.formatMonthShortYear(filter.monthYear, filter.month1Based)})" to buckets
            }
            ReportPeriodType.YEARLY -> {
                val buckets = buildTwelveMonthBuckets(allWorks, filter.reportYear)
                "Monthly Gross vs Net (${filter.reportYear})" to buckets
            }
            ReportPeriodType.CUSTOM -> {
                val spanDays = DateUtils.daysBetweenInclusive(rangeStart, rangeEnd)
                if (spanDays <= 14) {
                    val days = DateUtils.enumerateDaysInRange(rangeStart, rangeEnd, maxDays = 14)
                    val grouped = periodWorks.groupBy { it.work.workDate }
                    val buckets = days.map { dayIso ->
                        val parts = DateUtils.parseIsoParts(dayIso)
                        val lbl = if (parts != null) "${parts.third}/${parts.second}" else dayIso
                        toBucket(
                            label = lbl,
                            fullLabel = DateUtils.formatDisplayDate(dayIso),
                            works = grouped[dayIso].orEmpty(),
                        )
                    }
                    "Custom Range Daily Trend" to buckets
                } else {
                    // Group by YYYY-MM month buckets across the custom range
                    val grouped = periodWorks.groupBy { it.work.workDate.take(7) }.toSortedMap()
                    val buckets = grouped.map { (ym, list) ->
                        val y = ym.substring(0, 4).toIntOrNull() ?: DateUtils.currentYear()
                        val m = ym.substring(5, 7).toIntOrNull() ?: 1
                        toBucket(
                            label = DateUtils.shortMonthName(m),
                            fullLabel = DateUtils.formatMonthYear(y, m),
                            works = list,
                        )
                    }
                    "Custom Range Monthly Trend" to buckets
                }
            }
        }
    }

    fun buildTwelveMonthBuckets(
        allWorks: List<WorkWithPayments>,
        year: Int,
    ): List<ChartBucket> {
        val yearPrefix = "$year-"
        val yearWorks = allWorks.filter { it.work.workDate.startsWith(yearPrefix) }
        val groupedByMonth = yearWorks.groupBy { DateUtils.parseIsoParts(it.work.workDate)?.second ?: 1 }
        return (1..12).map { m ->
            val shortName = DateUtils.shortMonthName(m)
            toBucket(
                label = shortName.take(1),
                fullLabel = "$shortName $year",
                works = groupedByMonth[m].orEmpty(),
            )
        }
    }

    private fun buildExpenseAnalytics(
        summary: FinancialSummary,
        yearlyMonthlyBuckets: List<ChartBucket>,
    ): ExpenseAnalyticsData {
        val avgPerJob = if (summary.shiftsCount > 0) {
            summary.totalExpensesMinor / summary.shiftsCount
        } else {
            0L
        }
        return ExpenseAnalyticsData(
            personalExpensesMinor = summary.totalPersonalExpensesMinor,
            goingExpenseMinor = summary.totalGoingExpenseMinor,
            returningExpenseMinor = summary.totalReturningExpenseMinor,
            totalTravelExpenseMinor = summary.totalTravelExpensesMinor,
            totalExpensesMinor = summary.totalExpensesMinor,
            averageExpensePerJobMinor = avgPerJob,
            monthlyExpenseBuckets = yearlyMonthlyBuckets,
        )
    }

    private fun buildTipsAnalytics(
        periodWorks: List<WorkWithPayments>,
        yearlyMonthlyBuckets: List<ChartBucket>,
    ): TipsAnalyticsData {
        val totalTips = periodWorks.sumOf { it.tipsMinor }
        val avgTips = if (periodWorks.isNotEmpty()) totalTips / periodWorks.size else 0L
        val tippedWorks = periodWorks.filter { it.tipsMinor > 0L }
        val highest = tippedWorks.maxByOrNull { it.tipsMinor }?.let { item ->
            HighlightedJobInsight(
                workId = item.work.id,
                dateIso = item.work.workDate,
                location = item.work.location,
                grossEarningsMinor = item.grossEarningsMinor,
                netEarningsMinor = item.netEarningsMinor,
                tipsMinor = item.tipsMinor,
            )
        }
        val rows = tippedWorks
            .sortedWith(compareByDescending<WorkWithPayments> { it.work.workDate }.thenByDescending { it.work.createdAt })
            .map { item ->
                TipsByDateRow(
                    workId = item.work.id,
                    dateIso = item.work.workDate,
                    location = item.work.location,
                    tipsMinor = item.tipsMinor,
                    grossEarningsMinor = item.grossEarningsMinor,
                )
            }
        return TipsAnalyticsData(
            totalTipsMinor = totalTips,
            averageTipsPerJobMinor = avgTips,
            tippedJobsCount = tippedWorks.size,
            highestTipJob = highest,
            tipsByMonthBuckets = yearlyMonthlyBuckets,
            tipsByDate = rows,
        )
    }

    private fun buildWorkStatistics(
        allWorks: List<WorkWithPayments>,
        periodWorks: List<WorkWithPayments>,
        rangeStart: String,
        rangeEnd: String,
        filter: AnalyticsFilterState,
        todayIso: String,
    ): WorkStatisticsData {
        val todayCount = allWorks.count { it.work.workDate == todayIso }
        val (weekStart, weekEnd) = DateUtils.weekRangeContaining(todayIso)
        val thisWeekCount = allWorks.count { DateUtils.isDateInRange(it.work.workDate, weekStart, weekEnd) }
        val todayParts = DateUtils.parseIsoParts(todayIso)
        val thisMonthPrefix = if (todayParts != null) DateUtils.monthPrefix(todayParts.first, todayParts.second) else ""
        val thisYearPrefix = if (todayParts != null) "${todayParts.first}-" else ""
        val thisMonthCount = allWorks.count { it.work.workDate.startsWith(thisMonthPrefix) }
        val thisYearCount = allWorks.count { it.work.workDate.startsWith(thisYearPrefix) }

        val spanDays = DateUtils.daysBetweenInclusive(rangeStart, rangeEnd)
        val weeksInSpan = max(1.0, spanDays / 7.0)
        val avgJobsPerWeek = if (periodWorks.isEmpty()) 0.0 else periodWorks.size / weeksInSpan

        val mostActiveMonth = findMostActiveMonth(allWorks)

        // Heatmap focuses on the active month (or month of selected date/end date)
        val heatmapPair = when (filter.periodType) {
            ReportPeriodType.MONTHLY -> filter.monthYear to filter.month1Based
            ReportPeriodType.DAILY -> DateUtils.parseIsoParts(filter.selectedDateIso)?.let { it.first to it.second }
                ?: (DateUtils.currentYear() to DateUtils.currentMonth())
            ReportPeriodType.WEEKLY -> DateUtils.parseIsoParts(filter.weekAnchorIso)?.let { it.first to it.second }
                ?: (DateUtils.currentYear() to DateUtils.currentMonth())
            ReportPeriodType.YEARLY -> {
                val bestInYear = allWorks.filter { it.work.workDate.startsWith("${filter.reportYear}-") }
                    .groupBy { DateUtils.parseIsoParts(it.work.workDate)?.second ?: 1 }
                    .maxByOrNull { it.value.size }?.key ?: DateUtils.currentMonth()
                filter.reportYear to bestInYear
            }
            ReportPeriodType.CUSTOM -> DateUtils.parseIsoParts(filter.customEndIso)?.let { it.first to it.second }
                ?: (DateUtils.currentYear() to DateUtils.currentMonth())
        }
        val hmPrefix = DateUtils.monthPrefix(heatmapPair.first, heatmapPair.second)
        val hmWorks = allWorks.filter { it.work.workDate.startsWith(hmPrefix) }
        val hmCounts = hmWorks.groupingBy { it.work.workDate }.eachCount()
        val hmNet = hmWorks.groupBy { it.work.workDate }.mapValues { (_, list) -> list.sumOf { it.netEarningsMinor } }

        return WorkStatisticsData(
            totalJobsInPeriod = periodWorks.size,
            workDaysInPeriod = periodWorks.map { it.work.workDate }.distinct().size,
            jobsTodayCount = todayCount,
            jobsThisWeekCount = thisWeekCount,
            jobsThisMonthCount = thisMonthCount,
            jobsThisYearCount = thisYearCount,
            averageJobsPerWeek = avgJobsPerWeek,
            mostActiveMonth = mostActiveMonth,
            heatmapYear = heatmapPair.first,
            heatmapMonth1Based = heatmapPair.second,
            heatmapJobCountsByDate = hmCounts,
            heatmapNetByDate = hmNet,
        )
    }

    private fun buildPaymentAnalytics(
        allWorks: List<WorkWithPayments>,
        periodWorks: List<WorkWithPayments>,
        rangeStart: String,
        rangeEnd: String,
    ): PaymentAnalyticsData {
        val totalReceivedForPeriodWorks = periodWorks.sumOf { it.totalReceivedMinor }
        val totalPendingForPeriodWorks = periodWorks.sumOf { it.pendingMinor }
        val totalAgreed = periodWorks.sumOf { it.work.agreedAmountMinor }
        val paidCount = periodWorks.count { it.paymentStatus == PaymentStatus.PAID }
        val partialCount = periodWorks.count { it.paymentStatus == PaymentStatus.PARTIALLY_PAID }
        val unpaidCount = periodWorks.count { it.paymentStatus == PaymentStatus.PENDING }
        val rate = if (totalAgreed > 0L) {
            ((totalReceivedForPeriodWorks.toDouble() / totalAgreed.toDouble()) * 100.0)
                .roundToLong()
                .toInt()
                .coerceIn(0, 100)
        } else {
            0
        }

        // Actual payment collection rows recorded within the period date range
        val collectionHistory = allWorks.flatMap { item ->
            item.payments
                .filter { DateUtils.isDateInRange(it.paymentDate, rangeStart, rangeEnd) }
                .map { PaymentHistoryRow(it, item.work) }
        }.sortedWith(
            compareByDescending<PaymentHistoryRow> { it.payment.paymentDate }
                .thenByDescending { it.payment.createdAt }
        )

        return PaymentAnalyticsData(
            totalReceivedMinor = totalReceivedForPeriodWorks,
            totalPendingMinor = totalPendingForPeriodWorks,
            fullyPaidJobsCount = paidCount,
            partiallyPaidJobsCount = partialCount,
            unpaidJobsCount = unpaidCount,
            collectionRatePercent = rate,
            paymentCollectionHistory = collectionHistory,
        )
    }

    fun buildMonthlyComparison(
        allWorks: List<WorkWithPayments>,
        yearA: Int,
        monthA: Int,
        yearB: Int,
        monthB: Int,
    ): MonthlyComparisonData {
        val prefixA = DateUtils.monthPrefix(yearA, monthA)
        val prefixB = DateUtils.monthPrefix(yearB, monthB)
        val summaryA = FinancialCalculator.calculateSummary(allWorks.filter { it.work.workDate.startsWith(prefixA) })
        val summaryB = FinancialCalculator.calculateSummary(allWorks.filter { it.work.workDate.startsWith(prefixB) })

        return MonthlyComparisonData(
            monthALabel = DateUtils.formatMonthShortYear(yearA, monthA),
            monthBLabel = DateUtils.formatMonthShortYear(yearB, monthB),
            monthAYear = yearA,
            monthA = monthA,
            monthBYear = yearB,
            monthB = monthB,
            monthASummary = summaryA,
            monthBSummary = summaryB,
            grossDelta = makeDelta(summaryA.totalGrossEarningsMinor, summaryB.totalGrossEarningsMinor),
            netDelta = makeDelta(summaryA.totalNetEarningsMinor, summaryB.totalNetEarningsMinor),
            expensesDelta = makeDelta(summaryA.totalExpensesMinor, summaryB.totalExpensesMinor),
            tipsDelta = makeDelta(summaryA.totalTipsMinor, summaryB.totalTipsMinor),
            jobsDelta = makeDelta(summaryA.shiftsCount.toLong(), summaryB.shiftsCount.toLong()),
            receivedDelta = makeDelta(summaryA.totalReceivedMinor, summaryB.totalReceivedMinor),
        )
    }

    private fun makeDelta(a: Long, b: Long): ComparisonDelta {
        val diff = a - b
        val pct = if (b == 0L) {
            null
        } else {
            ((diff.toDouble() / kotlin.math.abs(b).toDouble()) * 100.0).roundToLong().toInt()
        }
        return ComparisonDelta(
            monthAMinorOrCount = a,
            monthBMinorOrCount = b,
            diff = diff,
            percentChange = pct,
        )
    }

    private fun buildBestPerformanceInsights(
        periodWorks: List<WorkWithPayments>,
        allWorks: List<WorkWithPayments>,
        summary: FinancialSummary,
    ): BestPerformanceInsights {
        // Best earning month & most active month evaluate across all saved records when period is narrower than multi-month,
        // or across periodWorks if period spans multiple months. Using allWorks ensures "Best Earning Month" is genuinely informative
        // even when viewing Daily/Weekly, while still returning null honestly when there are no saved records.
        val monthSource = if (periodWorks.map { it.work.workDate.take(7) }.distinct().size > 1) periodWorks else allWorks
        val bestMonth = findBestEarningMonth(monthSource)
        val mostActiveMonth = findMostActiveMonth(monthSource)

        val highestDay = periodWorks
            .groupBy { it.work.workDate }
            .map { (dateIso, list) ->
                HighlightedDayInsight(
                    dateIso = dateIso,
                    formattedDate = DateUtils.formatDisplayDate(dateIso),
                    netEarningsMinor = list.sumOf { it.netEarningsMinor },
                    grossEarningsMinor = list.sumOf { it.grossEarningsMinor },
                    jobsCount = list.size,
                )
            }
            .maxByOrNull { it.netEarningsMinor }

        val highestJob = periodWorks
            .maxByOrNull { it.netEarningsMinor }
            ?.let { item ->
                HighlightedJobInsight(
                    workId = item.work.id,
                    dateIso = item.work.workDate,
                    location = item.work.location,
                    grossEarningsMinor = item.grossEarningsMinor,
                    netEarningsMinor = item.netEarningsMinor,
                    tipsMinor = item.tipsMinor,
                )
            }

        val avgNet = if (summary.shiftsCount > 0) summary.totalNetEarningsMinor / summary.shiftsCount else 0L
        val avgGross = if (summary.shiftsCount > 0) summary.totalGrossEarningsMinor / summary.shiftsCount else 0L

        return BestPerformanceInsights(
            bestEarningMonth = bestMonth,
            highestEarningDay = highestDay,
            highestEarningJob = highestJob,
            averageNetPerJobMinor = avgNet,
            averageGrossPerJobMinor = avgGross,
            mostActiveMonth = mostActiveMonth,
            totalJobsCompleted = summary.shiftsCount,
            totalTipsReceivedMinor = summary.totalTipsMinor,
        )
    }

    private fun findBestEarningMonth(works: List<WorkWithPayments>): HighlightedMonthInsight? {
        if (works.isEmpty()) return null
        return works.groupBy { it.work.workDate.take(7) }
            .mapNotNull { (ym, list) ->
                val y = ym.substring(0, 4).toIntOrNull() ?: return@mapNotNull null
                val m = ym.substring(5, 7).toIntOrNull() ?: return@mapNotNull null
                val agg = FinancialCalculator.calculateSummary(list)
                HighlightedMonthInsight(
                    year = y,
                    month1Based = m,
                    label = DateUtils.formatMonthYear(y, m),
                    netEarningsMinor = agg.totalNetEarningsMinor,
                    grossEarningsMinor = agg.totalGrossEarningsMinor,
                    jobsCount = agg.shiftsCount,
                )
            }
            .maxByOrNull { it.netEarningsMinor }
    }

    private fun findMostActiveMonth(works: List<WorkWithPayments>): HighlightedMonthInsight? {
        if (works.isEmpty()) return null
        return works.groupBy { it.work.workDate.take(7) }
            .mapNotNull { (ym, list) ->
                val y = ym.substring(0, 4).toIntOrNull() ?: return@mapNotNull null
                val m = ym.substring(5, 7).toIntOrNull() ?: return@mapNotNull null
                val agg = FinancialCalculator.calculateSummary(list)
                HighlightedMonthInsight(
                    year = y,
                    month1Based = m,
                    label = DateUtils.formatMonthYear(y, m),
                    netEarningsMinor = agg.totalNetEarningsMinor,
                    grossEarningsMinor = agg.totalGrossEarningsMinor,
                    jobsCount = agg.shiftsCount,
                )
            }
            .maxWithOrNull(compareBy<HighlightedMonthInsight> { it.jobsCount }.thenBy { it.netEarningsMinor })
    }

    private fun toBucket(
        label: String,
        fullLabel: String,
        works: List<WorkWithPayments>,
    ): ChartBucket {
        val agg = FinancialCalculator.calculateSummary(works)
        return ChartBucket(
            label = label,
            fullLabel = fullLabel,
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
