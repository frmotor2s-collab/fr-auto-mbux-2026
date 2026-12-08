package com.frauto.launcher.apps

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Gives every app icon the same modern look:
 * - one shared "squircle" (superellipse) shape for all icons;
 * - adaptive icons (Android 8+) are drawn full-bleed inside that shape;
 * - legacy icons are centred on a graphite plate of the same shape;
 * - a soft top highlight and a hairline edge finish the icon.
 *
 * Pure drawing: nothing about the apps themselves is changed.
 */
class IconStyler(private val resources: Resources, private val sizePx: Int) {

    private val shape: Path = squircle(sizePx.toFloat(), EXPONENT)

    fun style(source: Drawable): Drawable =
        if (source is AdaptiveIconDrawable) {
            styleLayers(source.background, source.foreground)
        } else {
            render { canvas, s ->
                canvas.drawPath(shape, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, 0f, 0f, s.toFloat(), PLATE_TOP, PLATE_BOTTOM, Shader.TileMode.CLAMP)
                })
                val inset = (s * LEGACY_INSET).toInt()
                source.setBounds(inset, inset, s - inset, s - inset)
                source.draw(canvas)
            }
        }

    /** Adaptive icon layers (108dp, 72dp visible): extend 25% past each edge, full-bleed. */
    fun styleLayers(background: Drawable?, foreground: Drawable?): Drawable =
        render { canvas, s ->
            val bleed = s / 4
            background?.apply { setBounds(-bleed, -bleed, s + bleed, s + bleed); draw(canvas) }
            foreground?.apply { setBounds(-bleed, -bleed, s + bleed, s + bleed); draw(canvas) }
        }

    private inline fun render(content: (Canvas, Int) -> Unit): Drawable {
        val s = sizePx
        val bitmap = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.save()
        canvas.clipPath(shape)
        content(canvas, s)
        // Soft glass highlight on the upper half.
        canvas.drawRect(0f, 0f, s.toFloat(), s * 0.55f, Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, s * 0.55f, HIGHLIGHT, Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })
        canvas.restore()

        // Hairline edge so icons read cleanly on black.
        canvas.drawPath(shape, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = s / 72f
            color = EDGE
        })
        return BitmapDrawable(resources, bitmap)
    }

    companion object {
        /** Higher = squarer. 4–5 matches modern launcher squircles. */
        private const val EXPONENT = 4.6
        private const val LEGACY_INSET = 0.17f
        private val PLATE_TOP = Color.parseColor("#FF3C4048")
        private val PLATE_BOTTOM = Color.parseColor("#FF23262C")
        private val HIGHLIGHT = Color.argb(34, 255, 255, 255)
        private val EDGE = Color.argb(46, 255, 255, 255)

        /** Superellipse |x|^n + |y|^n = 1, scaled to [size]. */
        fun squircle(size: Float, n: Double): Path {
            val r = size / 2f
            val path = Path()
            val steps = 128
            for (i in 0..steps) {
                val t = 2 * Math.PI * i / steps
                val c = cos(t)
                val sn = sin(t)
                val x = r + r * (sign(c) * abs(c).pow(2.0 / n)).toFloat()
                val y = r + r * (sign(sn) * abs(sn).pow(2.0 / n)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            return path
        }
    }
}
