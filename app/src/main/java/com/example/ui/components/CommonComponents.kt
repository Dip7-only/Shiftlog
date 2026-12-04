package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.PaymentHistoryRow
import com.example.domain.PaymentStatus
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MidnightPlumDeep
import com.example.ui.theme.MidnightPlumElevated
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle

private const val HEADER_LOGO_ASPECT_RATIO = 1024f / 201f

/**
 * Official SHIFTLOG S-symbol brand icon.
 */
@Composable
fun ShiftLogBrandMark(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.brand_s_symbol_badge),
        contentDescription = "SHIFTLOG Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .testTag("shiftlog_brand_mark"),
    )
}

/**
 * Official horizontal SHIFTLOG header logo (bold wordmark + custom S symbol).
 * Automatically adapts between dark-ink (Cloud Light) and crisp white-ink (Midnight Dark).
 */
@Composable
fun ShiftLogWordmark(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
    onDarkSurface: Boolean = false,
    logoHeight: Dp = 26.dp,
) {
    val c = ShiftLogThemeTokens.colors
    val useDarkVariant = onDarkSurface || c.isDark
    val logoRes = if (useDarkVariant) {
        R.drawable.brand_header_logo_dark
    } else {
        R.drawable.brand_header_logo_light
    }

    Column(
        modifier = modifier.testTag("shiftlog_header_logo"),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Image(
            painter = painterResource(id = logoRes),
            contentDescription = "SHIFTLOG",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(logoHeight)
                .aspectRatio(HEADER_LOGO_ASPECT_RATIO),
        )
        if (showTagline) {
            Text(
                text = "Your Work. Your Money. Your Records.",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                color = if (onDarkSurface) SurfaceWhite.copy(alpha = 0.78f) else c.inkMuted,
            )
        }
    }
}

/**
 * Original SHIFTLOG Splash Screen with the S-symbol badge, wordmark, and tagline
 * over a clean Midnight Plum surface.
 */
@Composable
fun ShiftLogSplashOverlay(visible: Boolean) {
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }

    val logoScale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.92f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "splash_scale",
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "splash_alpha",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(300, easing = FastOutSlowInEasing)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightPlum,
                            MidnightPlumElevated,
                            MidnightPlumDeep,
                        ),
                    )
                )
                .testTag("splash_screen"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .padding(horizontal = 32.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MidnightPlum.copy(alpha = 0.80f),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.linearGradient(
                            listOf(
                                SurfaceWhite.copy(alpha = 0.30f),
                                FreshMint.copy(alpha = 0.50f),
                                SoftLavender.copy(alpha = 0.38f),
                            )
                        ),
                    ),
                    shadowElevation = 18.dp,
                ) {
                    Box(
                        modifier = Modifier.padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ShiftLogBrandMark(size = 76.dp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Image(
                    painter = painterResource(id = R.drawable.brand_header_logo_dark),
                    contentDescription = "SHIFTLOG",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(30.dp)
                        .aspectRatio(HEADER_LOGO_ASPECT_RATIO),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your Work. Your Money. Your Records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SurfaceWhite.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                )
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
    LiquidGlassCard(
        modifier = modifier,
        padding = padding,
        containerColor = containerColor,
        borderColor = borderColor,
        onClick = onClick,
        content = content,
    )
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
                style = MaterialTheme.typography.titleLarge,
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
                    color = c.mintText,
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = ShiftLogIcons.ChevronRight,
                    contentDescription = null,
                    tint = c.mintText,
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
            ShiftLogGlassIconBadge(
                icon = icon,
                tint = accentColor,
                containerColor = accentContainer,
                badgeSize = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 11.dp,
            )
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
        border = BorderStroke(0.75.dp, fg.copy(alpha = 0.28f)),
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
    val displayTitle = item.work.location.ifBlank {
        item.work.description.ifBlank { "Catering Shift" }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Midnight Plum Liquid Glass date badge
        Column(
            modifier = Modifier
                .width(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(c.plumHeroElevated, c.plumHero)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(SurfaceWhite.copy(alpha = 0.25f), FreshMint.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(14.dp),
                )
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
                    letterSpacing = 0.5.sp,
                ),
                color = FreshMint,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            val metaParts = buildList {
                if (item.work.takenByPerson.isNotBlank()) add("By ${item.work.takenByPerson}")
                if (item.work.paymentResponsiblePerson.isNotBlank() && item.work.paymentResponsiblePerson != item.work.takenByPerson) {
                    add("Payer ${item.work.paymentResponsiblePerson}")
                }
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
    val displayTitle = row.work.location.ifBlank {
        row.work.description.ifBlank { "Catering Shift" }
    }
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
                .border(1.dp, c.mint.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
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
                text = displayTitle,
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
    icon: ImageVector = ShiftLogIcons.EmptyInbox,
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
        ShiftLogGlassIconBadge(
            icon = icon,
            tint = c.mintText,
            containerColor = c.mintSoft,
            badgeSize = 58.dp,
            iconSize = 26.dp,
            cornerRadius = 18.dp,
        )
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
                icon = ShiftLogIcons.Plus,
                onClick = onAction,
            )
        }
    }
}

@Composable
fun LoadingStatePanel(
    message: String = "Loading records...",
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            color = c.mint,
            trackColor = c.surfaceMuted,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = c.inkMuted,
        )
    }
}

@Composable
fun ErrorStateBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = c.roseSoft,
        border = BorderStroke(1.dp, c.rose.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = ShiftLogIcons.AlertCircle,
                contentDescription = null,
                tint = c.rose,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = c.rose,
                modifier = Modifier.weight(1f),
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
        border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.42f)),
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
        border = BorderStroke(1.dp, if (c.isDark) SurfaceWhite.copy(alpha = 0.28f) else FreshMint.copy(alpha = 0.40f)),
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
        c.isDark -> c.glassSurfaceDense
        else -> SurfaceWhite.copy(alpha = 0.84f)
    }
    val fg = when {
        selected && c.isDark -> MidnightPlum
        selected -> SurfaceWhite
        else -> c.inkSecondary
    }
    val borderStroke = when {
        selected && c.isDark -> BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.45f))
        selected -> BorderStroke(1.dp, FreshMint.copy(alpha = 0.50f))
        c.isDark -> BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.16f))
        else -> BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.94f))
    }
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = borderStroke,
        shadowElevation = if (selected) 5.dp else 1.dp,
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
                    color = c.inkMuted.copy(alpha = 0.72f),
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
                unfocusedContainerColor = c.surfaceMuted.copy(alpha = if (c.isDark) 0.52f else 0.45f),
                focusedBorderColor = c.mintText,
                unfocusedBorderColor = c.border,
                errorBorderColor = c.rose,
                focusedTextColor = c.ink,
                unfocusedTextColor = c.ink,
                cursorColor = c.mintText,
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
            color = c.surfaceMuted.copy(alpha = if (c.isDark) 0.52f else 0.45f),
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
                    imageVector = ShiftLogIcons.Calendar,
                    contentDescription = "Choose date",
                    tint = c.mintText,
                    modifier = Modifier.size(ShiftLogDimens.IconMedium),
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
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.96f) else SurfaceWhite.copy(alpha = 0.97f),
        titleContentColor = c.ink,
        textContentColor = c.inkSecondary,
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 0.dp,
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(14.dp),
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
        enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { -it / 2 },
        exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { -it / 2 },
        modifier = modifier,
    ) {
        Surface(
            shape = CircleShape,
            color = if (isError) c.rose.copy(alpha = 0.95f) else MidnightPlum.copy(alpha = 0.95f),
            border = BorderStroke(
                1.dp,
                if (isError) SurfaceWhite.copy(alpha = 0.38f) else FreshMint.copy(alpha = 0.72f),
            ),
            shadowElevation = 14.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isError) ShiftLogIcons.AlertCircle else ShiftLogIcons.CheckCircle,
                    contentDescription = null,
                    tint = if (isError) SurfaceWhite else FreshMint,
                    modifier = Modifier.size(ShiftLogDimens.IconSmall),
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
