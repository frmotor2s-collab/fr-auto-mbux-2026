package com.frauto.launcher.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.annotation.WorkerThread
import com.frauto.launcher.R

/** Lists launchable apps. Visible on Android 11+ thanks to the `<queries>` manifest entry. */
class AppRepository(private val context: Context) {

    private val styler = IconStyler(
        context.resources,
        context.resources.getDimensionPixelSize(R.dimen.app_icon),
    )

    @WorkerThread
    fun loadLaunchableApps(): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved: List<ResolveInfo> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }

        return resolved
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                AppEntry(
                    label = info.loadLabel(pm).toString(),
                    component = ComponentName(info.activityInfo.packageName, info.activityInfo.name),
                    icon = styler.style(info.loadIcon(pm)),
                )
            }
            .distinctBy { it.component }
            .sortedBy { it.label.lowercase() }
    }
}
