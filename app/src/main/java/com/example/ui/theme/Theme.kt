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
data class CalendarExtraColors(
    val washTop: Color,
    val washMid: Color,
    val washBottom: Color,
    val editorBackground: Color,
    val noteDot: Color,
    val noteDotContainer: Color,
    val todayFill: Color,
    val todayOutline: Color,
    val outOfMonthText: Color,
    val sundayText: Color,
    val unsavedText: Color,
    val unsavedContainer: Color,
    val cardBorder: Color,
    val primaryGlow: Color,
    val clearText: Color,
)

private val LightExtraColors = CalendarExtraColors(
    washTop = LavenderWash,
    washMid = LavenderMid,
    washBottom = LavenderBackground,
    editorBackground = EditorSurface,
    noteDot = EmeraldAccent,
    noteDotContainer = EmeraldSoft,
    todayFill = TodayFill,
    todayOutline = TodayOutline,
    outOfMonthText = DayOutOfMonth,
    sundayText = SundayAccent,
    unsavedText = AmberUnsaved,
    unsavedContainer = AmberUnsavedSoft,
    cardBorder = SurfaceLine,
    primaryGlow = IndigoPrimaryDark,
    clearText = DangerText,
)

private val DarkExtraColors = CalendarExtraColors(
    washTop = DarkWashTop,
    washMid = DarkBackground,
    washBottom = DarkBackground,
    editorBackground = DarkSurfaceHigh,
    noteDot = DarkEmerald,
    noteDotContainer = DarkEmeraldSoft,
    todayFill = DarkTodayFill,
    todayOutline = DarkTodayOutline,
    outOfMonthText = DarkOutOfMonth,
    sundayText = DarkSundayAccent,
    unsavedText = DarkAmber,
    unsavedContainer = DarkAmberSoft,
    cardBorder = DarkLine,
    primaryGlow = DarkIndigoPrimary,
    clearText = DarkSundayAccent,
)

val LocalCalendarColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = LavenderWash,
    onPrimaryContainer = IndigoPrimaryDark,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = EmeraldAccent,
    background = LavenderBackground,
    onBackground = InkPrimary,
    surface = PureSurface,
    onSurface = InkPrimary,
    surfaceVariant = EditorSurface,
    onSurfaceVariant = InkMuted,
    outline = SurfaceLine,
    outlineVariant = SurfaceLine,
    error = DangerText,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkTodayFill,
    onPrimaryContainer = DarkInk,
    secondary = DarkEmerald,
    onSecondary = Color(0xFF0A261D),
    secondaryContainer = DarkEmeraldSoft,
    onSecondaryContainer = DarkEmerald,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = DarkLine,
    error = DarkSundayAccent,
    onError = Color(0xFF3A0F14),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NaalKurippugalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalCalendarColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
