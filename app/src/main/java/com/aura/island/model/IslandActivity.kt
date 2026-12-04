package com.aura.island.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable

enum class IslandExpansion {
    IDLE,
    MINIMAL,
    COMPACT,
    EXPANDED
}

enum class RingerMode {
    SILENT,
    VIBRATE,
    NORMAL
}

enum class ManeuverType {
    LEFT,
    RIGHT,
    STRAIGHT,
    UTURN,
    ARRIVE
}

/**
 * Priority order determines which activity occupies the primary pill when multiple are live.
 * Lower number = higher priority.
 */
@Immutable
sealed interface IslandActivity {
    val id: String
    val priority: Int

    @Immutable
    data class IncomingCall(
        override val id: String = "call_incoming",
        val callerName: String,
        val phoneLabel: String = "mobile",
        val avatar: Bitmap? = null,
        val isVideo: Boolean = false
    ) : IslandActivity {
        override val priority: Int = 1
    }

    @Immutable
    data class OngoingCall(
        override val id: String = "call_ongoing",
        val callerName: String,
        val startedAtMs: Long,
        val elapsedSec: Long = 0L,
        val isMuted: Boolean = false,
        val isSpeakerOn: Boolean = false,
        val avatar: Bitmap? = null
    ) : IslandActivity {
        override val priority: Int = 2
    }

    @Immutable
    data class CameraRecording(
        override val id: String = "camera_rec",
        val elapsedSec: Long = 0L,
        val isPaused: Boolean = false,
        val zoomLabel: String = "1×",
        val zoomIndex: Int = 1
    ) : IslandActivity {
        override val priority: Int = 3
    }

    @Immutable
    data class ScreenRecording(
        override val id: String = "screen_rec",
        val elapsedSec: Long = 0L
    ) : IslandActivity {
        override val priority: Int = 4
    }

    @Immutable
    data class VoiceMemo(
        override val id: String = "voice_memo",
        val elapsedSec: Long = 0L,
        val isPaused: Boolean = false
    ) : IslandActivity {
        override val priority: Int = 5
    }

    @Immutable
    data class Timer(
        override val id: String = "timer",
        val label: String = "Timer",
        val totalMs: Long,
        val remainingMs: Long,
        val isRunning: Boolean
    ) : IslandActivity {
        override val priority: Int = 6
    }

    @Immutable
    data class Stopwatch(
        override val id: String = "stopwatch",
        val elapsedMs: Long = 0L,
        val isRunning: Boolean = true
    ) : IslandActivity {
        override val priority: Int = 6
    }

    @Immutable
    data class Navigation(
        override val id: String = "navigation",
        val distanceText: String,
        val streetName: String,
        val maneuver: ManeuverType = ManeuverType.LEFT,
        val progressFraction: Float = 0.45f
    ) : IslandActivity {
        override val priority: Int = 7
    }

    @Immutable
    data class MediaPlayback(
        override val id: String = "media",
        val packageName: String = "",
        val title: String,
        val artist: String,
        val albumArt: Bitmap? = null,
        val ambientColorArgb: Long = 0xFF7A1C1CL,
        val isPlaying: Boolean = true,
        val positionMs: Long = 0L,
        val durationMs: Long = 180_000L,
        val isPodcast: Boolean = false,
        val isRadio: Boolean = false,
        val radioFreq: Float = 98.4f,
        val outputLabel: String = "Speaker"
    ) : IslandActivity {
        override val priority: Int = 8
    }

    @Immutable
    data class DownloadProgress(
        override val id: String,
        val packageName: String,
        val title: String,
        val subtitle: String,
        val progressFraction: Float,
        val isIndeterminate: Boolean = false
    ) : IslandActivity {
        override val priority: Int = 9
    }

    @Immutable
    data class NotificationAlert(
        override val id: String,
        val sbnKey: String = "",
        val packageName: String,
        val appName: String,
        val title: String,
        val text: String,
        val icon: Bitmap? = null,
        val accentColorArgb: Long = 0xFF3B82F6L
    ) : IslandActivity {
        override val priority: Int = 10
    }
}

@Immutable
sealed interface TransientAlert {
    val id: String
    val durationMs: Long

    @Immutable
    data class BatteryAlert(
        override val id: String = "battery",
        val percent: Int,
        val isCharging: Boolean,
        val isLow: Boolean,
        val estimatedTimeMinutes: Int? = null,
        override val durationMs: Long = 3200L
    ) : TransientAlert

    @Immutable
    data class RingerAlert(
        override val id: String = "ringer",
        val mode: RingerMode,
        override val durationMs: Long = 2600L
    ) : TransientAlert

    @Immutable
    data class DoNotDisturbAlert(
        override val id: String = "dnd",
        val enabled: Boolean,
        override val durationMs: Long = 2600L
    ) : TransientAlert

    @Immutable
    data class AccessoryConnected(
        override val id: String = "accessory",
        val deviceName: String,
        val batteryPercent: Int? = null,
        override val durationMs: Long = 3500L
    ) : TransientAlert

    @Immutable
    data class BiometricVerify(
        override val id: String = "biometric",
        val verified: Boolean = true,
        val label: String = "Verified",
        override val durationMs: Long = 2400L
    ) : TransientAlert

    @Immutable
    data class TransferProgress(
        override val id: String = "transfer",
        val title: String = "Nearby Share",
        val subtitle: String = "1 file",
        val progress: Float = 0.72f,
        override val durationMs: Long = 4000L
    ) : TransientAlert

    @Immutable
    data class GoldenHour(
        override val id: String = "golden_hour",
        val minutesRemaining: Int = 4,
        val progress: Float = 0.78f,
        override val durationMs: Long = 4500L
    ) : TransientAlert

    @Immutable
    data class LiveJoinAlert(
        override val id: String = "live_join",
        val personName: String,
        val actionText: String = "joined.",
        override val durationMs: Long = 3200L
    ) : TransientAlert

    @Immutable
    data class PaymentAlert(
        override val id: String = "payment",
        val provider: NepaliPaymentProvider,
        val direction: PaymentDirection,
        val amountText: String,
        val counterparty: String,
        val appIcon: Bitmap? = null,
        override val durationMs: Long = 4200L
    ) : TransientAlert
}
