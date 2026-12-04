package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.preferences.ThemeMode

@Immutable
data class ShiftLogColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceMuted: Color,
    val plumHero: Color,
    val plumHeroElevated: Color,
    val plumHeroSoft: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val border: Color,
    val borderStrong: Color,
    // Primary Accent — Fresh Mint Green (#5EDB8A)
    val mint: Color,
    val mintText: Color,
    val mintSoft: Color,
    // Secondary Accent — Soft Lavender (#A78BFA)
    val lavender: Color,
    val lavenderText: Color,
    val lavenderSoft: Color,
    // Restrained Status — Rose/Coral for Pending & Destructive
    val rose: Color,
    val roseSoft: Color,
)

private val LightShiftLogColors = ShiftLogColors(
    isDark = false,
    background = CloudWhite,
    surface = SurfaceWhite,
    surfaceElevated = SurfaceWhite,
    surfaceMuted = CloudTintLight,
    plumHero = MidnightPlum,
    plumHeroElevated = MidnightPlumElevated,
    plumHeroSoft = MidnightPlumSoft,
    ink = LightInk,
    inkSecondary = LightInkSecondary,
    inkMuted = LightInkMuted,
    border = LightBorder,
    borderStrong = LightBorderStrong,
    mint = FreshMint,
    mintText = FreshMintTextLight,
    mintSoft = FreshMintSoftLight,
    lavender = SoftLavender,
    lavenderText = SoftLavenderTextLight,
    lavenderSoft = SoftLavenderSoftLight,
    rose = StatusRoseLight,
    roseSoft = StatusRoseSoftLight,
)

private val DarkShiftLogColors = ShiftLogColors(
    isDark = true,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceElevated = DarkSurfaceElevated,
    surfaceMuted = DarkSurfaceSubtle,
    plumHero = MidnightPlumElevated,
    plumHeroElevated = MidnightPlumSoft,
    plumHeroSoft = Color(0xFF37325E),
    ink = DarkInk,
    inkSecondary = DarkInkSecondary,
    inkMuted = DarkInkMuted,
    border = DarkBorder,
    borderStrong = DarkBorderStrong,
    mint = FreshMint,
    mintText = FreshMint,
    mintSoft = FreshMintSoftDark,
    lavender = SoftLavender,
    lavenderText = SoftLavender,
    lavenderSoft = SoftLavenderSoftDark,
    rose = StatusRoseDark,
    roseSoft = StatusRoseSoftDark,
)

val LocalShiftLogColors = staticCompositionLocalOf { LightShiftLogColors }

private val LightMaterialColorScheme = lightColorScheme(
    primary = MidnightPlum,
    onPrimary = SurfaceWhite,
    primaryContainer = FreshMintSoftLight,
    onPrimaryContainer = MidnightPlum,
    secondary = SoftLavenderTextLight,
    onSecondary = SurfaceWhite,
    secondaryContainer = SoftLavenderSoftLight,
    onSecondaryContainer = MidnightPlum,
    tertiary = FreshMintTextLight,
    onTertiary = SurfaceWhite,
    tertiaryContainer = FreshMintSoftLight,
    onTertiaryContainer = MidnightPlum,
    background = CloudWhite,
    onBackground = LightInk,
    surface = SurfaceWhite,
    onSurface = LightInk,
    surfaceVariant = CloudTintLight,
    onSurfaceVariant = LightInkMuted,
    outline = LightBorder,
    outlineVariant = LightBorderStrong,
    error = StatusRoseLight,
    onError = SurfaceWhite,
    errorContainer = StatusRoseSoftLight,
    onErrorContainer = StatusRoseLight,
)

private val DarkMaterialColorScheme = darkColorScheme(
    primary = FreshMint,
    onPrimary = MidnightPlum,
    primaryContainer = FreshMintSoftDark,
    onPrimaryContainer = FreshMint,
    secondary = SoftLavender,
    onSecondary = MidnightPlum,
    secondaryContainer = SoftLavenderSoftDark,
    onSecondaryContainer = SoftLavender,
    tertiary = FreshMint,
    onTertiary = MidnightPlum,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorderStrong,
    error = StatusRoseDark,
    onError = MidnightPlum,
    errorContainer = StatusRoseSoftDark,
    onErrorContainer = StatusRoseDark,
)

val ShiftLogShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ShiftLogTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val customColors = if (isDark) DarkShiftLogColors else LightShiftLogColors
    val m3Scheme = if (isDark) DarkMaterialColorScheme else LightMaterialColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalShiftLogColors provides customColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = ShiftLogTypography,
            shapes = ShiftLogShapes,
            content = content,
        )
    }
}

object ShiftLogThemeTokens {
    val colors: ShiftLogColors
        @Composable get() = LocalShiftLogColors.current
}
