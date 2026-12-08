package com.frauto.launcher.radio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioLauncherTest {

    @Test
    fun matchesRadioApps() {
        listOf("Radio", "FM Radio", "FM", "AM/FM Radio", "Car Radio", "Tuner", "radio").forEach {
            assertTrue(it, RadioLauncher.isRadioName(it))
        }
    }

    @Test
    fun ignoresOtherApps() {
        listOf("Music", "Radiology Notes", "Podcasts", "Spotify", "Maps", "Firmware").forEach {
            assertFalse(it, RadioLauncher.isRadioName(it))
        }
    }
}
