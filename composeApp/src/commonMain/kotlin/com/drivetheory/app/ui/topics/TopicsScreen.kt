package com.drivetheory.app.ui.topics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CarCrash
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.EditRoad
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Merge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.model.ProgressOverview
import com.drivetheory.app.domain.model.TopicProgress
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.SmoothProgressBar
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.home.HomeViewModel
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.theme.LocalQuizColors

@Composable
fun TopicsScreen(
    viewModel: HomeViewModel,
    onTopic: (String) -> Unit,
    onBack: () -> Unit,
) {
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    Scaffold(topBar = { AppTopBar(title = LocalStrings.current.topics, onBack = onBack) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            TopicsBody(overview, onTopic)
        }
    }
}

@Composable
private fun TopicsBody(overview: ResultState<ProgressOverview>, onTopic: (String) -> Unit) {
    when (overview) {
        is ResultState.Loading -> LoadingBox()
        is ResultState.Error -> MessageBox(LocalStrings.current.contentMissing)
        is ResultState.Success -> TopicList(overview.data.topics, onTopic)
    }
}

@Composable
private fun TopicList(topics: List<TopicProgress>, onTopic: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(topics, key = { _, t -> t.category.key }) { index, topic ->
            TopicRow(topic, onClick = { onTopic(topic.category.key) }, modifier = Modifier.staggeredEntrance(index))
        }
    }
}

@Composable
private fun TopicRow(topic: TopicProgress, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val quiz = LocalQuizColors.current
    val fraction = if (topic.total == 0) 0f else topic.lastCorrect.toFloat() / topic.total
    PressableSurface(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = topicIcon(topic.category.key),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Column(modifier = Modifier.padding(start = 14.dp).weight(1f)) {
                Text(topic.category.name[strings.languageCode], style = MaterialTheme.typography.titleMedium)
                Text(
                    text = strings.topicProgress(topic.lastCorrect, topic.total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                VSpace(8.dp)
                SmoothProgressBar(
                    fraction = fraction,
                    color = if (fraction >= 0.8f) quiz.correct else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun topicIcon(key: String): ImageVector = when (key) {
    "signs" -> Icons.Rounded.Traffic
    "right_of_way" -> Icons.Rounded.Merge
    "vulnerable" -> Icons.AutoMirrored.Rounded.DirectionsWalk
    "speed" -> Icons.Rounded.Speed
    "placement" -> Icons.Rounded.SwapHoriz
    "parking" -> Icons.Rounded.LocalParking
    "motorway" -> Icons.Rounded.AddRoad
    "lights" -> Icons.Rounded.Highlight
    "rail" -> Icons.Rounded.Train
    "alcohol" -> Icons.Rounded.LocalBar
    "vehicle" -> Icons.Rounded.DirectionsCar
    "safety" -> Icons.Rounded.HealthAndSafety
    "winter" -> Icons.Rounded.AcUnit
    "hazard" -> Icons.Rounded.Visibility
    "environment" -> Icons.Rounded.Eco
    "licence" -> Icons.Rounded.Badge
    "accidents" -> Icons.Rounded.CarCrash
    "markings" -> Icons.Rounded.EditRoad
    else -> Icons.Rounded.Quiz
}
