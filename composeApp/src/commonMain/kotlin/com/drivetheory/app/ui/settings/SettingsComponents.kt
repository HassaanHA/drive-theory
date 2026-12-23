package com.drivetheory.app.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.domain.model.daysUntil
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.dropInEntrance
import com.drivetheory.app.ui.common.shakeOn
import com.drivetheory.app.ui.country.flagOf
import com.drivetheory.app.ui.strings.LocalStrings
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Gradient header: the current country and language, with a slowly turning gear behind a sliders icon. */
@Composable
internal fun SettingsHeader(country: Country?, language: String, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val spin = rememberInfiniteTransition(label = "headerGear")
    val rotation by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing)),
        label = "headerGearRotation",
    )
    val bob by spin.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1_800), RepeatMode.Reverse),
        label = "headerIconBob",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary))),
    ) {
        Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = null,
            tint = scheme.onPrimary.copy(alpha = 0.12f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 28.dp)
                .size(150.dp)
                .graphicsLayer { rotationZ = rotation },
        )
        Row(modifier = Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.settings,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onPrimary,
                )
                VSpace(6.dp)
                val place = country?.let { "${flagOf(it)}  ${strings.countryName(it)}" }
                Text(
                    text = listOfNotNull(place, strings.languageName(language)).joinToString("  ·  "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onPrimary.copy(alpha = 0.9f),
                )
            }
            Surface(shape = CircleShape, color = scheme.onPrimary.copy(alpha = 0.18f), modifier = Modifier.size(56.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(28.dp).graphicsLayer { translationY = bob * density },
                    )
                }
            }
        }
    }
}

/** A rounded card with an icon chip and a title; drops in with the others. */
@Composable
internal fun SettingsSection(
    title: String,
    icon: ImageVector,
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = scheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().dropInEntrance(index),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = scheme.primaryContainer, modifier = Modifier.size(34.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            VSpace(14.dp)
            content()
        }
    }
}

/** Flag tiles, three per row; the chosen one grows, changes colour and shows a tick. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CountryTiles(selected: Country?, onSelect: (Country) -> Unit) {
    val strings = LocalStrings.current
    FlowRow(
        maxItemsInEachRow = 3,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Country.entries.forEach { country ->
            CountryTile(
                flag = flagOf(country),
                name = strings.countryName(country),
                selected = country == selected,
                onClick = { onSelect(country) },
                modifier = Modifier.weight(1f).fillMaxRowHeight(),
            )
        }
    }
}

@Composable
private fun CountryTile(flag: String, name: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh, label = "countryTile")
    val flagScale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "flagScale",
    )
    val outline by animateColorAsState(if (selected) scheme.primary else Color.Transparent, label = "countryOutline")
    Box(modifier = modifier) {
        PressableSurface(
            onClick = onClick,
            color = container,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .border(2.dp, outline, MaterialTheme.shapes.large),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            ) {
                Text(flag, fontSize = 32.sp, modifier = Modifier.graphicsLayer { scaleX = flagScale; scaleY = flagScale })
                VSpace(8.dp)
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                )
            }
        }
        AnimatedVisibility(
            visible = selected,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

/** A pill with a sliding thumb under the chosen option. */
@Composable
internal fun SlidingSelector(options: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    Surface(shape = CircleShape, color = scheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.padding(4.dp)) {
            val segment = maxWidth / options.size.coerceAtLeast(1)
            val thumbOffset by animateDpAsState(
                targetValue = segment * selectedIndex,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "selectorThumb",
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(segment)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(scheme.primary, scheme.tertiary))),
            )
            Row {
                options.forEachIndexed { index, (code, label) ->
                    val textColor by animateColorAsState(
                        if (index == selectedIndex) scheme.onPrimary else scheme.onSurface,
                        label = "selectorText",
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(segment)
                            .height(46.dp)
                            .clip(CircleShape)
                            .clickable { onSelect(code) },
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = textColor)
                    }
                }
            }
        }
    }
}

/** Light / Dark / System tiles; the chosen one fills with colour and its icon turns a full circle. */
@Composable
internal fun ThemeTiles(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val strings = LocalStrings.current
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM).forEach { theme ->
            ThemeTile(
                icon = themeIcon(theme),
                label = strings.themeName(theme),
                selected = theme == selected,
                onClick = { onSelect(theme) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ThemeTile(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) scheme.primary else scheme.surfaceContainerHigh, label = "themeTile")
    val content by animateColorAsState(if (selected) scheme.onPrimary else scheme.onSurface, label = "themeTileContent")
    val rotation by animateFloatAsState(
        targetValue = if (selected) 360f else 0f,
        animationSpec = tween(650),
        label = "themeIconTurn",
    )
    PressableSurface(onClick = onClick, color = container, shape = MaterialTheme.shapes.large, modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp)) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = rotation })
            VSpace(6.dp)
            Text(label, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
        }
    }
}

private fun themeIcon(theme: ThemeMode): ImageVector = when (theme) {
    ThemeMode.LIGHT -> Icons.Rounded.LightMode
    ThemeMode.DARK -> Icons.Rounded.DarkMode
    ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
}

/** The test date with a calendar badge and a countdown; the text slides when the date changes. */
@Composable
internal fun TestDateCard(date: LocalDate?, today: LocalDate, onPick: () -> Unit, onRemove: () -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    PressableSurface(onClick = onPick, color = scheme.surfaceContainerHigh, shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(scheme.tertiary, scheme.primary))),
            ) {
                Icon(Icons.Rounded.Event, contentDescription = null, tint = scheme.onPrimary)
            }
            AnimatedContent(
                targetState = date,
                transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
                label = "testDate",
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            ) { shown ->
                Column {
                    Text(
                        text = if (shown == null) strings.testDateNotSet else strings.formatDate(shown),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val days = shown?.let { daysUntil(today, it) }
                    if (days != null) {
                        Text(
                            text = strings.daysToTest(days),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = scheme.primary,
                        )
                    }
                }
            }
            if (date != null) {
                TextButton(onClick = onRemove) { Text(strings.removeTestDate) }
            } else {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = scheme.onSurfaceVariant)
            }
        }
    }
}

/** The reset row: shakes and turns its icon backwards when tapped, then asks for confirmation. */
@Composable
internal fun ResetCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    var shakes by remember { mutableIntStateOf(0) }
    val turn = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    PressableSurface(
        onClick = {
            shakes++
            scope.launch {
                turn.snapTo(0f)
                turn.animateTo(-360f, tween(550))
            }
            onClick()
        },
        color = scheme.errorContainer,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier.fillMaxWidth().shakeOn(shakes),
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                tint = scheme.onErrorContainer,
                modifier = Modifier.size(26.dp).graphicsLayer { rotationZ = turn.value },
            )
            Text(
                text = strings.resetProgress,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onErrorContainer,
                modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
            )
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = scheme.onErrorContainer)
        }
    }
}
