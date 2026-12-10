package com.example.ctrlfem.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CtrlFemColorScheme = lightColorScheme(
    primary = CfPinkStrong,
    onPrimary = CfInk,
    primaryContainer = CfPink,
    onPrimaryContainer = CfInk,
    secondary = CfCyan,
    onSecondary = CfOnCyan,
    secondaryContainer = CfCyanBg,
    onSecondaryContainer = CfCyanDeep,
    tertiary = CfPurple,
    background = CfWhite,
    onBackground = CfInk,
    surface = CfWhite,
    onSurface = CfInk,
    surfaceVariant = CfBlush,
    onSurfaceVariant = CfMuted,
    outline = CfLine
)

/** La app usa siempre la paleta clara de Ctrl+Fem (sin colores dinámicos). */
@Composable
fun CtrlFemTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CtrlFemColorScheme,
        typography = Typography,
        content = content
    )
}
