package com.drivetheory.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Road palette: sign blue, warning amber, go green.
private val SignBlue = Color(0xFF1652A8)
private val SignBlueLight = Color(0xFF9EC2FF)
private val Amber = Color(0xFFF2B705)
private val Go = Color(0xFF1E8E3E)
private val GoLight = Color(0xFF7FDB9A)
private val Stop = Color(0xFFD93025)
private val StopLight = Color(0xFFFFB4AB)

private val LightColors = lightColorScheme(
    primary = SignBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E5FF),
    onPrimaryContainer = Color(0xFF001A43),
    secondary = Color(0xFF7A5900),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE08A),
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = Go,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFB7F1C4),
    onTertiaryContainer = Color(0xFF00210B),
    error = Stop,
    errorContainer = Color(0xFFFFDAD5),
    background = Color(0xFFF7F9FF),
    surface = Color(0xFFF7F9FF),
    surfaceContainerLow = Color(0xFFF0F4FC),
    surfaceContainer = Color(0xFFE9EEF8),
    surfaceContainerHigh = Color(0xFFE3E9F4),
)

private val DarkColors = darkColorScheme(
    primary = SignBlueLight,
    onPrimary = Color(0xFF002E6A),
    primaryContainer = Color(0xFF0B3E85),
    onPrimaryContainer = Color(0xFFD8E5FF),
    secondary = Color(0xFFF2C14E),
    onSecondary = Color(0xFF402D00),
    secondaryContainer = Color(0xFF5C4300),
    onSecondaryContainer = Color(0xFFFFE08A),
    tertiary = GoLight,
    onTertiary = Color(0xFF003916),
    tertiaryContainer = Color(0xFF005323),
    onTertiaryContainer = Color(0xFFB7F1C4),
    error = StopLight,
    errorContainer = Color(0xFF93000A),
)

/** Answer colours used by the quiz on top of the Material scheme. */
@Immutable
data class QuizColors(
    val correct: Color,
    val onCorrect: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val accent: Color,
)

val LocalQuizColors = staticCompositionLocalOf {
    QuizColors(Go, Color.White, Color(0xFFB7F1C4), Stop, Color(0xFFFFDAD5), Amber)
}

/** The ConfettiKit palette: the same four colours as the Goodiebox bursts, plus the road blue and green. */
val ConfettiColors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def, 0x1652a8, 0x1e8e3e)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun DriveTheoryTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val base = Typography()
    val typography = base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Black),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    )
    val quiz = if (dark) {
        QuizColors(GoLight, Color(0xFF003916), Color(0xFF005323), StopLight, Color(0xFF93000A), Amber)
    } else {
        QuizColors(Go, Color.White, Color(0xFFB7F1C4), Stop, Color(0xFFFFDAD5), Amber)
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalQuizColors provides quiz) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
