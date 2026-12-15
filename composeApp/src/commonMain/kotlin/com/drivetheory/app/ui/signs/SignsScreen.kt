package com.drivetheory.app.ui.signs

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.drivetheory.app.domain.model.SignEntry
import com.drivetheory.app.domain.model.common.ResultState
import com.drivetheory.app.domain.usecase.bank.GetSignsUseCase
import com.drivetheory.app.domain.usecase.settings.ObserveSettingsUseCase
import com.drivetheory.app.ui.common.AppTopBar
import com.drivetheory.app.ui.common.BankImage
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SignsViewModel(
    observeSettings: ObserveSettingsUseCase,
    getSigns: GetSignsUseCase,
) : ViewModel() {

    private val _signs = MutableStateFlow<ResultState<List<SignEntry>>>(ResultState.Loading)
    val signs: StateFlow<ResultState<List<SignEntry>>> = _signs.asStateFlow()

    init {
        viewModelScope.launch {
            val country = observeSettings().first().country
            val result = country?.let { getSigns(it) } ?: Result.failure(IllegalStateException("No country"))
            _signs.value = result.fold(onSuccess = { ResultState.Success(it) }, onFailure = { ResultState.Error(it) })
        }
    }
}

@Composable
fun SignsScreen(
    viewModel: SignsViewModel,
    onQuiz: () -> Unit,
    onBack: () -> Unit,
) {
    val signs by viewModel.signs.collectAsStateWithLifecycle()
    val strings = LocalStrings.current
    Scaffold(
        topBar = { AppTopBar(title = strings.roadSigns, onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onQuiz,
                // The extended FAB hides its text from screen readers: the icon carries the button's label.
                icon = { Icon(Icons.Rounded.Quiz, contentDescription = strings.signQuiz) },
                text = { Text(strings.signQuiz) },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            SignsBody(signs)
        }
    }
}

@Composable
private fun SignsBody(signs: ResultState<List<SignEntry>>) {
    when (signs) {
        is ResultState.Loading -> LoadingBox()
        is ResultState.Error -> MessageBox(LocalStrings.current.contentMissing)
        is ResultState.Success -> SignGrid(signs.data)
    }
}

@Composable
private fun SignGrid(all: List<SignEntry>) {
    val strings = LocalStrings.current
    val lang = strings.languageCode
    var query by rememberSaveable { mutableStateOf("") }
    var openCode by rememberSaveable { mutableStateOf<String?>(null) }
    // Only the signs on screen when the library opens build up one by one. Signs scrolled into view later appear
    // at once: a delayed entrance on every new row made scrolling stutter and showed empty cards.
    var opening by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(OPENING_MILLIS)
        opening = false
    }
    val shown = remember(all, query, lang) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) all else all.filter { it.code.lowercase().contains(q) || it.name[lang].lowercase().contains(q) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text(strings.signsSearchHint) },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(shown, key = { it.code }) { sign ->
                val index = all.indexOf(sign)
                PressableSurface(
                    onClick = { openCode = sign.code },
                    modifier = if (opening) {
                        Modifier.animateItem().staggeredEntrance(index.coerceAtMost(15), stepMillis = 30L)
                    } else {
                        Modifier.animateItem()
                    },
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        BankImage(sign.image, contentDescription = sign.name[lang], modifier = Modifier.fillMaxWidth().aspectRatio(1f))
                        VSpace(6.dp)
                        Text(
                            text = sign.code,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = sign.name[lang],
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
    all.firstOrNull { it.code == openCode }?.let { sign ->
        SignDialog(sign, onDismiss = { openCode = null })
    }
}

@Composable
private fun SignDialog(sign: SignEntry, onDismiss: () -> Unit) {
    val strings = LocalStrings.current
    val lang = strings.languageCode
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
        title = { Text("${sign.code} – ${sign.name[lang]}") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(
                    visible = visible,
                    enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                ) {
                    BankImage(sign.image, contentDescription = null, modifier = Modifier.size(160.dp))
                }
                VSpace(12.dp)
                Text(sign.meaning[lang], style = MaterialTheme.typography.bodyLarge)
                VSpace(4.dp)
                Text(
                    text = strings.imageCredits,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(36.dp),
                )
            }
        },
    )
}

/** How long after opening the sign library new cards still get the build-up entrance. */
private const val OPENING_MILLIS = 900L
