package com.example.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.FinancialCalculator
import com.example.domain.HistorySortOrder
import com.example.domain.PaymentStatus
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.FilterPillChip
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDatePickerField
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.FreshMint
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.viewmodel.HistoryFilterState

@Composable
fun HistoryScreen(
    filter: HistoryFilterState,
    works: List<WorkWithPayments>,
    currency: CurrencyOption,
    onQueryChange: (String) -> Unit,
    onFromDateChange: (String) -> Unit,
    onToDateChange: (String) -> Unit,
    onStatusChange: (PaymentStatus?) -> Unit,
    onSortChange: (HistorySortOrder) -> Unit,
    onClearFilters: () -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
    onAddWork: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val summary = remember(works) { FinancialCalculator.calculateSummary(works) }
    val hasActiveFilters = filter.query.isNotBlank() ||
        filter.fromDateIso.isNotBlank() ||
        filter.toDateIso.isNotBlank() ||
        filter.statusFilter != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("history_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = true, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // Search + Filters Card (with integrated count & reset)
        item {
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${works.size} ${if (works.size == 1) "shift" else "shifts"} found",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink,
                    )
                    if (hasActiveFilters) {
                        TextButton(
                            onClick = onClearFilters,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("Reset Filters", color = c.lavenderText)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search venue, person, notes...", color = c.inkMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = ShiftLogIcons.Search,
                            contentDescription = null,
                            tint = c.lavenderText,
                            modifier = Modifier.size(ShiftLogDimens.IconSmall),
                        )
                    },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = ShiftLogIcons.Close,
                                    contentDescription = "Clear search",
                                    tint = c.inkMuted,
                                    modifier = Modifier.size(ShiftLogDimens.IconSmall),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = c.surface,
                        unfocusedContainerColor = c.surfaceMuted.copy(alpha = 0.5f),
                        focusedBorderColor = if (c.isDark) FreshMint else c.lavenderText,
                        unfocusedBorderColor = c.border,
                        focusedTextColor = c.ink,
                        unfocusedTextColor = c.ink,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status & Sort pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterPillChip(
                        label = "All",
                        selected = filter.statusFilter == null,
                        onClick = { onStatusChange(null) },
                    )
                    FilterPillChip(
                        label = "Paid",
                        selected = filter.statusFilter == PaymentStatus.PAID,
                        onClick = { onStatusChange(PaymentStatus.PAID) },
                    )
                    FilterPillChip(
                        label = "Partial",
                        selected = filter.statusFilter == PaymentStatus.PARTIALLY_PAID,
                        onClick = { onStatusChange(PaymentStatus.PARTIALLY_PAID) },
                    )
                    FilterPillChip(
                        label = "Pending",
                        selected = filter.statusFilter == PaymentStatus.PENDING,
                        onClick = { onStatusChange(PaymentStatus.PENDING) },
                    )
                    FilterPillChip(
                        label = if (filter.sortOrder == HistorySortOrder.NEWEST_FIRST) "Newest ↓" else "Oldest ↑",
                        selected = false,
                        onClick = {
                            onSortChange(
                                if (filter.sortOrder == HistorySortOrder.NEWEST_FIRST) {
                                    HistorySortOrder.OLDEST_FIRST
                                } else {
                                    HistorySortOrder.NEWEST_FIRST
                                }
                            )
                        },
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShiftLogDatePickerField(
                        label = "From",
                        isoDate = filter.fromDateIso,
                        onDateSelected = onFromDateChange,
                        allowClear = true,
                        placeholder = "Start date",
                        modifier = Modifier.weight(1f),
                    )
                    ShiftLogDatePickerField(
                        label = "To",
                        isoDate = filter.toDateIso,
                        onDateSelected = onToDateChange,
                        allowClear = true,
                        placeholder = "End date",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Liquid Glass Midnight Plum Filtered Totals Strip
        item {
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(22.dp),
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    HistorySummaryCell(
                        label = "Net",
                        value = CurrencyFormatter.format(summary.totalNetEarningsMinor, currency),
                        color = FreshMint,
                        modifier = Modifier.weight(1f),
                    )
                    HistorySummaryCell(
                        label = "Gross",
                        value = CurrencyFormatter.format(summary.totalGrossEarningsMinor, currency),
                        color = SurfaceWhite,
                        modifier = Modifier.weight(1f),
                    )
                    HistorySummaryCell(
                        label = "Expenses",
                        value = CurrencyFormatter.format(summary.totalExpensesMinor, currency),
                        color = SoftLavender,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Work Records List
        item {
            ShiftLogCard(padding = PaddingValues(0.dp)) {
                if (works.isEmpty()) {
                    EmptyStatePanel(
                        title = if (hasActiveFilters) "No matching records" else "Your work history is empty",
                        subtitle = if (hasActiveFilters) {
                            "Try clearing a filter or broadening your date range."
                        } else {
                            "All catering shifts you log will be organized here."
                        },
                        icon = ShiftLogIcons.WorkRecords,
                        actionLabel = if (hasActiveFilters) null else "Add Work",
                        onAction = if (hasActiveFilters) null else onAddWork,
                    )
                } else {
                    works.forEachIndexed { idx, item ->
                        WorkRecordRowItem(
                            item = item,
                            currency = currency,
                            onClick = { onOpenWorkDetail(item.work.id) },
                        )
                        if (idx < works.lastIndex) {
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
private fun HistorySummaryCell(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.6.sp),
            color = SurfaceWhite.copy(alpha = 0.65f),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = TabularAmountSmallStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
