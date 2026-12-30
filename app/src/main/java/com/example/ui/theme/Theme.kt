package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = CrispWhite,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = DeepRoyalBlue,
    secondary = IrisPurple,
    onSecondary = CrispWhite,
    secondaryContainer = LavenderContainer,
    onSecondaryContainer = DeepPurple,
    tertiary = SkyBlue,
    onTertiary = SlateInk,
    tertiaryContainer = IceBlueSurface,
    onTertiaryContainer = DeepRoyalBlue,
    background = CloudBackground,
    onBackground = SlateInk,
    surface = CrispWhite,
    onSurface = SlateInk,
    surfaceVariant = IceBlueSurface,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFF1F5FD),
    surfaceContainerHigh = Color(0xFFE8EEFB),
    surfaceContainerHighest = SoftBlueContainer,
    outline = SubtleBorder,
    outlineVariant = Color(0xFFEBF0FA),
    error = RoseAlert,
    onError = CrispWhite,
    errorContainer = RoseSoft,
    onErrorContainer = Color(0xFF991B1B),
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CrispWhite,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = SoftBlueContainer,
    secondary = SoftViolet,
    onSecondary = MidnightBg,
    secondaryContainer = Color(0xFF4C1D95),
    onSecondaryContainer = LavenderContainer,
    tertiary = SkyBlue,
    onTertiary = MidnightBg,
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),
    background = MidnightBg,
    onBackground = DarkTextPrimary,
    surface = MidnightSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = Color(0xFF090E1B),
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = Color(0xFF182238),
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF253252),
    outline = MidnightOutline,
    outlineVariant = Color(0xFF1F2B47),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SmartStudyPlannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
