package com.frauto.launcher.screenshots

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.NightMode
import com.android.resources.ScreenOrientation
import com.frauto.launcher.R
import com.frauto.launcher.apps.AppEntry
import com.frauto.launcher.apps.AppGridAdapter
import com.frauto.launcher.databinding.ActivityAppDrawerBinding
import com.frauto.launcher.databinding.ActivityHomeBinding
import com.frauto.launcher.databinding.ActivitySettingsShortcutsBinding
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * Renders the real layouts, themes and day/night resources with layoutlib
 * (the Android Studio preview renderer) on a 1024x600 @160dpi landscape head unit.
 *
 * Record:  ./gradlew :app:recordPaparazziDebug
 * Verify:  ./gradlew :app:verifyPaparazziDebug
 */
abstract class LauncherScreenshotBase(nightMode: NightMode) {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = HEAD_UNIT_7_INCH.copy(nightMode = nightMode),
        theme = "Theme.FrAuto.Fullscreen",
        maxPercentDifference = 0.1,
    )

    /**
     * Paparazzi downscales its golden images to 1000px wide. This additionally draws the
     * same view at the exact head-unit resolution into build/screenshots-1024x600/.
     */
    protected fun snapshotFullRes(view: View, name: String) {
        paparazzi.snapshot(view)
        val w = HEAD_UNIT_7_INCH.screenWidth
        val h = HEAD_UNIT_7_INCH.screenHeight
        view.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        view.layout(0, 0, w, h)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        val dir = File("build/screenshots-1024x600").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    protected fun home(): View {
        val binding = ActivityHomeBinding.inflate(paparazzi.layoutInflater)
        binding.greeting.setText(R.string.greeting_afternoon)
        binding.themeModeLabel.setText(R.string.theme_auto_time)
        return binding.root
    }

    protected fun appDrawer(): View {
        val context = paparazzi.context
        val binding = ActivityAppDrawerBinding.inflate(paparazzi.layoutInflater)
        binding.header.title.setText(R.string.apps_title)
        val adapter = AppGridAdapter(onClick = {}, onLongClick = {})
        binding.appGrid.layoutManager = GridLayoutManager(context, 6)
        binding.appGrid.adapter = adapter
        adapter.submitList(SAMPLE_APPS.mapIndexed { i, (label, color) ->
            AppEntry(
                label = label,
                component = ComponentName("sample.app$i", "Main"),
                icon = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                },
            )
        })
        binding.status.visibility = View.GONE
        return binding.root
    }

    protected fun settings(): View {
        val context = paparazzi.context
        val binding = ActivitySettingsShortcutsBinding.inflate(paparazzi.layoutInflater)
        binding.header.title.setText(R.string.settings_title)
        binding.themeAuto.setTextColor(ContextCompat.getColor(context, R.color.fr_gold))
        binding.themeAuto.isSelected = true
        return binding.root
    }

    companion object {
        val HEAD_UNIT_7_INCH = DeviceConfig.NEXUS_7.copy(
            screenWidth = 1024,
            screenHeight = 600,
            xdpi = 160,
            ydpi = 160,
            density = Density.MEDIUM,
            orientation = ScreenOrientation.LANDSCAPE,
            softButtons = false,
        )

        private val SAMPLE_APPS = listOf(
            "Maps" to Color.parseColor("#3D7A5C"),
            "Music" to Color.parseColor("#9C3D4E"),
            "Radio" to Color.parseColor("#B07A3C"),
            "Phone" to Color.parseColor("#3C6E9C"),
            "Camera" to Color.parseColor("#5A5F6A"),
            "Chrome" to Color.parseColor("#4F7FBF"),
            "Files" to Color.parseColor("#7A6A3D"),
            "Gallery" to Color.parseColor("#6A4F9C"),
            "Podcasts" to Color.parseColor("#8E5A9C"),
            "Settings" to Color.parseColor("#6F737A"),
            "Weather" to Color.parseColor("#3C8E9C"),
            "YouTube Music" to Color.parseColor("#B03C3C"),
            "Bluetooth Audio" to Color.parseColor("#3C5A9C"),
            "Dashcam" to Color.parseColor("#4A4E57"),
            "Equalizer" to Color.parseColor("#9C7A3C"),
            "Tyre Pressure" to Color.parseColor("#3C9C6E"),
        )
    }
}

class LauncherDayScreenshotTest : LauncherScreenshotBase(NightMode.NOTNIGHT) {
    @Test fun homeDay() = snapshotFullRes(home(), "homeDay")
    @Test fun appLauncherDay() = snapshotFullRes(appDrawer(), "appLauncherDay")
    @Test fun settingsDay() = snapshotFullRes(settings(), "settingsDay")
}

class LauncherNightScreenshotTest : LauncherScreenshotBase(NightMode.NIGHT) {
    @Test fun homeNight() = snapshotFullRes(home(), "homeNight")
    @Test fun appLauncherNight() = snapshotFullRes(appDrawer(), "appLauncherNight")
    @Test fun settingsNight() = snapshotFullRes(settings(), "settingsNight")
}
