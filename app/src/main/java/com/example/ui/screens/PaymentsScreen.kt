package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.FinancialSummary
import com.example.domain.PaymentHistoryRow
import com.example.domain.PaymentStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterPillChip
import com.example.ui.components.MetricTileCard
import com.example.ui.components.PaymentRecordRowItem
import com.example.ui.components.PaymentStatusStackedBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens

@Composable
fun PaymentsScreen(
    allTimeSummary: FinancialSummary,
    allWorks: List<WorkWithPayments>,
    pendingWorks: List<WorkWithPayments>,
    paymentRows: List<PaymentHistoryRow>,
    currency: CurrencyOption,
    onQuickAddPayment: (Long) -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Pending Dues, 1 = Payment History

    val paidCount = remember(allWorks) { allWorks.count { it.paymentStatus == PaymentStatus.PAID } }
    val partialCount = remember(allWorks) { allWorks.count { it.paymentStatus == PaymentStatus.PARTIALLY_PAID } }
    val unpaidCount = remember(allWorks) { allWorks.count { it.paymentStatus == PaymentStatus.PENDING } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("payments_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = true, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // Received & Pending summary tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ShiftLogDimens.ItemGap),
            ) {
                MetricTileCard(
                    label = "Total Received",
                    value = CurrencyFormatter.format(allTimeSummary.totalReceivedMinor, currency),
                    subtitle = "${paymentRows.size} payments logged",
                    icon = ShiftLogIcons.Payments,
                    accentColor = c.mintText,
                    accentContainer = c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
                MetricTileCard(
                    label = "Total Pending",
                    value = CurrencyFormatter.format(allTimeSummary.totalPendingMinor, currency),
                    subtitle = "${pendingWorks.size} ${if (pendingWorks.size == 1) "job" else "jobs"} due",
                    icon = ShiftLogIcons.PendingClock,
                    accentColor = if (allTimeSummary.totalPendingMinor > 0L) c.rose else c.mintText,
                    accentContainer = if (allTimeSummary.totalPendingMinor > 0L) c.roseSoft else c.mintSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Payment Status Distribution Card
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Collection Status",
                    subtitle = "${allWorks.size} total work records",
                )
                Spacer(modifier = Modifier.height(12.dp))
                PaymentStatusStackedBar(
                    paidCount = paidCount,
                    partialCount = partialCount,
                    unpaidCount = unpaidCount,
                )
            }
        }

        // Segmented Pills: Pending Dues vs Payment History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterPillChip(
                    label = "Pending (${pendingWorks.size})",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("payments_tab_pending"),
                )
                FilterPillChip(
                    label = "History (${paymentRows.size})",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("payments_tab_history"),
                )
            }
        }

        // Active Tab List
        if (selectedTab == 0) {
            item {
                ShiftLogCard(padding = PaddingValues(0.dp)) {
                    if (pendingWorks.isEmpty()) {
                        EmptyStatePanel(
                            title = "All payments settled",
                            subtitle = "Every recorded shift has been paid in full. Great work!",
                            icon = ShiftLogIcons.CheckCircle,
                        )
                    } else {
                        pendingWorks.forEachIndexed { idx, item ->
                            WorkRecordRowItem(
                                item = item,
                                currency = currency,
                                onClick = { onOpenWorkDetail(item.work.id) },
                                trailingAction = {
                                    Button(
                                        onClick = { onQuickAddPayment(item.work.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = FreshMint,
                                            contentColor = MidnightPlum,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("quick_pay_${item.work.id}"),
                                    ) {
                                        Text(
                                            text = "+ Pay",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        )
                                    }
                                },
                            )
                            if (idx < pendingWorks.lastIndex) {
                                HorizontalDivider(
                                    color = c.border.copy(alpha = 0.65f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                ShiftLogCard(padding = PaddingValues(0.dp)) {
                    if (paymentRows.isEmpty()) {
                        EmptyStatePanel(
                            title = "No payment history yet",
                            subtitle = "Whenever you log a full or partial payment for a job, it will appear here.",
                            icon = ShiftLogIcons.Payments,
                        )
                    } else {
                        paymentRows.forEachIndexed { idx, row ->
                            PaymentRecordRowItem(
                                row = row,
                                currency = currency,
                                onClick = { onOpenWorkDetail(row.work.id) },
                            )
                            if (idx < paymentRows.lastIndex) {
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
