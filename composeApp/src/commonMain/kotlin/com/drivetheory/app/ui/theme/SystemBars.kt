package com.drivetheory.app.ui.theme

import androidx.compose.runtime.Composable

/**
 * Makes the phone's status bar (clock, battery) and navigation bar readable on the app's colours when the member
 * picks light or dark in the app instead of following the phone.
 */
@Composable
expect fun SystemBarsStyle(dark: Boolean, followSystem: Boolean)
