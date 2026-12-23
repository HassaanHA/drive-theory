package com.drivetheory.app.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drivetheory.app.resources.Res
import com.drivetheory.app.ui.strings.LocalStrings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap

/** The language switch of the current country (national language ⇄ English), shown in every top bar. */
@Immutable
data class LanguageControl(
    val current: String,
    val available: List<String>,
    val onSelect: (String) -> Unit,
)

val LocalLanguageControl = staticCompositionLocalOf<LanguageControl?> { null }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable () -> Unit = {},
    showLanguageToggle: Boolean = true,
    titleContent: (@Composable () -> Unit)? = null,
) {
    TopAppBar(
        // Every screen shows the driving car instead of a text title; the title stays as the screen-reader label.
        title = { titleContent?.invoke() ?: DrivingCarTitle(description = title) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = LocalStrings.current.back)
                }
            }
        },
        actions = {
            actions()
            if (showLanguageToggle) LanguageToggle(modifier = Modifier.padding(end = 8.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

/** A two-segment pill with a sliding thumb: "SV | EN", "DA | EN". */
@Composable
fun LanguageToggle(modifier: Modifier = Modifier) {
    val control = LocalLanguageControl.current ?: return
    if (control.available.size < 2) return
    val segment = 44.dp
    val selectedIndex = control.available.indexOf(control.current).coerceAtLeast(0)
    val thumbOffset by animateDpAsState(
        targetValue = segment * selectedIndex,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "languageThumb",
    )
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(modifier = Modifier.padding(3.dp)) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(width = segment, height = 30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Row {
                control.available.forEachIndexed { index, code ->
                    val selected = index == selectedIndex
                    Box(
                        modifier = Modifier
                            .size(width = segment, height = 30.dp)
                            .clip(CircleShape)
                            .clickable { control.onSelect(code) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = code.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Decoded bundled images, least recently used first. Bounded: one decoded sign takes up to ~1.4 MB and a country's
 * sign library has ~200 of them, so keeping every one would hold 50-60 MB. Used from the main thread only.
 */
private object ImageCache {
    private const val MAX_ENTRIES = 48
    private val entries = LinkedHashMap<String, ImageBitmap>()

    fun get(path: String): ImageBitmap? = entries.remove(path)?.also { entries[path] = it }

    fun put(path: String, bitmap: ImageBitmap) {
        entries.remove(path)
        entries[path] = bitmap
        while (entries.size > MAX_ENTRIES) entries.remove(entries.keys.first())
    }
}

/** Shows a bundled image from `composeResources/files/<path>`, fading it in once decoded. */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun BankImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    // Restarts when [path] changes and always sets the value, so a reused BankImage never keeps the old picture.
    val bitmap by produceState(initialValue = ImageCache.get(path), path) {
        value = ImageCache.get(path)
        if (value == null) {
            value = try {
                // Reading (Res.readBytes does not switch threads itself) and decoding take several ms per sign:
                // on the main thread they made the sign grid stutter on a real phone (Samsung A26).
                withContext(Dispatchers.Default) { Res.readBytes("files/$path").decodeToImageBitmap() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }?.also { ImageCache.put(path, it) }
        }
    }
    val alpha by animateFloatAsState(if (bitmap != null) 1f else 0f, tween(220), label = "imageFade")
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha },
            )
        }
    }
}

/** A ring that sweeps from empty to [fraction] when first shown, with the percentage counting up in the middle. */
@Composable
fun ProgressRing(
    fraction: Float,
    size: Dp,
    stroke: Dp,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    centerContent: @Composable () -> Unit = {},
) {
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        sweep.animateTo(fraction.coerceIn(0f, 1f), tween(durationMillis = 1100, easing = FastOutSlowInEasing))
    }
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = stroke.toPx()
            val style = Stroke(width = strokePx, cap = StrokeCap.Round)
            val inset = strokePx / 2
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(this.size.width - strokePx, this.size.height - strokePx),
                style = style,
            )
            if (sweep.value > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * sweep.value,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(this.size.width - strokePx, this.size.height - strokePx),
                    style = style,
                )
            }
        }
        centerContent()
    }
}

/** A number that counts up (or down) to its new value. */
@Composable
fun AnimatedCount(
    value: Int,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    suffix: String = "",
) {
    val shown by animateIntAsState(value, tween(durationMillis = 900, easing = FastOutSlowInEasing), label = "count")
    Text(text = "$shown$suffix", style = style, color = color, modifier = modifier)
}

/** A progress bar that glides to its new value instead of jumping. */
@Composable
fun SmoothProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    // Starts empty and fills to the value, so a list of topics "charges up" when it opens.
    val animated = remember { Animatable(0f) }
    LaunchedEffect(fraction) {
        animated.animateTo(
            fraction.coerceIn(0f, 1f),
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        )
    }
    LinearProgressIndicator(
        progress = { animated.value },
        modifier = modifier.height(10.dp).clip(CircleShape),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        drawStopIndicator = {},
        gapSize = 0.dp,
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier.fillMaxSize()) {
    val pulse = rememberInfiniteTransition(label = "loading")
    val scale by pulse.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "loadingScale",
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(modifier = Modifier.scale(scale))
            Spacer(Modifier.height(12.dp))
            Text(LocalStrings.current.loading, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun MessageBox(
    text: String,
    modifier: Modifier = Modifier.fillMaxSize(),
    action: (@Composable () -> Unit)? = null,
) {
    Box(modifier = modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }
}

/** A tappable card surface with the springy press effect. */
@Composable
fun PressableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.large,
    tonalElevation: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.pressScale(interaction),
        shape = shape,
        color = color,
        tonalElevation = tonalElevation,
        interactionSource = interaction,
        content = content,
    )
}

/** Small spacer helpers keep layouts readable. */
@Composable
fun VSpace(height: Dp) = Spacer(Modifier.height(height))

@Composable
fun HSpace(width: Dp) = Spacer(Modifier.width(width))

/** "Question 3 of 20": the number rolls up (next) or down (previous) instead of jumping. */
@Composable
fun QuestionCounter(index: Int, total: Int, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    AnimatedContent(
        targetState = index,
        transitionSpec = {
            val forward = targetState > initialState
            (slideInVertically { if (forward) it else -it } + fadeIn()) togetherWith
                (slideOutVertically { if (forward) -it else it } + fadeOut())
        },
        label = "questionCounter",
        modifier = modifier,
    ) { shown ->
        Text(
            text = strings.questionOf(shown + 1, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
