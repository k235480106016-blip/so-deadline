package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class DeadlineColors(
    val urgentAccent: Color,
    val urgentContainer: Color,
    val urgentOnContainer: Color,
    val soonAccent: Color,
    val soonContainer: Color,
    val soonOnContainer: Color,
    val safeAccent: Color,
    val safeContainer: Color,
    val safeOnContainer: Color,
    val doneAccent: Color,
    val doneContainer: Color,
    val doneOnContainer: Color,
)

private val LightDeadlineColors = DeadlineColors(
    urgentAccent = UrgentRedLight,
    urgentContainer = UrgentRedContainerLight,
    urgentOnContainer = UrgentRedOnContainerLight,
    soonAccent = SoonAmberLight,
    soonContainer = SoonAmberContainerLight,
    soonOnContainer = SoonAmberOnContainerLight,
    safeAccent = SafeGreenLight,
    safeContainer = SafeGreenContainerLight,
    safeOnContainer = SafeGreenOnContainerLight,
    doneAccent = DoneMutedLight,
    doneContainer = DoneContainerLight,
    doneOnContainer = DoneOnContainerLight,
)

private val DarkDeadlineColors = DeadlineColors(
    urgentAccent = UrgentRedDark,
    urgentContainer = UrgentRedContainerDark,
    urgentOnContainer = UrgentRedOnContainerDark,
    soonAccent = SoonAmberDark,
    soonContainer = SoonAmberContainerDark,
    soonOnContainer = SoonAmberOnContainerDark,
    safeAccent = SafeGreenDark,
    safeContainer = SafeGreenContainerDark,
    safeOnContainer = SafeGreenOnContainerDark,
    doneAccent = DoneMutedDark,
    doneContainer = DoneContainerDark,
    doneOnContainer = DoneOnContainerDark,
)

val LocalDeadlineColors = staticCompositionLocalOf { LightDeadlineColors }

private val LightColorScheme = lightColorScheme(
    primary = InkPrimary,
    onPrimary = InkOnPrimary,
    primaryContainer = InkPrimaryContainer,
    onPrimaryContainer = InkOnPrimaryContainer,
    secondary = SlateSecondary,
    onSecondary = SlateOnSecondary,
    secondaryContainer = SlateSecondaryContainer,
    onSecondaryContainer = SlateOnSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = CoralOnTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = CoralOnTertiaryContainer,
    background = PaperBackground,
    onBackground = InkText,
    surface = PaperSurface,
    onSurface = InkText,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkTextMuted,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = Color(0xFFFCFBF8),
    surfaceContainer = Color(0xFFF3F0E8),
    surfaceContainerHigh = PaperSurfaceVariant,
    surfaceContainerHighest = PaperSurfaceHigh,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = UrgentRedLight,
    onError = Color.White,
    errorContainer = UrgentRedContainerLight,
    onErrorContainer = UrgentRedOnContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightPrimaryContainer,
    onPrimaryContainer = NightOnPrimaryContainer,
    secondary = NightSecondary,
    onSecondary = NightOnSecondary,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightOnSecondaryContainer,
    tertiary = NightTertiary,
    onTertiary = NightOnTertiary,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightTextMuted,
    surfaceContainerLowest = Color(0xFF0E1115),
    surfaceContainerLow = Color(0xFF151920),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceVariant,
    surfaceContainerHighest = NightSurfaceHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = UrgentRedDark,
    onError = Color(0xFF450A0A),
    errorContainer = UrgentRedContainerDark,
    onErrorContainer = UrgentRedOnContainerDark,
)

private val SoDeadlineShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SoDeadlineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val deadlineColors = if (darkTheme) DarkDeadlineColors else LightDeadlineColors

    CompositionLocalProvider(LocalDeadlineColors provides deadlineColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SoDeadlineShapes,
            content = content,
        )
    }
}
