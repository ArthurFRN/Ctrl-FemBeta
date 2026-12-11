package com.example.ctrlfem.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ctrlfem.data.AccentPalette
import com.example.ctrlfem.data.ThemeMode

data class CtrlFemColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val cardBg: Color,
    val blush: Color,
    val pinkSoft: Color,
    val pink: Color,
    val primary: Color,
    val primaryDark: Color,
    val secondary: Color,
    val secondaryBg: Color,
    val secondaryDeep: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val purple: Color,
    val lavender: Color
)

val LocalCtrlFemColors = staticCompositionLocalOf {
    createCtrlFemColors(ThemeMode.LIGHT, AccentPalette.PINK, false)
}

val AppThemeColors: CtrlFemColors
    @Composable
    @ReadOnlyComposable
    get() = LocalCtrlFemColors.current

fun createCtrlFemColors(themeMode: ThemeMode, palette: AccentPalette, isSystemDark: Boolean): CtrlFemColors {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    return when (palette) {
        AccentPalette.PINK -> if (!isDark) {
            CtrlFemColors(
                isDark = false,
                bg = CfPinkBgLight,
                surface = CfWhite,
                cardBg = CfWhite,
                blush = CfPinkBlushLight,
                pinkSoft = CfPinkSoftLight,
                pink = CfPinkLight,
                primary = CfPinkStrongLight,
                primaryDark = CfPinkRoseLight,
                secondary = CfCyan,
                secondaryBg = CfCyanBg,
                secondaryDeep = CfCyanDeep,
                ink = CfPinkInkLight,
                muted = CfPinkMutedLight,
                line = CfLine,
                purple = CfPurple,
                lavender = CfLavender
            )
        } else {
            CtrlFemColors(
                isDark = true,
                bg = CfPinkBgDark,
                surface = CfPinkSurfaceDark,
                cardBg = CfPinkCardDark,
                blush = CfPinkBlushDark,
                pinkSoft = CfPinkSoftDark,
                pink = CfPinkLight,
                primary = CfPinkStrongDark,
                primaryDark = CfPinkRoseDark,
                secondary = CfCyanLight,
                secondaryBg = Color(0xFF193940),
                secondaryDeep = CfCyanBg,
                ink = CfPinkInkDark,
                muted = CfPinkMutedDark,
                line = Color(0xFF42323D),
                purple = Color(0xFFB39DDB),
                lavender = Color(0xFF382B42)
            )
        }
        AccentPalette.LAVENDER -> if (!isDark) {
            CtrlFemColors(
                isDark = false,
                bg = CfLavenderBgLight,
                surface = CfWhite,
                cardBg = CfWhite,
                blush = CfLavenderBlushLight,
                pinkSoft = CfLavenderSoftLight,
                pink = CfLavenderLight,
                primary = CfLavenderStrongLight,
                primaryDark = CfLavenderRoseLight,
                secondary = CfCyan,
                secondaryBg = CfCyanBg,
                secondaryDeep = CfCyanDeep,
                ink = CfLavenderInkLight,
                muted = CfLavenderMutedLight,
                line = Color(0xFFE2D6F5),
                purple = CfLavenderRoseLight,
                lavender = CfLavenderBlushLight
            )
        } else {
            CtrlFemColors(
                isDark = true,
                bg = CfLavenderBgDark,
                surface = CfLavenderSurfaceDark,
                cardBg = CfLavenderCardDark,
                blush = CfLavenderBlushDark,
                pinkSoft = CfLavenderSoftDark,
                pink = CfLavenderLight,
                primary = CfLavenderStrongDark,
                primaryDark = CfLavenderRoseDark,
                secondary = CfCyanLight,
                secondaryBg = Color(0xFF193940),
                secondaryDeep = CfCyanBg,
                ink = CfLavenderInkDark,
                muted = CfLavenderMutedDark,
                line = Color(0xFF3F3452),
                purple = Color(0xFFE1BEE7),
                lavender = Color(0xFF342845)
            )
        }
        AccentPalette.MINT -> if (!isDark) {
            CtrlFemColors(
                isDark = false,
                bg = CfMintBgLight,
                surface = CfWhite,
                cardBg = CfWhite,
                blush = CfMintBlushLight,
                pinkSoft = CfMintSoftLight,
                pink = CfMintLight,
                primary = CfMintStrongLight,
                primaryDark = CfMintRoseLight,
                secondary = CfCyan,
                secondaryBg = CfCyanBg,
                secondaryDeep = CfCyanDeep,
                ink = CfMintInkLight,
                muted = CfMintMutedLight,
                line = Color(0xFFCEEAD6),
                purple = CfPurple,
                lavender = Color(0xFFE8F5E9)
            )
        } else {
            CtrlFemColors(
                isDark = true,
                bg = CfMintBgDark,
                surface = CfMintSurfaceDark,
                cardBg = CfMintCardDark,
                blush = CfMintBlushDark,
                pinkSoft = CfMintSoftDark,
                pink = CfMintLight,
                primary = CfMintStrongDark,
                primaryDark = CfMintRoseDark,
                secondary = CfCyanLight,
                secondaryBg = Color(0xFF193940),
                secondaryDeep = CfCyanBg,
                ink = CfMintInkDark,
                muted = CfMintMutedDark,
                line = Color(0xFF2E483A),
                purple = Color(0xFFB39DDB),
                lavender = Color(0xFF243A2F)
            )
        }
        AccentPalette.PEACH -> if (!isDark) {
            CtrlFemColors(
                isDark = false,
                bg = CfPeachBgLight,
                surface = CfWhite,
                cardBg = CfWhite,
                blush = CfPeachBlushLight,
                pinkSoft = CfPeachSoftLight,
                pink = CfPeachLight,
                primary = CfPeachStrongLight,
                primaryDark = CfPeachRoseLight,
                secondary = CfCyan,
                secondaryBg = CfCyanBg,
                secondaryDeep = CfCyanDeep,
                ink = CfPeachInkLight,
                muted = CfPeachMutedLight,
                line = Color(0xFFFBD7CB),
                purple = CfPurple,
                lavender = Color(0xFFFFF3E0)
            )
        } else {
            CtrlFemColors(
                isDark = true,
                bg = CfPeachBgDark,
                surface = CfPeachSurfaceDark,
                cardBg = CfPeachCardDark,
                blush = CfPeachBlushDark,
                pinkSoft = CfPeachSoftDark,
                pink = CfPeachLight,
                primary = CfPeachStrongDark,
                primaryDark = CfPeachRoseDark,
                secondary = CfCyanLight,
                secondaryBg = Color(0xFF193940),
                secondaryDeep = CfCyanBg,
                ink = CfPeachInkDark,
                muted = CfPeachMutedDark,
                line = Color(0xFF4A342C),
                purple = Color(0xFFB39DDB),
                lavender = Color(0xFF38251E)
            )
        }
    }
}

@Composable
fun CtrlFemTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.PINK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val customColors = createCtrlFemColors(themeMode, accentPalette, systemDark)

    val colorScheme = if (!customColors.isDark) {
        lightColorScheme(
            primary = customColors.primary,
            onPrimary = customColors.ink,
            primaryContainer = customColors.pinkSoft,
            onPrimaryContainer = customColors.ink,
            secondary = customColors.secondary,
            onSecondary = customColors.ink,
            background = customColors.bg,
            onBackground = customColors.ink,
            surface = customColors.surface,
            onSurface = customColors.ink,
            surfaceVariant = customColors.blush,
            onSurfaceVariant = customColors.muted,
            outline = customColors.line
        )
    } else {
        darkColorScheme(
            primary = customColors.primary,
            onPrimary = customColors.bg,
            primaryContainer = customColors.pinkSoft,
            onPrimaryContainer = customColors.ink,
            secondary = customColors.secondary,
            onSecondary = customColors.bg,
            background = customColors.bg,
            onBackground = customColors.ink,
            surface = customColors.surface,
            onSurface = customColors.ink,
            surfaceVariant = customColors.blush,
            onSurfaceVariant = customColors.muted,
            outline = customColors.line
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = customColors.bg.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !customColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalCtrlFemColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
