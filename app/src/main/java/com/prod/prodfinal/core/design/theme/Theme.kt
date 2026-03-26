package com.prod.prodfinal.core.design.theme

import android.app.Activity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryYellow,
    onPrimary = DarkBackground,
    primaryContainer = SecondaryYellow,
    onPrimaryContainer = DarkBackground,
    secondary = NavyAccent,
    onSecondary = TextPrimary,
    secondaryContainer = BoardBackground,
    onSecondaryContainer = TextPrimary,
    tertiary = RarityBadgeRare,
    onTertiary = TextPrimary,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = BoardBackground,
    onSurface = TextPrimary,
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary,
    error = Error,
    onError = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = SecondaryYellow,
    onPrimary = TextPrimary,
    primaryContainer = PrimaryYellow,
    onPrimaryContainer = DarkBackground,
    secondary = NavyAccent,
    onSecondary = TextPrimary,
    secondaryContainer = BoardBackground,
    onSecondaryContainer = TextPrimary,
    tertiary = RarityBadgeRare,
    onTertiary = TextPrimary,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = OnSurfaceLight,
    error = Error,
    onError = TextPrimary
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PRODFinalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GameTypography,
            shapes = GameShapes,
            content = content
        )
    }
}
