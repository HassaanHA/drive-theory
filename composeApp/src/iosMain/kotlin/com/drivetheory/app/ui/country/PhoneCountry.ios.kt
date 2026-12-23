package com.drivetheory.app.ui.country

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleCountryCode
import platform.Foundation.currentLocale

@Composable
actual fun rememberPhoneCountryCodes(): List<String> = remember {
    cleanCountryCodes(listOf(NSLocale.currentLocale.objectForKey(NSLocaleCountryCode) as? String))
}
