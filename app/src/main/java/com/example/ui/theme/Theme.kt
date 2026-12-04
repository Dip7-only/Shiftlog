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
import com.example.data.preferences.DoomsdayRealm
import com.example.data.preferences.KrackleIntensity
import com.example.data.preferences.ThemeMode

@Immutable
data class ShiftLogColors(
    val isDark: Boolean,
    val realm: DoomsdayRealm,
    val krackleIntensity: KrackleIntensity,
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
    // Primary Energy Accent (Realm-adaptive; Latverian Arcane Emerald in Doom mode)
    val mint: Color,
    val mintText: Color,
    val mintSoft: Color,
    // Secondary Cinematic Accent (Realm-adaptive; Mystic Forged Gold in Doom mode)
    val lavender: Color,
    val lavenderText: Color,
    val lavenderSoft: Color,
    // Restrained Semantic Status — Optic Crimson for Pending Dues & Destructive Actions
    val rose: Color,
    val roseSoft: Color,
    // Cinematic Doomsday & Kirby Krackle FX Tokens
    val obsidianVoid: Color,
    val glassSurface: Color,
    val glassRimHighlight: Color,
    val krackleCore: Color,
    val krackleAura: Color,
    val krackleSecondaryAura: Color,
)

private data class RealmPalette(
    val primary: Color,
    val primaryTextLight: Color,
    val primarySoftDark: Color,
    val primarySoftLight: Color,
    val secondary: Color,
    val secondaryTextLight: Color,
    val secondarySoftDark: Color,
    val secondarySoftLight: Color,
    val heroBase: Color,
    val heroMid: Color,
    val heroEdge: Color,
)

private fun paletteForRealm(realm: DoomsdayRealm): RealmPalette = when (realm) {
    DoomsdayRealm.DOOM -> RealmPalette(
        primary = DoomEmerald,
        primaryTextLight = DoomEmeraldDeep,
        primarySoftDark = DoomEmeraldSoftDark,
        primarySoftLight = DoomEmeraldSoftLight,
        secondary = DoomMysticGold,
        secondaryTextLight = DoomMysticGoldLight,
        secondarySoftDark = DoomMysticGoldSoftDark,
        secondarySoftLight = DoomMysticGoldSoftLight,
        heroBase = Color(0xFF071014),
        heroMid = Color(0xFF0F1D22),
        heroEdge = Color(0xFF142925),
    )
    DoomsdayRealm.STORM -> RealmPalette(
        primary = StormCyan,
        primaryTextLight = StormCyanDeep,
        primarySoftDark = StormCyanSoftDark,
        primarySoftLight = StormCyanSoftLight,
        secondary = AsgardGold,
        secondaryTextLight = AsgardGoldLight,
        secondarySoftDark = AsgardGoldSoftDark,
        secondarySoftLight = AsgardGoldSoftLight,
        heroBase = Color(0xFF070C17),
        heroMid = Color(0xFF0E1B30),
        heroEdge = Color(0xFF13263E),
    )
    DoomsdayRealm.VANGUARD -> RealmPalette(
        primary = VanguardCobalt,
        primaryTextLight = VanguardCobaltDeep,
        primarySoftDark = VanguardCobaltSoftDark,
        primarySoftLight = VanguardCobaltSoftLight,
        secondary = VibraniumAmber,
        secondaryTextLight = VibraniumAmberLight,
        secondarySoftDark = VibraniumAmberSoftDark,
        secondarySoftLight = VibraniumAmberSoftLight,
        heroBase = Color(0xFF080D16),
        heroMid = Color(0xFF111C2D),
        heroEdge = Color(0xFF1A2436),
    )
    DoomsdayRealm.FANTASTIC -> RealmPalette(
        primary = CosmicPlasma,
        primaryTextLight = CosmicPlasmaDeep,
        primarySoftDark = CosmicPlasmaSoftDark,
        primarySoftLight = CosmicPlasmaSoftLight,
        secondary = SolarNova,
        secondaryTextLight = SolarNovaLight,
        secondarySoftDark = SolarNovaSoftDark,
        secondarySoftLight = SolarNovaSoftLight,
        heroBase = Color(0xFF06101B),
        heroMid = Color(0xFF0B2034),
        heroEdge = Color(0xFF122C3E),
    )
    DoomsdayRealm.MUTANT -> RealmPalette(
        primary = CerebroViolet,
        primaryTextLight = CerebroVioletDeep,
        primarySoftDark = CerebroVioletSoftDark,
        primarySoftLight = CerebroVioletSoftLight,
        secondary = OpticRuby,
        secondaryTextLight = OpticRubyLight,
        secondarySoftDark = OpticRubySoftDark,
        secondarySoftLight = OpticRubySoftLight,
        heroBase = Color(0xFF0C0814),
        heroMid = Color(0xFF19122B),
        heroEdge = Color(0xFF281633),
    )
}

private fun buildShiftLogColors(
    isDark: Boolean,
    realm: DoomsdayRealm,
    krackleIntensity: KrackleIntensity,
): ShiftLogColors {
    val p = paletteForRealm(realm)
    return if (isDark) {
        ShiftLogColors(
            isDark = true,
            realm = realm,
            krackleIntensity = krackleIntensity,
            background = ObsidianVoid,
            surface = ObsidianSteel,
            surfaceElevated = ForgedTitaniumElevated,
            surfaceMuted = ForgedTitaniumSubtle,
            plumHero = p.heroBase,
            plumHeroElevated = p.heroMid,
            plumHeroSoft = p.heroEdge,
            ink = DarkInk,
            inkSecondary = DarkInkSecondary,
            inkMuted = DarkInkMuted,
            border = TitaniumRimDark,
            borderStrong = TitaniumRimStrongDark,
            mint = p.primary,
            mintText = p.primary,
            mintSoft = p.primarySoftDark,
            lavender = p.secondary,
            lavenderText = p.secondary,
            lavenderSoft = p.secondarySoftDark,
            rose = StatusRoseDark,
            roseSoft = StatusRoseSoftDark,
            obsidianVoid = ObsidianVoid,
            glassSurface = ForgedTitanium.copy(alpha = 0.72f),
            glassRimHighlight = TitaniumSilver.copy(alpha = 0.24f),
            krackleCore = Color(0xFF030507),
            krackleAura = p.primary,
            krackleSecondaryAura = p.secondary,
        )
    } else {
        ShiftLogColors(
            isDark = false,
            realm = realm,
            krackleIntensity = krackleIntensity,
            background = AlloyMistLight,
            surface = AlloySurfaceLight,
            surfaceElevated = AlloySurfaceLight,
            surfaceMuted = AlloyMutedLight,
            plumHero = p.heroBase,
            plumHeroElevated = p.heroMid,
            plumHeroSoft = p.heroEdge,
            ink = AlloyInkLight,
            inkSecondary = AlloyInkSecondaryLight,
            inkMuted = AlloyInkMutedLight,
            border = AlloyBorderLight,
            borderStrong = AlloyBorderStrongLight,
            mint = p.primary,
            mintText = p.primaryTextLight,
            mintSoft = p.primarySoftLight,
            lavender = p.secondary,
            lavenderText = p.secondaryTextLight,
            lavenderSoft = p.secondarySoftLight,
            rose = StatusRoseLight,
            roseSoft = StatusRoseSoftLight,
            obsidianVoid = ObsidianVoid,
            glassSurface = AlloySurfaceLight.copy(alpha = 0.82f),
            glassRimHighlight = SurfaceWhite.copy(alpha = 0.96f),
            krackleCore = Color(0xFF070C10),
            krackleAura = p.primary,
            krackleSecondaryAura = p.secondary,
        )
    }
}

private val DefaultDarkColors = buildShiftLogColors(
    isDark = true,
    realm = DoomsdayRealm.DOOM,
    krackleIntensity = KrackleIntensity.FULL,
)

val LocalShiftLogColors = staticCompositionLocalOf { DefaultDarkColors }

val ShiftLogShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ShiftLogTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    doomsdayRealm: DoomsdayRealm = DoomsdayRealm.DOOM,
    krackleIntensity: KrackleIntensity = KrackleIntensity.FULL,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val customColors = buildShiftLogColors(
        isDark = isDark,
        realm = doomsdayRealm,
        krackleIntensity = krackleIntensity,
    )
    val m3Scheme = if (isDark) {
        darkColorScheme(
            primary = customColors.mint,
            onPrimary = ObsidianVoid,
            primaryContainer = customColors.mintSoft,
            onPrimaryContainer = customColors.mint,
            secondary = customColors.lavender,
            onSecondary = ObsidianVoid,
            secondaryContainer = customColors.lavenderSoft,
            onSecondaryContainer = customColors.lavender,
            tertiary = customColors.mint,
            onTertiary = ObsidianVoid,
            background = customColors.background,
            onBackground = customColors.ink,
            surface = customColors.surface,
            onSurface = customColors.ink,
            surfaceVariant = customColors.surfaceElevated,
            onSurfaceVariant = customColors.inkMuted,
            outline = customColors.border,
            outlineVariant = customColors.borderStrong,
            error = customColors.rose,
            onError = ObsidianVoid,
            errorContainer = customColors.roseSoft,
            onErrorContainer = customColors.rose,
        )
    } else {
        lightColorScheme(
            primary = customColors.plumHero,
            onPrimary = SurfaceWhite,
            primaryContainer = customColors.mintSoft,
            onPrimaryContainer = customColors.plumHero,
            secondary = customColors.lavenderText,
            onSecondary = SurfaceWhite,
            secondaryContainer = customColors.lavenderSoft,
            onSecondaryContainer = customColors.plumHero,
            tertiary = customColors.mintText,
            onTertiary = SurfaceWhite,
            tertiaryContainer = customColors.mintSoft,
            onTertiaryContainer = customColors.plumHero,
            background = customColors.background,
            onBackground = customColors.ink,
            surface = customColors.surface,
            onSurface = customColors.ink,
            surfaceVariant = customColors.surfaceMuted,
            onSurfaceVariant = customColors.inkMuted,
            outline = customColors.border,
            outlineVariant = customColors.borderStrong,
            error = customColors.rose,
            onError = SurfaceWhite,
            errorContainer = customColors.roseSoft,
            onErrorContainer = customColors.rose,
        )
    }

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
