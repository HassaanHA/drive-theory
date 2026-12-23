package com.drivetheory.app.ui.country

import androidx.compose.runtime.Composable

/**
 * The countries the phone points to, best guess first, as lower-case ISO 3166 codes ("dk", "se", ...). Read from the
 * phone's own settings only: no location permission, nothing leaves the phone. Empty when the phone says nothing.
 * Android: the SIM card's country, then the mobile network's, then the region in the phone's settings.
 * iOS: the region in the phone's settings (iOS no longer tells apps the SIM's country).
 */
@Composable
expect fun rememberPhoneCountryCodes(): List<String>

/** Keeps the two-letter codes only, lower case, without repeats. */
internal fun cleanCountryCodes(raw: List<String?>): List<String> =
    raw.mapNotNull { it?.trim()?.lowercase() }.filter { it.length == 2 && it.all(Char::isLetter) }.distinct()
