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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkWithPayments
import com.example.data.preferences.DoomsdayRealm
import com.example.domain.ChartBucket
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialSummary
import com.example.domain.PaymentHistoryRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GrossVsNetBarChart
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.MetricTileCard
import com.example.ui.components.PaymentRecordRowItem
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogWordmark
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.CinematicEyebrowStyle
import com.example.ui.theme.HeroAmountStyle
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import java.util.Calendar

@Composable
fun HomeScreen(
    allTimeSummary: FinancialSummary,
    todaySummary: FinancialSummary,
    currentMonthSummary: FinancialSummary,
    currentMonthWeeklyBuckets: List<ChartBucket>,
    recentWorks: List<WorkWithPayments>,
    recentPayments: List<PaymentHistoryRow>,
    currency: CurrencyOption,
    activeRealm: DoomsdayRealm,
    onCycleRealm: () -> Unit,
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
    val greetingLine = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        "$greeting • ${DateUtils.formatDisplayDate(DateUtils.todayIso())}"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("home_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = true),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // 1. Header and Greeting
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ShiftLogDimens.TopBarMinHeight)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ShiftLogWordmark(showTagline = false, logoHeight = 26.dp)
                    Text(
                        text = greetingLine,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = c.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LiquidGlassIconButton(
                        icon = ShiftLogIcons.Calendar,
                        contentDescription = "Open Calendar",
                        onClick = onNavigateCalendar,
                        modifier = Modifier.testTag("home_calendar_button"),
                    )
                    LiquidGlassIconButton(
                        icon = ShiftLogIcons.Settings,
                        contentDescription = "Open Settings",
                        onClick = onNavigateSettings,
                        modifier = Modifier.testTag("home_settings_button"),
                    )
                }
            }
        }

        // 2. Main Earnings Overview — Doomsday Forged Command Panel
        item {
            DashboardHeroPlumCard(
                allTimeSummary = allTimeSummary,
                currentMonthSummary = currentMonthSummary,
                todaySummary = todaySummary,
                currency = currency,
                activeRealm = activeRealm,
                onCycleRealm = onCycleRealm,
                onAddWork = onAddWork,
                onOpenReports = onNavigateReports,
            )
        }

        // 3. Financial Statistics (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.ItemGap)) {
                SectionHeader(
                    title = "Financial Statistics",
                    subtitle = "All-time earnings, tips, expenses & dues",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShiftLogDimens.ItemGap),
                ) {
                    MetricTileCard(
                        label = "Gross Earnings",
                        value = CurrencyFormatter.format(allTimeSummary.totalGrossEarningsMinor, currency),
                        subtitle = "Work + Tips",
                        icon = ShiftLogIcons.Wallet,
                        accentColor = c.lavenderText,
                        accentContainer = c.lavenderSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                    MetricTileCard(
                        label = "Tips Received",
                        value = CurrencyFormatter.format(allTimeSummary.totalTipsMinor, currency),
                        subtitle = "${CurrencyFormatter.format(currentMonthSummary.totalTipsMinor, currency)} this mo",
                        icon = ShiftLogIcons.TipsSparkle,
                        accentColor = c.mintText,
                        accentContainer = c.mintSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ShiftLogDimens.ItemGap),
                ) {
                    MetricTileCard(
                        label = "Total Expenses",
                        value = CurrencyFormatter.format(allTimeSummary.totalExpensesMinor, currency),
                        subtitle = "Travel ${CurrencyFormatter.format(allTimeSummary.totalTravelExpensesMinor, currency)}",
                        icon = ShiftLogIcons.TravelRoute,
                        accentColor = c.lavenderText,
                        accentContainer = c.lavenderSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateReports,
                    )
                    MetricTileCard(
                        label = "Pending Due",
                        value = CurrencyFormatter.format(allTimeSummary.totalPendingMinor, currency),
                        subtitle = if (allTimeSummary.totalPendingMinor > 0L) "Tap to collect" else "All settled",
                        icon = ShiftLogIcons.PendingClock,
                        accentColor = if (allTimeSummary.totalPendingMinor > 0L) c.rose else c.mintText,
                        accentContainer = if (allTimeSummary.totalPendingMinor > 0L) c.roseSoft else c.mintSoft,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigatePayments,
                    )
                }
            }
        }

        // 4. Monthly Earnings Chart
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Monthly Earnings Chart",
                    subtitle = "$currentMonthName • ${currentMonthSummary.shiftsCount} ${if (currentMonthSummary.shiftsCount == 1) "job" else "jobs"} (${currentMonthSummary.workDaysCount} ${if (currentMonthSummary.workDaysCount == 1) "day" else "days"})",
                    actionLabel = "Analytics",
                    onAction = onNavigateReports,
                )
                Spacer(modifier = Modifier.height(14.dp))
                GrossVsNetBarChart(
                    buckets = currentMonthWeeklyBuckets,
                    currency = currency,
                    chartHeight = 148.dp,
                )
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = c.border.copy(alpha = 0.65f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CompactHighlightPill(
                        label = "Month Net",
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

        // 5. Recent Work Records
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recent Work Records",
                    subtitle = if (recentWorks.isNotEmpty()) "Latest logged catering shifts" else null,
                    actionLabel = if (recentWorks.isNotEmpty()) "View All" else null,
                    onAction = if (recentWorks.isNotEmpty()) onNavigateHistory else null,
                )
                ShiftLogCard(padding = PaddingValues(0.dp)) {
                    if (recentWorks.isEmpty()) {
                        EmptyStatePanel(
                            title = "No work logged yet",
                            subtitle = "Log your first catering shift to track earnings, tips, travel expenses, and pending balances.",
                            icon = ShiftLogIcons.WorkRecords,
                            actionLabel = "Add First Work",
                            onAction = onAddWork,
                        )
                    } else {
                        val visibleWorks = recentWorks.take(5)
                        visibleWorks.forEachIndexed { idx, item ->
                            WorkRecordRowItem(
                                item = item,
                                currency = currency,
                                onClick = { onOpenWorkDetail(item.work.id) },
                            )
                            if (idx < visibleWorks.lastIndex) {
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

        // 6. Recent Payment Activity
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recent Payment Activity",
                    subtitle = if (recentPayments.isNotEmpty()) "Latest money collected" else "Payment collections will appear here",
                    actionLabel = "Payments",
                    onAction = onNavigatePayments,
                )
                ShiftLogCard(padding = PaddingValues(0.dp)) {
                    if (recentPayments.isEmpty()) {
                        EmptyStatePanel(
                            title = "No payments logged yet",
                            subtitle = "Payments recorded on any shift appear here automatically.",
                            icon = ShiftLogIcons.Payments,
                        )
                    } else {
                        val visiblePayments = recentPayments.take(4)
                        visiblePayments.forEachIndexed { idx, row ->
                            PaymentRecordRowItem(
                                row = row,
                                currency = currency,
                                onClick = { onOpenWorkDetail(row.work.id) },
                            )
                            if (idx < visiblePayments.lastIndex) {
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
}

@Composable
private fun DashboardHeroPlumCard(
    allTimeSummary: FinancialSummary,
    currentMonthSummary: FinancialSummary,
    todaySummary: FinancialSummary,
    currency: CurrencyOption,
    activeRealm: DoomsdayRealm,
    onCycleRealm: () -> Unit,
    onAddWork: () -> Unit,
    onOpenReports: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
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
                    text = "TOTAL NET EARNINGS",
                    style = CinematicEyebrowStyle.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp,
                    ),
                    color = c.lavender,
                )
                // Interactive Doomsday Ensemble Atmosphere Quick-Switcher Pill
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, c.mint.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onCycleRealm)
                        .testTag("home_realm_cycle_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(c.mint),
                        )
                        Text(
                            text = "${activeRealm.shortLabel.uppercase()} • ${allTimeSummary.shiftsCount} JOBS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = c.mint,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                color = SurfaceWhite.copy(alpha = 0.74f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3-column translucent forged financial strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.14f)),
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
                        color = c.mint,
                        modifier = Modifier.weight(1f),
                    )
                    HeroStripMetric(
                        label = "Pending",
                        value = CurrencyFormatter.format(allTimeSummary.totalPendingMinor, currency),
                        color = if (allTimeSummary.totalPendingMinor > 0L) c.rose else SurfaceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    HeroStripMetric(
                        label = "This Month",
                        value = CurrencyFormatter.format(currentMonthSummary.totalNetEarningsMinor, currency),
                        color = c.lavender,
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
                    icon = ShiftLogIcons.Plus,
                    onClick = onAddWork,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_add_work_button"),
                )
                Surface(
                    shape = RoundedCornerShape(ShiftLogDimens.ButtonCorner),
                    color = SurfaceWhite.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.22f)),
                    onClick = onOpenReports,
                    modifier = Modifier
                        .weight(1f)
                        .height(ShiftLogDimens.ButtonMinHeight)
                        .testTag("hero_reports_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        Icon(
                            imageVector = ShiftLogIcons.Reports,
                            contentDescription = null,
                            tint = c.lavender,
                            modifier = Modifier.size(ShiftLogDimens.IconSmall),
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
            color = SurfaceWhite.copy(alpha = 0.68f),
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
