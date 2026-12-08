package com.frauto.launcher.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.frauto.launcher.R
import com.frauto.launcher.apps.AppDrawerActivity
import com.frauto.launcher.databinding.ActivityHomeBinding
import com.frauto.launcher.music.MediaControls
import com.frauto.launcher.music.MusicActivity
import com.frauto.launcher.navigation.NavigationActivity
import com.frauto.launcher.navigation.NavigationShortcuts
import com.frauto.launcher.radio.RadioLauncher
import com.frauto.launcher.settings.SettingsShortcutsActivity
import com.frauto.launcher.theme.ThemeManager
import com.frauto.launcher.theme.ThemeMode
import java.util.Calendar

/**
 * The HOME screen: clock & date, navigation, media and a dock of large shortcuts.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var themeManager: ThemeManager

    /** Fires every minute: refresh the greeting and re-check the automatic day/night switch. */
    private val minuteTicker = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            themeManager.apply()
            updateGreeting()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        themeManager = ThemeManager(this)

        // A launcher is the bottom of the stack: Back should do nothing here.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = Unit
        })

        binding.openMaps.setOnClickListener { NavigationShortcuts.openMaps(this) }
        NavigationShortcuts.bind(binding.navQuick, this)

        MediaControls.bind(binding.musicControls, this)
        binding.musicInfo.setOnClickListener { open(MusicActivity::class.java) }
        binding.openPlayer.setOnClickListener { MediaControls.openPlayer(this) }

        binding.dockHome.setOnClickListener { /* already home */ }
        binding.dockNavigation.setOnClickListener { open(NavigationActivity::class.java) }
        binding.dockMusic.setOnClickListener { open(MusicActivity::class.java) }
        binding.dockRadio.setOnClickListener { RadioLauncher.open(this) }
        binding.dockApps.setOnClickListener { open(AppDrawerActivity::class.java) }
        binding.dockSettings.setOnClickListener { open(SettingsShortcutsActivity::class.java) }
        binding.dockTheme.setOnClickListener { themeManager.toggle(this) }
    }

    override fun onResume() {
        super.onResume()
        themeManager.apply()
        updateGreeting()
        updateThemeLabel()
        ContextCompat.registerReceiver(
            this,
            minuteTicker,
            IntentFilter(Intent.ACTION_TIME_TICK),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onPause() {
        unregisterReceiver(minuteTicker)
        super.onPause()
    }

    private fun open(target: Class<*>) {
        startActivity(Intent(this, target))
    }

    private fun updateGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.greeting.setText(
            when (hour) {
                in 5..11 -> R.string.greeting_morning
                in 12..17 -> R.string.greeting_afternoon
                else -> R.string.greeting_evening
            }
        )
    }

    private fun updateThemeLabel() {
        binding.themeModeLabel.setText(
            when (themeManager.mode) {
                ThemeMode.AUTO_TIME -> R.string.theme_auto_time
                ThemeMode.SYSTEM -> R.string.theme_system
                ThemeMode.DAY -> R.string.theme_day
                ThemeMode.NIGHT -> R.string.theme_night
            }
        )
    }
}
