package com.drivetheory.app.ui.guide

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.GuideStep
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.usecase.bank.GetGuideUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.strings.LocalStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GuideViewModel(
    observeSettings: ObserveSettingsUseCase,
    getGuide: GetGuideUseCase,
) : ViewModel() {

    private val _steps = MutableStateFlow<ResultState<List<GuideStep>>>(ResultState.Loading)
    val steps: StateFlow<ResultState<List<GuideStep>>> = _steps.asStateFlow()

    init {
        viewModelScope.launch {
            val country = observeSettings().first().country
            val result = country?.let { getGuide(it) } ?: Result.failure(IllegalStateException("No country"))
            _steps.value = result.fold(onSuccess = { ResultState.Success(it) }, onFailure = { ResultState.Error(it) })
        }
    }
}

@Composable
fun GuideScreen(viewModel: GuideViewModel, onBack: () -> Unit) {
    val steps by viewModel.steps.collectAsStateWithLifecycle()
    Scaffold(topBar = { AppTopBar(title = LocalStrings.current.guideTitle, onBack = onBack) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            GuideBody(steps)
        }
    }
}

@Composable
private fun GuideBody(steps: ResultState<List<GuideStep>>) {
    when (steps) {
        is ResultState.Loading -> LoadingBox()
        is ResultState.Error -> MessageBox(LocalStrings.current.contentMissing)
        is ResultState.Success -> Timeline(steps.data)
    }
}

@Composable
private fun Timeline(steps: List<GuideStep>) {
    val strings = LocalStrings.current
    var expanded by rememberSaveable { mutableStateOf(0) }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp)) {
        item(key = "intro") {
            Text(
                text = strings.guideIntro,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp).staggeredEntrance(0),
            )
        }
        itemsIndexed(steps) { index, step ->
            TimelineStep(
                number = index + 1,
                step = step,
                isLast = index == steps.lastIndex,
                expanded = expanded == index,
                onToggle = { expanded = if (expanded == index) -1 else index },
                modifier = Modifier.staggeredEntrance(index + 1),
            )
        }
    }
}

@Composable
private fun TimelineStep(
    number: Int,
    step: GuideStep,
    isLast: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val lang = strings.languageCode
    val uriHandler = LocalUriHandler.current
    val arrow by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "arrow",
    )
    Row(modifier = modifier.height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(44.dp).fillMaxHeight()) {
            Surface(
                shape = CircleShape,
                color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$number",
                        fontWeight = FontWeight.Bold,
                        color = if (expanded) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                )
            }
        }
        PressableSurface(
            onClick = onToggle,
            modifier = Modifier.weight(1f).padding(start = 8.dp, bottom = 12.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp).animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(step.title[lang], style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.rotate(arrow))
                }
                if (expanded) {
                    VSpace(8.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        step.body(lang).forEach { paragraph ->
                            Text(paragraph, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    step.link?.let { link ->
                        TextButton(onClick = { runCatching { uriHandler.openUri(link) } }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(strings.openOfficialPage, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
