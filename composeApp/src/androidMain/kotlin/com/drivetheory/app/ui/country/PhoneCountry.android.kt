package com.drivetheory.app.ui.country

import android.content.Context
import android.telephony.TelephonyManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
actual fun rememberPhoneCountryCodes(): List<String> {
    val context = LocalContext.current
    return remember(context) {
        // Neither call needs a permission. runCatching: some phones without telephony throw instead of returning null.
        val telephony = runCatching { context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager }.getOrNull()
        cleanCountryCodes(
            listOf(
                runCatching { telephony?.simCountryIso }.getOrNull(),
                runCatching { telephony?.networkCountryIso }.getOrNull(),
                Locale.getDefault().country,
            ),
        )
    }
}
