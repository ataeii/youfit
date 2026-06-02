package com.hadi.youfit.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = YouFitPrimary,
    onPrimary = YouFitOnPrimary,
    primaryContainer = YouFitSurfaceVariant,
    onPrimaryContainer = YouFitPrimaryVariant,
    secondary = YouFitPrimary,
    onSecondary = YouFitOnPrimary,
    tertiary = YouFitPrimaryVariant,
    background = YouFitBackground,
    onBackground = YouFitTextPrimary,
    surface = YouFitSurface,
    onSurface = YouFitTextPrimary,
    surfaceVariant = YouFitSurfaceVariant,
    onSurfaceVariant = YouFitTextSecondary,
    error = YouFitError
)

@Composable
fun YouFitTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
