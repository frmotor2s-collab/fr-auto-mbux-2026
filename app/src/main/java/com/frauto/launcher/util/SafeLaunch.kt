package com.frauto.launcher.util

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.frauto.launcher.R

/**
 * Starts [intent] without crashing when no app can handle it — head units often ship
 * without maps, music or some Settings pages.
 */
fun Context.launchSafely(intent: Intent): Boolean {
    if (this !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show()
        false
    } catch (e: SecurityException) {
        Toast.makeText(this, R.string.error_no_app, Toast.LENGTH_SHORT).show()
        false
    }
}

/** Tries each intent in order until one starts. */
fun Context.launchFirstAvailable(vararg intents: Intent): Boolean {
    for ((i, intent) in intents.withIndex()) {
        if (this !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
            return true
        } catch (e: ActivityNotFoundException) {
            if (i == intents.lastIndex) return launchSafely(intent)
        } catch (e: SecurityException) {
            if (i == intents.lastIndex) return launchSafely(intent)
        }
    }
    return false
}
