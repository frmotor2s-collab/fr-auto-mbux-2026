package com.frauto.launcher.radio

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.frauto.launcher.R
import com.frauto.launcher.util.AppFinder
import com.frauto.launcher.util.launchSafely

/**
 * Opens the head unit's FM/AM radio app.
 *
 * Android has no standard "radio" intent, and every head-unit vendor ships its own radio
 * app. So: try well-known radio packages first, then any launchable app whose name looks
 * like a radio (e.g. "Radio", "FM Radio", "Tuner"). Nothing is installed or modified.
 */
object RadioLauncher {

    /** Common radio apps on aftermarket Android head units. Order = priority. */
    private val KNOWN_PACKAGES = listOf(
        "com.android.fmradio",
        "com.caf.fmradio",
        "com.syu.radio",
        "com.microntek.radio",
        "com.ts.radio",
        "com.fyt.radio",
        "com.android.radio",
        "com.hct.radio",
        "com.autochips.fmradio",
        "com.mediatek.fmradio",
        "com.google.android.car.radio",
        "com.android.car.radio",
    )

    private val NAME_PATTERN = Regex("""\b(fm|am)?\s*radio\b|\btuner\b|\bfm\b""", RegexOption.IGNORE_CASE)

    fun open(context: Context) {
        val intent = findRadioIntent(context)
        if (intent == null) {
            Toast.makeText(context, R.string.radio_not_found, Toast.LENGTH_SHORT).show()
            return
        }
        context.launchSafely(intent)
    }

    fun findRadioIntent(context: Context): Intent? =
        AppFinder.find(context, KNOWN_PACKAGES, listOf(NAME_PATTERN))

    /** Pure name check, unit tested. */
    fun isRadioName(label: String): Boolean = NAME_PATTERN.containsMatchIn(label)
}
