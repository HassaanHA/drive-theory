package com.drivetheory.app.ui.country

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.ui.common.DrivingCarTitle
import com.drivetheory.app.ui.common.LanguageToggle
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.dropInEntrance
import com.drivetheory.app.ui.strings.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun flagOf(country: Country): String = when (country) {
    Country.SE -> "🇸🇪"
    Country.DK -> "🇩🇰"
    Country.FI -> "🇫🇮"
    Country.DE -> "🇩🇪"
    Country.NO -> "🇳🇴"
    Country.FR -> "🇫🇷"
}

/**
 * First launch: pick the country. The country cards fly in one by one from scattered directions and snap into
 * place; picking one shatters the others away (they spin off and fade) while the chosen card pops, then the app
 * moves on. The list scrolls when it does not fit, and stays centred when it does.
 */
@Composable
fun CountryScreen(onCountry: (Country) -> Unit) {
    val strings = LocalStrings.current
    var picked by remember { mutableStateOf<Country?>(null) }
    val phoneCodes = rememberPhoneCountryCodes()
    val phoneCountry = remember(phoneCodes) { orderedForPhone(phoneCodes).first().code.takeIf { it in phoneCodes } }
    val latestOnCountry by rememberUpdatedState(onCountry)
    val headerExit by animateFloatAsState(
        targetValue = if (picked != null) 1f else 0f,
        animationSpec = tween(320),
        label = "headerExit",
    )
    LaunchedEffect(picked) {
        val chosen = picked ?: return@LaunchedEffect
        delay(SHATTER_MILLIS + 120L)
        latestOnCountry(chosen)
    }
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            RoadBackground()
            BoxWithConstraints(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Column(modifier = Modifier.graphicsLayer { alpha = 1f - headerExit }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { LanguageToggle() }
                        VSpace(16.dp)
                        DrivingCarTitle(description = strings.appName, modifier = Modifier.dropInEntrance(0))
                        VSpace(16.dp)
                        Text(
                            strings.chooseCountryTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.dropInEntrance(1),
                        )
                        VSpace(8.dp)
                        Text(
                            strings.chooseCountryBody,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.dropInEntrance(2),
                        )
                    }
                    VSpace(28.dp)
                    orderedForPhone(phoneCodes).forEachIndexed { index, entry ->
                        val yours = entry.code == phoneCountry
                        when (entry) {
                            is Entry.Available -> CountryCard(
                                country = entry.country,
                                index = index,
                                yours = yours,
                                picked = picked,
                                onClick = { if (picked == null) picked = entry.country },
                            )
                            is Entry.Soon -> UpcomingCard(entry.upcoming, index = index, yours = yours, shatter = picked != null)
                        }
                    }
                }
            }
        }
    }
}

/** Countries not in the app yet: shown faded with a "coming soon" pill, and not tappable. */
private data class Upcoming(val code: String, val flag: String)

private val UpcomingCountries = listOf(
    Upcoming("pl", "🇵🇱"),
    Upcoming("nl", "🇳🇱"),
    Upcoming("es", "🇪🇸"),
    Upcoming("it", "🇮🇹"),
)

/** One card on the first screen: a country in the app, or one coming soon. */
private sealed interface Entry {
    val code: String
    data class Available(val country: Country) : Entry { override val code get() = country.code }
    data class Soon(val upcoming: Upcoming) : Entry { override val code get() = upcoming.code }
}

/**
 * The countries in the app, then the ones coming soon; the first of [phoneCodes] that is on the list (the country the
 * phone points to) moves to the top. Country codes in the app are ISO codes, so they compare directly.
 */
private fun orderedForPhone(phoneCodes: List<String>): List<Entry> {
    val all = Country.entries.map { Entry.Available(it) } + UpcomingCountries.map { Entry.Soon(it) }
    val yours = phoneCodes.firstNotNullOfOrNull { code -> all.firstOrNull { it.code == code } } ?: return all
    return listOf(yours) + (all - yours)
}

/** "📍 Your country", over the card of the country the phone points to. */
@Composable
private fun YourCountryLabel() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp)) {
        Icon(Icons.Rounded.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Text(
            text = LocalStrings.current.yourCountry,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun CountryCard(country: Country, index: Int, yours: Boolean, picked: Country?, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    ShardCard(index = index, chosen = picked == country, shatter = picked != null && picked != country, highlight = yours, onClick = onClick) {
        Column {
            if (yours) YourCountryLabel()
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = scheme.primaryContainer, modifier = Modifier.size(60.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(flagOf(country), fontSize = 34.sp) }
                }
                Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                    Text(strings.countryName(country), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = country.languages.joinToString(" · ") { strings.languageName(it) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Surface(shape = CircleShape, color = scheme.primary.copy(alpha = 0.12f), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = scheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingCard(upcoming: Upcoming, index: Int, yours: Boolean, shatter: Boolean) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    ShardCard(index = index, chosen = false, shatter = shatter, highlight = yours, onClick = null) {
        Column {
            if (yours) YourCountryLabel()
            Row(
                modifier = Modifier.padding(16.dp).graphicsLayer { alpha = 0.5f },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = scheme.surfaceContainerHighest, modifier = Modifier.size(60.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(upcoming.flag, fontSize = 34.sp) }
                }
                Text(
                    text = strings.upcomingCountryName(upcoming.code),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp).weight(1f),
                )
                Surface(shape = CircleShape, color = scheme.tertiaryContainer) {
                    Text(
                        text = strings.comingSoon,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

/**
 * A card that assembles in from a scattered spot (its own direction and tilt per [index]) and, when another
 * country is picked, shatters away: it flies off, spins and fades. The [chosen] card pops instead.
 * Without [onClick] the card is not tappable. [highlight] outlines it (the country the phone points to).
 */
@Composable
private fun ShardCard(
    index: Int,
    chosen: Boolean,
    shatter: Boolean,
    highlight: Boolean,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val angle = remember(index) { index * 2.4f + 0.7f }
    val tilt = if (index % 2 == 0) 26f else -22f
    val enter = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    val out = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        delay(ENTRANCE_DELAY_MILLIS + index * 150L)
        launch { fade.animateTo(1f, tween(450, easing = LinearEasing)) }
        enter.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(chosen, shatter) {
        if (chosen) {
            pop.animateTo(1.07f, tween(140))
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else if (shatter) {
            out.animateTo(1f, tween(SHATTER_MILLIS.toInt(), easing = FastOutSlowInEasing))
        }
    }
    val motion = Modifier
        .fillMaxWidth()
        .padding(bottom = 14.dp)
        .graphicsLayer {
            val inT = 1f - enter.value
            val o = out.value
            val reach = (240f * inT + 720f * o) * density
            translationX = cos(angle) * reach
            translationY = sin(angle) * reach
            rotationZ = tilt * inT + tilt * 2.2f * o
            val scale = (0.45f + 0.55f * enter.value) * (1f - 0.35f * o) * pop.value
            scaleX = scale
            scaleY = scale
            alpha = fade.value * (1f - o)
        }
        .then(if (highlight) Modifier.border(2.dp, scheme.primary, MaterialTheme.shapes.extraLarge) else Modifier)
    if (onClick != null) {
        PressableSurface(onClick = onClick, color = scheme.surfaceContainer, shape = MaterialTheme.shapes.extraLarge, modifier = motion) { content() }
    } else {
        Surface(color = scheme.surfaceContainerLow, shape = MaterialTheme.shapes.extraLarge, modifier = motion) { content() }
    }
}

private const val ENTRANCE_DELAY_MILLIS = 350L
private const val SHATTER_MILLIS = 480L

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
                cap = StrokeCap.Round,
            )
            x += period
        }
    }
}
