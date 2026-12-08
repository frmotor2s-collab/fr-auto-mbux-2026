package com.frauto.launcher.util

import android.app.Activity
import androidx.annotation.StringRes
import com.frauto.launcher.databinding.LayoutScreenHeaderBinding

/** Wires the shared header used by every secondary screen. */
fun LayoutScreenHeaderBinding.bind(activity: Activity, @StringRes title: Int) {
    this.title.setText(title)
    back.setOnClickListener { activity.finish() }
}
