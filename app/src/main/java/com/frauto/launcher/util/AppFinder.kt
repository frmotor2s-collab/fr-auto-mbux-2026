package com.frauto.launcher.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build

/**
 * Finds an installed app to open for a feature that has no standard Android intent
 * (radio, CarPlay, Android Auto): known package names first, then app names, in order.
 */
object AppFinder {

    fun find(
        context: Context,
        knownPackages: List<String>,
        namePatterns: List<Regex>,
        excludedPackages: Set<String> = emptySet(),
    ): Intent? {
        val pm = context.packageManager
        knownPackages.firstNotNullOfOrNull { pm.getLaunchIntentForPackage(it) }?.let { return it }

        val apps = launchableApps(context)
            .filter { it.activityInfo.packageName != context.packageName }
            .filter { it.activityInfo.packageName !in excludedPackages }
            .map { it to it.loadLabel(pm).toString() }

        for (pattern in namePatterns) {
            val match = apps.firstOrNull { (_, label) -> pattern.containsMatchIn(label) } ?: continue
            val info = match.first.activityInfo
            return Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(info.packageName, info.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        return null
    }

    private fun launchableApps(context: Context): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }
}
