package com.frauto.launcher.navigation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.frauto.launcher.R
import com.frauto.launcher.databinding.ActivityNavigationBinding
import com.frauto.launcher.util.bind

class NavigationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityNavigationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.bind(this, R.string.nav_title)
        binding.openMaps.setOnClickListener { NavigationShortcuts.openMaps(this) }
        NavigationShortcuts.bind(binding.navQuick, this)
        binding.hotel.setOnClickListener {
            NavigationShortcuts.searchNearby(this, getString(R.string.nav_query_hotel))
        }
    }
}
