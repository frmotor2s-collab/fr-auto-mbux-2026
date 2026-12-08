package com.frauto.launcher.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.frauto.launcher.R
import com.frauto.launcher.databinding.LayoutNavQuickBinding
import com.frauto.launcher.util.launchSafely

/**
 * Navigation shortcuts built on the standard `geo:` URI, so they work with whichever
 * maps app is installed on the head unit (the system shows a chooser if there are several).
 */
object NavigationShortcuts {

    fun openMaps(context: Context) {
        context.launchSafely(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")))
    }

    fun searchNearby(context: Context, query: String) {
        val uri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
        context.launchSafely(Intent(Intent.ACTION_VIEW, uri))
    }

    fun bind(binding: LayoutNavQuickBinding, context: Context) {
        binding.fuel.setOnClickListener { searchNearby(context, context.getString(R.string.nav_query_fuel)) }
        binding.parking.setOnClickListener { searchNearby(context, context.getString(R.string.nav_query_parking)) }
        binding.food.setOnClickListener { searchNearby(context, context.getString(R.string.nav_query_food)) }
        binding.charging.setOnClickListener { searchNearby(context, context.getString(R.string.nav_query_charging)) }
    }
}
