package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkWithPayments
import com.example.domain.ChartBucket
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialSummary
import com.example.domain.PaymentHistoryRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GrossVsNetBarChart
import com.example.ui.components.MetricTileCard
import com.example.ui.components.PaymentRecordRowItem
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SecondaryGhostButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogWordmark
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.theme.FreshMint
import com.example.ui.theme.HeroAmountStyle
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MidnightPlumElevated
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle

@Composable
fun HomeScreen(
    allTimeSummary: FinancialSummary,
    todaySummary: FinancialSummary,
    currentMonthSummary: FinancialSummary,
    currentMonthWeeklyBuckets: List<ChartBucket>,
    recentWorks: List<WorkWithPayments>,
    recentPayments: List<PaymentHistoryRow>,
    currency: CurrencyOption,
    onAddWork: () -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
    onNavigatePayments: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateReports: () -> Unit,
    onNavigateCalendar: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val currentMonthName = DateUtils.formatMonthYear(DateUtils.currentYear(), DateUtils.currentMonth())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShiftLogWordmark(showTagline = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = c.surface,
                        border = BorderStroke(1.dp, c.border),
                    ) {
                        IconButton(
                            onClick = onNavigateCalendar,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("home_calendar_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Open Calendar",
                                tint = c.ink,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = c.surface,
                        border = BorderStroke(1.dp, c.border),
                    ) {
                        IconButton(
                            onClick = onNavigateSettings,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("home_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Open Settings",
                                tint = c.ink,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero Midnight Plum Financial Card
        item {
            DashboardHeroPlumCard(
                allTimeSummary = allTimeSummary,
                currentMonthSummary = currentMonthSummary,
                todaySummary = todaySummary,
                currency = currency,
                onAddWork = onAddWork,
                onOpenReports = onNavigateReports,
            )
        }

        // 3. Key Metrics 2x2 Grid (Gross, Tips, Expenses, Pending)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricTileCard(
                        label = "Gross Earnings",
                        value = CurrencyFormatter.format(allTimeSummary.totalGrossEarningsMinor, currency),
                        subtitle = "Work + Tips",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        accentColor = c.lavenderText,
                        accentContainer = c.lavenderSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                    MetricTileCard(
                        label = "Tips Received",
                        value = CurrencyFormatter.format(allTimeSummary.totalTipsMinor, currency),
                        subtitle = "${CurrencyFormatter.format(currentMonthSummary.totalTipsMinor, currency)} this mo",
                        icon = Icons.Outlined.VolunteerActivism,
                        accentColor = c.mintText,
                        accentContainer = c.mintSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MetricTileCard(
                        label = "Total Expenses",
                        value = CurrencyFormatter.format(allTimeSummary.totalExpensesMinor, currency),
                        subtitle = "Travel ${CurrencyFormatter.format(allTimeSummary.totalTravelExpensesMinor, currency)}",
                        icon = Icons.Outlined.DirectionsBus,
                        accentColor = c.lavenderText,
                        accentContainer = c.lavenderSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                    MetricTileCard(
                        label = "Pending Due",
                        value = CurrencyFormatter.format(allTimeSummary.totalPendingMinor, currency),
                        subtitle = if (allTimeSummary.totalPendingMinor > 0L) "Tap to collect" else "All settled",
                        icon = Icons.Outlined.PendingActions,
                        accentColor = if (allTimeSummary.totalPendingMinor > 0L) c.rose else c.mintText,
                        accentContainer = if (allTimeSummary.totalPendingMinor > 0L) c.roseSoft else c.mintSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigatePayments,
                    )
                }
            }
        }

        // 4. Monthly Earnings Overview Chart
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Earnings Overview",
                    subtitle = "$currentMonthName • Weekly Gross vs Net",
                    actionLabel = "Analytics",
                    onAction = onNavigateReports,
                )
                Spacer(modifier = Modifier.height(14.dp))
                GrossVsNetBarChart(
                    buckets = currentMonthWeeklyBuckets,
                    currency = currency,
                    chartHeight = 148.dp,
                )
            }
        }

        // 5. This Month Summary Card (with Expense breakdown)
        item {
            ShiftLogCard {
                SectionHeader(
                    title = currentMonthName,
                    subtitle = "${currentMonthSummary.shiftsCount} ${if (currentMonthSummary.shiftsCount == 1) "job" else "jobs"} across ${currentMonthSummary.workDaysCount} ${if (currentMonthSummary.workDaysCount == 1) "day" else "days"}",
                    actionLabel = "Full Report",
                    onAction = onNavigateReports,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompactHighlightPill(
                        label = "Net",
                        value = CurrencyFormatter.format(currentMonthSummary.totalNetEarningsMinor, currency),
                        bg = c.mintSoft,
                        fg = c.mintText,
                        modifier = Modifier.weight(1f),
                    )
                    CompactHighlightPill(
                        label = "Travel",
                        value = CurrencyFormatter.format(currentMonthSummary.totalTravelExpensesMinor, currency),
                        bg = c.lavenderSoft,
                        fg = c.lavenderText,
                        modifier = Modifier.weight(1f),
                    )
                    CompactHighlightPill(
                        label = "Personal",
                        value = CurrencyFormatter.format(currentMonthSummary.totalPersonalExpensesMinor, currency),
                        bg = c.surfaceMuted,
                        fg = c.ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 6. Recent Work Records
        item {
            SectionHeader(
                title = "Recent Work",
                subtitle = if (recentWorks.isNotEmpty()) "Latest logged catering jobs" else null,
                actionLabel = if (recentWorks.isNotEmpty()) "View All" else null,
                onAction = if (recentWorks.isNotEmpty()) onNavigateHistory else null,
            )
        }

        item {
            ShiftLogCard(padding = PaddingValues(0.dp)) {
                if (recentWorks.isEmpty()) {
                    EmptyStatePanel(
                        title = "No work logged yet",
                        subtitle = "Log your first catering shift to track earnings, tips, travel expenses, and pending balances.",
                        icon = Icons.Outlined.ReceiptLong,
                        actionLabel = "Add First Work",
                        onAction = onAddWork,
                    )
                } else {
                    recentWorks.take(5).forEachIndexed { idx, item ->
                        WorkRecordRowItem(
                            item = item,
                            currency = currency,
                            onClick = { onOpenWorkDetail(item.work.id) },
                        )
                        if (idx < recentWorks.take(5).lastIndex) {
                            HorizontalDivider(
                                color = c.border.copy(alpha = 0.65f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }

        // 7. Recent Payments
        if (recentPayments.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Payments",
                    subtitle = "Latest money collected",
                    actionLabel = "Payments",
                    onAction = onNavigatePayments,
                )
            }
            item {
                ShiftLogCard(padding = PaddingValues(0.dp)) {
                    recentPayments.take(4).forEachIndexed { idx, row ->
                        PaymentRecordRowItem(
                            row = row,
                            currency = currency,
                            onClick = { onOpenWorkDetail(row.work.id) },
                        )
                        if (idx < recentPayments.take(4).lastIndex) {
                            HorizontalDivider(
                                color = c.border.copy(alpha = 0.65f),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeroPlumCard(
    allTimeSummary: FinancialSummary,
    currentMonthSummary: FinancialSummary,
    todaySummary: FinancialSummary,
    currency: CurrencyOption,
    onAddWork: () -> Unit,
    onOpenReports: () -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(MidnightPlum, MidnightPlumElevated, Color(0xFF231F44)),
                )
            ),
    ) {
        // Ambient Mint & Lavender architectural radial highlights
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                    radius = size.width * 0.55f,
                ),
                center = Offset(size.width * 0.92f, size.height * 0.14f),
                radius = size.width * 0.55f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.10f, size.height * 0.90f),
                    radius = size.width * 0.50f,
                ),
                center = Offset(size.width * 0.10f, size.height * 0.90f),
                radius = size.width * 0.50f,
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TOTAL NET EARNINGS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = SoftLavender,
                )
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, FreshMint.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "${allTimeSummary.shiftsCount} jobs • ${currentMonthSummary.shiftsCount} this mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = FreshMint,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = CurrencyFormatter.format(allTimeSummary.totalNetEarningsMinor, currency),
                style = HeroAmountStyle,
                color = SurfaceWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("hero_net_earnings"),
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (todaySummary.shiftsCount > 0) {
                    "Today: ${CurrencyFormatter.format(todaySummary.totalNetEarningsMinor, currency)} net (${todaySummary.shiftsCount} ${if (todaySummary.shiftsCount == 1) "shift" else "shifts"})"
                } else {
                    "After deducting personal & travel expenses"
                },
                style = MaterialTheme.typography.bodySmall,
                color = SurfaceWhite.copy(alpha = 0.72f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3-column financial strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.10f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HeroStripMetric(
                        label = "Received",
                        value = CurrencyFormatter.format(allTimeSummary.totalReceivedMinor, currency),
                        color = FreshMint,
                        modifier = Modifier.weight(1f),
                    )
                    HeroStripMetric(
                        label = "Pending",
                        value = CurrencyFormatter.format(allTimeSummary.totalPendingMinor, currency),
                        color = if (allTimeSummary.totalPendingMinor > 0L) Color(0xFFFB7185) else SurfaceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    HeroStripMetric(
                        label = "This Month",
                        value = CurrencyFormatter.format(currentMonthSummary.totalNetEarningsMinor, currency),
                        color = SoftLavender,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrimaryMintButton(
                    text = "Add Work",
                    icon = Icons.Rounded.Add,
                    onClick = onAddWork,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_add_work_button"),
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.18f)),
                    onClick = onOpenReports,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_reports_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Analytics,
                            contentDescription = null,
                            tint = SoftLavender,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.labelLarge,
                            color = SurfaceWhite,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStripMetric(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = SurfaceWhite.copy(alpha = 0.65f),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CompactHighlightPill(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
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
            color = fg.copy(alpha = 0.85f),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
