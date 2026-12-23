package com.drivetheory.app.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import com.drivetheory.app.ui.theme.ConfettiColors
import io.github.vinceglb.confettikit.compose.ConfettiKit
import io.github.vinceglb.confettikit.core.Angle
import io.github.vinceglb.confettikit.core.Party
import io.github.vinceglb.confettikit.core.Position
import io.github.vinceglb.confettikit.core.Spread
import io.github.vinceglb.confettikit.core.emitter.Emitter
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * A short confetti burst from the upper middle of the screen, restarted every time [trigger] changes to a new
 * positive value. Same library and colours as the Goodiebox celebrations.
 */
@Composable
fun ConfettiBurst(trigger: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    if (trigger <= 0) return
    key(trigger) {
        ConfettiKit(
            modifier = modifier,
            parties = persistentListOf(
                Party(
                    speed = 10f,
                    maxSpeed = 38f,
                    damping = 0.9f,
                    spread = Spread.ROUND,
                    colors = ConfettiColors,
                    emitter = Emitter(duration = 120.milliseconds).max(90),
                    position = Position.Relative(0.5, 0.28),
                ),
            ),
        )
    }
}

/** The big celebration: confetti raining from the whole top edge for a few seconds (Goodiebox rating-flow party). */
@Composable
fun ConfettiRain(trigger: Int, modifier: Modifier = Modifier.fillMaxSize()) {
    if (trigger <= 0) return
    key(trigger) {
        ConfettiKit(
            modifier = modifier,
            parties = persistentListOf(
                Party(
                    speed = 0f,
                    maxSpeed = 15f,
                    damping = 0.9f,
                    angle = Angle.BOTTOM,
                    spread = Spread.ROUND,
                    colors = ConfettiColors,
                    emitter = Emitter(duration = 3.5.seconds).perSecond(110),
                    position = Position.Relative(0.0, 0.0).between(Position.Relative(1.0, 0.0)),
                ),
            ),
        )
    }
}

/** Shakes the element sideways, like a head saying "no", each time [trigger] changes to a new positive value. */
fun Modifier.shakeOn(trigger: Int): Modifier = composed {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        offset.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 480
                -22f at 60
                20f at 130
                -16f at 200
                12f at 270
                -7f at 340
                3f at 410
            },
        )
    }
    graphicsLayer { translationX = offset.value * density }
}

/** A quick springy "pop" (scale up and settle) each time [trigger] changes to a new positive value. */
fun Modifier.popOn(trigger: Int, peak: Float = 1.12f): Modifier = composed {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        scale.snapTo(0.92f)
        scale.animateTo(peak, tween(110))
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

/** Shrinks slightly while pressed and springs back: makes every tappable card feel physical. */
fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Slides and fades an item in after a delay based on its [index], so lists build up one by one. */
fun Modifier.staggeredEntrance(index: Int, stepMillis: Long = 55L): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * stepMillis)
        progress.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow))
    }
    graphicsLayer {
        alpha = progress.value.coerceIn(0f, 1f)
        translationY = (1f - progress.value) * 48f * density
    }
}

/**
 * Drops an item in from above while it fades in: it starts invisible and higher up, fades in over [fadeMillis]
 * and falls into place with a bounce. Items start one after another based on their [index].
 */
fun Modifier.dropInEntrance(
    index: Int,
    stepMillis: Long = 90L,
    dropDp: Float = 90f,
    fadeMillis: Int = 1_000,
): Modifier = composed {
    val drop = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * stepMillis)
        launch { fade.animateTo(1f, tween(fadeMillis, easing = LinearEasing)) }
        drop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow))
    }
    graphicsLayer {
        alpha = fade.value
        translationY = (1f - drop.value) * -dropDp * density
        val scale = 0.9f + 0.1f * drop.value
        scaleX = scale
        scaleY = scale
    }
}
