package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialCalculator
import com.example.domain.PaymentStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KeyValueDividerRow
import com.example.ui.components.LegendDotLabel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogTopAppBar
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.viewmodel.CalendarMonthState

@Composable
fun WorkCalendarScreen(
    monthState: CalendarMonthState,
    allWorks: List<WorkWithPayments>,
    currency: CurrencyOption,
    onShiftMonth: (Int) -> Unit,
    onDayClick: (String) -> Unit,
    onAddWorkOnDate: (String) -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val todayIso = remember { DateUtils.todayIso() }
    val monthPrefix = DateUtils.monthPrefix(monthState.year, monthState.month1Based)
    val monthWorks = remember(allWorks, monthPrefix) {
        allWorks.filter { it.work.workDate.startsWith(monthPrefix) }
            .sortedWith(compareByDescending<WorkWithPayments> { it.work.workDate }.thenByDescending { it.work.createdAt })
    }
    val worksByDate = remember(monthWorks) { monthWorks.groupBy { it.work.workDate } }
    val monthSummary = remember(monthWorks) { FinancialCalculator.calculateSummary(monthWorks) }
    val offset = remember(monthState) { DateUtils.firstDayOfMonthMondayOffset(monthState.year, monthState.month1Based) }
    val daysInMonth = remember(monthState) { DateUtils.daysInMonth(monthState.year, monthState.month1Based) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("calendar_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = true),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // 1. Unified Top App Bar
        item {
            ShiftLogTopAppBar(
                title = "Work Calendar",
                subtitle = "Tap any day to view or log shifts",
                actions = {
                    PrimaryMintButton(
                        text = "Add",
                        icon = ShiftLogIcons.Plus,
                        onClick = { onAddWorkOnDate(todayIso) },
                        modifier = Modifier.testTag("calendar_add_button"),
                    )
                },
            )
        }

        // 2. Calendar Card with integrated Month Stepper & Grid
        item {
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.plumHero,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onShiftMonth(-1) },
                            modifier = Modifier.testTag("calendar_prev_month"),
                        ) {
                            Icon(
                                imageVector = ShiftLogIcons.ChevronLeft,
                                contentDescription = "Previous month",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(ShiftLogDimens.IconMedium),
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateUtils.formatMonthYear(monthState.year, monthState.month1Based),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SurfaceWhite,
                            )
                            Text(
                                text = "${monthSummary.shiftsCount} ${if (monthSummary.shiftsCount == 1) "shift" else "shifts"} • Net ${CurrencyFormatter.format(monthSummary.totalNetEarningsMinor, currency)}",
                                style = TabularAmountSmallStyle.copy(fontSize = 11.5.sp),
                                color = c.mint,
                            )
                        }
                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier.testTag("calendar_next_month"),
                        ) {
                            Icon(
                                imageVector = ShiftLogIcons.ChevronRight,
                                contentDescription = "Next month",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(ShiftLogDimens.IconMedium),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Weekday labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { d ->
                        Text(
                            text = d,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = c.inkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val totalCells = offset + daysInMonth
                val rows = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            for (col in 0 until 7) {
                                val day = r * 7 + col - offset + 1
                                if (day !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f).height(62.dp))
                                } else {
                                    val iso = DateUtils.formatIso(monthState.year, monthState.month1Based, day)
                                    val dayWorks = worksByDate[iso].orEmpty()
                                    val isToday = iso == todayIso
                                    val hasWork = dayWorks.isNotEmpty()
                                    val dayNet = dayWorks.sumOf { it.netEarningsMinor }
                                    val dotColor = when {
                                        !hasWork -> null
                                        dayWorks.all { it.paymentStatus == PaymentStatus.PAID } -> c.mint
                                        dayWorks.any { it.paymentStatus == PaymentStatus.PENDING } -> c.rose
                                        else -> c.lavender
                                    }

                                    val cellBg = when {
                                        isToday -> c.plumHero
                                        hasWork -> c.mintSoft.copy(alpha = if (c.isDark) 0.85f else 0.78f)
                                        else -> c.surfaceMuted.copy(alpha = if (c.isDark) 0.35f else 0.42f)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(cellBg)
                                            .then(
                                                if (isToday) {
                                                    Modifier.border(1.5.dp, c.mint, RoundedCornerShape(12.dp))
                                                } else if (hasWork) {
                                                    Modifier.border(1.dp, c.mint.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onDayClick(iso) }
                                            .padding(vertical = 4.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (hasWork || isToday) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp,
                                                ),
                                                color = if (isToday) SurfaceWhite else c.ink,
                                            )
                                            if (dotColor != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor),
                                                )
                                            }
                                        }

                                        if (hasWork) {
                                            Text(
                                                text = CurrencyFormatter.formatCompact(dayNet, currency),
                                                style = TabularAmountSmallStyle.copy(fontSize = 9.sp, lineHeight = 10.sp),
                                                color = if (isToday) c.mint else c.mintText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Clip,
                                            )
                                            Text(
                                                text = "${dayWorks.size} ${if (dayWorks.size == 1) "job" else "jobs"}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.sp,
                                                    lineHeight = 9.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                                color = if (isToday) c.lavender else c.lavenderText,
                                                maxLines = 1,
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.height(10.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    LegendDotLabel(color = c.mint, label = "Paid")
                    LegendDotLabel(color = c.lavender, label = "Partial")
                    LegendDotLabel(color = c.rose, label = "Pending")
                }
            }
        }

        // 3. Monthly Financial Summary
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Month Breakdown",
                    subtitle = DateUtils.formatMonthYear(monthState.year, monthState.month1Based),
                )
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueDividerRow("Gross Earnings", CurrencyFormatter.format(monthSummary.totalGrossEarningsMinor, currency))
                KeyValueDividerRow("Tips Received", CurrencyFormatter.format(monthSummary.totalTipsMinor, currency), valueColor = c.lavenderText)
                KeyValueDividerRow("Total Expenses", CurrencyFormatter.format(monthSummary.totalExpensesMinor, currency))
                KeyValueDividerRow("Net Earnings", CurrencyFormatter.format(monthSummary.totalNetEarningsMinor, currency), valueColor = c.mintText)
                KeyValueDividerRow(
                    "Pending Balance",
                    CurrencyFormatter.format(monthSummary.totalPendingMinor, currency),
                    valueColor = if (monthSummary.totalPendingMinor > 0L) c.rose else c.mintText,
                    showDivider = false,
                )
            }
        }

        // 4. Shifts in Selected Month
        item {
            SectionHeader(
                title = "Shifts in ${DateUtils.shortMonthName(monthState.month1Based)}",
                subtitle = "${monthWorks.size} ${if (monthWorks.size == 1) "record" else "records"}",
            )
        }

        item {
            ShiftLogCard(padding = PaddingValues(0.dp)) {
                if (monthWorks.isEmpty()) {
                    EmptyStatePanel(
                        title = "No shifts in ${DateUtils.formatMonthYear(monthState.year, monthState.month1Based)}",
                        subtitle = "Tap any day on the calendar above to record a job for that date.",
                        actionLabel = "Log Work",
                        onAction = { onAddWorkOnDate(todayIso) },
                    )
                } else {
                    monthWorks.forEachIndexed { idx, item ->
                        WorkRecordRowItem(
                            item = item,
                            currency = currency,
                            onClick = { onOpenWorkDetail(item.work.id) },
                        )
                        if (idx < monthWorks.lastIndex) {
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
