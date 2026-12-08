package com.frauto.launcher.music

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.frauto.launcher.R
import com.frauto.launcher.databinding.ActivityMusicBinding
import com.frauto.launcher.util.bind

class MusicActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMusicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.bind(this, R.string.music_title)
        MediaControls.bind(binding.musicControls, this)
        binding.openPlayer.setOnClickListener { MediaControls.openPlayer(this) }
    }
}
