package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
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
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.LiquidGlassPillContainer
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SecondaryGhostButton
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDatePickerField
import com.example.ui.theme.FreshMint
import com.example.ui.theme.HeroAmountStyle
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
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
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent)
            .testTag("reports_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 128.dp + navBottomInset,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Title & Liquid Glass Period Filter Bar (Daily / Weekly / Monthly / Yearly / Custom)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text(
                        text = "Reports & Analytics",
                        style = MaterialTheme.typography.headlineLarge,
                        color = c.ink,
                    )
                    Text(
                        text = "Live insights across earnings, expenses, tips & payments",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                    )
                }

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
            }
        }

        // 2. Period Stepper / Custom Date Picker + Liquid Glass Midnight Plum Hero Net Banner
        item {
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(18.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Period navigation header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceWhite.copy(alpha = 0.08f))
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onStepPeriod(-1) },
                            modifier = Modifier.testTag("report_prev_period"),
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous period", tint = SurfaceWhite)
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
                                color = SoftLavender,
                            )
                            Text(
                                text = report.periodLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SurfaceWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onStepPeriod(1) },
                            modifier = Modifier.testTag("report_next_period"),
                        ) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next period", tint = SurfaceWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "NET EARNINGS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = FreshMint,
                    )
                    Text(
                        text = CurrencyFormatter.format(report.summary.totalNetEarningsMinor, currency),
                        style = HeroAmountStyle.copy(fontSize = 32.sp),
                        color = SurfaceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ReportHeroMiniStat("Gross", CurrencyFormatter.format(report.summary.totalGrossEarningsMinor, currency), SurfaceWhite)
                        ReportHeroMiniStat("Expenses", CurrencyFormatter.format(report.summary.totalExpensesMinor, currency), SoftLavender)
                        ReportHeroMiniStat("Tips", CurrencyFormatter.format(report.summary.totalTipsMinor, currency), FreshMint)
                        ReportHeroMiniStat("Jobs", "${report.summary.shiftsCount}", SurfaceWhite)
                    }
                }
            }
        }

        // Optional Daily or Custom date picker card
        if (filter.periodType == ReportPeriodType.DAILY) {
            item {
                ShiftLogCard(padding = PaddingValues(14.dp)) {
                    ShiftLogDatePickerField(
                        label = "Pick Specific Day",
                        isoDate = filter.selectedDateIso,
                        onDateSelected = onSelectDailyDate,
                    )
                }
            }
        } else if (filter.periodType == ReportPeriodType.CUSTOM) {
            item {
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
        }

        // 3. Working Export & Native Share Bar (PDF, CSV, Share PDF, Share CSV)
        item {
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text(
                    text = "Export & Share Report",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.ink,
                )
                Text(
                    text = "Exports reflect the active ${report.periodType.label.lowercase()} filter (${report.periodLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PrimaryMintButton(
                        text = "Export PDF",
                        icon = Icons.Outlined.PictureAsPdf,
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button"),
                    )
                    SecondaryGhostButton(
                        text = "Export CSV",
                        icon = Icons.Outlined.TableChart,
                        onClick = onExportCsv,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_csv_button"),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryGhostButton(
                        text = "Share PDF",
                        icon = Icons.Outlined.Share,
                        onClick = onSharePdf,
                        contentColor = c.lavenderText,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_pdf_button"),
                    )
                    SecondaryGhostButton(
                        text = "Share CSV",
                        icon = Icons.Outlined.Share,
                        onClick = onShareCsv,
                        contentColor = c.mintText,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_csv_button"),
                    )
                }
            }
        }

        // 4. Analytics Focus Sub-tabs
        item {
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

        // 5. Modular Analytics Sections
        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.EARNINGS) {
            item { FinancialSummarySection(report = report, currency = currency) }
            item { EarningsAnalyticsSection(report = report, currency = currency) }
        }

        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.EXPENSES) {
            item {
                ExpenseAnalyticsSection(
                    expense = report.expenseAnalytics,
                    trendYear = report.trendYear,
                    currency = currency,
                )
            }
        }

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

        if (focusTab == AnalyticsFocusTab.ALL || focusTab == AnalyticsFocusTab.WORK_PAY) {
            item {
                WorkStatisticsSection(
                    stats = report.workStatistics,
                    currency = currency,
                )
            }
            item {
                PaymentAnalyticsSection(
                    payments = report.paymentAnalytics,
                    currency = currency,
                    onOpenWorkDetail = onOpenWorkDetail,
                )
            }
        }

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
    }
}

@Composable
private fun ReportHeroMiniStat(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = SurfaceWhite.copy(alpha = 0.65f),
        )
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}
