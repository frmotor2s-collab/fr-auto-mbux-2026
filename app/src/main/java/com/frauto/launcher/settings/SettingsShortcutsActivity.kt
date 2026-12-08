package com.frauto.launcher.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.frauto.launcher.R
import com.frauto.launcher.databinding.ActivitySettingsShortcutsBinding
import com.frauto.launcher.theme.ThemeManager
import com.frauto.launcher.theme.ThemeMode
import com.frauto.launcher.util.bind
import com.frauto.launcher.util.launchFirstAvailable
import com.frauto.launcher.wallpaper.WallpaperMode
import com.frauto.launcher.wallpaper.WallpaperStore

/**
 * Shortcuts into the stock Android Settings app plus the launcher's theme selector.
 * Only public Settings intents are used; nothing here touches system partitions.
 */
class SettingsShortcutsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsShortcutsBinding
    private lateinit var themeManager: ThemeManager
    private lateinit var wallpaperStore: WallpaperStore

    /** System document picker: no storage permission needed, works on Android 11. */
    private val pickWallpaper = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onWallpaperPicked(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsShortcutsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        themeManager = ThemeManager(this)
        wallpaperStore = WallpaperStore(this)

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

        binding.wallpaperDefault.setOnClickListener { setWallpaperMode(WallpaperMode.DEFAULT) }
        binding.wallpaperNone.setOnClickListener { setWallpaperMode(WallpaperMode.NONE) }
        binding.wallpaperChoose.setOnClickListener {
            if (!launchPicker()) setWallpaperMode(WallpaperMode.DEFAULT)
        }
        highlightWallpaperMode()
    }

    private fun launchPicker(): Boolean = try {
        pickWallpaper.launch(arrayOf("image/*"))
        true
    } catch (e: android.content.ActivityNotFoundException) {
        android.widget.Toast.makeText(this, R.string.error_no_app, android.widget.Toast.LENGTH_SHORT).show()
        false
    }

    private fun onWallpaperPicked(uri: Uri) {
        // Keep read access after reboot so the home screen can reload the image.
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Some providers don't offer persistable access; it still works until reboot.
        }
        wallpaperStore.customUri = uri
        setWallpaperMode(WallpaperMode.CUSTOM)
    }

    private fun setWallpaperMode(mode: WallpaperMode) {
        wallpaperStore.mode = mode
        highlightWallpaperMode()
    }

    private fun highlightWallpaperMode() {
        highlight(
            mapOf(
                binding.wallpaperDefault to WallpaperMode.DEFAULT,
                binding.wallpaperChoose to WallpaperMode.CUSTOM,
                binding.wallpaperNone to WallpaperMode.NONE,
            ),
            wallpaperStore.mode,
        )
    }

    private fun <T> highlight(buttons: Map<TextView, T>, current: T) {
        val gold = ContextCompat.getColor(this, R.color.fr_gold)
        val normal = ContextCompat.getColor(this, R.color.fr_text_primary)
        buttons.forEach { (button, value) ->
            button.setTextColor(if (value == current) gold else normal)
            button.isSelected = value == current
        }
    }

    private fun themeButtons(): Map<TextView, ThemeMode> = mapOf(
        binding.themeAuto to ThemeMode.AUTO_TIME,
        binding.themeSystem to ThemeMode.SYSTEM,
        binding.themeDay to ThemeMode.DAY,
        binding.themeNight to ThemeMode.NIGHT,
    )

    private fun highlightThemeMode() = highlight(themeButtons(), themeManager.mode)
}
