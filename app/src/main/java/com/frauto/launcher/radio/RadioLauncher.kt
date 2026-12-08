package com.frauto.launcher.radio

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import com.frauto.launcher.R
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

    fun findRadioIntent(context: Context): Intent? {
        val pm = context.packageManager
        KNOWN_PACKAGES.firstNotNullOfOrNull { pm.getLaunchIntentForPackage(it) }?.let { return it }

        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcher, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcher, 0)
        }
        val match = apps
            .filter { it.activityInfo.packageName != context.packageName }
            .firstOrNull { isRadioName(it.loadLabel(pm).toString()) }
            ?: return null
        return Intent(launcher)
            .setClassName(match.activityInfo.packageName, match.activityInfo.name)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    }

    /** Pure name check, unit tested. */
    fun isRadioName(label: String): Boolean = NAME_PATTERN.containsMatchIn(label)
}
