package com.frauto.launcher

import android.app.Application
import com.frauto.launcher.theme.ThemeManager

class LauncherApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Apply the saved day/night choice before any activity inflates.
        ThemeManager(this).apply()
    }
}
