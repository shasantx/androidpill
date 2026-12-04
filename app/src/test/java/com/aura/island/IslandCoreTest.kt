package com.aura.island

import com.aura.island.adaptation.CutoutBounds
import com.aura.island.adaptation.CutoutPlacement
import com.aura.island.adaptation.DeviceAdaptationEngine
import com.aura.island.model.IslandActivity
import com.aura.island.model.IslandConfig
import com.aura.island.model.IslandPreset
import com.aura.island.model.IslandTheme
import com.aura.island.model.NepaliPaymentParser
import com.aura.island.model.NepaliPaymentProvider
import com.aura.island.model.PaymentDirection
import com.aura.island.util.ColorExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandCoreTest {

    @Test
    fun formatDurationMs_handlesMinutesAndHours() {
        assertEquals("0:00", ColorExtractor.formatDurationMs(0L))
        assertEquals("1:21", ColorExtractor.formatDurationMs(81_000L))
        assertEquals("1:01:05", ColorExtractor.formatDurationMs(3_665_000L))
    }

    @Test
    fun formatTimerSec_padsMinutesAndSeconds() {
        assertEquals("00:00", ColorExtractor.formatTimerSec(0L))
        assertEquals("02:13", ColorExtractor.formatTimerSec(133L))
        assertEquals("01:00:05", ColorExtractor.formatTimerSec(3605L))
    }

    @Test
    fun activityPriorities_rankCallsAboveMediaDownloadsAndNotifications() {
        val incoming = IslandActivity.IncomingCall(callerName = "Tania")
        val cam = IslandActivity.CameraRecording()
        val timer = IslandActivity.Timer(totalMs = 60_000L, remainingMs = 22_000L, isRunning = true)
        val media = IslandActivity.MediaPlayback(title = "Glow", artist = "Echo")
        val download = IslandActivity.DownloadProgress(
            id = "dl",
            packageName = "com.android.vending",
            title = "Updating App",
            subtitle = "50%",
            progressFraction = 0.5f
        )
        val notif = IslandActivity.NotificationAlert(
            id = "n1",
            packageName = "pkg",
            appName = "App",
            title = "Hi",
            text = "There"
        )

        val sorted = listOf(notif, download, media, timer, cam, incoming).sortedBy { it.priority }
        assertTrue(sorted[0] is IslandActivity.IncomingCall)
        assertTrue(sorted[1] is IslandActivity.CameraRecording)
        assertTrue(sorted[2] is IslandActivity.Timer)
        assertTrue(sorted[3] is IslandActivity.MediaPlayback)
        assertTrue(sorted[4] is IslandActivity.DownloadProgress)
        assertTrue(sorted[5] is IslandActivity.NotificationAlert)
    }

    @Test
    fun deviceAdaptation_detectsCenteredPunchHole() {
        val profile = DeviceAdaptationEngine.fromRawMetrics(
            screenWidthPx = 1080,
            screenHeightPx = 2400,
            density = 3.0f,
            isLandscape = false,
            statusBarPx = 108,
            safeLeftPx = 0,
            safeRightPx = 0,
            topCutoutRect = CutoutBounds(504, 24, 576, 96)
        )
        assertEquals(CutoutPlacement.CENTER_PUNCH_HOLE, profile.cutoutPlacement)
        assertEquals(360f, profile.screenWidthDp, 0.1f)
        assertEquals(0f, profile.cutoutCenterOffsetFromScreenCenterDp, 0.5f)
        assertEquals(340f, profile.maxSafeExpandedWidthDp(), 0.5f)
    }

    @Test
    fun deviceAdaptation_detectsLeftOffsetPunchHoleAndClampsSafely() {
        val profile = DeviceAdaptationEngine.fromRawMetrics(
            screenWidthPx = 1080,
            screenHeightPx = 2400,
            density = 3.0f,
            isLandscape = false,
            statusBarPx = 108,
            safeLeftPx = 0,
            safeRightPx = 0,
            topCutoutRect = CutoutBounds(48, 24, 120, 96)
        )
        assertEquals(CutoutPlacement.LEFT_PUNCH_HOLE, profile.cutoutPlacement)
        assertTrue(profile.cutoutCenterOffsetFromScreenCenterDp < -100f)

        // Expanded pill (340dp) must clamp so left edge stays >= 8dp inside screen
        val clampedOffset = profile.resolveOverlayOffsetXdp(
            pillWidthDp = 340f,
            userOffsetXdp = 0f,
            followCutout = true
        )
        val leftEdge = (profile.screenWidthDp / 2f) + clampedOffset - (340f / 2f)
        assertTrue("Left edge $leftEdge must be >= 8dp", leftEdge >= 7.9f)
    }

    @Test
    fun deviceAdaptation_handlesSmallPhoneAndTablet() {
        val smallPhone = DeviceAdaptationEngine.fromRawMetrics(
            screenWidthPx = 640,
            screenHeightPx = 1136,
            density = 2.0f,
            isLandscape = false,
            statusBarPx = 48,
            safeLeftPx = 0,
            safeRightPx = 0,
            topCutoutRect = null
        )
        assertEquals(CutoutPlacement.NONE, smallPhone.cutoutPlacement)
        assertEquals(300f, smallPhone.maxSafeExpandedWidthDp(), 0.5f)

        val tablet = DeviceAdaptationEngine.fromRawMetrics(
            screenWidthPx = 1600,
            screenHeightPx = 2560,
            density = 2.0f,
            isLandscape = false,
            statusBarPx = 48,
            safeLeftPx = 0,
            safeRightPx = 0,
            topCutoutRect = null
        )
        assertEquals(420f, tablet.maxSafeExpandedWidthDp(), 0.5f)
    }

    @Test
    fun presets_configureDistinctModes() {
        val base = IslandConfig()
        val minimal = base.applyPreset(IslandPreset.MINIMAL)
        assertFalse(minimal.showBorder)
        assertFalse(minimal.showText)

        val prod = base.applyPreset(IslandPreset.PRODUCTIVITY)
        assertEquals(IslandTheme.DARK, prod.theme)
        assertEquals(6000L, prod.autoCollapseDelayMs)
    }

    @Test
    fun nepaliPaymentParser_detectsEsewaSentAndKhaltiReceived() {
        val esewa = NepaliPaymentParser.parseNotification(
            packageName = "com.f1soft.esewa",
            title = "Payment Successful",
            text = "You paid Rs. 1,250.00 to Himalayan Java."
        )
        assertEquals(NepaliPaymentProvider.ESEWA, esewa?.provider)
        assertEquals(PaymentDirection.SENT, esewa?.direction)
        assertEquals("Rs. 1,250.00", esewa?.amountText)

        val khalti = NepaliPaymentParser.parseNotification(
            packageName = "com.khalti",
            title = "Money Received",
            text = "You received NPR 4,500 from Aarav Shrestha."
        )
        assertEquals(NepaliPaymentProvider.KHALTI, khalti?.provider)
        assertEquals(PaymentDirection.RECEIVED, khalti?.direction)
        assertEquals("Rs. 4,500", khalti?.amountText)
    }
}
