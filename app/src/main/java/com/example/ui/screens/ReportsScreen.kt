package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdvancedAnalyticsReport
import com.example.domain.AnalyticsFilterState
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.ReportPeriodType
import com.example.ui.components.FilterPillChip
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPillContainer
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SecondaryGhostButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDatePickerField
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogTopAppBar
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.HeroAmountStyle
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle

private enum class AnalyticsFocusTab(val label: String) {
    ALL("All"),
    EARNINGS("Earnings"),
    EXPENSES("Expenses"),
    TIPS("Tips"),
    WORK_PAY("Work & Pay"),
    COMPARE("Compare"),
}

@Composable
fun ReportsScreen(
    filter: AnalyticsFilterState,
    report: AdvancedAnalyticsReport,
    currency: CurrencyOption,
    onSelectPeriodType: (ReportPeriodType) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onSelectDailyDate: (String) -> Unit,
    onSelectCustomStart: (String) -> Unit,
    onSelectCustomEnd: (String) -> Unit,
    onShiftCompareMonthA: (Int) -> Unit,
    onShiftCompareMonthB: (Int) -> Unit,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onSharePdf: () -> Unit,
    onShareCsv: () -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var focusTab by remember { mutableStateOf(AnalyticsFocusTab.ALL) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("reports_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = false),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // 1. Reports Header
        item {
            ShiftLogTopAppBar(
                title = "Reports & Analytics",
                subtitle = "${report.periodType.label} • ${report.periodLabel}",
                actions = {
                    LiquidGlassIconButton(
                        icon = ShiftLogIcons.Share,
                        contentDescription = "Share PDF report",
                        onClick = onSharePdf,
                        modifier = Modifier.testTag("reports_header_share_button"),
                    )
                },
            )
        }

        // 2. Date Range Selector (Period Pills + Stepper + Optional Daily/Custom Pickers + Focus Chips)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.ItemGap)) {
                LiquidGlassPillContainer(
                    modifier = Modifier.fillMaxWidth(),
                    padding = PaddingValues(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReportPeriodType.entries.forEach { periodType ->
                            FilterPillChip(
                                label = periodType.label,
                                selected = filter.periodType == periodType,
                                onClick = { onSelectPeriodType(periodType) },
                                modifier = Modifier.testTag("period_filter_${periodType.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Period Stepper Bar
                ShiftLogCard(padding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onStepPeriod(-1) },
                            modifier = Modifier.testTag("report_prev_period"),
                        ) {
                            Icon(
                                imageVector = ShiftLogIcons.ChevronLeft,
                                contentDescription = "Previous period",
                                tint = c.ink,
                                modifier = Modifier.size(ShiftLogDimens.IconMedium),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = report.periodType.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                ),
                                color = c.lavenderText,
                            )
                            Text(
                                text = report.periodLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = c.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onStepPeriod(1) },
                            modifier = Modifier.testTag("report_next_period"),
                        ) {
                            Icon(
                                imageVector = ShiftLogIcons.ChevronRight,
                                contentDescription = "Next period",
                                tint = c.ink,
                                modifier = Modifier.size(ShiftLogDimens.IconMedium),
                            )
                        }
                    }
                }

                if (filter.periodType == ReportPeriodType.DAILY) {
                    ShiftLogCard(padding = PaddingValues(14.dp)) {
                        ShiftLogDatePickerField(
                            label = "Pick Specific Day",
                            isoDate = filter.selectedDateIso,
                            onDateSelected = onSelectDailyDate,
                        )
                    }
                } else if (filter.periodType == ReportPeriodType.CUSTOM) {
                    ShiftLogCard(padding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ShiftLogDatePickerField(
                                label = "From Date",
                                isoDate = filter.customStartIso,
                                onDateSelected = onSelectCustomStart,
                                modifier = Modifier.weight(1f),
                            )
                            ShiftLogDatePickerField(
                                label = "To Date",
                                isoDate = filter.customEndIso,
                                onDateSelected = onSelectCustomEnd,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Focus Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AnalyticsFocusTab.entries.forEach { tab ->
                        FilterPillChip(
                            label = tab.label,
                            selected = focusTab == tab,
                            onClick = { focusTab = tab },
                        )
                    }
                }
            }
        }

        // 3. Midnight Plum Net Earnings Hero Panel
        item {
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(ShiftLogDimens.HeroCorner),
                padding = PaddingValues(20.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "NET EARNINGS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = c.mint,
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SurfaceWhite.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.16f)),
                        ) {
                            Text(
                                text = report.periodType.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.8.sp),
                                color = c.lavender,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CurrencyFormatter.format(report.summary.totalNetEarningsMinor, currency),
                        style = HeroAmountStyle.copy(fontSize = 32.sp),
                        color = SurfaceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceWhite.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.15f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            ReportHeroMiniStat("Gross", CurrencyFormatter.format(report.summary.totalGrossEarningsMinor, currency), SurfaceWhite)
                            ReportHeroMiniStat("Expenses", CurrencyFormatter.format(report.summary.totalExpensesMinor, currency), c.lavender)
                            ReportHeroMiniStat("Tips", CurrencyFormatter.format(report.summary.totalTipsMinor, currency), c.mint)
                            ReportHeroMiniStat("Jobs", "${report.summary.shiftsCount}", SurfaceWhite)
                        }
                    }
                }
            }
        }

        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.EARNINGS) {
            item { FinancialSummarySection(report = report, currency = currency) }
        }

        // 4. Earnings Analytics
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.EARNINGS) {
            item { EarningsAnalyticsSection(report = report, currency = currency) }
        }

        // 5. Expense Breakdown
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.EXPENSES) {
            item {
                ExpenseAnalyticsSection(
                    expense = report.expenseAnalytics,
                    trendYear = report.trendYear,
                    currency = currency,
                )
            }
        }

        // 6. Tips Analytics
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.TIPS) {
            item {
                TipsAnalyticsSection(
                    tips = report.tipsAnalytics,
                    trendYear = report.trendYear,
                    currency = currency,
                    onOpenWorkDetail = onOpenWorkDetail,
                )
            }
        }

        // 7. Work Statistics
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.WORK_PAY) {
            item {
                WorkStatisticsSection(
                    stats = report.workStatistics,
                    currency = currency,
                )
            }
        }

        // 8. Payment Analytics
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.WORK_PAY) {
            item {
                PaymentAnalyticsSection(
                    payments = report.paymentAnalytics,
                    currency = currency,
                    onOpenWorkDetail = onOpenWorkDetail,
                )
            }
        }

        // 9. Monthly Comparisons & Best Performance Insights
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.COMPARE) {
            item {
                MonthlyComparisonSection(
                    comparison = report.monthlyComparison,
                    currency = currency,
                    onShiftMonthA = onShiftCompareMonthA,
                    onShiftMonthB = onShiftCompareMonthB,
                )
            }
            item {
                BestPerformanceInsightsSection(
                    insights = report.bestPerformance,
                    currency = currency,
                    onOpenWorkDetail = onOpenWorkDetail,
                )
            }
        }

        // 10. Export and Sharing Actions
        item {
            ShiftLogCard(padding = PaddingValues(ShiftLogDimens.CardPadding)) {
                SectionHeader(
                    title = "Export & Share Report",
                    subtitle = "Matches active ${report.periodType.label.lowercase()} filter (${report.periodLabel})",
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PrimaryMintButton(
                        text = "Export PDF",
                        icon = ShiftLogIcons.ExportPdf,
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button"),
                    )
                    SecondaryGhostButton(
                        text = "Export CSV",
                        icon = ShiftLogIcons.ExportCsv,
                        onClick = onExportCsv,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_csv_button"),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryGhostButton(
                        text = "Share PDF",
                        icon = ShiftLogIcons.Share,
                        onClick = onSharePdf,
                        contentColor = c.lavenderText,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_pdf_button"),
                    )
                    SecondaryGhostButton(
                        text = "Share CSV",
                        icon = ShiftLogIcons.Share,
                        onClick = onShareCsv,
                        contentColor = c.mintText,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_csv_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportHeroMiniStat(
    label: String,
    value: String,
    color: Color,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = SurfaceWhite.copy(alpha = 0.68f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
