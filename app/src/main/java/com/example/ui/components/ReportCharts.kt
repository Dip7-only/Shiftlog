package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ChartBucket
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle
import kotlin.math.max

/**
 * Interactive Gross vs Net Grouped Bar Chart styled in Soft Lavender (#A78BFA) and
 * Fresh Mint Green (#5EDB8A) with tap-to-inspect period breakdown.
 */
@Composable
fun GrossVsNetBarChart(
    buckets: List<ChartBucket>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 156.dp,
) {
    val c = ShiftLogThemeTokens.colors
    var selectedIdx by remember(buckets) {
        mutableIntStateOf(buckets.indexOfLast { it.grossEarningsMinor > 0L || it.jobsCount > 0 })
    }
    var played by remember(buckets) { mutableStateOf(false) }
    LaunchedEffect(buckets) { played = true }
    val animProgress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "gross_net_bars",
    )

    val hasData = buckets.any { it.grossEarningsMinor > 0L || it.netEarningsMinor != 0L }
    val maxVal = max(
        1L,
        buckets.maxOfOrNull { max(it.grossEarningsMinor, max(0L, it.netEarningsMinor)) } ?: 1L,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LegendDotLabel(color = SoftLavender, label = "Gross")
                LegendDotLabel(color = FreshMint, label = "Net")
            }
            if (hasData) {
                Text(
                    text = "Peak ${CurrencyFormatter.formatCompact(maxVal, currency)}",
                    style = TabularAmountSmallStyle.copy(fontSize = 11.sp),
                    color = c.inkMuted,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surfaceMuted.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No earnings recorded in this period",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
            }
            return
        }

        // Interactive bar slots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            buckets.forEachIndexed { idx, bucket ->
                val isSelected = idx == selectedIdx
                val grossRatio = (bucket.grossEarningsMinor.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * animProgress
                val netRatio = (max(0L, bucket.netEarningsMinor).toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * animProgress

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) c.lavenderSoft.copy(alpha = 0.65f) else Color.Transparent)
                        .clickable { selectedIdx = idx }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        val barAreaH = size.height - 4f
                        val barW = (size.width * 0.34f).coerceIn(4f, 18f)
                        val gap = (size.width * 0.08f).coerceAtLeast(2f)
                        val totalW = barW * 2f + gap
                        val startX = (size.width - totalW) / 2f

                        // Gross bar (Soft Lavender)
                        val gH = (grossRatio * barAreaH).let { if (bucket.grossEarningsMinor > 0L) max(it, 6f) else 0f }
                        if (gH > 0f) {
                            drawRoundRect(
                                color = if (isSelected) SoftLavender else SoftLavender.copy(alpha = 0.68f),
                                topLeft = Offset(startX, size.height - gH),
                                size = Size(barW, gH),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                            )
                        }

                        // Net bar (Fresh Mint Green)
                        val nH = (netRatio * barAreaH).let { if (bucket.netEarningsMinor > 0L) max(it, 6f) else 0f }
                        if (nH > 0f) {
                            drawRoundRect(
                                color = if (isSelected) FreshMint else FreshMint.copy(alpha = 0.85f),
                                topLeft = Offset(startX + barW + gap, size.height - nH),
                                size = Size(barW, nH),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            lineHeight = 11.sp,
                        ),
                        color = if (isSelected) c.ink else c.inkMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
            }
        }

        // Selected bucket inspector strip
        val inspected = buckets.getOrNull(selectedIdx)
        if (inspected != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = c.surfaceMuted.copy(alpha = if (c.isDark) 0.7f else 0.65f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = inspected.fullLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = c.ink,
                        )
                        Text(
                            text = "${inspected.jobsCount} ${if (inspected.jobsCount == 1) "job" else "jobs"} • Exp ${CurrencyFormatter.format(inspected.totalExpensesMinor, currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Net ${CurrencyFormatter.format(inspected.netEarningsMinor, currency)}",
                            style = TabularAmountSmallStyle,
                            color = c.mintText,
                        )
                        Text(
                            text = "Gross ${CurrencyFormatter.format(inspected.grossEarningsMinor, currency)}",
                            style = TabularAmountSmallStyle.copy(fontSize = 11.sp),
                            color = c.lavenderText,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Single-series interactive bar chart used for Tips by Month, Monthly Expense Trends,
 * and Personal Expense Trends.
 */
@Composable
fun SingleMetricBarChart(
    buckets: List<ChartBucket>,
    valueSelector: (ChartBucket) -> Long,
    barColor: Color,
    currency: CurrencyOption,
    emptyText: String,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 128.dp,
) {
    val c = ShiftLogThemeTokens.colors
    val values = remember(buckets) { buckets.map(valueSelector) }
    val hasData = values.any { it > 0L }
    val maxVal = max(1L, values.maxOrNull() ?: 1L)
    var selectedIdx by remember(buckets) {
        mutableIntStateOf(values.indexOfLast { it > 0L })
    }
    var played by remember(buckets) { mutableStateOf(false) }
    LaunchedEffect(buckets) { played = true }
    val progress by animateFloatAsState(
        targetValue = if (played) 1f else 0f,
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "single_metric_bars",
    )

    if (!hasData) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(c.surfaceMuted.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = emptyText, style = MaterialTheme.typography.bodySmall, color = c.inkMuted)
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            buckets.forEachIndexed { idx, bucket ->
                val v = values[idx]
                val isSelected = idx == selectedIdx
                val frac = (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * progress
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) barColor.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { selectedIdx = idx }
                        .padding(vertical = 4.dp, horizontal = 1.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        val barW = (size.width * 0.54f).coerceIn(5f, 20f)
                        val startX = (size.width - barW) / 2f
                        val h = (frac * (size.height - 4f)).let { if (v > 0L) max(it, 6f) else 0f }
                        if (h > 0f) {
                            drawRoundRect(
                                color = if (isSelected) barColor else barColor.copy(alpha = 0.72f),
                                topLeft = Offset(startX, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bucket.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isSelected) c.ink else c.inkMuted,
                        maxLines = 1,
                    )
                }
            }
        }

        val sel = buckets.getOrNull(selectedIdx)
        val selVal = values.getOrNull(selectedIdx) ?: 0L
        if (sel != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceMuted.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = sel.fullLabel, style = MaterialTheme.typography.labelMedium, color = c.ink)
                Text(
                    text = CurrencyFormatter.format(selVal, currency),
                    style = TabularAmountSmallStyle,
                    color = c.ink,
                )
            }
        }
    }
}

/**
 * Expense Distribution Donut / Ring Chart breaking down Personal, Going Travel,
 * and Returning Travel expenses.
 */
@Composable
fun ExpenseDistributionDonutChart(
    personalMinor: Long,
    goingMinor: Long,
    returningMinor: Long,
    currency: CurrencyOption,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val total = personalMinor + goingMinor + returningMinor
    val slices = listOf(
        Triple("Personal", personalMinor, SoftLavender),
        Triple("Going Travel", goingMinor, if (c.isDark) SurfaceWhite.copy(alpha = 0.75f) else MidnightPlum),
        Triple("Returning Travel", returningMinor, FreshMint),
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(
            modifier = Modifier.size(126.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(126.dp)) {
                val strokeW = 16.dp.toPx()
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                val topLeft = Offset(strokeW / 2f, strokeW / 2f)

                // Track ring
                drawArc(
                    color = c.border,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Butt),
                )

                if (total > 0L) {
                    var start = -90f
                    slices.forEach { (_, amt, color) ->
                        if (amt > 0L) {
                            val sweep = (amt.toFloat() / total.toFloat()) * 360f
                            drawArc(
                                color = color,
                                startAngle = start,
                                sweepAngle = (sweep - 2f).coerceAtLeast(2f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            start += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TOTAL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    color = c.inkMuted,
                )
                Text(
                    text = CurrencyFormatter.formatCompact(total, currency),
                    style = TabularAmountStyle.copy(fontSize = 15.sp),
                    color = c.ink,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            slices.forEach { (label, amt, color) ->
                val pct = if (total > 0L) ((amt * 100L) / total).toInt() else 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = c.ink,
                            )
                            Text(
                                text = "$pct% of total",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = c.inkMuted,
                            )
                        }
                    }
                    Text(
                        text = CurrencyFormatter.format(amt, currency),
                        style = TabularAmountSmallStyle,
                        color = c.ink,
                    )
                }
            }
        }
    }
}

/**
 * Dual horizontal comparison bar for Going vs Returning Travel Expenses.
 */
@Composable
fun GoingVsReturningComparisonBars(
    goingMinor: Long,
    returningMinor: Long,
    currency: CurrencyOption,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val maxVal = max(1L, max(goingMinor, returningMinor))
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalProgressMetric(
            label = "Going Travel Expense",
            amountText = CurrencyFormatter.format(goingMinor, currency),
            fraction = if (goingMinor > 0L) goingMinor.toFloat() / maxVal.toFloat() else 0f,
            barColor = SoftLavender,
        )
        HorizontalProgressMetric(
            label = "Returning Travel Expense",
            amountText = CurrencyFormatter.format(returningMinor, currency),
            fraction = if (returningMinor > 0L) returningMinor.toFloat() / maxVal.toFloat() else 0f,
            barColor = FreshMint,
        )
    }
}

@Composable
private fun HorizontalProgressMetric(
    label: String,
    amountText: String,
    fraction: Float,
    barColor: Color,
) {
    val c = ShiftLogThemeTokens.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = c.inkSecondary)
            Text(text = amountText, style = TabularAmountSmallStyle, color = c.ink)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(c.surfaceMuted),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
    }
}

/**
 * Payment Status Stacked Bar showing Fully Paid (Mint), Partially Paid (Lavender),
 * and Unpaid (Rose) job distribution.
 */
@Composable
fun PaymentStatusStackedBar(
    paidCount: Int,
    partialCount: Int,
    unpaidCount: Int,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val total = paidCount + partialCount + unpaidCount
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(c.surfaceMuted),
        ) {
            if (total > 0) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    if (paidCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(paidCount.toFloat())
                                .height(12.dp)
                                .background(FreshMint),
                        )
                    }
                    if (partialCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(partialCount.toFloat())
                                .height(12.dp)
                                .background(SoftLavender),
                        )
                    }
                    if (unpaidCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(unpaidCount.toFloat())
                                .height(12.dp)
                                .background(c.rose),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LegendDotLabel(color = FreshMint, label = "Paid ($paidCount)")
            LegendDotLabel(color = SoftLavender, label = "Partial ($partialCount)")
            LegendDotLabel(color = c.rose, label = "Unpaid ($unpaidCount)")
        }
    }
}

/**
 * Monthly Work Activity Heatmap visualizing shift intensity across calendar days
 * in Midnight Plum / Soft Lavender / Fresh Mint Green tiers.
 */
@Composable
fun WorkActivityHeatmap(
    year: Int,
    month1Based: Int,
    jobCountsByDate: Map<String, Int>,
    netByDate: Map<String, Long>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val offset = remember(year, month1Based) { DateUtils.firstDayOfMonthMondayOffset(year, month1Based) }
    val daysInMonth = remember(year, month1Based) { DateUtils.daysInMonth(year, month1Based) }
    var inspectedDate by remember(year, month1Based) { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = DateUtils.formatMonthYear(year, month1Based),
                style = MaterialTheme.typography.titleSmall,
                color = c.ink,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = "Less", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = c.inkMuted)
                listOf(
                    c.surfaceMuted,
                    SoftLavender.copy(alpha = 0.45f),
                    FreshMint.copy(alpha = 0.65f),
                    FreshMint,
                ).forEach { col ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(col),
                    )
                }
                Text(text = "More", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = c.inkMuted)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                Text(
                    text = d,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = c.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        val totalCells = offset + daysInMonth
        val rows = (totalCells + 6) / 7
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (col in 0 until 7) {
                        val cellIdx = r * 7 + col
                        val day = cellIdx - offset + 1
                        if (day !in 1..daysInMonth) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val iso = DateUtils.formatIso(year, month1Based, day)
                            val count = jobCountsByDate[iso] ?: 0
                            val bg = when {
                                count <= 0 -> c.surfaceMuted.copy(alpha = 0.55f)
                                count == 1 -> FreshMint.copy(alpha = 0.55f)
                                count == 2 -> FreshMint.copy(alpha = 0.85f)
                                else -> FreshMint
                            }
                            val isSelected = inspectedDate == iso
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .then(
                                        if (isSelected) Modifier.border(1.5.dp, MidnightPlum, RoundedCornerShape(8.dp))
                                        else Modifier
                                    )
                                    .clickable { inspectedDate = iso },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = if (count > 0) MidnightPlum else c.inkMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        inspectedDate?.let { iso ->
            val cnt = jobCountsByDate[iso] ?: 0
            val net = netByDate[iso] ?: 0L
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceMuted.copy(alpha = 0.65f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = DateUtils.formatDisplayDate(iso),
                    style = MaterialTheme.typography.labelMedium,
                    color = c.ink,
                )
                Text(
                    text = if (cnt > 0) "$cnt ${if (cnt == 1) "job" else "jobs"} • Net ${CurrencyFormatter.format(net, currency)}" else "No shifts logged",
                    style = TabularAmountSmallStyle.copy(fontSize = 12.sp),
                    color = if (cnt > 0) c.mintText else c.inkMuted,
                )
            }
        }
    }
}
