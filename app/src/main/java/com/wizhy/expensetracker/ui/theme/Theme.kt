package com.wizhy.expensetracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System Default");

    companion object {
        fun fromStored(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DARK
    }
}

private fun darkScheme(tokens: WizhyColorTokens) = darkColorScheme(
    primary = tokens.accentPrimary,
    onPrimary = Color.White,
    secondary = tokens.incomeMint,
    onSecondary = Color(0xFF002110),
    background = tokens.backgroundPrimary,
    onBackground = tokens.textPrimary,
    surface = tokens.surfaceCard,
    onSurface = tokens.textPrimary,
    surfaceVariant = tokens.surfaceElevated,
    onSurfaceVariant = tokens.textSecondary,
    outline = tokens.borderSubtle,
    error = tokens.expenseCoral,
    onError = Color.White,
)

private fun lightScheme(tokens: WizhyColorTokens) = lightColorScheme(
    primary = tokens.accentPrimary,
    onPrimary = Color.White,
    secondary = tokens.incomeMint,
    onSecondary = Color.White,
    background = tokens.backgroundPrimary,
    onBackground = tokens.textPrimary,
    surface = tokens.surfaceCard,
    onSurface = tokens.textPrimary,
    surfaceVariant = tokens.surfaceElevated,
    onSurfaceVariant = tokens.textSecondary,
    outline = tokens.borderSubtle,
    error = tokens.expenseCoral,
    onError = Color.White,
)

object WizhyTheme {
    val colors: WizhyColorTokens
        @Composable
        get() = LocalWizhyColors.current
}

@Composable
fun WizhyExpenseTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val tokens = if (useDarkTheme) WizhyDarkTokens else WizhyLightTokens
    val colorScheme = if (useDarkTheme) darkScheme(tokens) else lightScheme(tokens)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = tokens.backgroundPrimary.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = tokens.surfaceCard.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDarkTheme
            controller.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    CompositionLocalProvider(LocalWizhyColors provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WizhyTypography,
            shapes = WizhyShapes,
            content = content,
        )
    }
}
