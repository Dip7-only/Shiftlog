package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FreshMint
import com.example.ui.theme.GlassSilver
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MidnightPlumElevated
import com.example.ui.theme.MidnightPlumSoft
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite

/**
 * Global design system tokens ensuring consistent 8dp-grid spacing, corner radii,
 * icon metrics, and system navigation safe-area clearances across every screen.
 */
object ShiftLogDimens {
    val ScreenHorizontal = 16.dp
    val ScreenTop = 8.dp
    val SectionGap = 16.dp
    val ItemGap = 12.dp
    val CompactGap = 8.dp

    val TopBarMinHeight = 60.dp
    val CardPadding = 16.dp
    val CardCorner = 24.dp
    val HeroCorner = 26.dp
    val ButtonCorner = 14.dp
    val ButtonMinHeight = 48.dp
    val TouchTarget = 48.dp

    val IconSmall = 18.dp
    val IconMedium = 20.dp
    val IconNav = 21.dp

    val FloatingNavHorizontalMargin = 16.dp
    val FloatingNavBottomMargin = 12.dp
    val FabEndMargin = 16.dp
    val FabBottomOffset = 94.dp

    val ScrollBottomWithFab = 168.dp
    val ScrollBottomNavOnly = 124.dp
}

/**
 * Computes consistent LazyColumn ContentPadding respecting Android system navigation bars
 * so the bottom-most card or button always scrolls comfortably above the floating pill bar.
 */
@Composable
fun shiftLogScrollContentPadding(
    hasFab: Boolean = true,
    top: Dp = ShiftLogDimens.ScreenTop,
): PaddingValues {
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val extraBottom = if (hasFab) ShiftLogDimens.ScrollBottomWithFab else ShiftLogDimens.ScrollBottomNavOnly
    return PaddingValues(
        start = ShiftLogDimens.ScreenHorizontal,
        end = ShiftLogDimens.ScreenHorizontal,
        top = top,
        bottom = extraBottom + navBottomInset,
    )
}

/**
 * Original SHIFTLOG Liquid Glass ambient backdrop using only the approved
 * Cloud White / Midnight Plum canvas with soft Lavender and Fresh Mint ambient diffusion.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(54.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurMod),
        ) {
            val baseAlpha = if (c.isDark) 0.14f else 0.12f

            // Top-right Fresh Mint ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = baseAlpha), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.08f),
                    radius = size.width * 0.72f,
                ),
                center = Offset(size.width * 0.90f, size.height * 0.08f),
                radius = size.width * 0.72f,
            )
            // Mid-left Soft Lavender ambient glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = baseAlpha), Color.Transparent),
                    center = Offset(size.width * 0.06f, size.height * 0.42f),
                    radius = size.width * 0.68f,
                ),
                center = Offset(size.width * 0.06f, size.height * 0.42f),
                radius = size.width * 0.68f,
            )
            // Lower-right subtle Fresh Mint diffusion behind floating nav
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = baseAlpha * 0.85f), Color.Transparent),
                    center = Offset(size.width * 0.84f, size.height * 0.90f),
                    radius = size.width * 0.64f,
                ),
                center = Offset(size.width * 0.84f, size.height * 0.90f),
                radius = size.width * 0.64f,
            )
        }
    }
}

/**
 * Unified Top App Bar used across SHIFTLOG screens with Outfit hierarchy
 * and frosted Liquid Glass action buttons.
 */
@Composable
fun ShiftLogTopAppBar(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ShiftLogDimens.TopBarMinHeight)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) {
            leading()
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions,
            )
        }
    }
}

/**
 * Liquid Glass circular icon button (48dp minimum touch target) with frosted body,
 * top specular reflection, and Material ripple.
 */
@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val c = ShiftLogThemeTokens.colors
    val interactionSource = remember { MutableInteractionSource() }
    val baseFill = if (c.isDark) c.glassSurfaceDense else SurfaceWhite.copy(alpha = 0.86f)
    val rim = Brush.linearGradient(
        colors = if (c.isDark) {
            listOf(
                SurfaceWhite.copy(alpha = 0.28f),
                FreshMint.copy(alpha = 0.22f),
                SoftLavender.copy(alpha = 0.18f),
            )
        } else {
            listOf(
                SurfaceWhite.copy(alpha = 0.98f),
                SoftLavender.copy(alpha = 0.26f),
                c.border,
            )
        }
    )

    Box(
        modifier = modifier
            .size(ShiftLogDimens.TouchTarget)
            .shadow(
                elevation = if (c.isDark) 10.dp else 6.dp,
                shape = CircleShape,
                ambientColor = MidnightPlum.copy(alpha = if (c.isDark) 0.60f else 0.14f),
                spotColor = MidnightPlum.copy(alpha = if (c.isDark) 0.55f else 0.14f),
            )
            .clip(CircleShape)
            .background(baseFill)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.12f else 0.65f),
                        Color.Transparent,
                    ),
                )
            )
            .border(1.dp, rim, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = c.mint),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: c.ink,
            modifier = Modifier.size(ShiftLogDimens.IconMedium),
        )
    }
}

/**
 * Clean Liquid Glass Card container with frosted Midnight Plum / Cloud White body,
 * subtle top sheen, and multi-stop glass rim reflection.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(ShiftLogDimens.CardCorner),
    padding: PaddingValues = PaddingValues(ShiftLogDimens.CardPadding),
    containerColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val shadowElev = elevation ?: if (c.isDark) 12.dp else 8.dp
    val baseColor = containerColor ?: c.glassSurface

    val diagonalRefraction = if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.085f),
                Color.Transparent,
                SoftLavender.copy(alpha = 0.045f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.80f),
                SurfaceWhite.copy(alpha = 0.22f),
                SoftLavender.copy(alpha = 0.04f),
            ),
        )
    }

    val topInnerHighlight = Brush.verticalGradient(
        colors = listOf(
            SurfaceWhite.copy(alpha = if (c.isDark) 0.10f else 0.62f),
            Color.Transparent,
            Color.Transparent,
        ),
    )

    val rimBrush = if (borderColor != null) {
        Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.45f)))
    } else if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.22f),
                SoftLavender.copy(alpha = 0.22f),
                FreshMint.copy(alpha = 0.16f),
                SurfaceWhite.copy(alpha = 0.10f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.98f),
                SoftLavender.copy(alpha = 0.22f),
                c.border,
            ),
        )
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = shadowElev,
                shape = shape,
                ambientColor = MidnightPlum.copy(alpha = if (c.isDark) 0.60f else 0.12f),
                spotColor = MidnightPlum.copy(alpha = if (c.isDark) 0.65f else 0.14f),
            )
            .clip(shape)
            .background(baseColor)
            .background(diagonalRefraction)
            .background(topInnerHighlight)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = c.mint),
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            content = content,
        )
    }
}

/**
 * Midnight Plum (#17152B) Liquid Glass Hero Panel with subtle Fresh Mint and
 * Soft Lavender internal glass diffusion and crisp top specular reflection.
 */
@Composable
fun LiquidGlassPlumPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(ShiftLogDimens.HeroCorner),
    padding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val glassBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(28.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = MidnightPlum.copy(alpha = 0.45f),
                spotColor = MidnightPlum.copy(alpha = 0.38f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MidnightPlum,
                        MidnightPlumElevated,
                        MidnightPlumSoft,
                    ),
                )
            )
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = 0.30f),
                        FreshMint.copy(alpha = 0.40f),
                        SoftLavender.copy(alpha = 0.30f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .then(glassBlur),
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.20f),
                    radius = size.width * 0.50f,
                ),
                center = Offset(size.width * 0.90f, size.height * 0.20f),
                radius = size.width * 0.50f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.92f),
                    radius = size.width * 0.48f,
                ),
                center = Offset(size.width * 0.08f, size.height * 0.92f),
                radius = size.width * 0.48f,
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SurfaceWhite.copy(alpha = 0.13f),
                            Color.Transparent,
                            Color.Transparent,
                        ),
                    )
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            content = content,
        )
    }
}

/**
 * Frosted Liquid Glass pill container used for segmented controls and filter strips.
 */
@Composable
fun LiquidGlassPillContainer(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(5.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val shape = CircleShape
    Box(
        modifier = modifier
            .shadow(
                elevation = if (c.isDark) 10.dp else 6.dp,
                shape = shape,
                ambientColor = MidnightPlum.copy(alpha = if (c.isDark) 0.55f else 0.12f),
                spotColor = MidnightPlum.copy(alpha = if (c.isDark) 0.60f else 0.14f),
            )
            .clip(shape)
            .background(if (c.isDark) c.glassSurfaceDense else SurfaceWhite.copy(alpha = 0.86f))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.12f else 0.58f),
                        Color.Transparent,
                    ),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (c.isDark) {
                        listOf(SurfaceWhite.copy(alpha = 0.24f), SoftLavender.copy(alpha = 0.24f))
                    } else {
                        listOf(SurfaceWhite.copy(alpha = 0.98f), SoftLavender.copy(alpha = 0.22f))
                    },
                ),
                shape = shape,
            )
            .padding(padding),
        content = content,
    )
}

/**
 * Subtle bottom fade behind the floating pill navigation bar so scrolled content
 * visually separates from the floating bar cleanly.
 */
@Composable
fun LiquidGlassBottomNavScrim(
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(98.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        c.background.copy(alpha = 0.72f),
                        c.background.copy(alpha = 0.96f),
                    ),
                )
            ),
    )
}

data class FloatingNavItem(
    val routeId: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * SHIFTLOG Floating Pill Bottom Navigation Bar with translucent Liquid Glass styling,
 * Fresh Mint Green active highlight, smooth spring transitions, and system gesture-bar clearance.
 */
@Composable
fun LiquidGlassFloatingNavBar(
    items: List<FloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(32.dp)
    val ambientBlurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(22.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                start = ShiftLogDimens.FloatingNavHorizontalMargin,
                end = ShiftLogDimens.FloatingNavHorizontalMargin,
                bottom = ShiftLogDimens.FloatingNavBottomMargin,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (c.isDark) 24.dp else 18.dp,
                    shape = pillShape,
                    ambientColor = MidnightPlum.copy(alpha = if (c.isDark) 0.72f else 0.20f),
                    spotColor = MidnightPlum.copy(alpha = if (c.isDark) 0.65f else 0.18f),
                )
                .clip(pillShape)
                .background(
                    if (c.isDark) MidnightPlum.copy(alpha = 0.88f)
                    else SurfaceWhite.copy(alpha = 0.90f)
                )
                .border(
                    width = 1.15.dp,
                    brush = Brush.linearGradient(
                        colors = if (c.isDark) {
                            listOf(
                                SurfaceWhite.copy(alpha = 0.28f),
                                FreshMint.copy(alpha = 0.34f),
                                SoftLavender.copy(alpha = 0.26f),
                            )
                        } else {
                            listOf(
                                SurfaceWhite.copy(alpha = 0.98f),
                                FreshMint.copy(alpha = 0.36f),
                                SoftLavender.copy(alpha = 0.28f),
                            )
                        },
                    ),
                    shape = pillShape,
                ),
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(ambientBlurMod),
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SoftLavender.copy(alpha = if (c.isDark) 0.16f else 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.22f),
                        radius = size.width * 0.36f,
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.22f),
                    radius = size.width * 0.36f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FreshMint.copy(alpha = if (c.isDark) 0.16f else 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.78f),
                        radius = size.width * 0.38f,
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.78f),
                    radius = size.width * 0.38f,
                )
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SurfaceWhite.copy(alpha = if (c.isDark) 0.12f else 0.58f),
                                Color.Transparent,
                            ),
                        )
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, item ->
                    val selected = idx == selectedIndex
                    val pillBg by animateColorAsState(
                        targetValue = when {
                            selected && c.isDark -> FreshMint
                            selected -> FreshMint.copy(alpha = 0.24f)
                            else -> Color.Transparent
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill_bg_$idx",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = when {
                            selected -> MidnightPlum
                            c.isDark -> GlassSilver.copy(alpha = 0.72f)
                            else -> c.inkSecondary.copy(alpha = 0.74f)
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_icon_tint_$idx",
                    )
                    val labelTint by animateColorAsState(
                        targetValue = when {
                            selected -> MidnightPlum
                            c.isDark -> GlassSilver.copy(alpha = 0.66f)
                            else -> c.inkMuted
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_label_tint_$idx",
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.03f else 0.96f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "nav_scale_$idx",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .scale(itemScale)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillBg)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = if (c.isDark) SurfaceWhite.copy(alpha = 0.45f) else FreshMint.copy(alpha = 0.70f),
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = FreshMint),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(idx)
                                },
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                            .testTag("nav_${item.routeId}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(ShiftLogDimens.IconNav),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.2.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = labelTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * SHIFTLOG Floating Action Button in Fresh Mint Green (#5EDB8A) with Midnight Plum icon
 * and subtle Liquid Glass top specular reflection.
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Add new work",
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = FreshMint.copy(alpha = 0.45f),
                spotColor = MidnightPlum.copy(alpha = 0.24f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        FreshMint,
                        FreshMint.copy(alpha = 0.88f),
                    ),
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = 0.42f),
                        Color.Transparent,
                    ),
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = 0.88f),
                        FreshMint.copy(alpha = 0.55f),
                    ),
                ),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MidnightPlum),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                },
            )
            .testTag("main_add_fab"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ShiftLogIcons.Plus,
            contentDescription = contentDescription,
            tint = MidnightPlum,
            modifier = Modifier.size(24.dp),
        )
    }
}
