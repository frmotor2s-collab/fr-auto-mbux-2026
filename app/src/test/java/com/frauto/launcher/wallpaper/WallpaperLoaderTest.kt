package com.frauto.launcher.wallpaper

import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperLoaderTest {

    @Test
    fun largePhoto_isDownscaledToCoverScreen() {
        // 12 MP 4:3 photo on a 1024x600 screen: width-limited.
        assertEquals(1024 to 768, WallpaperLoader.coverSize(4000, 3000, 1024, 600))
    }

    @Test
    fun tallImage_coversWidth() {
        assertEquals(1024 to 2048, WallpaperLoader.coverSize(2000, 4000, 1024, 600))
    }

    @Test
    fun wideImage_coversHeight() {
        assertEquals(2400 to 600, WallpaperLoader.coverSize(8000, 2000, 1024, 600))
    }

    @Test
    fun smallImage_isNotUpscaled() {
        assertEquals(800 to 480, WallpaperLoader.coverSize(800, 480, 1024, 600))
    }
}
