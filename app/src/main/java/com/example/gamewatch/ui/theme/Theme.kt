package com.example.gamewatch.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GameWatchColorScheme = darkColorScheme(
    primary = GameWatchCyan,
    onPrimary = GameWatchBackground,

    secondary = GameWatchCyanLight,
    onSecondary = GameWatchBackground,

    tertiary = GameWatchCyan,

    background = GameWatchBackground,
    onBackground = GameWatchText,

    surface = GameWatchSurface,
    onSurface = GameWatchText,

    surfaceVariant = GameWatchSurfaceVariant,
    onSurfaceVariant = GameWatchTextSecondary,

    outline = GameWatchOutline,
    error = GameWatchError
)

@Composable
fun GameWatchTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameWatchColorScheme,
        typography = Typography,
        content = content
    )
}