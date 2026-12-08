package com.frauto.launcher.settings

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.frauto.launcher.R
import com.frauto.launcher.databinding.ActivitySettingsShortcutsBinding
import com.frauto.launcher.theme.ThemeManager
import com.frauto.launcher.theme.ThemeMode
import com.frauto.launcher.util.bind
import com.frauto.launcher.util.launchFirstAvailable

/**
 * Shortcuts into the stock Android Settings app plus the launcher's theme selector.
 * Only public Settings intents are used; nothing here touches system partitions.
 */
class SettingsShortcutsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsShortcutsBinding
    private lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsShortcutsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        themeManager = ThemeManager(this)

        binding.header.bind(this, R.string.settings_title)

        mapOf(
            binding.setWifi to Settings.ACTION_WIFI_SETTINGS,
            binding.setBluetooth to Settings.ACTION_BLUETOOTH_SETTINGS,
            binding.setDisplay to Settings.ACTION_DISPLAY_SETTINGS,
            binding.setSound to Settings.ACTION_SOUND_SETTINGS,
            binding.setDateTime to Settings.ACTION_DATE_SETTINGS,
            binding.setApps to Settings.ACTION_APPLICATION_SETTINGS,
            binding.setLauncher to Settings.ACTION_HOME_SETTINGS,
            binding.setAll to Settings.ACTION_SETTINGS,
        ).forEach { (button, action) ->
            // Fall back to the main Settings screen if a specific page is missing.
            button.setOnClickListener {
                launchFirstAvailable(Intent(action), Intent(Settings.ACTION_SETTINGS))
            }
        }

        themeButtons().forEach { (button, mode) ->
            button.setOnClickListener {
                themeManager.mode = mode
                highlightThemeMode()
            }
        }
        highlightThemeMode()
    }

    private fun themeButtons(): Map<TextView, ThemeMode> = mapOf(
        binding.themeAuto to ThemeMode.AUTO_TIME,
        binding.themeSystem to ThemeMode.SYSTEM,
        binding.themeDay to ThemeMode.DAY,
        binding.themeNight to ThemeMode.NIGHT,
    )

    private fun highlightThemeMode() {
        val current = themeManager.mode
        val gold = ContextCompat.getColor(this, R.color.fr_gold)
        val normal = ContextCompat.getColor(this, R.color.fr_text_primary)
        themeButtons().forEach { (button, mode) ->
            button.setTextColor(if (mode == current) gold else normal)
            button.isSelected = mode == current
        }
    }
}
