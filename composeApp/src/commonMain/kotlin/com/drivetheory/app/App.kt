package com.drivetheory.app

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.ThemeMode
import com.drivetheory.app.ui.common.LanguageControl
import com.drivetheory.app.ui.common.LocalLanguageControl
import com.drivetheory.app.ui.navigation.AppNavHost
import com.drivetheory.app.ui.root.RootViewModel
import com.drivetheory.app.ui.strings.LocalStrings
import com.drivetheory.app.ui.strings.stringsFor
import com.drivetheory.app.ui.theme.DriveTheoryTheme
import com.drivetheory.app.ui.theme.SystemBarsStyle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    val rootViewModel = koinViewModel<RootViewModel>()
    val settings by rootViewModel.settings.collectAsStateWithLifecycle()

    // Before the settings are read the phone's setting is used, so nothing flashes for most members.
    val theme = settings?.theme ?: ThemeMode.SYSTEM
    val dark = when (theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBarsStyle(dark = dark, followSystem = theme == ThemeMode.SYSTEM)
    DriveTheoryTheme(dark = dark) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // Wait for the stored settings once, so the country picker never flashes for a returning member.
            val loaded = settings
            if (loaded != null) {
                // Before a country is picked every language is offered; after, its own language and English.
                val available = loaded.country?.languages
                    ?: (Country.entries.map { it.nativeLanguage } + Country.ENGLISH)
                val control = remember(loaded.language, available) {
                    LanguageControl(current = loaded.language, available = available, onSelect = rootViewModel::onLanguage)
                }
                CompositionLocalProvider(
                    LocalStrings provides stringsFor(loaded.language),
                    LocalLanguageControl provides control,
                ) {
                    val navController = rememberNavController()
                    // Decided once, from the first stored settings: picking a country later must not rebuild the graph.
                    val startAtHome = remember { loaded.country != null }
                    AppNavHost(
                        navController = navController,
                        startAtHome = startAtHome,
                        onCountry = rootViewModel::onCountry,
                    )
                }
            }
        }
    }
}
