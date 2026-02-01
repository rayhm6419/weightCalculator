package com.weighttracker.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Primary = Color(0xFF2196F3)
private val PrimaryDark = Color(0xFF1976D2)
private val OnPrimary = Color.White
private val Surface = Color(0xFFFAFAFA)
private val OnSurface = Color(0xFF212121)
private val OnSurfaceVariant = Color(0xFF757575)
private val Outline = Color(0xFFE0E0E0)
private val _Success = Color(0xFF4CAF50)
private val _Error = Color(0xFFF44336)

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    error = _Error
)

@Composable
fun WeightTrackerTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}

object AppColors {
    val Success = _Success
    val Error = _Error
}
