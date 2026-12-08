package com.frauto.launcher.wallpaper

import android.content.Context
import android.net.Uri

enum class WallpaperMode {
    /** Built-in FR AUTO artwork. */
    DEFAULT,

    /** An image the user picked; the URI permission is persisted. */
    CUSTOM,

    /** Plain background, no image. */
    NONE,
}

/** Remembers the home-screen wallpaper choice. */
class WallpaperStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var mode: WallpaperMode
        get() = WallpaperMode.values().firstOrNull { it.name == prefs.getString(KEY_MODE, null) }
            ?: WallpaperMode.DEFAULT
        set(value) = prefs.edit().putString(KEY_MODE, value.name).apply()

    var customUri: Uri?
        get() = prefs.getString(KEY_URI, null)?.let(Uri::parse)
        set(value) = prefs.edit().putString(KEY_URI, value?.toString()).apply()

    private companion object {
        const val PREFS = "fr_wallpaper"
        const val KEY_MODE = "mode"
        const val KEY_URI = "uri"
    }
}
