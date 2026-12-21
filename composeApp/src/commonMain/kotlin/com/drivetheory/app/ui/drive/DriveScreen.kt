package com.drivetheory.app.ui.drive

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.drive.DriveTimeline
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.resources.Res
import com.drivetheory.app.ui.common.ConfettiBurst
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.QuestionCard
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.popOn
import com.drivetheory.app.ui.common.shakeOn
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.math.roundToInt

@Composable
fun DriveScreen(
    viewModel: DriveViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    Scaffold(
        topBar = {
            com.drivetheory.app.ui.common.AppTopBar(
                title = state.drive?.title?.get(strings.languageCode) ?: strings.drives,
                onBack = onBack,
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            val drive = state.drive
            val timeline = state.timeline
            val country = state.country
            when {
                state.loading -> LoadingBox()
                state.missing || drive == null || timeline == null || country == null -> MessageBox(strings.contentMissing)
                else -> {
                    val signs = rememberSignImages(country, drive.signCodes)
                    if (signs == null) LoadingBox() else DriveContent(state, timeline, country, signs, viewModel, onBack)
                }
            }
            ConfettiBurst(trigger = state.cheerTick)
        }
    }
}

/** The drive's sign pictures, decoded off the main thread before the drive starts. */
@OptIn(ExperimentalResourceApi::class)
@Composable
private fun rememberSignImages(country: Country, codes: Set<String>): Map<String, ImageBitmap>? {
    val images by produceState<Map<String, ImageBitmap>?>(initialValue = null, country, codes) {
        value = withContext(Dispatchers.Default) {
            codes.mapNotNull { code ->
                try {
                    code to Res.readBytes("files/signs/${country.code}/$code.png").decodeToImageBitmap()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // A missing picture is drawn as a blank sign rather than stopping the drive.
                    null
                }
            }.toMap()
        }
    }
    return images
}

@Composable
private fun DriveContent(
    state: DriveUiState,
    timeline: DriveTimeline,
    country: Country,
    signs: Map<String, ImageBitmap>,
    viewModel: DriveViewModel,
    onBack: () -> Unit,
) {
    val renderer = remember(timeline, country) { DriveRenderer(timeline, CountryLook.of(country)) }
    var time by remember { mutableFloatStateOf(viewModel.position) }
    LaunchedEffect(state.jumpTick) { time = viewModel.position }

    // The film's clock: runs while playing, stops exactly at the next cue or at the end.
    LaunchedEffect(state.playing, state.nextCue, state.jumpTick) {
        if (!state.playing) return@LaunchedEffect
        var last = -1L
        while (isActive) {
            val now = withFrameNanos { it }
            if (last < 0L) {
                last = now
                continue
            }
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.1f)
            last = now
            val next = time + dt
            val cueTime = timeline.cueTimes.getOrNull(state.nextCue)
            if (cueTime != null && next >= cueTime) {
                time = cueTime
                viewModel.onCueReached(state.nextCue, cueTime)
                break
            }
            if (next >= timeline.duration) {
                time = timeline.duration
                viewModel.onFinished(time)
                break
            }
            time = next
            viewModel.onTick(next)
        }
    }

    val player: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Scene(state, timeline, renderer, signs, { time }, viewModel)
            ProgressStrip(state, timeline, { time }, viewModel::onSeek)
            Controls(state, viewModel, pauseAt = { time })
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            Row(modifier = Modifier.fillMaxSize()) {
                player(Modifier.weight(1.3f).fillMaxHeight().verticalScroll(rememberScrollState()))
                Panel(state, viewModel, onBack, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                player(Modifier.fillMaxWidth())
                Panel(state, viewModel, onBack, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Scene(
    state: DriveUiState,
    timeline: DriveTimeline,
    renderer: DriveRenderer,
    signs: Map<String, ImageBitmap>,
    time: () -> Float,
    viewModel: DriveViewModel,
) {
    val strings = LocalStrings.current
    val kmh by remember(timeline) { derivedStateOf { timeline.egoKmh(time()).roundToInt() } }
    val stopped = state.cueIndex != null
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clipToBounds()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = !stopped,
            ) {
                if (state.playing) viewModel.onPause(time()) else viewModel.onPlay()
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = strings.driveScene },
        ) {
            renderer.draw(this, time(), signs, frozen = state.cue != null)
        }
        // The speedometer sits on the dashboard.
        Surface(
            color = Color(0xCC0B0D10),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 6.dp),
        ) {
            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp), verticalAlignment = Alignment.Bottom) {
                Text("$kmh", color = Color(0xFF8EF0A8), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(" km/h", color = Color(0xFFB9C2CC), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
        AnimatedVisibility(visible = stopped, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.12f)))
        }
        AnimatedVisibility(
            visible = stopped,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp),
        ) {
            Surface(color = Color(0xFFD32F2F), shape = RoundedCornerShape(50)) {
                Text(
                    text = strings.driveWhatNow,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                )
            }
        }
        val idle = !state.playing && !stopped
        AnimatedVisibility(
            visible = idle,
            enter = scaleIn() + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(shape = CircleShape, color = Color(0xB3000000), modifier = Modifier.size(64.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (state.finished) Icons.Rounded.RestartAlt else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.finished) strings.restart else strings.play,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }
    }
}

/** The drive's progress with a dot per stop: green right, red wrong, white still to come. Tap or drag to jump. */
@Composable
private fun ProgressStrip(state: DriveUiState, timeline: DriveTimeline, time: () -> Float, onSeek: (Float) -> Unit) {
    val quiz = LocalQuizColors.current
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val fill = MaterialTheme.colorScheme.primary
    val pending = MaterialTheme.colorScheme.outline
    val drive = state.drive ?: return
    val cueColours = drive.cues.map { cue ->
        val answers = cue.questions.mapNotNull { state.results[it.id] }
        when {
            answers.isEmpty() -> pending
            answers.all { it } -> quiz.correct
            else -> quiz.wrong
        }
    }
    val seekable = state.cueIndex == null
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .padding(horizontal = 16.dp)
            .pointerInput(seekable, timeline) {
                if (!seekable) return@pointerInput
                detectTapGestures { onSeek(it.x / size.width * timeline.duration) }
            }
            .pointerInput(seekable, timeline) {
                if (!seekable) return@pointerInput
                detectHorizontalDragGestures { change, _ -> onSeek(change.position.x / size.width * timeline.duration) }
            },
    ) {
        val y = size.height / 2f
        val barH = 5.dp.toPx()
        drawRoundRect(track, Offset(0f, y - barH / 2f), Size(size.width, barH), CornerRadius(barH))
        val f = (time() / timeline.duration).coerceIn(0f, 1f)
        drawRoundRect(fill, Offset(0f, y - barH / 2f), Size(size.width * f, barH), CornerRadius(barH))
        timeline.cueTimes.forEachIndexed { i, t ->
            val x = (t / timeline.duration) * size.width
            drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(x, y))
            drawCircle(cueColours.getOrElse(i) { pending }, radius = 4.5.dp.toPx(), center = Offset(x, y))
        }
        drawCircle(fill, radius = 7.dp.toPx(), center = Offset(size.width * f, y))
    }
}

@Composable
private fun Controls(state: DriveUiState, viewModel: DriveViewModel, pauseAt: () -> Float) {
    val strings = LocalStrings.current
    val drive = state.drive ?: return
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = viewModel::onRestart, enabled = state.cueIndex == null) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = strings.restart)
        }
        IconButton(
            onClick = { if (state.playing) viewModel.onPause(pauseAt()) else viewModel.onPlay() },
            enabled = state.cueIndex == null,
        ) {
            Icon(
                imageVector = if (state.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (state.playing) strings.pause else strings.play,
            )
        }
        val shown = state.cueIndex ?: state.nextCue
        Text(
            text = strings.driveStop(minOf(shown + 1, drive.cues.size), drive.cues.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "${state.rightCount}/${state.totalQuestions}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = LocalQuizColors.current.correct,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

@Composable
private fun Panel(state: DriveUiState, viewModel: DriveViewModel, onBack: () -> Unit, modifier: Modifier) {
    val question = state.question
    Box(modifier = modifier) {
        when {
            question != null -> CueQuestion(state, question, viewModel)
            state.finished -> Finished(state, viewModel, onBack)
            else -> Waiting(state)
        }
    }
}

@Composable
private fun Waiting(state: DriveUiState) {
    val strings = LocalStrings.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Text(strings.driveWatch, style = MaterialTheme.typography.titleMedium)
        VSpace(8.dp)
        Text(
            text = state.drive?.description?.get(strings.languageCode).orEmpty(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CueQuestion(state: DriveUiState, question: Question, viewModel: DriveViewModel) {
    val strings = LocalStrings.current
    val cue = state.cue ?: return
    val scroll = rememberScrollState()
    LaunchedEffect(question.id) { scroll.scrollTo(0) }
    LaunchedEffect(state.revealed) {
        if (state.revealed) {
            delay(150)
            scroll.animateScrollTo(scroll.maxValue)
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .shakeOn(state.wrongTick),
        ) {
            if (cue.questions.size > 1) {
                Text(
                    text = strings.questionOf(state.questionIndex + 1, cue.questions.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                VSpace(6.dp)
            }
            QuestionCard(
                question = question,
                language = strings.languageCode,
                selected = state.selected,
                revealed = state.revealed,
                onOptionClick = { index -> viewModel.onOptionClick(question.id, index) },
            )
            AnimatedVisibility(
                visible = state.revealed,
                enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it / 2 } + fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    VSpace(14.dp)
                    Feedback(state, question)
                }
            }
            VSpace(12.dp)
        }
        val showCheck = question.isMultiSelect && !state.revealed
        AnimatedVisibility(visible = state.revealed || showCheck, enter = slideInVertically { it } + fadeIn(), exit = fadeOut()) {
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                val more = state.questionIndex + 1 < cue.questions.size
                Button(
                    onClick = if (showCheck) viewModel::onCheck else viewModel::onContinue,
                    enabled = !showCheck || state.selected.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(52.dp),
                ) {
                    Text(
                        text = when {
                            showCheck -> strings.check
                            more -> strings.next
                            else -> strings.driveOn
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun Feedback(state: DriveUiState, question: Question) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val headline = if (state.lastCorrect) {
        strings.correctCheers[state.cheerTick % strings.correctCheers.size]
    } else {
        strings.wrongNudges[state.wrongTick % strings.wrongNudges.size]
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (state.lastCorrect) quiz.correctContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (state.lastCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = if (state.lastCorrect) quiz.correct else quiz.accent,
                    modifier = Modifier.size(28.dp).popOn(state.cheerTick + state.wrongTick, peak = 1.3f),
                )
                Text(headline, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 10.dp))
            }
            VSpace(8.dp)
            Text(question.explanation[strings.languageCode], style = MaterialTheme.typography.bodyLarge)
            VSpace(6.dp)
            Text(
                text = strings.source(question.source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Finished(state: DriveUiState, viewModel: DriveViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = quiz.accent,
            modifier = Modifier.size(52.dp).popOn(1, peak = 1.3f),
        )
        VSpace(6.dp)
        Text(strings.driveDone, style = MaterialTheme.typography.headlineSmall)
        VSpace(6.dp)
        Text(
            text = strings.driveScore(state.rightCount, state.results.size),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        VSpace(20.dp)
        Button(onClick = viewModel::onRestart, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text(strings.driveAgain) }
        VSpace(8.dp)
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text(strings.backHome) }
    }
}
