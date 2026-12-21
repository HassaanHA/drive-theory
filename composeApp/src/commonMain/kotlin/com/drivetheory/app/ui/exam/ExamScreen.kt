package com.drivetheory.app.ui.exam

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.model.ExamOutcome
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.ui.common.AnimatedCount
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.BankImage
import com.drivetheory.app.ui.common.ConfettiRain
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.ProgressRing
import com.drivetheory.app.ui.common.QuestionCounter
import com.drivetheory.app.ui.common.QuestionCard
import com.drivetheory.app.ui.common.SmoothProgressBar
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.popOn
import com.drivetheory.app.ui.common.shakeOn
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ExamScreen(
    viewModel: ExamViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    var confirmSubmit by rememberSaveable { mutableStateOf(false) }
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val running = state.phase == ExamPhase.RUNNING

    // A dialog left open when the test ends (e.g. time ran out) must not reappear in the next test.
    LaunchedEffect(running) {
        if (!running) {
            confirmSubmit = false
            confirmLeave = false
        }
    }

    // Leaving a running test throws its answers away, so the back button and gesture ask first.
    val requestBack: () -> Unit = {
        if (running) {
            confirmLeave = true
        } else {
            onBack()
        }
    }
    @Suppress("DEPRECATION") // its replacement (NavigationEventHandler) is still changing between alphas
    BackHandler(enabled = running) { confirmLeave = true }

    Scaffold(
        topBar = {
            AppTopBar(
                title = strings.mockExam,
                onBack = requestBack,
                actions = {
                    if (state.phase == ExamPhase.RUNNING) {
                        TextButton(onClick = { confirmSubmit = true }) { Text(strings.submit) }
                    }
                },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            ExamBody(state, viewModel, onBack = onBack, onSubmitRequest = { confirmSubmit = true })
        }
    }

    if (confirmSubmit && state.phase == ExamPhase.RUNNING) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text(strings.submitConfirmTitle) },
            text = { Text(strings.submitConfirmBody(state.unanswered)) },
            confirmButton = {
                Button(onClick = {
                    confirmSubmit = false
                    viewModel.onSubmit()
                }) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text(strings.cancel) } },
        )
    }

    if (confirmLeave && running) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(strings.leaveExamTitle) },
            text = { Text(strings.leaveExamBody) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    onBack()
                }) { Text(strings.leaveExam) }
            },
            dismissButton = { Button(onClick = { confirmLeave = false }) { Text(strings.cancel) } },
        )
    }
}

@Composable
private fun ExamBody(
    state: ExamUiState,
    viewModel: ExamViewModel,
    onBack: () -> Unit,
    onSubmitRequest: () -> Unit,
) {
    val strings = LocalStrings.current
    when (state.phase) {
        ExamPhase.LOADING -> LoadingBox()
        ExamPhase.MISSING -> MessageBox(strings.contentMissing)
        ExamPhase.INTRO -> ExamIntro(state, onStart = viewModel::onStart)
        ExamPhase.RUNNING -> ExamRunning(state, viewModel, onSubmitRequest)
        ExamPhase.RESULT -> ExamResult(state, onRetake = viewModel::onRetake, onBack = onBack)
    }
}

@Composable
private fun ExamIntro(state: ExamUiState, onStart: () -> Unit) {
    val strings = LocalStrings.current
    val rules = state.rules ?: return
    val float = rememberInfiniteTransition(label = "introFloat")
    val bob by float.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "bob",
    )
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(120.dp).graphicsLayer { translationY = bob * density },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp),
                )
            }
        }
        VSpace(24.dp)
        Text(strings.examIntroTitle, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.staggeredEntrance(0))
        VSpace(12.dp)
        Text(
            text = rules.maxErrorPoints?.let { strings.examIntroBodyPoints(state.questions.size, rules.minutes, it) }
                ?: strings.examIntroBody(state.questions.size, rules.minutes, rules.passMark),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.staggeredEntrance(1),
        )
        VSpace(32.dp)
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(56.dp).staggeredEntrance(2),
        ) {
            Text(strings.startExam, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun ExamRunning(state: ExamUiState, viewModel: ExamViewModel, onSubmitRequest: () -> Unit) {
    val strings = LocalStrings.current
    val question = state.current ?: return
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QuestionCounter(state.index, state.questions.size, Modifier.weight(1f))
                TimerChip(state.secondsLeft)
            }
            VSpace(8.dp)
            SmoothProgressBar(
                fraction = (state.questions.size - state.unanswered).toFloat() / state.questions.size,
                modifier = Modifier.fillMaxWidth(),
            )
            VSpace(10.dp)
            QuestionStrip(state, onGoTo = viewModel::onGoTo)
        }
        AnimatedContent(
            targetState = question,
            contentKey = { it.id },
            transitionSpec = {
                val forward = targetState.id != initialState.id &&
                    state.questions.indexOf(targetState) > state.questions.indexOf(initialState)
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(300)) { dir * it / 3 } + fadeIn(tween(300))) togetherWith
                    (slideOutHorizontally(tween(240)) { -dir * it / 3 } + fadeOut(tween(200)))
            },
            label = "examQuestion",
            modifier = Modifier.weight(1f),
        ) { shown ->
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                // A test scored in error points shows what each question is worth, as the real one does.
                shown.points?.let { points ->
                    Text(
                        text = strings.questionPoints(points),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    VSpace(8.dp)
                }
                QuestionCard(
                    question = shown,
                    language = strings.languageCode,
                    selected = state.answers[shown.id].orEmpty(),
                    revealed = false,
                    onOptionClick = { index -> viewModel.onOptionClick(shown.id, index) },
                )
                VSpace(24.dp)
            }
        }
        Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = viewModel::onPrevious,
                    enabled = state.index > 0,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) { Text(strings.previous) }
                val isLast = state.index + 1 >= state.questions.size
                Button(
                    // The last question's Submit asks first, like the top-bar Submit: it warns about blanks.
                    onClick = if (isLast) onSubmitRequest else viewModel::onNext,
                    modifier = Modifier.weight(1f).height(52.dp),
                ) { Text(if (isLast) strings.submit else strings.next) }
            }
        }
    }
}

/** The countdown; it turns red and starts pulsing in the last five minutes. */
@Composable
private fun TimerChip(secondsLeft: Int) {
    val strings = LocalStrings.current
    val urgent = secondsLeft <= 5 * 60
    val pulse = rememberInfiniteTransition(label = "timerPulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (urgent) 1.08f else 1f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "timerScale",
    )
    val container by animateColorAsState(
        if (urgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
        label = "timerColor",
    )
    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val time = "$minutes:${seconds.toString().padStart(2, '0')}"
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = strings.timeLeft(time),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

/** Numbered dots: filled when answered, larger for the current one. Tap to jump. */
@Composable
private fun QuestionStrip(state: ExamUiState, onGoTo: (Int) -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.index) {
        listState.animateScrollToItem((state.index - 3).coerceAtLeast(0))
    }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        itemsIndexed(state.questions, key = { _, q -> q.id }) { index, q ->
            val answered = !state.answers[q.id].isNullOrEmpty()
            val isCurrent = index == state.index
            val size by animateDpAsState(if (isCurrent) 34.dp else 28.dp, label = "dotSize")
            val color by animateColorAsState(
                when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    answered -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                label = "dotColor",
            )
            Surface(
                shape = CircleShape,
                color = color,
                modifier = Modifier
                    .popOn(if (answered) 1 else 0, peak = 1.3f)
                    .size(size)
                    .clip(CircleShape)
                    .clickable { onGoTo(index) },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamResult(
    state: ExamUiState,
    onRetake: () -> Unit,
    onBack: () -> Unit,
) {
    val outcome = state.outcome ?: return
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val wrongQuestions = remember(outcome) {
        val ids = outcome.wrongQuestionIds.toSet()
        state.questions.filter { it.id in ids }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "header") { ResultHeader(outcome, state.timeUp) }
            item(key = "actions") {
                Column {
                    Button(onClick = onRetake, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(strings.startExam) }
                    VSpace(8.dp)
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(strings.backHome) }
                    VSpace(16.dp)
                    if (wrongQuestions.isNotEmpty()) {
                        Text(strings.reviewMistakes, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            itemsIndexed(wrongQuestions, key = { _, q -> q.id }) { index, q ->
                ReviewCard(q, state.answers[q.id].orEmpty(), modifier = Modifier.staggeredEntrance(index.coerceAtMost(8)))
            }
        }
        ConfettiRain(trigger = if (outcome.passed) 1 else 0)
    }
}

@Composable
private fun ResultHeader(outcome: ExamOutcome, timeUp: Boolean) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val fraction = if (outcome.total == 0) 0f else outcome.score.toFloat() / outcome.total
    Column(
        modifier = Modifier.fillMaxWidth().shakeOn(if (outcome.passed) 0 else 1),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (timeUp) {
            Text(strings.timeUp, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            VSpace(8.dp)
        }
        ProgressRing(
            fraction = fraction,
            size = 190.dp,
            stroke = 18.dp,
            color = if (outcome.passed) quiz.correct else quiz.wrong,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedCount(value = outcome.score, style = MaterialTheme.typography.displaySmall)
                Text("/ ${outcome.total}", style = MaterialTheme.typography.titleMedium)
            }
        }
        VSpace(16.dp)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.popOn(1, peak = 1.15f)) {
            Icon(
                imageVector = if (outcome.passed) Icons.Rounded.EmojiEvents else Icons.AutoMirrored.Rounded.TrendingUp,
                contentDescription = null,
                tint = if (outcome.passed) quiz.accent else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = if (outcome.passed) strings.passed else strings.failed,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        VSpace(6.dp)
        Text(
            text = outcome.errorPoints?.let { strings.examErrorPoints(it, outcome.maxErrorPoints ?: 0) }
                ?: strings.examScore(outcome.score, outcome.total, outcome.passMark),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        VSpace(20.dp)
    }
}

@Composable
private fun ReviewCard(question: Question, picked: Set<Int>, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val lang = strings.languageCode
    fun optionLabel(index: Int): String {
        val option = question.options[index]
        return if (option.image != null) "${('A' + index)}" else option.text[lang]
    }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                question.image?.let {
                    BankImage(it, contentDescription = null, modifier = Modifier.size(64.dp).padding(end = 12.dp))
                }
                Text(question.text[lang], style = MaterialTheme.typography.titleMedium)
            }
            if (question.hasImageOptions) {
                VSpace(8.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (question.correct + picked).sorted().forEach { index ->
                        val frame = if (index in question.correct) quiz.correct else quiz.wrong
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            BankImage(
                                question.options[index].image.orEmpty(),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(56.dp)
                                    .border(2.dp, frame, MaterialTheme.shapes.small)
                                    .padding(4.dp),
                            )
                            Text(optionLabel(index), style = MaterialTheme.typography.labelMedium, color = frame)
                        }
                    }
                }
            }
            VSpace(8.dp)
            Text(
                text = "${strings.yourAnswer}: " + if (picked.isEmpty()) strings.notAnswered else picked.sorted().joinToString { optionLabel(it) },
                color = quiz.wrong,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "${strings.rightAnswer}: " + question.correct.sorted().joinToString { optionLabel(it) },
                color = quiz.correct,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            VSpace(6.dp)
            Text(question.explanation[lang], style = MaterialTheme.typography.bodyMedium)
            Text(
                text = strings.source(question.source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
