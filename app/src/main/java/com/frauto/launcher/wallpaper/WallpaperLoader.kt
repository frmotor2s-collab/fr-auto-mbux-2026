package com.frauto.launcher.wallpaper

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.annotation.WorkerThread
import kotlin.math.max

/**
 * Decodes a user-picked wallpaper, downscaled so it is just large enough to cover the
 * screen (a 12-megapixel photo would otherwise waste ~48 MB of memory on a head unit).
 */
object WallpaperLoader {

    @WorkerThread
    fun load(resolver: ContentResolver, uri: Uri, screenWidth: Int, screenHeight: Int): Bitmap? =
        try {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val (w, h) = coverSize(info.size.width, info.size.height, screenWidth, screenHeight)
                if (w < info.size.width) decoder.setTargetSize(w, h)
            }
        } catch (e: Exception) {
            null
        }

    /** Smallest size, keeping aspect ratio, that still covers the whole screen. */
    fun coverSize(width: Int, height: Int, screenWidth: Int, screenHeight: Int): Pair<Int, Int> {
        val scale = max(screenWidth.toFloat() / width, screenHeight.toFloat() / height)
        if (scale >= 1f) return width to height
        return max(1, (width * scale).toInt()) to max(1, (height * scale).toInt())
    }
}
