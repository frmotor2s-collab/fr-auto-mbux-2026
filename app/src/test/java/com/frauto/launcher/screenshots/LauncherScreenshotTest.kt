package com.frauto.launcher.screenshots

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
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
import com.frauto.launcher.apps.IconStyler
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

    protected fun home(photoWallpaper: Boolean = false): View {
        val binding = ActivityHomeBinding.inflate(paparazzi.layoutInflater)
        if (photoWallpaper) {
            // Stand-in for a bright user photo (sunset sky): the hardest case for readability.
            binding.wallpaper.setImageDrawable(
                GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(
                        Color.parseColor("#FF5B8DD6"),
                        Color.parseColor("#FFF2B36B"),
                        Color.parseColor("#FFE8735A"),
                    ),
                )
            )
        }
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
        val styler = IconStyler(context.resources, context.resources.getDimensionPixelSize(R.dimen.app_icon))
        adapter.submitList(SAMPLE_APPS.mapIndexed { i, app ->
            AppEntry(
                label = app.label,
                component = ComponentName("sample.app$i", "Main"),
                icon = sampleIcon(styler, app),
            )
        })
        binding.status.visibility = View.GONE
        return binding.root
    }

    /**
     * Stand-ins for real app icons, run through the real [IconStyler]: layered (adaptive)
     * icons, plus a few legacy flat ones. Layoutlib cannot construct AdaptiveIconDrawable
     * (no system icon mask), so the layers go straight to [IconStyler.styleLayers], which
     * is exactly what [IconStyler.style] does for an adaptive icon on a device.
     */
    private fun sampleIcon(styler: IconStyler, app: SampleApp): Drawable {
        val context = paparazzi.context
        if (app.glyph == null) {
            return styler.style(GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(app.color) })
        }
        val glyph = ContextCompat.getDrawable(context, app.glyph)!!.mutate().apply { setTint(Color.WHITE) }
        val background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(lighten(app.color), app.color),
        )
        return styler.styleLayers(background, InsetDrawable(glyph, 0.34f))
    }

    private fun lighten(color: Int): Int = Color.rgb(
        (Color.red(color) + 60).coerceAtMost(255),
        (Color.green(color) + 60).coerceAtMost(255),
        (Color.blue(color) + 60).coerceAtMost(255),
    )

    protected fun settings(): View {
        val context = paparazzi.context
        val binding = ActivitySettingsShortcutsBinding.inflate(paparazzi.layoutInflater)
        binding.header.title.setText(R.string.settings_title)
        binding.themeAuto.setTextColor(ContextCompat.getColor(context, R.color.fr_gold))
        binding.themeAuto.isSelected = true
        binding.wallpaperDefault.setTextColor(ContextCompat.getColor(context, R.color.fr_gold))
        binding.wallpaperDefault.isSelected = true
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

        data class SampleApp(val label: String, val color: Int, val glyph: Int?)

        private fun app(label: String, hex: String, glyph: Int?) = SampleApp(label, Color.parseColor(hex), glyph)

        private val SAMPLE_APPS = listOf(
            app("Maps", "#2E7D5B", R.drawable.ic_navigation),
            app("Music", "#B0344B", R.drawable.ic_music),
            app("Radio", "#B9772E", R.drawable.ic_radio),
            app("Bluetooth Audio", "#2F5FA8", R.drawable.ic_bluetooth),
            app("Weather", "#2B8A9C", R.drawable.ic_theme),
            app("Clock", "#4A4E57", R.drawable.ic_clock),
            app("Files", "#7A6A3D", null),
            app("Gallery", "#6A4F9C", R.drawable.ic_apps),
            app("Equalizer", "#8E5A9C", R.drawable.ic_settings),
            app("Settings", "#5E636D", R.drawable.ic_settings),
            app("Wi-Fi Hotspot", "#3C6E9C", R.drawable.ic_wifi),
            app("Volume", "#9C3D4E", R.drawable.ic_volume),
            app("Parking Finder", "#3C9C6E", R.drawable.ic_place),
            app("Dashcam", "#3A3D44", null),
            app("Home Assistant", "#C9A86A", R.drawable.ic_home),
            app("Tyre Pressure", "#3D7A5C", null),
        )
    }
}

class LauncherDayScreenshotTest : LauncherScreenshotBase(NightMode.NOTNIGHT) {
    @Test fun homeDay() = snapshotFullRes(home(), "homeDay")
    @Test fun homePhotoWallpaperDay() = snapshotFullRes(home(photoWallpaper = true), "homePhotoWallpaperDay")
    @Test fun appLauncherDay() = snapshotFullRes(appDrawer(), "appLauncherDay")
    @Test fun settingsDay() = snapshotFullRes(settings(), "settingsDay")
}

class LauncherNightScreenshotTest : LauncherScreenshotBase(NightMode.NIGHT) {
    @Test fun homeNight() = snapshotFullRes(home(), "homeNight")
    @Test fun homePhotoWallpaperNight() = snapshotFullRes(home(photoWallpaper = true), "homePhotoWallpaperNight")
    @Test fun appLauncherNight() = snapshotFullRes(appDrawer(), "appLauncherNight")
    @Test fun settingsNight() = snapshotFullRes(settings(), "settingsNight")
}
