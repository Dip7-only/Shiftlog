package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TitaniumSilver

/**
 * Global design system tokens ensuring identical spacing, radii, typography alignment,
 * icon metrics, and safe-area clearances on every screen in SHIFTLOG — DOOMSDAY EDITION.
 */
object ShiftLogDimens {
    val ScreenHorizontal = 16.dp
    val ScreenTop = 8.dp
    val SectionGap = 16.dp
    val ItemGap = 12.dp
    val CompactGap = 8.dp

    val TopBarMinHeight = 64.dp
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

    /** Bottom scroll padding for screens displaying both Floating Nav Bar and FAB */
    val ScrollBottomWithFab = 168.dp

    /** Bottom scroll padding for screens displaying Floating Nav Bar without FAB */
    val ScrollBottomNavOnly = 122.dp
}

/**
 * Computes consistent LazyColumn ContentPadding respecting Android system navigation bars
 * so the bottom-most item, card, or button always scrolls comfortably above the floating pill.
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
 * Cinematic Doomsday Liquid Glass ambient backdrop behind scrollable screens.
 *
 * Combines the generated cosmic obsidian mist artwork (`img_doomsday_backdrop`) with
 * dynamic realm-adaptive volumetric nebula lighting fields blurred on API 31+ so every
 * Liquid Glass card and floating pill refracts authentic cinematic depth at 60/120 fps.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(46.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.background),
    ) {
        if (c.isDark) {
            Image(
                painter = painterResource(id = R.drawable.img_doomsday_backdrop_1796404242003),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.58f),
            )
            // Deep obsidian vignette ensuring effortless foreground legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.56f),
                                ObsidianVoid.copy(alpha = 0.34f),
                                ObsidianVoid.copy(alpha = 0.72f),
                            ),
                        )
                    ),
            )
        }

        // Dynamic Avengers: Doomsday Ensemble atmospheric aura field
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurMod),
        ) {
            val primaryAlpha = if (c.isDark) 0.20f else 0.14f
            val secondaryAlpha = if (c.isDark) 0.16f else 0.12f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c.mint.copy(alpha = primaryAlpha), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.08f),
                    radius = size.width * 0.78f,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.08f),
                radius = size.width * 0.78f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c.lavender.copy(alpha = secondaryAlpha), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.44f),
                    radius = size.width * 0.68f,
                ),
                center = Offset(size.width * 0.08f, size.height * 0.44f),
                radius = size.width * 0.68f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c.mint.copy(alpha = primaryAlpha * 0.72f), Color.Transparent),
                    center = Offset(size.width * 0.84f, size.height * 0.88f),
                    radius = size.width * 0.72f,
                ),
                center = Offset(size.width * 0.84f, size.height * 0.88f),
                radius = size.width * 0.72f,
            )
        }
    }
}

/**
 * Unified Cinematic Top App Bar used across SHIFTLOG screens for consistent height,
 * sharp Rajdhani display hierarchy, and frosted titanium Liquid Glass action slots.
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
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp,
                ),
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
 * Frosted Titanium Liquid Glass circular icon button (48dp touch target) with refractive
 * metallic-energy rim, top specular sheen, and tactile Material ripple.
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
    val baseFill = if (c.isDark) c.surfaceElevated.copy(alpha = 0.74f) else SurfaceWhite.copy(alpha = 0.84f)
    val rim = if (c.isDark) {
        Brush.linearGradient(
            listOf(
                TitaniumSilver.copy(alpha = 0.34f),
                c.mint.copy(alpha = 0.30f),
                c.lavender.copy(alpha = 0.22f),
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                SurfaceWhite.copy(alpha = 0.98f),
                c.mint.copy(alpha = 0.35f),
            )
        )
    }

    Box(
        modifier = modifier
            .size(ShiftLogDimens.TouchTarget)
            .shadow(
                elevation = if (c.isDark) 10.dp else 5.dp,
                shape = CircleShape,
                ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.65f) else c.plumHero.copy(alpha = 0.14f),
                spotColor = if (c.isDark) c.mint.copy(alpha = 0.22f) else c.plumHero.copy(alpha = 0.16f),
            )
            .clip(CircleShape)
            .background(baseFill)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.13f else 0.60f),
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
 * Translucent Cinematic Liquid Glass card container with forged titanium-tinted glass fill,
 * diagonal metallic reflection, crisp top specular highlight, realm-tinted refractive rim,
 * and grounded depth shadow.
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
    val shadowElev = elevation ?: if (c.isDark) 14.dp else 8.dp
    val baseColor = containerColor ?: c.glassSurface

    val specularBrush = if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                TitaniumSilver.copy(alpha = 0.10f),
                Color.Transparent,
                c.mint.copy(alpha = 0.045f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.78f),
                SurfaceWhite.copy(alpha = 0.18f),
                c.mint.copy(alpha = 0.05f),
            ),
        )
    }

    val topEdgeSheen = Brush.verticalGradient(
        colors = listOf(
            SurfaceWhite.copy(alpha = if (c.isDark) 0.09f else 0.56f),
            Color.Transparent,
            Color.Transparent,
        ),
    )

    val rimBrush = if (borderColor != null) {
        Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.50f)))
    } else if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                TitaniumSilver.copy(alpha = 0.28f),
                c.mint.copy(alpha = 0.22f),
                c.lavender.copy(alpha = 0.16f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.98f),
                c.mint.copy(alpha = 0.24f),
                c.lavender.copy(alpha = 0.20f),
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
                ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.68f) else c.plumHero.copy(alpha = 0.12f),
                spotColor = if (c.isDark) Color.Black.copy(alpha = 0.72f) else c.plumHero.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(baseColor)
            .background(specularBrush)
            .background(topEdgeSheen)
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
 * Doomsday Forged Titanium & Arcane Energy Liquid Glass Hero Panel.
 *
 * Layers our forged brushed-titanium armor art texture (`img_doomsday_hero_banner`),
 * API 31+ blurred realm energy light fields, live corner Kirby Krackle energy orbs,
 * diagonal glass specular sheen, and metallic-emerald refractive border.
 */
@Composable
fun LiquidGlassPlumPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(ShiftLogDimens.HeroCorner),
    padding: PaddingValues = PaddingValues(20.dp),
    showKrackleEdges: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val glassBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(30.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = c.mint.copy(alpha = 0.28f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        c.plumHero,
                        c.plumHeroElevated,
                        c.plumHeroSoft,
                    ),
                )
            )
            .border(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        TitaniumSilver.copy(alpha = 0.42f),
                        c.mint.copy(alpha = 0.52f),
                        c.lavender.copy(alpha = 0.40f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        // Forged dark brushed titanium armor texture softly fused into the hero plate
        Image(
            painter = painterResource(id = R.drawable.img_doomsday_hero_banner_1796404242115),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .alpha(0.24f),
        )

        // Deep cinematic contrast veil so hero typography stays effortlessly legible
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            c.plumHero.copy(alpha = 0.84f),
                            c.plumHeroElevated.copy(alpha = 0.72f),
                            c.plumHero.copy(alpha = 0.82f),
                        ),
                    )
                ),
        )

        // Blurred internal realm energy light diffusion
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .then(glassBlur),
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c.mint.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                    radius = size.width * 0.58f,
                ),
                center = Offset(size.width * 0.92f, size.height * 0.14f),
                radius = size.width * 0.58f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c.lavender.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.92f),
                    radius = size.width * 0.54f,
                ),
                center = Offset(size.width * 0.08f, size.height * 0.92f),
                radius = size.width * 0.54f,
            )
        }

        // Subtle animated Doctor Doom Kirby Krackle energy clusters in the frame corners
        if (showKrackleEdges) {
            KirbyKrackleEdgeField(
                modifier = Modifier.matchParentSize(),
                intensityMultiplier = 0.90f,
            )
        }

        // Crisp subtle diagonal Liquid Glass specular sheen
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
 * Frosted Liquid Glass pill container used for filter strips and segmented toggles.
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
                ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.55f) else c.plumHero.copy(alpha = 0.12f),
                spotColor = if (c.isDark) Color.Black.copy(alpha = 0.60f) else c.plumHero.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(
                if (c.isDark) c.surfaceElevated.copy(alpha = 0.78f)
                else SurfaceWhite.copy(alpha = 0.84f)
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = if (c.isDark) 0.10f else 0.52f),
                        Color.Transparent,
                    ),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (c.isDark) {
                        listOf(TitaniumSilver.copy(alpha = 0.28f), c.mint.copy(alpha = 0.22f))
                    } else {
                        listOf(SurfaceWhite.copy(alpha = 0.98f), c.mint.copy(alpha = 0.30f))
                    },
                ),
                shape = shape,
            )
            .padding(padding),
        content = content,
    )
}

/**
 * Subtle bottom atmospheric fade placed behind the floating pill navigation bar so scrolled
 * content visually separates from the floating bar without hard cutoffs or blocking gestures.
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
            .height(96.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        c.background.copy(alpha = 0.68f),
                        c.background.copy(alpha = 0.95f),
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
 * Premium Doomsday Cinematic Floating Pill Bottom Navigation Bar with Liquid Glass translucency,
 * internal blurred realm light diffusion, top specular reflection, realistic floating shadow,
 * gesture-bar safe-area padding, 48dp+ touch targets, tactile haptics, and spring-animated
 * active energy indicator.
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
                    elevation = if (c.isDark) 26.dp else 20.dp,
                    shape = pillShape,
                    ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.78f) else c.plumHero.copy(alpha = 0.22f),
                    spotColor = if (c.isDark) c.mint.copy(alpha = 0.24f) else c.plumHero.copy(alpha = 0.26f),
                )
                .clip(pillShape)
                .background(
                    if (c.isDark) {
                        c.plumHero.copy(alpha = 0.86f)
                    } else {
                        SurfaceWhite.copy(alpha = 0.88f)
                    }
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = if (c.isDark) {
                            listOf(
                                TitaniumSilver.copy(alpha = 0.36f),
                                c.mint.copy(alpha = 0.38f),
                                c.lavender.copy(alpha = 0.28f),
                            )
                        } else {
                            listOf(
                                SurfaceWhite.copy(alpha = 0.98f),
                                c.mint.copy(alpha = 0.38f),
                                c.lavender.copy(alpha = 0.30f),
                            )
                        },
                    ),
                    shape = pillShape,
                ),
        ) {
            // Frosted ambient glass refraction inside the floating pill
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(ambientBlurMod),
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.lavender.copy(alpha = if (c.isDark) 0.18f else 0.13f), Color.Transparent),
                        center = Offset(size.width * 0.16f, size.height * 0.20f),
                        radius = size.width * 0.36f,
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.20f),
                    radius = size.width * 0.36f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c.mint.copy(alpha = if (c.isDark) 0.20f else 0.15f), Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.80f),
                        radius = size.width * 0.38f,
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.80f),
                    radius = size.width * 0.38f,
                )
            }

            // Soft top specular glass reflection band
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SurfaceWhite.copy(alpha = if (c.isDark) 0.12f else 0.54f),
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
                            selected && c.isDark -> c.mint
                            selected -> c.mint.copy(alpha = 0.24f)
                            else -> Color.Transparent
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill_bg_$idx",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = when {
                            selected && c.isDark -> ObsidianVoid
                            selected -> c.plumHero
                            c.isDark -> TitaniumSilver.copy(alpha = 0.72f)
                            else -> c.inkSecondary.copy(alpha = 0.72f)
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_icon_tint_$idx",
                    )
                    val labelTint by animateColorAsState(
                        targetValue = when {
                            selected && c.isDark -> ObsidianVoid
                            selected -> c.plumHero
                            c.isDark -> TitaniumSilver.copy(alpha = 0.64f)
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
                                        color = if (c.isDark) SurfaceWhite.copy(alpha = 0.42f) else c.mint.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = c.mint),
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
                                    letterSpacing = 0.4.sp,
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
 * Doomsday Energy Liquid Glass Floating Action Button with orbiting Kirby Krackle plasma halo,
 * top specular glass sheen, refractive metallic rim, and tactile haptic surge.
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Add new work",
) {
    val c = ShiftLogThemeTokens.colors
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier.size(68.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Orbiting Doctor Doom Kirby Krackle energy orbs around the FAB perimeter
        KirbyKrackleFabHalo(modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = c.mint.copy(alpha = 0.56f),
                    spotColor = c.mint.copy(alpha = 0.52f),
                )
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            c.mint,
                            c.mint.copy(alpha = 0.84f),
                        ),
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SurfaceWhite.copy(alpha = 0.38f),
                            Color.Transparent,
                        ),
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            SurfaceWhite.copy(alpha = 0.85f),
                            c.lavender.copy(alpha = 0.55f),
                        ),
                    ),
                    shape = shape,
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = ObsidianVoid),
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
                tint = ObsidianVoid,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
