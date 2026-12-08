package com.frauto.launcher.theme

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import java.util.Calendar

/**
 * Stores the user's [ThemeMode] and applies it through AppCompat's DayNight mechanism.
 * AppCompat recreates visible activities automatically when the effective mode changes.
 */
class ThemeManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var mode: ThemeMode
        get() = ThemeMode.fromName(prefs.getString(KEY_MODE, null))
        set(value) {
            prefs.edit().putString(KEY_MODE, value.name).apply()
            apply()
        }

    /** Re-evaluates the mode (call on start and every minute for [ThemeMode.AUTO_TIME]). */
    fun apply(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        val target = when (DayNightSchedule.resolveNight(mode, hour)) {
            true -> AppCompatDelegate.MODE_NIGHT_YES
            false -> AppCompatDelegate.MODE_NIGHT_NO
            null -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != target) {
            AppCompatDelegate.setDefaultNightMode(target)
        }
    }

    /** True if the night palette is what is currently shown. */
    fun isNightActive(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    /** Quick dock toggle: switch to the opposite of what is on screen, as a fixed mode. */
    fun toggle(context: Context) {
        mode = if (isNightActive(context)) ThemeMode.DAY else ThemeMode.NIGHT
    }

    private companion object {
        const val PREFS = "fr_theme"
        const val KEY_MODE = "mode"
    }
}
