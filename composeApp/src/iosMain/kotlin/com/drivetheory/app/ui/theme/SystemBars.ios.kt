package com.drivetheory.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.coroutines.delay
import platform.UIKit.UIUserInterfaceStyle

@Composable
actual fun SystemBarsStyle(dark: Boolean, followSystem: Boolean) {
    val controller = LocalUIViewController.current
    LaunchedEffect(controller, dark, followSystem) {
        val style = if (followSystem) {
            UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        } else if (dark) {
            UIUserInterfaceStyle.UIUserInterfaceStyleDark
        } else {
            UIUserInterfaceStyle.UIUserInterfaceStyleLight
        }
        // The status bar follows the window's style (the app sits inside a SwiftUI window). On the very first frame
        // the view may not be in its window yet: wait a moment for it instead of missing the start-up choice.
        var window = controller.view.window
        var tries = 0
        while (window == null && tries < WINDOW_TRIES) {
            delay(WINDOW_WAIT_MILLIS)
            window = controller.view.window
            tries++
        }
        window?.overrideUserInterfaceStyle = style
    }
}

private const val WINDOW_TRIES = 20
private const val WINDOW_WAIT_MILLIS = 50L
