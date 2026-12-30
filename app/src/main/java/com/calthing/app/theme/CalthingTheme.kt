package com.calthing.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun CalthingTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val calthingColors = if (darkTheme) DarkCalthingColors else LightCalthingColors

    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = NothingRed,
            onPrimary = calthingColors.equalsContent,
            background = calthingColors.background,
            onBackground = calthingColors.textPrimary,
            surface = calthingColors.card,
            onSurface = calthingColors.textPrimary,
            surfaceVariant = calthingColors.surface,
            onSurfaceVariant = calthingColors.textSecondary,
            error = NothingRed,
            onError = calthingColors.equalsContent
        )
    } else {
        lightColorScheme(
            primary = NothingRed,
            onPrimary = calthingColors.equalsContent,
            background = calthingColors.background,
            onBackground = calthingColors.textPrimary,
            surface = calthingColors.card,
            onSurface = calthingColors.textPrimary,
            surfaceVariant = calthingColors.surface,
            onSurfaceVariant = calthingColors.textSecondary,
            error = NothingRed,
            onError = calthingColors.equalsContent
        )
    }

    CompositionLocalProvider(LocalCalthingColors provides calthingColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = CalthingTypography,
            content = content
        )
    }
}

object CalthingTheme {
    val colors: CalthingColors
        @Composable get() = LocalCalthingColors.current
}
