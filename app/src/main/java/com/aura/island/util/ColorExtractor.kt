package com.aura.island.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max

object ColorExtractor {

    /**
     * Samples a grid of pixels from [bitmap] to produce a rich, dark-suitable accent color
     * for the Dynamic Island's ambient album-art glow.
     */
    fun extractAmbientColor(bitmap: Bitmap?): Long {
        if (bitmap == null || bitmap.isRecycled || bitmap.width == 0 || bitmap.height == 0) {
            return 0xFF5B1B24L
        }
        val stepX = max(1, bitmap.width / 8)
        val stepY = max(1, bitmap.height / 8)

        var bestColor = 0xFF5B1B24.toInt()
        var bestScore = -1f
        val hsv = FloatArray(3)

        var y = stepY / 2
        while (y < bitmap.height) {
            var x = stepX / 2
            while (x < bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                if (Color.alpha(pixel) > 128) {
                    Color.colorToHSV(pixel, hsv)
                    val sat = hsv[1]
                    val value = hsv[2]
                    // Prefer vivid, mid-bright tones that glow nicely on pure black
                    val score = sat * 1.6f + (1f - kotlin.math.abs(value - 0.55f))
                    if (score > bestScore && value > 0.15f) {
                        bestScore = score
                        bestColor = pixel
                    }
                }
                x += stepX
            }
            y += stepY
        }

        // Clamp brightness so glow stays atmospheric and preserves white text contrast
        Color.colorToHSV(bestColor, hsv)
        hsv[1] = hsv[1].coerceIn(0.35f, 0.85f)
        hsv[2] = hsv[2].coerceIn(0.28f, 0.55f)
        val tuned = Color.HSVToColor(0xFF, hsv)
        return tuned.toLong() and 0xFFFFFFFFL
    }

    fun formatDurationMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format("%d:%02d", mins, secs)
        }
    }

    fun formatTimerSec(sec: Long): String {
        val s = sec.coerceAtLeast(0L)
        val hours = s / 3600L
        val mins = (s % 3600L) / 60L
        val rem = s % 60L
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, mins, rem)
        } else {
            String.format("%02d:%02d", mins, rem)
        }
    }
}
