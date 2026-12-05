package com.example.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AcademyLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = CrispWhite,
    primaryContainer = RoyalBlueContainerLight,
    onPrimaryContainer = OnRoyalBlueContainerLight,
    secondary = TechCyan,
    onSecondary = CrispWhite,
    secondaryContainer = TechCyanContainerLight,
    onSecondaryContainer = OnTechCyanContainerLight,
    tertiary = SafetyAmber,
    onTertiary = CrispWhite,
    tertiaryContainer = SafetyContainerLight,
    onTertiaryContainer = Color(0xFF78350F),
    background = SoftSlateBackground,
    onBackground = TextPrimaryLight,
    surface = CrispWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFCBD5E1),
    outlineVariant = SurfaceVariantLight,
    error = DangerCrimson,
    onError = CrispWhite,
    errorContainer = DangerContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val AcademyDarkColorScheme = darkColorScheme(
    primary = RoyalBlueBright,
    onPrimary = CrispWhite,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = TechCyanBright,
    onSecondary = DarkNavy,
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = SafetyAmberBright,
    onTertiary = DarkNavy,
    tertiaryContainer = SafetyContainerDark,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = DarkNavy,
    onBackground = TextPrimaryDark,
    surface = NavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1E293B),
    error = DangerCrimsonBright,
    onError = DarkNavy,
    errorContainer = DangerContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Composable
fun MobileRepairAcademyTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) AcademyDarkColorScheme else AcademyLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AcademyTypography,
        shapes = AcademyShapes,
        content = content
    )
}
