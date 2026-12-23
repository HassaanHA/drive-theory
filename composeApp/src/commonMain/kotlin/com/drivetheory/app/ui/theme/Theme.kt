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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivetheory.app.resources.Res
import com.drivetheory.app.resources.baloo2_bold
import com.drivetheory.app.resources.baloo2_extrabold
import com.drivetheory.app.resources.baloo2_semibold
import com.drivetheory.app.resources.nunito_bold
import com.drivetheory.app.resources.nunito_extrabold
import com.drivetheory.app.resources.nunito_medium
import com.drivetheory.app.resources.nunito_regular
import com.drivetheory.app.resources.nunito_semibold
import org.jetbrains.compose.resources.Font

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
    val typography = appTypography()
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

/**
 * Baloo 2 (rounded, playful) for display, headline and large titles; Nunito (rounded, easy to read) for everything
 * else. Both are SIL Open Font License fonts, cut to fixed weights and Latin characters (Nordic, German, French and
 * Polish letters included); licences in files/licenses. Baloo's capitals are smaller than Nunito's at the same size,
 * so its styles are scaled up to look the same size.
 */
@Composable
private fun appTypography(): Typography {
    val heading = FontFamily(
        Font(Res.font.baloo2_semibold, FontWeight.Medium),
        Font(Res.font.baloo2_semibold, FontWeight.SemiBold),
        Font(Res.font.baloo2_bold, FontWeight.Bold),
        Font(Res.font.baloo2_extrabold, FontWeight.ExtraBold),
        Font(Res.font.baloo2_extrabold, FontWeight.Black),
    )
    val body = FontFamily(
        Font(Res.font.nunito_regular, FontWeight.Normal),
        Font(Res.font.nunito_medium, FontWeight.Medium),
        Font(Res.font.nunito_semibold, FontWeight.SemiBold),
        Font(Res.font.nunito_bold, FontWeight.Bold),
        Font(Res.font.nunito_extrabold, FontWeight.ExtraBold),
        Font(Res.font.nunito_extrabold, FontWeight.Black),
    )
    val base = Typography()
    fun TextStyle.heading(weight: FontWeight) = copy(
        fontFamily = heading,
        fontWeight = weight,
        fontSize = fontSize * HEADING_SCALE,
        lineHeight = lineHeight * HEADING_LINE_SCALE,
    )
    fun TextStyle.body(weight: FontWeight? = null) = copy(fontFamily = body, fontWeight = weight ?: fontWeight)
    return base.copy(
        displayLarge = base.displayLarge.heading(FontWeight.ExtraBold),
        displayMedium = base.displayMedium.heading(FontWeight.ExtraBold),
        displaySmall = base.displaySmall.heading(FontWeight.ExtraBold),
        headlineLarge = base.headlineLarge.heading(FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.heading(FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.heading(FontWeight.Bold),
        titleLarge = base.titleLarge.heading(FontWeight.Bold),
        titleMedium = base.titleMedium.body(FontWeight.Bold).copy(fontSize = 17.sp),
        titleSmall = base.titleSmall.body(FontWeight.Bold),
        bodyLarge = base.bodyLarge.body(),
        bodyMedium = base.bodyMedium.body(),
        bodySmall = base.bodySmall.body(),
        labelLarge = base.labelLarge.body(FontWeight.Bold),
        labelMedium = base.labelMedium.body(FontWeight.Bold),
        labelSmall = base.labelSmall.body(FontWeight.Bold),
    )
}

private const val HEADING_SCALE = 1.12f
private const val HEADING_LINE_SCALE = 1.08f
