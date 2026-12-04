package com.aura.island.adaptation

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.DisplayCutout
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.runtime.Immutable
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Immutable
data class CutoutBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = (right - left).coerceAtLeast(0)
    val height: Int get() = (bottom - top).coerceAtLeast(0)
}

enum class CutoutPlacement {
    NONE,
    CENTER_PUNCH_HOLE,
    LEFT_PUNCH_HOLE,
    RIGHT_PUNCH_HOLE,
    NOTCH
}

@Immutable
data class DeviceDisplayProfile(
    val screenWidthDp: Float,
    val screenHeightDp: Float,
    val density: Float,
    val isLandscape: Boolean,
    val statusBarHeightDp: Float,
    val safeInsetLeftDp: Float,
    val safeInsetRightDp: Float,
    val cutoutPlacement: CutoutPlacement,
    val cutoutWidthDp: Float,
    val cutoutHeightDp: Float,
    val cutoutCenterOffsetFromScreenCenterDp: Float
) {
    /**
     * Maximum safe width for the expanded island so it never clips off screen edges
     * or overlaps system cutouts/insets in portrait, landscape, or tablet layouts.
     */
    fun maxSafeExpandedWidthDp(): Float {
        val horizontalMargin = 20f + max(safeInsetLeftDp, safeInsetRightDp) * 2f
        val available = (screenWidthDp - horizontalMargin).coerceAtLeast(240f)
        val cap = if (screenWidthDp >= 600f) 420f else 388f
        return min(available, cap)
    }

    /**
     * Computes horizontal WindowManager offset (from screen center) so the idle/compact pill
     * wraps around the actual hardware camera cutout while clamping expanded cards safely inside screen bounds.
     */
    fun resolveOverlayOffsetXdp(
        pillWidthDp: Float,
        userOffsetXdp: Float,
        followCutout: Boolean
    ): Float {
        val baseOffset = if (followCutout && cutoutPlacement != CutoutPlacement.NONE) {
            cutoutCenterOffsetFromScreenCenterDp
        } else {
            0f
        }
        val desiredCenter = baseOffset + userOffsetXdp
        val halfScreen = screenWidthDp / 2f
        val halfPill = pillWidthDp / 2f
        val minCenter = -halfScreen + safeInsetLeftDp + 8f + halfPill
        val maxCenter = halfScreen - safeInsetRightDp - 8f - halfPill
        return if (minCenter <= maxCenter) {
            desiredCenter.coerceIn(minCenter, maxCenter)
        } else {
            0f
        }
    }

    /**
     * Computes top Y position in dp so the pill sits cleanly inside the status bar / cutout band
     * without overlapping below-cutout app toolbars.
     */
    fun resolveDefaultTopOffsetDp(): Float {
        return when (cutoutPlacement) {
            CutoutPlacement.NONE -> 8f
            CutoutPlacement.NOTCH -> (statusBarHeightDp * 0.15f).coerceIn(4f, 12f)
            else -> ((statusBarHeightDp - cutoutHeightDp).coerceAtLeast(8f) * 0.35f).coerceIn(4f, 14f)
        }
    }
}

object DeviceAdaptationEngine {

    fun inspect(context: Context): DeviceDisplayProfile {
        val wm = context.getSystemService(WindowManager::class.java)
        val res = context.resources
        val density = res.displayMetrics.density.coerceAtLeast(1f)
        val isLandscape = res.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        var widthPx = res.displayMetrics.widthPixels
        var heightPx = res.displayMetrics.heightPixels
        var statusBarPx = 0
        var safeLeftPx = 0
        var safeRightPx = 0
        var cutoutTopRect: CutoutBounds? = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics = wm.currentWindowMetrics
            widthPx = metrics.bounds.width()
            heightPx = metrics.bounds.height()
            val insets = metrics.windowInsets
            val sysBars = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars())
            statusBarPx = sysBars.top
            val cutout = insets.displayCutout
            if (cutout != null) {
                safeLeftPx = cutout.safeInsetLeft
                safeRightPx = cutout.safeInsetRight
                val topRect = cutout.boundingRects.firstOrNull { it.top <= statusBarPx + 24 }
                if (topRect != null) {
                    cutoutTopRect = CutoutBounds(topRect.left, topRect.top, topRect.right, topRect.bottom)
                }
            }
        } else {
            val statusId = res.getIdentifier("status_bar_height", "dimen", "android")
            if (statusId > 0) statusBarPx = res.getDimensionPixelSize(statusId)
        }

        return fromRawMetrics(
            screenWidthPx = widthPx,
            screenHeightPx = heightPx,
            density = density,
            isLandscape = isLandscape,
            statusBarPx = statusBarPx,
            safeLeftPx = safeLeftPx,
            safeRightPx = safeRightPx,
            topCutoutRect = cutoutTopRect
        )
    }

    /**
     * Pure calculation entry point (also used directly by unit tests for multi-device verification).
     */
    fun fromRawMetrics(
        screenWidthPx: Int,
        screenHeightPx: Int,
        density: Float,
        isLandscape: Boolean,
        statusBarPx: Int,
        safeLeftPx: Int,
        safeRightPx: Int,
        topCutoutRect: CutoutBounds?
    ): DeviceDisplayProfile {
        val d = density.coerceAtLeast(1f)
        val screenWDp = screenWidthPx / d
        val screenHDp = screenHeightPx / d
        val statusBarDp = (statusBarPx / d).coerceAtLeast(24f)

        if (topCutoutRect == null || topCutoutRect.width <= 0) {
            return DeviceDisplayProfile(
                screenWidthDp = screenWDp,
                screenHeightDp = screenHDp,
                density = d,
                isLandscape = isLandscape,
                statusBarHeightDp = statusBarDp,
                safeInsetLeftDp = safeLeftPx / d,
                safeInsetRightDp = safeRightPx / d,
                cutoutPlacement = CutoutPlacement.NONE,
                cutoutWidthDp = 0f,
                cutoutHeightDp = 0f,
                cutoutCenterOffsetFromScreenCenterDp = 0f
            )
        }

        val cutoutWDp = topCutoutRect.width / d
        val cutoutHDp = topCutoutRect.height / d
        val cutoutCenterX = (topCutoutRect.left + topCutoutRect.right) / 2f
        val screenCenterX = screenWidthPx / 2f
        val offsetFromCenterDp = (cutoutCenterX - screenCenterX) / d

        val placement = when {
            cutoutWDp > screenWDp * 0.28f -> CutoutPlacement.NOTCH
            abs(offsetFromCenterDp) <= 18f -> CutoutPlacement.CENTER_PUNCH_HOLE
            offsetFromCenterDp < -18f -> CutoutPlacement.LEFT_PUNCH_HOLE
            else -> CutoutPlacement.RIGHT_PUNCH_HOLE
        }

        return DeviceDisplayProfile(
            screenWidthDp = screenWDp,
            screenHeightDp = screenHDp,
            density = d,
            isLandscape = isLandscape,
            statusBarHeightDp = statusBarDp,
            safeInsetLeftDp = safeLeftPx / d,
            safeInsetRightDp = safeRightPx / d,
            cutoutPlacement = placement,
            cutoutWidthDp = cutoutWDp,
            cutoutHeightDp = cutoutHDp,
            cutoutCenterOffsetFromScreenCenterDp = offsetFromCenterDp
        )
    }
}
