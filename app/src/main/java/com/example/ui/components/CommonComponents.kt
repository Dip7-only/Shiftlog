package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.PaymentHistoryRow
import com.example.domain.PaymentStatus
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MidnightPlumElevated
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle

/**
 * Custom geometric SHIFTLOG v4.0.0 brand emblem rendered in Midnight Plum (#17152B),
 * Fresh Mint Green (#5EDB8A), and Soft Lavender (#A78BFA).
 */
@Composable
fun ShiftLogBrandMark(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "SHIFTLOG Logo" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f

        // Midnight Plum rounded container
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(MidnightPlumElevated, MidnightPlum),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            cornerRadius = CornerRadius(radius, radius),
            size = Size(w, h),
        )
        // Subtle lavender-mint rim
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(SoftLavender.copy(alpha = 0.55f), FreshMint.copy(alpha = 0.55f)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            cornerRadius = CornerRadius(radius, radius),
            size = Size(w, h),
            style = Stroke(width = w * 0.032f),
        )

        // Upper prism ribbon — Soft Lavender
        val topRibbon = Path().apply {
            moveTo(w * 0.72f, h * 0.25f)
            lineTo(w * 0.36f, h * 0.25f)
            lineTo(w * 0.25f, h * 0.43f)
            lineTo(w * 0.62f, h * 0.50f)
        }
        drawPath(
            path = topRibbon,
            color = SoftLavender,
            style = Stroke(
                width = w * 0.125f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Lower ledger ribbon — Fresh Mint Green
        val bottomRibbon = Path().apply {
            moveTo(w * 0.38f, h * 0.50f)
            lineTo(w * 0.75f, h * 0.57f)
            lineTo(w * 0.64f, h * 0.75f)
            lineTo(w * 0.28f, h * 0.75f)
        }
        drawPath(
            path = bottomRibbon,
            color = FreshMint,
            style = Stroke(
                width = w * 0.125f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Crisp center spark dot
        drawCircle(
            color = SurfaceWhite,
            radius = w * 0.045f,
            center = Offset(w * 0.50f, h * 0.50f),
        )
    }
}

@Composable
fun ShiftLogWordmark(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
    onDarkSurface: Boolean = false,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ShiftLogBrandMark(size = if (showTagline) 42.dp else 36.dp)
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SHIFT",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    ),
                    color = if (onDarkSurface) SurfaceWhite else c.ink,
                )
                Text(
                    text = "LOG",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    ),
                    color = if (onDarkSurface) FreshMint else c.mintText,
                )
            }
            if (showTagline) {
                Text(
                    text = "Personal Earnings & Work Ledger",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (onDarkSurface) SoftLavender else c.inkMuted,
                )
            }
        }
    }
}

/**
 * Branded v4.0.0 animated Splash Overlay in Midnight Plum (#17152B), Fresh Mint Green (#5EDB8A),
 * and Soft Lavender (#A78BFA).
 */
@Composable
fun ShiftLogSplashOverlay(visible: Boolean) {
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }
    val logoScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.84f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "splash_scale",
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "splash_alpha",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(340)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MidnightPlum, Color(0xFF201C3B), MidnightPlum),
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Soft ambient Mint & Lavender orbs
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SoftLavender.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.22f),
                        radius = size.width * 0.65f,
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.22f),
                    radius = size.width * 0.65f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FreshMint.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.78f),
                        radius = size.width * 0.65f,
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.78f),
                    radius = size.width * 0.65f,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha),
            ) {
                ShiftLogBrandMark(size = 84.dp)
                Spacer(modifier = Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SHIFT",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            letterSpacing = 2.sp,
                        ),
                        color = SurfaceWhite,
                    )
                    Text(
                        text = "LOG",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            letterSpacing = 2.sp,
                        ),
                        color = FreshMint,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your Work. Your Money. Your Records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftLavender,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, SoftLavender.copy(alpha = 0.30f)),
                ) {
                    Text(
                        text = "VERSION 4.0",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = SurfaceWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ShiftLogCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clip(shape).clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = containerColor ?: c.surface,
        border = BorderStroke(1.dp, borderColor ?: c.border),
        shadowElevation = if (c.isDark) 0.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.lavenderText,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = c.lavenderText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun MetricTileCard(
    label: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    accentColor: Color,
    accentContainer: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val c = ShiftLogThemeTokens.colors
    ShiftLogCard(
        modifier = modifier,
        padding = PaddingValues(14.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = c.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = TabularAmountStyle.copy(fontSize = 18.sp),
            color = c.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun StatusPillBadge(
    status: PaymentStatus,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val (bg, fg) = when (status) {
        PaymentStatus.PAID -> c.mintSoft to c.mintText
        PaymentStatus.PARTIALLY_PAID -> c.lavenderSoft to c.lavenderText
        PaymentStatus.PENDING -> c.roseSoft to c.rose
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun WorkRecordRowItem(
    item: WorkWithPayments,
    currency: CurrencyOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val c = ShiftLogThemeTokens.colors
    val (dayNum, monthShort) = DateUtils.dayAndMonthBadge(item.work.workDate)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Midnight Plum / Soft Lavender date badge
        Column(
            modifier = Modifier
                .width(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (c.isDark) c.surfaceMuted else c.plumHero)
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = dayNum,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                ),
                color = SurfaceWhite,
            )
            Text(
                text = monthShort.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 0.6.sp,
                ),
                color = FreshMint,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.work.location,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val metaParts = buildList {
                if (item.work.takenByPerson.isNotBlank()) add("By ${item.work.takenByPerson}")
                if (item.tipsMinor > 0L) add("+${CurrencyFormatter.format(item.tipsMinor, currency)} tips")
                if (item.totalExpensesMinor > 0L) add("-${CurrencyFormatter.format(item.totalExpensesMinor, currency)} exp")
            }
            Text(
                text = if (metaParts.isNotEmpty()) metaParts.joinToString(" • ") else DateUtils.formatDisplayDate(item.work.workDate),
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StatusPillBadge(status = item.paymentStatus)
                if (item.pendingMinor > 0L) {
                    Text(
                        text = "${CurrencyFormatter.format(item.pendingMinor, currency)} due",
                        style = TabularAmountSmallStyle.copy(fontSize = 11.sp),
                        color = c.rose,
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = CurrencyFormatter.format(item.netEarningsMinor, currency),
                style = TabularAmountStyle.copy(fontSize = 16.sp),
                color = if (item.netEarningsMinor >= 0L) c.mintText else c.rose,
            )
            Text(
                text = "Net",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = c.inkMuted,
            )
            if (trailingAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                trailingAction()
            }
        }
    }
}

@Composable
fun PaymentRecordRowItem(
    row: PaymentHistoryRow,
    currency: CurrencyOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val (dayNum, monthShort) = DateUtils.dayAndMonthBadge(row.payment.paymentDate)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .width(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.mintSoft)
                .padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = dayNum,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c.mintText,
            )
            Text(
                text = monthShort.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = c.mintText,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = row.work.location,
                style = MaterialTheme.typography.titleSmall,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val subtitle = buildList {
                if (row.payment.paidByPerson.isNotBlank()) add("Paid by ${row.payment.paidByPerson}")
                add("Work ${DateUtils.formatShortDate(row.work.workDate)}")
                if (row.payment.notes.isNotBlank()) add(row.payment.notes)
            }.joinToString(" • ")
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = "+${CurrencyFormatter.format(row.payment.amountMinor, currency)}",
            style = TabularAmountStyle.copy(fontSize = 15.sp),
            color = c.mintText,
        )
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(c.lavenderSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = c.lavenderText,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = c.ink,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = c.inkMuted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryMintButton(
                text = actionLabel,
                icon = Icons.Rounded.Add,
                onClick = onAction,
            )
        }
    }
}

@Composable
fun PrimaryMintButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = FreshMint,
            contentColor = MidnightPlum,
            disabledContainerColor = FreshMint.copy(alpha = 0.4f),
            disabledContentColor = MidnightPlum.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PrimaryPlumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val c = ShiftLogThemeTokens.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (c.isDark) SoftLavender else MidnightPlum,
            contentColor = if (c.isDark) MidnightPlum else SurfaceWhite,
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SecondaryGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color? = null,
) {
    val c = ShiftLogThemeTokens.colors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, c.borderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor ?: c.ink,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun FilterPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val bg = when {
        selected && c.isDark -> FreshMint
        selected -> MidnightPlum
        else -> c.surface
    }
    val fg = when {
        selected && c.isDark -> MidnightPlum
        selected -> SurfaceWhite
        else -> c.inkSecondary
    }
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = if (selected) null else BorderStroke(1.dp, c.border),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = fg,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ShiftLogTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    isError: Boolean = false,
    supportingText: String? = null,
    leadingText: String? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val c = ShiftLogThemeTokens.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = c.inkSecondary,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.inkMuted.copy(alpha = 0.7f),
                )
            },
            prefix = if (leadingText != null) {
                {
                    Text(
                        text = leadingText,
                        style = TabularAmountStyle.copy(fontSize = 15.sp),
                        color = c.inkMuted,
                    )
                }
            } else {
                null
            },
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = c.surface,
                unfocusedContainerColor = c.surfaceMuted.copy(alpha = if (c.isDark) 0.55f else 0.45f),
                focusedBorderColor = if (c.isDark) FreshMint else c.lavenderText,
                unfocusedBorderColor = c.border,
                errorBorderColor = c.rose,
                focusedTextColor = c.ink,
                unfocusedTextColor = c.ink,
                cursorColor = if (c.isDark) FreshMint else MidnightPlum,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) c.rose else c.inkMuted,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShiftLogDatePickerField(
    label: String,
    isoDate: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    allowClear: Boolean = false,
    placeholder: String = "Select date",
) {
    val c = ShiftLogThemeTokens.colors
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = c.inkSecondary,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { showPicker = true },
            shape = RoundedCornerShape(14.dp),
            color = c.surfaceMuted.copy(alpha = if (c.isDark) 0.55f else 0.45f),
            border = BorderStroke(1.dp, c.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isoDate.isNotBlank()) DateUtils.formatDisplayDate(isoDate) else placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isoDate.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isoDate.isNotBlank()) c.ink else c.inkMuted,
                )
                Icon(
                    imageVector = Icons.Outlined.DateRange,
                    contentDescription = "Choose date",
                    tint = c.lavenderText,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }

    if (showPicker) {
        val initialMillis = remember(isoDate) {
            DateUtils.isoToUtcMillis(isoDate.ifBlank { DateUtils.todayIso() })
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onDateSelected(DateUtils.utcMillisToIso(it)) }
                        showPicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                Row {
                    if (allowClear && isoDate.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onDateSelected("")
                                showPicker = false
                            }
                        ) { Text("Clear") }
                    }
                    TextButton(onClick = { showPicker = false }) { Text("Cancel") }
                }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
fun ConfirmDangerDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surface,
        titleContentColor = c.ink,
        textContentColor = c.inkSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.rose,
                    contentColor = SurfaceWhite,
                ),
                modifier = Modifier.testTag("confirm_danger_button"),
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = c.inkMuted)
            }
        },
    )
}

@Composable
fun ShiftLogToastBanner(
    message: String?,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(240)),
        modifier = modifier,
    ) {
        Surface(
            shape = CircleShape,
            color = if (isError) c.rose else MidnightPlum,
            border = BorderStroke(
                1.dp,
                if (isError) SurfaceWhite.copy(alpha = 0.25f) else FreshMint.copy(alpha = 0.55f),
            ),
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (isError) SurfaceWhite else FreshMint,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = SurfaceWhite,
                )
            }
        }
    }
}

@Composable
fun KeyValueDividerRow(
    label: String,
    value: String,
    valueColor: Color? = null,
    showDivider: Boolean = true,
) {
    val c = ShiftLogThemeTokens.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = c.inkMuted,
            )
            Text(
                text = value,
                style = TabularAmountSmallStyle.copy(fontSize = 14.sp),
                color = valueColor ?: c.ink,
            )
        }
        if (showDivider) {
            HorizontalDivider(color = c.border.copy(alpha = 0.7f))
        }
    }
}

@Composable
fun LegendDotLabel(
    color: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.inkMuted,
        )
    }
}
