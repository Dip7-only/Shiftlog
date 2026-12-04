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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MidnightPlumElevated
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite

/**
 * Performant Liquid Glass ambient backdrop behind scrollable screens.
 * Uses subtle Soft Lavender (#A78BFA) and Fresh Mint Green (#5EDB8A) atmospheric orbs over
 * Cloud White (#F5F3FA) / Midnight Plum (#0E0C1C), applying native RenderEffect blur on API 31+
 * strictly to this static background layer so scrolling stays locked at 60/120 fps.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(42.dp)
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
            val lavenderAlpha = if (c.isDark) 0.16f else 0.13f
            val mintAlpha = if (c.isDark) 0.12f else 0.11f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = lavenderAlpha), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.10f),
                    radius = size.width * 0.72f,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.10f),
                radius = size.width * 0.72f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = mintAlpha), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.44f),
                    radius = size.width * 0.62f,
                ),
                center = Offset(size.width * 0.12f, size.height * 0.44f),
                radius = size.width * 0.62f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = lavenderAlpha * 0.8f), Color.Transparent),
                    center = Offset(size.width * 0.80f, size.height * 0.86f),
                    radius = size.width * 0.68f,
                ),
                center = Offset(size.width * 0.80f, size.height * 0.86f),
                radius = size.width * 0.68f,
            )
        }
    }
}

/**
 * Translucent Liquid Glass card container with frosted surface sheen, specular diagonal
 * reflection, refractive top-left border highlight, and realistic soft shadow.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    padding: PaddingValues = PaddingValues(16.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val shadowElev = elevation ?: if (c.isDark) 10.dp else 8.dp
    val baseColor = containerColor ?: if (c.isDark) {
        MidnightPlumElevated.copy(alpha = 0.78f)
    } else {
        SurfaceWhite.copy(alpha = 0.82f)
    }

    val specularBrush = if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.08f),
                Color.Transparent,
                SoftLavender.copy(alpha = 0.05f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.68f),
                SurfaceWhite.copy(alpha = 0.14f),
                SoftLavender.copy(alpha = 0.05f),
            ),
        )
    }

    val rimBrush = if (borderColor != null) {
        Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.55f)))
    } else if (c.isDark) {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.18f),
                SoftLavender.copy(alpha = 0.14f),
                FreshMint.copy(alpha = 0.08f),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                SurfaceWhite.copy(alpha = 0.96f),
                SoftLavender.copy(alpha = 0.24f),
                FreshMint.copy(alpha = 0.18f),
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
                ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.50f) else MidnightPlum.copy(alpha = 0.12f),
                spotColor = if (c.isDark) Color.Black.copy(alpha = 0.55f) else MidnightPlum.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(baseColor)
            .background(specularBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = if (c.isDark) FreshMint else MidnightPlum),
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
 * Midnight Plum (#17152B) Liquid Glass Hero / Summary panel with soft Mint & Lavender internal
 * glass light diffusion, subtle diagonal reflection, and crisp translucent glass border.
 */
@Composable
fun LiquidGlassPlumPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    padding: PaddingValues = PaddingValues(20.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val glassBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(26.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = MidnightPlum.copy(alpha = 0.34f),
                spotColor = MidnightPlum.copy(alpha = 0.40f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MidnightPlum.copy(alpha = 0.94f),
                        MidnightPlumElevated.copy(alpha = 0.90f),
                        Color(0xFF231F44).copy(alpha = 0.92f),
                    ),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = 0.28f),
                        SoftLavender.copy(alpha = 0.22f),
                        FreshMint.copy(alpha = 0.24f),
                    ),
                ),
                shape = shape,
            ),
    ) {
        // Blurred internal Liquid Glass glow layer
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .then(glassBlur),
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SoftLavender.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                    radius = size.width * 0.56f,
                ),
                center = Offset(size.width * 0.92f, size.height * 0.14f),
                radius = size.width * 0.56f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FreshMint.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.10f, size.height * 0.92f),
                    radius = size.width * 0.52f,
                ),
                center = Offset(size.width * 0.10f, size.height * 0.92f),
                radius = size.width * 0.52f,
            )
        }

        // Crisp subtle diagonal glass reflection sheen
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SurfaceWhite.copy(alpha = 0.10f),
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
                elevation = if (c.isDark) 8.dp else 6.dp,
                shape = shape,
                ambientColor = MidnightPlum.copy(alpha = 0.12f),
                spotColor = MidnightPlum.copy(alpha = 0.14f),
            )
            .clip(shape)
            .background(
                if (c.isDark) MidnightPlumElevated.copy(alpha = 0.82f)
                else SurfaceWhite.copy(alpha = 0.80f)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (c.isDark) {
                        listOf(SurfaceWhite.copy(alpha = 0.20f), SoftLavender.copy(alpha = 0.16f))
                    } else {
                        listOf(SurfaceWhite.copy(alpha = 0.95f), SoftLavender.copy(alpha = 0.26f))
                    },
                ),
                shape = shape,
            )
            .padding(padding),
        content = content,
    )
}

data class FloatingNavItem(
    val routeId: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Premium Floating Pill Bottom Navigation Bar with Liquid Glass translucency,
 * subtle internal blur sheen, realistic floating shadow, gesture-bar safe-area padding,
 * 48dp+ touch targets, and smooth spring-animated Fresh Mint Green (#5EDB8A) active state.
 */
@Composable
fun LiquidGlassFloatingNavBar(
    items: List<FloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val pillShape = RoundedCornerShape(32.dp)
    val ambientBlurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(20.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (c.isDark) 24.dp else 20.dp,
                    shape = pillShape,
                    ambientColor = if (c.isDark) Color.Black.copy(alpha = 0.65f) else MidnightPlum.copy(alpha = 0.22f),
                    spotColor = if (c.isDark) Color.Black.copy(alpha = 0.70f) else MidnightPlum.copy(alpha = 0.26f),
                )
                .clip(pillShape)
                .background(
                    if (c.isDark) {
                        MidnightPlum.copy(alpha = 0.86f)
                    } else {
                        SurfaceWhite.copy(alpha = 0.86f)
                    }
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = if (c.isDark) {
                            listOf(
                                SurfaceWhite.copy(alpha = 0.26f),
                                SoftLavender.copy(alpha = 0.20f),
                                FreshMint.copy(alpha = 0.22f),
                            )
                        } else {
                            listOf(
                                SurfaceWhite.copy(alpha = 0.98f),
                                SoftLavender.copy(alpha = 0.34f),
                                FreshMint.copy(alpha = 0.28f),
                            )
                        },
                    ),
                    shape = pillShape,
                ),
        ) {
            // Subtle frosted ambient glass tint inside the floating pill
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .then(ambientBlurMod),
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SoftLavender.copy(alpha = if (c.isDark) 0.16f else 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.20f),
                        radius = size.width * 0.35f,
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.20f),
                    radius = size.width * 0.35f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FreshMint.copy(alpha = if (c.isDark) 0.14f else 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.82f, size.height * 0.80f),
                        radius = size.width * 0.35f,
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.80f),
                    radius = size.width * 0.35f,
                )
            }

            // Soft top specular reflection band
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SurfaceWhite.copy(alpha = if (c.isDark) 0.09f else 0.45f),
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
                            selected -> FreshMint.copy(alpha = 0.26f)
                            else -> Color.Transparent
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill_bg_$idx",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = when {
                            selected && c.isDark -> MidnightPlum
                            selected -> MidnightPlum
                            c.isDark -> SurfaceWhite.copy(alpha = 0.68f)
                            else -> MidnightPlum.copy(alpha = 0.62f)
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_icon_tint_$idx",
                    )
                    val labelTint by animateColorAsState(
                        targetValue = when {
                            selected && c.isDark -> MidnightPlum
                            selected -> MidnightPlum
                            c.isDark -> SurfaceWhite.copy(alpha = 0.62f)
                            else -> MidnightPlum.copy(alpha = 0.56f)
                        },
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_label_tint_$idx",
                    )
                    val itemScale by animateFloatAsState(
                        targetValue = if (selected) 1.02f else 0.96f,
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
                                if (selected && !c.isDark) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = FreshMint.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = FreshMint),
                                onClick = { onSelect(idx) },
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
                                modifier = Modifier.size(21.dp),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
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
 * Liquid Glass Floating Action Button in Fresh Mint Green (#5EDB8A) with specular top highlight,
 * soft mint ambient shadow, and crisp Midnight Plum (+) icon.
 */
@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Add new work",
) {
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(56.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = FreshMint.copy(alpha = 0.50f),
                spotColor = MidnightPlum.copy(alpha = 0.30f),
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
                        SurfaceWhite.copy(alpha = 0.34f),
                        Color.Transparent,
                    ),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceWhite.copy(alpha = 0.72f),
                        FreshMint.copy(alpha = 0.45f),
                    ),
                ),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MidnightPlum),
                onClick = onClick,
            )
            .testTag("main_add_fab"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = contentDescription,
            tint = MidnightPlum,
            modifier = Modifier.size(26.dp),
        )
    }
}
