package com.frauto.launcher.apps

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.GridLayoutManager
import com.frauto.launcher.R
import com.frauto.launcher.databinding.ActivityAppDrawerBinding
import com.frauto.launcher.util.bind
import com.frauto.launcher.util.launchSafely
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AppDrawerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppDrawerBinding
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private var allApps: List<AppEntry> = emptyList()

    private val adapter = AppGridAdapter(
        onClick = { launch(it) },
        onLongClick = { openAppInfo(it) },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.bind(this, R.string.apps_title)
        binding.appGrid.layoutManager = GridLayoutManager(this, spanCount())
        binding.appGrid.adapter = adapter
        binding.search.doAfterTextChanged {
            val query = it?.toString().orEmpty()
            binding.searchClear.isVisible = query.isNotEmpty()
            showFiltered(query)
        }
        binding.searchClear.setOnClickListener { binding.search.text?.clear() }

        loadApps()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    /** About 150dp per tile: 6 columns on a 1024dp-wide 7-inch screen. */
    private fun spanCount(): Int =
        (resources.configuration.screenWidthDp / 150).coerceIn(3, 8)

    private fun loadApps() {
        val repository = AppRepository(applicationContext)
        executor.execute {
            val apps = repository.loadLaunchableApps()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                allApps = apps
                showFiltered(binding.search.text?.toString().orEmpty())
            }
        }
    }

    private fun showFiltered(query: String) {
        val filtered = if (query.isBlank()) allApps
        else allApps.filter { it.label.contains(query.trim(), ignoreCase = true) }
        adapter.submitList(filtered)
        binding.status.isVisible = filtered.isEmpty()
        binding.status.setText(R.string.apps_empty)
    }

    private fun launch(app: AppEntry) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(app.component)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        launchSafely(intent)
    }

    private fun openAppInfo(app: AppEntry) {
        launchSafely(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", app.component.packageName, null))
        )
    }
}
