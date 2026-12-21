package com.drivetheory.app.ui.country

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.ui.common.LanguageToggle
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.strings.LocalStrings
import kotlin.math.PI
import kotlin.math.sin

fun flagOf(country: Country): String = when (country) {
    Country.SE -> "🇸🇪"
    Country.DK -> "🇩🇰"
    Country.FI -> "🇫🇮"
    Country.DE -> "🇩🇪"
    Country.NO -> "\uD83C\uDDF3\uD83C\uDDF4"
}

/** First launch: pick the country. A dashed road line drifts across the background while the member decides. */
@Composable
fun CountryScreen(onCountry: (Country) -> Unit) {
    val strings = LocalStrings.current
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            RoadBackground()
            Column(
                modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { LanguageToggle() }
                VSpace(24.dp)
                Text("🚗", fontSize = 56.sp, modifier = Modifier.staggeredEntrance(0))
                VSpace(12.dp)
                Text(strings.chooseCountryTitle, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.staggeredEntrance(1))
                VSpace(8.dp)
                Text(
                    strings.chooseCountryBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.staggeredEntrance(2),
                )
                VSpace(28.dp)
                Country.entries.forEachIndexed { index, country ->
                    PressableSurface(
                        onClick = { onCountry(country) },
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp).staggeredEntrance(index + 3),
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(flagOf(country), fontSize = 40.sp)
                            Column(modifier = Modifier.padding(start = 16.dp)) {
                                Text(strings.countryName(country), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = country.languages.joinToString(" · ") { strings.languageName(it) },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Start,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadBackground() {
    val transition = rememberInfiniteTransition(label = "road")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "roadShift",
    )
    val lineColor = MaterialTheme.colorScheme.secondaryContainer
    Canvas(modifier = Modifier.fillMaxSize()) {
        val dash = 46.dp.toPx()
        val gap = 34.dp.toPx()
        val period = dash + gap
        val y0 = size.height * 0.86f
        var x = -period + shift * period
        while (x < size.width) {
            val wave = sin((x / size.width) * PI.toFloat()) * 18.dp.toPx()
            drawLine(
                color = lineColor,
                start = Offset(x, y0 - wave),
                end = Offset(x + dash, y0 - wave),
                strokeWidth = 10.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            x += period
        }
    }
}
