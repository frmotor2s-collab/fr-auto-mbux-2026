package com.frauto.launcher.music

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import com.frauto.launcher.databinding.LayoutMusicControlsBinding
import com.frauto.launcher.util.launchSafely

/**
 * Placeholder music integration.
 *
 * Buttons send standard media key events, which the currently active player
 * (any app holding a media session) receives — no special permission needed.
 * Now-playing metadata (title/artist/artwork) is a later milestone: it needs a
 * NotificationListenerService to read other apps' media sessions.
 */
object MediaControls {

    fun bind(binding: LayoutMusicControlsBinding, context: Context) {
        binding.previous.setOnClickListener { sendKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
        binding.playPause.setOnClickListener { sendKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }
        binding.next.setOnClickListener { sendKey(context, KeyEvent.KEYCODE_MEDIA_NEXT) }
    }

    fun openPlayer(context: Context) {
        context.launchSafely(
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
        )
    }

    private fun sendKey(context: Context, keyCode: Int) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val now = SystemClock.uptimeMillis()
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
    }
}
