package com.colorpour.app.ui.theme

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.colorpour.app.data.ThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A63),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF9BF2E7),
    onPrimaryContainer = Color(0xFF00201D),
    inversePrimary = Color(0xFF80D5CB),
    secondary = Color(0xFF9C4145),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD9),
    onSecondaryContainer = Color(0xFF410009),
    tertiary = Color(0xFF52618D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDEE1FF),
    onTertiaryContainer = Color(0xFF0E1A43),
    background = Color(0xFFF7F7FF),
    onBackground = Color(0xFF191B24),
    surface = Color(0xFFF7F7FF),
    onSurface = Color(0xFF191B24),
    surfaceVariant = Color(0xFFE1E2EF),
    onSurfaceVariant = Color(0xFF444650),
    surfaceTint = Color(0xFF006A63),
    inverseSurface = Color(0xFF2E3039),
    inverseOnSurface = Color(0xFFF0F0F8),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF747680),
    outlineVariant = Color(0xFFC5C6D3),
    scrim = Color.Black,
    surfaceBright = Color(0xFFF7F7FF),
    surfaceDim = Color(0xFFD8D9E1),
    surfaceContainer = Color(0xFFECECF4),
    surfaceContainerHigh = Color(0xFFE6E7EF),
    surfaceContainerHighest = Color(0xFFE0E1E9),
    surfaceContainerLow = Color(0xFFF2F2FA),
    surfaceContainerLowest = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2EC4B6),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFB1F2E9),
    inversePrimary = Color(0xFF006A63),
    secondary = Color(0xFFFF6B6B),
    onSecondary = Color(0xFF5F1017),
    secondaryContainer = Color(0xFF7D2930),
    onSecondaryContainer = Color(0xFFFFDAD9),
    tertiary = Color(0xFFB9C5FF),
    onTertiary = Color(0xFF202D59),
    tertiaryContainer = Color(0xFF394574),
    onTertiaryContainer = Color(0xFFDEE1FF),
    background = Color(0xFF0F1630),
    onBackground = Color(0xFFE1E4F6),
    surface = Color(0xFF0F1630),
    onSurface = Color(0xFFE1E4F6),
    surfaceVariant = Color(0xFF252D49),
    onSurfaceVariant = Color(0xFFC4C9DF),
    surfaceTint = Color(0xFF2EC4B6),
    inverseSurface = Color(0xFFE1E4F6),
    inverseOnSurface = Color(0xFF292B35),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8E93AC),
    outlineVariant = Color(0xFF444B65),
    scrim = Color.Black,
    surfaceBright = Color(0xFF353D58),
    surfaceDim = Color(0xFF0F1630),
    surfaceContainer = Color(0xFF191F3A),
    surfaceContainerHigh = Color(0xFF202641),
    surfaceContainerHighest = Color(0xFF2B314D),
    surfaceContainerLow = Color(0xFF151B36),
    surfaceContainerLowest = Color(0xFF0A1028)
)

@Composable
fun ColorPourTheme(
    mode: ThemeMode,
    largeText: Boolean,
    content: @Composable () -> Unit
) {
    val darkTheme = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    val activity = LocalActivity.current
    if (!view.isInEditMode && activity != null) {
        WindowCompat.getInsetsController(activity.window, view).isAppearanceLightStatusBars = !darkTheme
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = if (largeText) MaterialTheme.typography.scaled(1.15f) else Typography(),
        content = content
    )
}

private fun Typography.scaled(multiplier: Float) = Typography(
    displayLarge = displayLarge.scale(multiplier),
    displayMedium = displayMedium.scale(multiplier),
    displaySmall = displaySmall.scale(multiplier),
    headlineLarge = headlineLarge.scale(multiplier),
    headlineMedium = headlineMedium.scale(multiplier),
    headlineSmall = headlineSmall.scale(multiplier),
    titleLarge = titleLarge.scale(multiplier),
    titleMedium = titleMedium.scale(multiplier),
    titleSmall = titleSmall.scale(multiplier),
    bodyLarge = bodyLarge.scale(multiplier),
    bodyMedium = bodyMedium.scale(multiplier),
    bodySmall = bodySmall.scale(multiplier),
    labelLarge = labelLarge.scale(multiplier),
    labelMedium = labelMedium.scale(multiplier),
    labelSmall = labelSmall.scale(multiplier)
)

private fun TextStyle.scale(multiplier: Float) = copy(fontSize = (fontSize.value * multiplier).sp)
