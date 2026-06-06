package com.giraso.fiscalis.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = DeepBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlue,
    onPrimaryContainer = DeepBlueDark,
    
    secondary = ModernTeal,
    onSecondary = Color.White,
    secondaryContainer = SoftTeal,
    onSecondaryContainer = ModernTealDark,
    
    tertiary = WarningAmber,
    onTertiary = Color.White,
    
    error = ErrorRed,
    onError = Color.White,
    errorContainer = SoftRed,
    onErrorContainer = ErrorRed,
    
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = Color(0xFFE7E9ED),
    onSurfaceVariant = OnSurfaceVariantLight,
    
    outline = Color(0xFFC7C7C7)
)

private val DarkColorScheme = darkColorScheme(
    primary = DeepBlueLight,
    onPrimary = Color.Black,
    primaryContainer = DeepBlueDark,
    onPrimaryContainer = SoftBlue,
    
    secondary = ModernTealLight,
    onSecondary = Color.Black,
    secondaryContainer = ModernTealDark,
    onSecondaryContainer = SoftTeal,
    
    tertiary = WarningAmber,
    onTertiary = Color.Black,
    
    error = ErrorRed,
    onError = Color.Black,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = SoftRed,
    
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = Color(0xFF44474E),
    onSurfaceVariant = OnSurfaceVariantDark,
    
    outline = Color(0xFF8E9199)
)

@Composable
fun FiscalisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}