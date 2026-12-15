package com.drivetheory.app.ui.practice

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.domain.model.Question
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.ConfettiBurst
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
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors
import kotlinx.coroutines.delay

@Composable
fun PracticeScreen(
    viewModel: PracticeViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    val title = state.topicName?.get(strings.languageCode) ?: practiceTitle(state.kind)
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.wrongTick) {
        if (state.wrongTick > 0) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    var streakParties by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.streak) {
        if (state.streak >= STREAK_PARTY && state.streak % STREAK_PARTY == 0) streakParties++
    }

    Scaffold(
        topBar = { AppTopBar(title = title, onBack = onBack) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            PracticeBody(state, viewModel, onBack)
            ConfettiBurst(trigger = state.cheerTick)
            ConfettiRain(trigger = streakParties)
        }
    }
}

@Composable
private fun practiceTitle(kind: PracticeKind): String {
    val strings = LocalStrings.current
    return when (kind) {
        PracticeKind.MISTAKES -> strings.myMistakes
        PracticeKind.QUICK -> strings.quickPractice
        PracticeKind.TOPIC -> strings.practiceByTopic
    }
}

@Composable
private fun PracticeBody(
    state: PracticeUiState,
    viewModel: PracticeViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val current = state.current
    if (state.loading) {
        LoadingBox()
    } else if (state.missing) {
        MessageBox(strings.contentMissing)
    } else if (state.questions.isEmpty()) {
        MessageBox(if (state.kind == PracticeKind.MISTAKES) strings.noMistakes else strings.noQuestions) {
            Button(onClick = onBack) { Text(strings.backHome) }
        }
    } else if (state.finished || current == null) {
        SessionDone(state, onRestart = viewModel::onRestart, onBack = onBack)
    } else {
        QuestionStep(state, current, viewModel)
    }
}

@Composable
private fun QuestionStep(
    state: PracticeUiState,
    question: Question,
    viewModel: PracticeViewModel,
) {
    val strings = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                QuestionCounter(state.index, state.questions.size, Modifier.weight(1f))
                StreakChip(state.streak)
            }
            VSpace(8.dp)
            SmoothProgressBar(
                fraction = (state.index + if (state.revealed) 1 else 0).toFloat() / state.questions.size,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        // Material shared-axis motion: the next question slides in from the right as the old one leaves left.
        AnimatedContent(
            targetState = question,
            contentKey = { it.id },
            transitionSpec = {
                (slideInHorizontally(tween(320)) { it / 3 } + fadeIn(tween(320))) togetherWith
                    (slideOutHorizontally(tween(260)) { -it / 3 } + fadeOut(tween(200)))
            },
            label = "questionSwap",
            modifier = Modifier.weight(1f),
        ) { shown ->
            // The live answer belongs to the current question only. The outgoing one keeps the answer it had while it
            // slides away, instead of being drawn with the next question's (empty) state.
            val answer = remember(shown.id) { ShownAnswer() }
            if (shown.id == question.id) {
                answer.selected = state.selected
                answer.revealed = state.revealed
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
                    .shakeOn(state.wrongTick),
            ) {
                QuestionCard(
                    question = shown,
                    language = strings.languageCode,
                    selected = answer.selected,
                    revealed = answer.revealed,
                    onOptionClick = { index -> viewModel.onOptionClick(shown.id, index) },
                )
                VSpace(16.dp)
                AnimatedVisibility(
                    visible = answer.revealed,
                    enter = slideInVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)) { it / 2 } +
                        fadeIn(),
                    exit = fadeOut(),
                ) {
                    // On a phone the panel opens below the fold: scroll it up so the explanation is seen.
                    val requester = remember { BringIntoViewRequester() }
                    LaunchedEffect(Unit) {
                        delay(REVEAL_SCROLL_DELAY_MILLIS)
                        requester.bringIntoView()
                    }
                    FeedbackPanel(state, shown, Modifier.bringIntoViewRequester(requester))
                }
                VSpace(96.dp)
            }
        }
        BottomAction(state, question, viewModel)
    }
}

/** Every this many right answers in a row, confetti rains from the top. */
private const val STREAK_PARTY = 5

/** Lets the answer marking show for a moment before the screen scrolls down to the explanation. */
private const val REVEAL_SCROLL_DELAY_MILLIS = 150L

/** The last answer drawn for one shown question; frozen once that question stops being the current one. */
private class ShownAnswer {
    var selected: Set<Int> = emptySet()
    var revealed: Boolean = false
}

@Composable
private fun StreakChip(streak: Int) {
    val strings = LocalStrings.current
    AnimatedVisibility(
        visible = streak >= 2,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
        exit = fadeOut(),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.popOn(streak, peak = 1.2f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = LocalQuizColors.current.accent,
                    modifier = Modifier.size(18.dp),
                )
                AnimatedContent(
                    targetState = streak,
                    transitionSpec = {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    },
                    label = "streakCount",
                ) { value ->
                    Text(
                        text = strings.streak(value),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackPanel(state: PracticeUiState, question: Question, modifier: Modifier = Modifier) {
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
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (state.lastCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = if (state.lastCorrect) quiz.correct else quiz.accent,
                    modifier = Modifier.size(30.dp).popOn(state.cheerTick + state.wrongTick, peak = 1.3f),
                )
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            VSpace(10.dp)
            Text(
                text = strings.explanation,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = question.explanation[strings.languageCode], style = MaterialTheme.typography.bodyLarge)
            VSpace(8.dp)
            Text(
                text = strings.source(question.source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BottomAction(
    state: PracticeUiState,
    question: Question,
    viewModel: PracticeViewModel,
) {
    val strings = LocalStrings.current
    val isLast = state.index + 1 >= state.questions.size
    val showCheck = question.isMultiSelect && !state.revealed
    AnimatedVisibility(
        visible = state.revealed || showCheck,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = if (showCheck) viewModel::onCheck else viewModel::onNext,
                enabled = !showCheck || state.selected.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(54.dp),
            ) {
                Text(
                    text = if (showCheck) strings.check else if (isLast) strings.finish else strings.next,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun SessionDone(
    state: PracticeUiState,
    onRestart: () -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val fraction = if (state.questions.isEmpty()) 0f else state.correctCount.toFloat() / state.questions.size
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = quiz.accent,
                modifier = Modifier.size(64.dp).popOn(1, peak = 1.3f),
            )
            VSpace(8.dp)
            Text(strings.sessionDone, style = MaterialTheme.typography.headlineMedium)
            VSpace(24.dp)
            ProgressRing(
                fraction = fraction,
                size = 180.dp,
                stroke = 16.dp,
                color = if (fraction >= 0.8f) quiz.correct else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                com.drivetheory.app.ui.common.AnimatedCount(
                    value = (fraction * 100).toInt(),
                    suffix = "%",
                    style = MaterialTheme.typography.displaySmall,
                )
            }
            VSpace(20.dp)
            Text(
                text = strings.sessionScore(state.correctCount, state.questions.size),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            if (state.bestStreak >= 2) {
                VSpace(6.dp)
                Text(
                    text = "🔥 " + strings.streak(state.bestStreak),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            VSpace(28.dp)
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(strings.practiceAgain)
            }
            VSpace(10.dp)
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(strings.backHome)
            }
        }
        ConfettiRain(trigger = if (fraction >= 0.8f) 1 else 0)
    }
}
