package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdvancedAnalyticsReport
import com.example.domain.BestPerformanceInsights
import com.example.domain.ComparisonDelta
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.ExpenseAnalyticsData
import com.example.domain.MonthlyComparisonData
import com.example.domain.PaymentAnalyticsData
import com.example.domain.TipsAnalyticsData
import com.example.domain.WorkStatisticsData
import com.example.ui.components.ExpenseDistributionDonutChart
import com.example.ui.components.GoingVsReturningComparisonBars
import com.example.ui.components.GrossVsNetBarChart
import com.example.ui.components.KeyValueDividerRow
import com.example.ui.components.PaymentRecordRowItem
import com.example.ui.components.PaymentStatusStackedBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.SingleMetricBarChart
import com.example.ui.components.WorkActivityHeatmap
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle
import java.util.Locale

@Composable
fun FinancialSummarySection(
    report: AdvancedAnalyticsReport,
    currency: CurrencyOption,
) {
    val c = ShiftLogThemeTokens.colors
    val s = report.summary
    ShiftLogCard {
        SectionHeader(
            title = "Financial Summary",
            subtitle = "${report.periodLabel} • ${s.shiftsCount} ${if (s.shiftsCount == 1) "job" else "jobs"}",
        )
        Spacer(modifier = Modifier.height(8.dp))
        KeyValueDividerRow("Work Payments", CurrencyFormatter.format(s.totalWorkPaymentMinor, currency))
        KeyValueDividerRow("Tips Received", CurrencyFormatter.format(s.totalTipsMinor, currency), valueColor = c.lavenderText)
        KeyValueDividerRow("Gross Earnings", CurrencyFormatter.format(s.totalGrossEarningsMinor, currency))
        KeyValueDividerRow("Personal Expenses", CurrencyFormatter.format(s.totalPersonalExpensesMinor, currency))
        KeyValueDividerRow("Going Travel Expense", CurrencyFormatter.format(s.totalGoingExpenseMinor, currency))
        KeyValueDividerRow("Returning Travel Expense", CurrencyFormatter.format(s.totalReturningExpenseMinor, currency))
        KeyValueDividerRow("Total Travel Expense", CurrencyFormatter.format(s.totalTravelExpensesMinor, currency), valueColor = c.lavenderText)
        KeyValueDividerRow("Total Expenses", CurrencyFormatter.format(s.totalExpensesMinor, currency))
        KeyValueDividerRow("Net Earnings", CurrencyFormatter.format(s.totalNetEarningsMinor, currency), valueColor = c.mintText)
        KeyValueDividerRow("Payments Received", CurrencyFormatter.format(s.totalReceivedMinor, currency), valueColor = c.mintText)
        KeyValueDividerRow(
            "Pending Payments",
            CurrencyFormatter.format(s.totalPendingMinor, currency),
            valueColor = if (s.totalPendingMinor > 0L) c.rose else c.mintText,
            showDivider = false,
        )
    }
}

@Composable
fun EarningsAnalyticsSection(
    report: AdvancedAnalyticsReport,
    currency: CurrencyOption,
) {
    val c = ShiftLogThemeTokens.colors
    val bp = report.bestPerformance
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShiftLogCard {
            SectionHeader(
                title = "Earnings Analytics",
                subtitle = report.primaryChartTitle,
            )
            Spacer(modifier = Modifier.height(12.dp))
            GrossVsNetBarChart(
                buckets = report.primaryChartBuckets,
                currency = currency,
                chartHeight = 160.dp,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStatPill(
                    label = "Avg Net / Job",
                    value = CurrencyFormatter.format(bp.averageNetPerJobMinor, currency),
                    accent = c.mintText,
                    bg = c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
                MiniStatPill(
                    label = "Avg Gross / Job",
                    value = CurrencyFormatter.format(bp.averageGrossPerJobMinor, currency),
                    accent = c.lavenderText,
                    bg = c.lavenderSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 12-Month Earnings Comparison Chart
        ShiftLogCard {
            SectionHeader(
                title = "Monthly Earnings (${report.trendYear})",
                subtitle = "12-month Gross vs Net comparison",
            )
            Spacer(modifier = Modifier.height(12.dp))
            GrossVsNetBarChart(
                buckets = report.yearlyMonthlyBuckets,
                currency = currency,
                chartHeight = 148.dp,
            )
        }
    }
}

@Composable
fun ExpenseAnalyticsSection(
    expense: ExpenseAnalyticsData,
    trendYear: Int,
    currency: CurrencyOption,
) {
    val c = ShiftLogThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShiftLogCard {
            SectionHeader(
                title = "Expense Distribution",
                subtitle = "Personal, going & returning travel breakdown",
            )
            Spacer(modifier = Modifier.height(14.dp))
            ExpenseDistributionDonutChart(
                personalMinor = expense.personalExpensesMinor,
                goingMinor = expense.goingExpenseMinor,
                returningMinor = expense.returningExpenseMinor,
                currency = currency,
            )
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = c.border.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Going vs Returning Travel",
                style = MaterialTheme.typography.titleSmall,
                color = c.ink,
            )
            Spacer(modifier = Modifier.height(10.dp))
            GoingVsReturningComparisonBars(
                goingMinor = expense.goingExpenseMinor,
                returningMinor = expense.returningExpenseMinor,
                currency = currency,
            )
        }

        ShiftLogCard {
            SectionHeader(
                title = "Monthly Expense Trends ($trendYear)",
                subtitle = "Combined personal & travel expenses by month",
            )
            Spacer(modifier = Modifier.height(12.dp))
            SingleMetricBarChart(
                buckets = expense.monthlyExpenseBuckets,
                valueSelector = { it.totalExpensesMinor },
                barColor = SoftLavender,
                currency = currency,
                emptyText = "No expenses logged in $trendYear",
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = c.border.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                title = "Personal Expense Trends ($trendYear)",
                subtitle = "Personal expenses alone across the year",
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleMetricBarChart(
                buckets = expense.monthlyExpenseBuckets,
                valueSelector = { it.personalExpensesMinor },
                barColor = if (c.isDark) FreshMint else MidnightPlum,
                currency = currency,
                emptyText = "No personal expenses logged in $trendYear",
                chartHeight = 112.dp,
            )
        }
    }
}

@Composable
fun TipsAnalyticsSection(
    tips: TipsAnalyticsData,
    trendYear: Int,
    currency: CurrencyOption,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShiftLogCard {
            SectionHeader(
                title = "Tips Analytics",
                subtitle = "${tips.tippedJobsCount} ${if (tips.tippedJobsCount == 1) "job" else "jobs"} with tips in this period",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatPill(
                    label = "Total Tips",
                    value = CurrencyFormatter.format(tips.totalTipsMinor, currency),
                    accent = c.mintText,
                    bg = c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
                MiniStatPill(
                    label = "Avg / Job",
                    value = CurrencyFormatter.format(tips.averageTipsPerJobMinor, currency),
                    accent = c.lavenderText,
                    bg = c.lavenderSoft,
                    modifier = Modifier.weight(1f),
                )
                MiniStatPill(
                    label = "Highest Tip",
                    value = tips.highestTipJob?.let { CurrencyFormatter.format(it.tipsMinor, currency) } ?: "—",
                    accent = c.ink,
                    bg = c.surfaceMuted,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tips by Month ($trendYear)",
                style = MaterialTheme.typography.titleSmall,
                color = c.ink,
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleMetricBarChart(
                buckets = tips.tipsByMonthBuckets,
                valueSelector = { it.tipsMinor },
                barColor = FreshMint,
                currency = currency,
                emptyText = "No tips logged in $trendYear",
                chartHeight = 118.dp,
            )
        }

        // Tips by Date List
        ShiftLogCard(padding = PaddingValues(0.dp)) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
                SectionHeader(
                    title = "Tips by Date",
                    subtitle = "Tipped shifts in selected period",
                )
            }
            if (tips.tipsByDate.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolunteerActivism,
                        contentDescription = null,
                        tint = c.inkMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "No tips recorded in this period.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                    )
                }
            } else {
                tips.tipsByDate.take(12).forEachIndexed { idx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenWorkDetail(row.workId) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = row.location,
                                style = MaterialTheme.typography.titleSmall,
                                color = c.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = DateUtils.formatDisplayDate(row.dateIso),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkMuted,
                            )
                        }
                        Text(
                            text = "+${CurrencyFormatter.format(row.tipsMinor, currency)}",
                            style = TabularAmountStyle.copy(fontSize = 15.sp),
                            color = c.mintText,
                        )
                    }
                    if (idx < tips.tipsByDate.take(12).lastIndex) {
                        HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun WorkStatisticsSection(
    stats: WorkStatisticsData,
    currency: CurrencyOption,
) {
    val c = ShiftLogThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShiftLogCard {
            SectionHeader(
                title = "Work Statistics",
                subtitle = "${stats.totalJobsInPeriod} ${if (stats.totalJobsInPeriod == 1) "job" else "jobs"} across ${stats.workDaysInPeriod} work ${if (stats.workDaysInPeriod == 1) "day" else "days"} in period",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MiniStatPill("Today", "${stats.jobsTodayCount}", c.ink, c.surfaceMuted, Modifier.weight(1f))
                MiniStatPill("Week", "${stats.jobsThisWeekCount}", c.lavenderText, c.lavenderSoft, Modifier.weight(1f))
                MiniStatPill("Month", "${stats.jobsThisMonthCount}", c.mintText, c.mintSoft, Modifier.weight(1f))
                MiniStatPill("Year", "${stats.jobsThisYearCount}", c.ink, c.surfaceMuted, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            KeyValueDividerRow(
                label = "Avg Jobs Per Week (Period)",
                value = String.format(Locale.US, "%.1f jobs/wk", stats.averageJobsPerWeek),
            )
            KeyValueDividerRow(
                label = "Most Active Month",
                value = stats.mostActiveMonth?.let { "${it.label} (${it.jobsCount} jobs)" } ?: "No data yet",
                valueColor = c.lavenderText,
                showDivider = false,
            )
        }

        ShiftLogCard {
            SectionHeader(
                title = "Work Activity Heatmap",
                subtitle = "Tap any day to inspect jobs & net earnings",
            )
            Spacer(modifier = Modifier.height(12.dp))
            WorkActivityHeatmap(
                year = stats.heatmapYear,
                month1Based = stats.heatmapMonth1Based,
                jobCountsByDate = stats.heatmapJobCountsByDate,
                netByDate = stats.heatmapNetByDate,
                currency = currency,
            )
        }
    }
}

@Composable
fun PaymentAnalyticsSection(
    payments: PaymentAnalyticsData,
    currency: CurrencyOption,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShiftLogCard {
            SectionHeader(
                title = "Payment Analytics",
                subtitle = "Collection rate ${payments.collectionRatePercent}% • Pending never counted as received",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStatPill(
                    label = "Received",
                    value = CurrencyFormatter.format(payments.totalReceivedMinor, currency),
                    accent = c.mintText,
                    bg = c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
                MiniStatPill(
                    label = "Pending",
                    value = CurrencyFormatter.format(payments.totalPendingMinor, currency),
                    accent = if (payments.totalPendingMinor > 0L) c.rose else c.mintText,
                    bg = if (payments.totalPendingMinor > 0L) c.roseSoft else c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            PaymentStatusStackedBar(
                paidCount = payments.fullyPaidJobsCount,
                partialCount = payments.partiallyPaidJobsCount,
                unpaidCount = payments.unpaidJobsCount,
            )
        }

        ShiftLogCard(padding = PaddingValues(0.dp)) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
                SectionHeader(
                    title = "Payment Collection History",
                    subtitle = "${payments.paymentCollectionHistory.size} payments collected in period",
                )
            }
            if (payments.paymentCollectionHistory.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Payments,
                        contentDescription = null,
                        tint = c.inkMuted,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "No payments collected within this date range.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                    )
                }
            } else {
                payments.paymentCollectionHistory.take(10).forEachIndexed { idx, row ->
                    PaymentRecordRowItem(
                        row = row,
                        currency = currency,
                        onClick = { onOpenWorkDetail(row.work.id) },
                    )
                    if (idx < payments.paymentCollectionHistory.take(10).lastIndex) {
                        HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyComparisonSection(
    comparison: MonthlyComparisonData,
    currency: CurrencyOption,
    onShiftMonthA: (Int) -> Unit,
    onShiftMonthB: (Int) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    ShiftLogCard {
        SectionHeader(
            title = "Monthly Comparison",
            subtitle = "Compare any two months side-by-side",
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Month A vs Month B interactive selectors
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MonthSelectorPill(
                tag = "MONTH A",
                label = comparison.monthALabel,
                accentColor = FreshMint,
                onPrev = { onShiftMonthA(-1) },
                onNext = { onShiftMonthA(1) },
                modifier = Modifier.weight(1f),
            )
            MonthSelectorPill(
                tag = "MONTH B",
                label = comparison.monthBLabel,
                accentColor = SoftLavender,
                onPrev = { onShiftMonthB(-1) },
                onNext = { onShiftMonthB(1) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        ComparisonMetricRow(
            label = "Net Earnings",
            delta = comparison.netDelta,
            isCurrency = true,
            lowerIsBetter = false,
            currency = currency,
        )
        ComparisonMetricRow(
            label = "Gross Earnings",
            delta = comparison.grossDelta,
            isCurrency = true,
            lowerIsBetter = false,
            currency = currency,
        )
        ComparisonMetricRow(
            label = "Total Expenses",
            delta = comparison.expensesDelta,
            isCurrency = true,
            lowerIsBetter = true,
            currency = currency,
        )
        ComparisonMetricRow(
            label = "Tips Received",
            delta = comparison.tipsDelta,
            isCurrency = true,
            lowerIsBetter = false,
            currency = currency,
        )
        ComparisonMetricRow(
            label = "Jobs Completed",
            delta = comparison.jobsDelta,
            isCurrency = false,
            lowerIsBetter = false,
            currency = currency,
        )
        ComparisonMetricRow(
            label = "Payments Received",
            delta = comparison.receivedDelta,
            isCurrency = true,
            lowerIsBetter = false,
            currency = currency,
            showDivider = false,
        )
    }
}

@Composable
private fun MonthSelectorPill(
    tag: String,
    label: String,
    accentColor: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MidnightPlum,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                color = accentColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrev, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous $tag", tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SurfaceWhite,
                    maxLines = 1,
                )
                IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next $tag", tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ComparisonMetricRow(
    label: String,
    delta: ComparisonDelta,
    isCurrency: Boolean,
    lowerIsBetter: Boolean,
    currency: CurrencyOption,
    showDivider: Boolean = true,
) {
    val c = ShiftLogThemeTokens.colors
    val aTxt = if (isCurrency) CurrencyFormatter.format(delta.monthAMinorOrCount, currency) else "${delta.monthAMinorOrCount}"
    val bTxt = if (isCurrency) CurrencyFormatter.format(delta.monthBMinorOrCount, currency) else "${delta.monthBMinorOrCount}"
    val diffTxt = when {
        delta.diff == 0L -> "No change"
        isCurrency -> "${if (delta.diff > 0L) "+" else ""}${CurrencyFormatter.format(delta.diff, currency)}"
        else -> "${if (delta.diff > 0L) "+" else ""}${delta.diff}"
    }
    val isPositiveOutcome = if (lowerIsBetter) delta.diff <= 0L else delta.diff >= 0L
    val badgeBg = when {
        delta.diff == 0L -> c.surfaceMuted
        isPositiveOutcome -> c.mintSoft
        else -> c.roseSoft
    }
    val badgeFg = when {
        delta.diff == 0L -> c.inkMuted
        isPositiveOutcome -> c.mintText
        else -> c.rose
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.titleSmall, color = c.ink)
                Text(
                    text = "$aTxt vs $bTxt",
                    style = TabularAmountSmallStyle.copy(fontSize = 12.sp),
                    color = c.inkMuted,
                )
            }
            Surface(shape = CircleShape, color = badgeBg) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    if (delta.diff != 0L) {
                        Icon(
                            imageVector = if (delta.diff > 0L) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                    Text(
                        text = buildString {
                            append(diffTxt)
                            delta.percentChange?.let { pct ->
                                if (delta.diff != 0L) append(" (${if (pct > 0) "+" else ""}$pct%)")
                            }
                        },
                        style = TabularAmountSmallStyle.copy(fontSize = 11.sp),
                        color = badgeFg,
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(color = c.border.copy(alpha = 0.65f))
        }
    }
}

@Composable
fun BestPerformanceInsightsSection(
    insights: BestPerformanceInsights,
    currency: CurrencyOption,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    ShiftLogCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MidnightPlum),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = null,
                    tint = FreshMint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = "Best Performance Insights",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.ink,
                )
                Text(
                    text = "Computed live from your saved shifts",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        KeyValueDividerRow(
            label = "Best Earning Month",
            value = insights.bestEarningMonth?.let {
                "${it.label} • ${CurrencyFormatter.format(it.netEarningsMinor, currency)}"
            } ?: "Not enough data",
            valueColor = c.mintText,
        )
        KeyValueDividerRow(
            label = "Highest Earning Day",
            value = insights.highestEarningDay?.let {
                "${it.formattedDate} • ${CurrencyFormatter.format(it.netEarningsMinor, currency)}"
            } ?: "Not enough data",
            valueColor = c.lavenderText,
        )
        val bestJob = insights.highestEarningJob
        if (bestJob != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenWorkDetail(bestJob.workId) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Highest Earning Job", style = MaterialTheme.typography.bodyMedium, color = c.inkMuted)
                    Text(
                        text = "${bestJob.location} (${DateUtils.formatShortDate(bestJob.dateIso)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = CurrencyFormatter.format(bestJob.netEarningsMinor, currency),
                    style = TabularAmountSmallStyle.copy(fontSize = 14.sp),
                    color = c.mintText,
                )
            }
            HorizontalDivider(color = c.border.copy(alpha = 0.7f))
        } else {
            KeyValueDividerRow("Highest Earning Job", "Not enough data")
        }
        KeyValueDividerRow(
            label = "Average Net Per Job",
            value = CurrencyFormatter.format(insights.averageNetPerJobMinor, currency),
        )
        KeyValueDividerRow(
            label = "Most Active Month",
            value = insights.mostActiveMonth?.let { "${it.label} (${it.jobsCount} jobs)" } ?: "Not enough data",
        )
        KeyValueDividerRow(
            label = "Total Jobs Completed",
            value = "${insights.totalJobsCompleted}",
        )
        KeyValueDividerRow(
            label = "Total Tips Received",
            value = CurrencyFormatter.format(insights.totalTipsReceivedMinor, currency),
            valueColor = c.mintText,
            showDivider = false,
        )
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = accent.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
