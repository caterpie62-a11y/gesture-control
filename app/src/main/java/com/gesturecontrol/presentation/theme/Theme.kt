package com.gesturecontrol.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Тема приложения — Dark Tech (раздел 3.1 ТЗ).
 * Всегда тёмная тема, кастомная цветова палитра.
 */
private val DarkColorScheme = darkColorScheme(
    background = Colors.Background,
    surface = Colors.Surface,
    surfaceVariant = Colors.SurfaceVariant,
    outline = Colors.Outline,
    primary = Colors.Primary,
    primaryContainer = Colors.PrimaryContainer,
    onPrimary = Colors.OnPrimary,
    surfaceTint = Color.Transparent,
)

/**
 * Основные темы для Material 3.
 */

@Composable
fun GestureControlTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = if (isSystemInDarkTheme()) {
        DarkColorScheme
    } else {
        DarkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
