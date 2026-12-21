package com.drivetheory.app.ui.drive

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
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AddRoad
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivetheory.app.domain.model.RoadKind
import com.drivetheory.app.domain.model.Weather
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.LoadingBox
import com.drivetheory.app.ui.common.MessageBox
import com.drivetheory.app.ui.common.PressableSurface
import com.drivetheory.app.ui.common.SmoothProgressBar
import com.drivetheory.app.ui.common.VSpace
import com.drivetheory.app.ui.common.staggeredEntrance
import com.drivetheory.app.ui.strings.LocalStrings

@Composable
fun DrivesScreen(
    viewModel: DrivesViewModel,
    onDrive: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    Scaffold(topBar = { AppTopBar(title = strings.drives, onBack = onBack) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.loading -> LoadingBox()
                state.missing -> MessageBox(strings.contentMissing)
                state.drives.isEmpty() -> MessageBox(strings.noDrives)
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "intro") {
                        Text(
                            text = strings.drivesIntro,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                    itemsIndexed(state.drives, key = { _, it -> it.drive.id }) { index, summary ->
                        DriveCard(summary, Modifier.staggeredEntrance(index + 1)) { onDrive(summary.drive.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriveCard(summary: DriveSummary, modifier: Modifier, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val drive = summary.drive
    val scheme = MaterialTheme.colorScheme
    val icon = when {
        drive.weather == Weather.SNOW -> Icons.Rounded.AcUnit
        drive.roads.any { it.kind == RoadKind.MOTORWAY } -> Icons.Rounded.AddRoad
        drive.roads.any { it.kind == RoadKind.TOWN } -> Icons.Rounded.LocationCity
        drive.roads.any { it.kind == RoadKind.RURAL } -> Icons.Rounded.Park
        else -> Icons.Rounded.DirectionsCar
    }
    PressableSurface(
        onClick = onClick,
        color = scheme.secondaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = scheme.onSecondaryContainer.copy(alpha = 0.1f), modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(28.dp))
                }
            }
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    text = drive.title[strings.languageCode],
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSecondaryContainer,
                )
                Text(
                    text = drive.description[strings.languageCode],
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
                VSpace(6.dp)
                Text(
                    text = strings.driveMeta(summary.minutes, drive.cues.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSecondaryContainer,
                )
                if (summary.questions > 0) {
                    VSpace(6.dp)
                    SmoothProgressBar(
                        fraction = summary.right.toFloat() / summary.questions,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    VSpace(2.dp)
                    Text(
                        text = strings.driveRight(summary.right, summary.questions),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSecondaryContainer.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
