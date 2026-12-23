package com.drivetheory.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.usecase.practice.GetPracticeQuestionsUseCase
import com.drivetheory.app.ui.common.AnimatedCount
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.ProgressRing
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.dropInEntrance
import com.drivetheory.app.ui.common.pressScale
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors

data class HomeActions(
    val onTopics: () -> Unit,
    val onExam: () -> Unit,
    val onDrives: () -> Unit,
    val onMistakes: () -> Unit,
    val onQuick: () -> Unit,
    val onSigns: () -> Unit,
    val onGuide: () -> Unit,
    val onSettings: () -> Unit,
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    actions: HomeActions,
) {
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val daysToTest by viewModel.daysToTest.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    Scaffold(
        topBar = {
            AppTopBar(
                title = strings.appName,
                onBack = null,
                actions = { SettingsBadge(onClick = actions.onSettings, contentDescription = strings.settings) },
                showLanguageToggle = false,
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            HomeBody(overview, daysToTest, actions)
        }
    }
}

@Composable
private fun HomeBody(overview: ResultState<ProgressOverview>, daysToTest: Int?, actions: HomeActions) {
    when (overview) {
        is ResultState.Loading -> LoadingBox()
        is ResultState.Error -> MessageBox(LocalStrings.current.contentMissing)
        is ResultState.Success -> HomeContent(overview.data, daysToTest, actions)
    }
}

@Composable
private fun HomeContent(data: ProgressOverview, daysToTest: Int?, actions: HomeActions) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    // Tile sizes are chosen so the two columns interleave (tall, short, tall…) instead of lining up.
    val tiles = listOf(
        HomeCard(strings.practiceByTopic, strings.practiceByTopicBody, Icons.AutoMirrored.Rounded.MenuBook, scheme.primaryContainer, scheme.onPrimaryContainer, actions.onTopics, TileSize.Tall),
        HomeCard(strings.drives, strings.drivesBody, Icons.Rounded.DirectionsCar, scheme.tertiaryContainer, scheme.onTertiaryContainer, actions.onDrives, TileSize.Short),
        HomeCard(strings.mockExam, data.exam.maxErrorPoints?.let { strings.mockExamBodyPoints(data.exam.questions, it) } ?: strings.mockExamBody(data.exam.questions, data.exam.minutes, data.exam.passMark), Icons.Rounded.Timer, scheme.secondaryContainer, scheme.onSecondaryContainer, actions.onExam, TileSize.Tall),
        HomeCard(strings.quickPractice, strings.quickPracticeBody(GetPracticeQuestionsUseCase.QUICK_SIZE), Icons.Rounded.Bolt, scheme.tertiaryContainer, scheme.onTertiaryContainer, actions.onQuick, TileSize.Short),
        HomeCard(strings.myMistakes, strings.myMistakesBody(data.mistakes), Icons.Rounded.Replay, scheme.errorContainer, scheme.onErrorContainer, actions.onMistakes, TileSize.Short),
        HomeCard(strings.roadSigns, strings.roadSignsBody, Icons.Rounded.Traffic, scheme.surfaceContainerHigh, scheme.onSurface, actions.onSigns, TileSize.Tall),
    )
    val guide = HomeCard(strings.licenceSteps, strings.licenceStepsBody, Icons.Rounded.School, scheme.surfaceContainerHigh, scheme.onSurface, actions.onGuide, TileSize.Short)
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "hero", span = StaggeredGridItemSpan.FullLine) { ProgressHero(data, daysToTest, Modifier.dropInEntrance(0)) }
        tiles.forEachIndexed { index, card ->
            item(key = card.title) { TileCard(card, Modifier.dropInEntrance(index + 1)) }
        }
        item(key = guide.title, span = StaggeredGridItemSpan.FullLine) { ActionCard(guide, Modifier.dropInEntrance(tiles.size + 1)) }
    }
}

private enum class TileSize(val minHeight: Dp) { Tall(196.dp), Short(136.dp) }

private data class HomeCard(
    val title: String,
    val body: String,
    val icon: ImageVector,
    val container: Color,
    val content: Color,
    val onClick: () -> Unit,
    val size: TileSize = TileSize.Short,
)

@Composable
private fun ProgressHero(data: ProgressOverview, daysToTest: Int?, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val readiness = data.readiness
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.homeGreeting,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                VSpace(10.dp)
                Text(
                    text = strings.answeredOf(data.answered, data.totalQuestions),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
                if (data.mistakes > 0) {
                    Text(
                        text = strings.mistakesCount(data.mistakes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                    )
                }
                val last = data.lastExam
                Text(
                    text = if (last == null) strings.noExamYet else strings.lastExam(last.score, last.total, last.passed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
                if (daysToTest != null) {
                    VSpace(8.dp)
                    Text(
                        text = strings.daysToTest(daysToTest),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            ProgressRing(
                fraction = readiness,
                size = 104.dp,
                stroke = 11.dp,
                color = quiz.accent,
                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedCount(
                        value = (readiness * 100).toInt(),
                        suffix = "%",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = strings.readyMeterLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionCard(card: HomeCard, modifier: Modifier = Modifier) {
    val wiggle = rememberInfiniteTransition(label = "iconWiggle")
    val rotation by wiggle.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "iconRotation",
    )
    PressableSurface(
        onClick = card.onClick,
        color = card.container,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = card.content.copy(alpha = 0.1f), modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = card.icon,
                        contentDescription = null,
                        tint = card.content,
                        modifier = Modifier.size(28.dp).graphicsLayer { rotationZ = rotation },
                    )
                }
            }
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(card.title, style = MaterialTheme.typography.titleMedium, color = card.content, fontWeight = FontWeight.Bold)
                Text(card.body, style = MaterialTheme.typography.bodyMedium, color = card.content.copy(alpha = 0.85f))
            }
        }
    }
}

/** A grid tile: icon on top, title and text at the bottom; tall tiles carry a large faded icon as decoration. */
@Composable
private fun TileCard(card: HomeCard, modifier: Modifier = Modifier) {
    val wiggle = rememberInfiniteTransition(label = "tileWiggle")
    val rotation by wiggle.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "tileRotation",
    )
    val tall = card.size == TileSize.Tall
    PressableSurface(
        onClick = card.onClick,
        color = card.container,
        shape = MaterialTheme.shapes.extraLarge,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box {
            if (tall) {
                Icon(
                    imageVector = card.icon,
                    contentDescription = null,
                    tint = card.content.copy(alpha = 0.07f),
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = 18.dp, y = 18.dp).size(112.dp),
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = card.size.minHeight).padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(shape = CircleShape, color = card.content.copy(alpha = 0.1f), modifier = Modifier.size(if (tall) 52.dp else 44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = card.icon,
                            contentDescription = null,
                            tint = card.content,
                            modifier = Modifier.size(if (tall) 28.dp else 24.dp).graphicsLayer { rotationZ = rotation },
                        )
                    }
                }
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = card.title,
                        style = if (tall) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                        color = card.content,
                        fontWeight = FontWeight.Bold,
                    )
                    VSpace(4.dp)
                    Text(
                        text = card.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = card.content.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

/** The settings button: a gradient badge with a sliders icon that spins in when Home opens and squeezes when pressed. */
@Composable
private fun SettingsBadge(onClick: () -> Unit, contentDescription: String) {
    val scheme = MaterialTheme.colorScheme
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        interactionSource = interaction,
        modifier = Modifier
            .padding(end = 12.dp)
            .size(42.dp)
            .pressScale(interaction)
            .graphicsLayer {
                val p = entrance.value
                scaleX = p
                scaleY = p
                rotationZ = (1f - p) * -180f
            },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.clip(CircleShape).background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary))),
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = contentDescription, tint = scheme.onPrimary, modifier = Modifier.size(22.dp))
        }
    }
}
