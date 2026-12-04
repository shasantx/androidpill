package com.aura.island.state

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import com.aura.island.adaptation.DeviceAdaptationEngine
import com.aura.island.adaptation.DeviceDisplayProfile
import com.aura.island.model.IslandActivity
import com.aura.island.model.IslandConfigStore
import com.aura.island.model.IslandExpansion
import com.aura.island.model.ManeuverType
import com.aura.island.model.NepaliPaymentProvider
import com.aura.island.model.PaymentDirection
import com.aura.island.model.RingerMode
import com.aura.island.model.TransientAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Central state engine for the Dynamic Island.
 * Coordinates real system events (media, calls, notifications, downloads, battery, DND, ringer, Bluetooth)
 * alongside built-in live activities (Timer, Stopwatch, Camera REC, Voice Memo, Screen REC).
 */
class IslandStateManager private constructor(context: Context) {

    val configStore = IslandConfigStore(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _displayProfile = MutableStateFlow<DeviceDisplayProfile?>(
        runCatching { DeviceAdaptationEngine.inspect(context) }.getOrNull()
    )
    val displayProfile: StateFlow<DeviceDisplayProfile?> = _displayProfile.asStateFlow()

    private val _activities = MutableStateFlow<List<IslandActivity>>(emptyList())
    val activities: StateFlow<List<IslandActivity>> = _activities.asStateFlow()

    private val _transientAlert = MutableStateFlow<TransientAlert?>(null)
    val transientAlert: StateFlow<TransientAlert?> = _transientAlert.asStateFlow()

    private val _expansion = MutableStateFlow(IslandExpansion.IDLE)
    val expansion: StateFlow<IslandExpansion> = _expansion.asStateFlow()

    private val _activeIndex = MutableStateFlow(0)
    val activeIndex: StateFlow<Int> = _activeIndex.asStateFlow()

    private var transientJob: Job? = null
    private var autoCollapseJob: Job? = null
    private var tickerJob: Job? = null

    /** Cache extracted ambient colors by track key so rapid position updates avoid re-sampling bitmaps. */
    val ambientColorCache = LruCache<String, Long>(24)
    val artworkCache = LruCache<String, Bitmap>(12)

    var mediaTransportHandler: MediaTransportHandler? = null
    var notificationDismissHandler: ((String) -> Unit)? = null

    interface MediaTransportHandler {
        fun togglePlayPause()
        fun skipNext()
        fun skipPrevious()
        fun seekTo(positionMs: Long)
        fun openSourceApp()
    }

    init {
        startTicker()
    }

    fun refreshDisplayProfile(context: Context) {
        _displayProfile.value = runCatching { DeviceAdaptationEngine.inspect(context) }.getOrNull()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (true) {
                delay(1000L)
                val list = _activities.value
                if (list.isEmpty()) continue

                var changed = false
                val updated = list.mapNotNull { activity ->
                    when (activity) {
                        is IslandActivity.Timer -> {
                            if (activity.isRunning) {
                                changed = true
                                val nextMs = (activity.remainingMs - 1000L).coerceAtLeast(0L)
                                if (nextMs == 0L) {
                                    showTransient(
                                        TransientAlert.BiometricVerify(
                                            verified = true,
                                            label = "Timer Done"
                                        )
                                    )
                                    null
                                } else {
                                    activity.copy(remainingMs = nextMs)
                                }
                            } else activity
                        }
                        is IslandActivity.Stopwatch -> {
                            if (activity.isRunning) {
                                changed = true
                                activity.copy(elapsedMs = activity.elapsedMs + 1000L)
                            } else activity
                        }
                        is IslandActivity.OngoingCall -> {
                            changed = true
                            activity.copy(elapsedSec = activity.elapsedSec + 1L)
                        }
                        is IslandActivity.CameraRecording -> {
                            if (!activity.isPaused) {
                                changed = true
                                activity.copy(elapsedSec = activity.elapsedSec + 1L)
                            } else activity
                        }
                        is IslandActivity.ScreenRecording -> {
                            changed = true
                            activity.copy(elapsedSec = activity.elapsedSec + 1L)
                        }
                        is IslandActivity.VoiceMemo -> {
                            if (!activity.isPaused) {
                                changed = true
                                activity.copy(elapsedSec = activity.elapsedSec + 1L)
                            } else activity
                        }
                        is IslandActivity.MediaPlayback -> {
                            if (activity.isPlaying && activity.packageName.isEmpty()) {
                                changed = true
                                val nextPos = (activity.positionMs + 1000L) % activity.durationMs.coerceAtLeast(1L)
                                activity.copy(positionMs = nextPos)
                            } else activity
                        }
                        else -> activity
                    }
                }
                if (changed) {
                    _activities.value = updated.sortedBy { it.priority }
                    syncExpansionWithActivities()
                }
            }
        }
    }

    fun upsertActivity(activity: IslandActivity, expandOnInsert: Boolean = false) {
        _activities.update { current ->
            val filtered = current.filterNot { it.id == activity.id }
            (filtered + activity).sortedBy { it.priority }
        }
        val idx = _activities.value.indexOfFirst { it.id == activity.id }.coerceAtLeast(0)
        _activeIndex.value = idx
        val nextExp = if (expandOnInsert) {
            IslandExpansion.EXPANDED
        } else if (_expansion.value == IslandExpansion.EXPANDED) {
            IslandExpansion.EXPANDED
        } else {
            IslandExpansion.COMPACT
        }
        setExpansion(nextExp)
    }

    fun removeActivity(id: String) {
        val target = _activities.value.firstOrNull { it.id == id }
        if (target is IslandActivity.NotificationAlert && target.sbnKey.isNotEmpty()) {
            notificationDismissHandler?.invoke(target.sbnKey)
        }
        _activities.update { current -> current.filterNot { it.id == id } }
        _activeIndex.value = _activeIndex.value.coerceIn(0, (_activities.value.size - 1).coerceAtLeast(0))
        syncExpansionWithActivities()
    }

    fun clearAll() {
        _activities.value = emptyList()
        _transientAlert.value = null
        autoCollapseJob?.cancel()
        _expansion.value = IslandExpansion.IDLE
        _activeIndex.value = 0
    }

    fun showTransient(alert: TransientAlert) {
        if (!configStore.config.value.enableSystemAlerts && alert !is TransientAlert.BiometricVerify) {
            return
        }
        transientJob?.cancel()
        _transientAlert.value = alert
        if (_expansion.value == IslandExpansion.IDLE) {
            _expansion.value = IslandExpansion.COMPACT
        }
        transientJob = scope.launch {
            delay(alert.durationMs)
            _transientAlert.value = null
            syncExpansionWithActivities()
        }
    }

    fun setExpansion(state: IslandExpansion) {
        autoCollapseJob?.cancel()
        val hasContent = _activities.value.isNotEmpty() || _transientAlert.value != null
        val next = when {
            state == IslandExpansion.IDLE && hasContent -> IslandExpansion.COMPACT
            state != IslandExpansion.IDLE && !hasContent -> IslandExpansion.IDLE
            else -> state
        }
        _expansion.value = next

        val delayMs = configStore.config.value.autoCollapseDelayMs
        if (next == IslandExpansion.EXPANDED && delayMs > 0L) {
            autoCollapseJob = scope.launch {
                delay(delayMs)
                collapseToCompact()
            }
        }
    }

    fun toggleExpanded() {
        when (_expansion.value) {
            IslandExpansion.IDLE -> Unit
            IslandExpansion.MINIMAL -> setExpansion(IslandExpansion.COMPACT)
            IslandExpansion.COMPACT -> setExpansion(IslandExpansion.EXPANDED)
            IslandExpansion.EXPANDED -> setExpansion(IslandExpansion.COMPACT)
        }
    }

    fun setMinimal() {
        if (_activities.value.isNotEmpty()) {
            setExpansion(IslandExpansion.MINIMAL)
        }
    }

    fun collapseToCompact() {
        if (_expansion.value == IslandExpansion.EXPANDED) {
            setExpansion(
                if (_activities.value.isEmpty() && _transientAlert.value == null) {
                    IslandExpansion.IDLE
                } else {
                    IslandExpansion.COMPACT
                }
            )
        }
    }

    fun cycleActivity(delta: Int) {
        val size = _activities.value.size
        if (size <= 1) return
        val next = (_activeIndex.value + delta + size) % size
        _activeIndex.value = next
    }

    fun focusSecondaryActivity() {
        if (_activities.value.size > 1) {
            _activeIndex.value = if (_activeIndex.value == 0) 1 else 0
            setExpansion(IslandExpansion.EXPANDED)
        }
    }

    // --- Interactive Controls ---

    fun toggleMediaPlayPause() {
        val handler = mediaTransportHandler
        val media = _activities.value.filterIsInstance<IslandActivity.MediaPlayback>().firstOrNull()
        if (handler != null && media != null && media.packageName.isNotEmpty()) {
            handler.togglePlayPause()
        } else if (media != null) {
            upsertActivity(media.copy(isPlaying = !media.isPlaying), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
        }
    }

    fun skipMediaNext() {
        val handler = mediaTransportHandler
        val media = _activities.value.filterIsInstance<IslandActivity.MediaPlayback>().firstOrNull()
        if (handler != null && media != null && media.packageName.isNotEmpty()) {
            handler.skipNext()
        } else if (media != null) {
            upsertActivity(media.copy(positionMs = 0L), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
        }
    }

    fun skipMediaPrev() {
        val handler = mediaTransportHandler
        val media = _activities.value.filterIsInstance<IslandActivity.MediaPlayback>().firstOrNull()
        if (handler != null && media != null && media.packageName.isNotEmpty()) {
            handler.skipPrevious()
        } else if (media != null) {
            upsertActivity(media.copy(positionMs = 0L), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
        }
    }

    fun seekMedia(positionMs: Long) {
        val handler = mediaTransportHandler
        val media = _activities.value.filterIsInstance<IslandActivity.MediaPlayback>().firstOrNull()
        if (handler != null && media != null && media.packageName.isNotEmpty()) {
            handler.seekTo(positionMs)
        } else if (media != null) {
            upsertActivity(media.copy(positionMs = positionMs), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
        }
    }

    fun openMediaSourceApp() {
        mediaTransportHandler?.openSourceApp()
    }

    fun toggleTimer() {
        val timer = _activities.value.filterIsInstance<IslandActivity.Timer>().firstOrNull() ?: return
        upsertActivity(timer.copy(isRunning = !timer.isRunning), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun stopTimer() = removeActivity("timer")

    fun startStopwatch() {
        upsertActivity(IslandActivity.Stopwatch(elapsedMs = 0L, isRunning = true), expandOnInsert = false)
    }

    fun toggleStopwatch() {
        val sw = _activities.value.filterIsInstance<IslandActivity.Stopwatch>().firstOrNull() ?: return
        upsertActivity(sw.copy(isRunning = !sw.isRunning), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun stopStopwatch() = removeActivity("stopwatch")

    fun toggleCameraPause() {
        val cam = _activities.value.filterIsInstance<IslandActivity.CameraRecording>().firstOrNull() ?: return
        upsertActivity(cam.copy(isPaused = !cam.isPaused), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun setCameraZoom(index: Int) {
        val cam = _activities.value.filterIsInstance<IslandActivity.CameraRecording>().firstOrNull() ?: return
        val labels = listOf("0.5×", "1×", "2×", "3×")
        val clamped = index.coerceIn(0, labels.lastIndex)
        upsertActivity(cam.copy(zoomIndex = clamped, zoomLabel = labels[clamped]), expandOnInsert = true)
    }

    fun stopCameraRec() = removeActivity("camera_rec")

    fun toggleVoiceMemoPause() {
        val memo = _activities.value.filterIsInstance<IslandActivity.VoiceMemo>().firstOrNull() ?: return
        upsertActivity(memo.copy(isPaused = !memo.isPaused), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun stopVoiceMemo() = removeActivity("voice_memo")

    fun stopScreenRec() = removeActivity("screen_rec")

    fun answerIncomingCall() {
        val call = _activities.value.filterIsInstance<IslandActivity.IncomingCall>().firstOrNull() ?: return
        removeActivity(call.id)
        upsertActivity(
            IslandActivity.OngoingCall(
                callerName = call.callerName,
                startedAtMs = System.currentTimeMillis(),
                avatar = call.avatar
            ),
            expandOnInsert = false
        )
    }

    fun declineOrEndCall() {
        removeActivity("call_incoming")
        removeActivity("call_ongoing")
    }

    fun toggleCallMute() {
        val call = _activities.value.filterIsInstance<IslandActivity.OngoingCall>().firstOrNull() ?: return
        upsertActivity(call.copy(isMuted = !call.isMuted), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun toggleCallSpeaker() {
        val call = _activities.value.filterIsInstance<IslandActivity.OngoingCall>().firstOrNull() ?: return
        upsertActivity(call.copy(isSpeakerOn = !call.isSpeakerOn), expandOnInsert = _expansion.value == IslandExpansion.EXPANDED)
    }

    fun endNavigation() = removeActivity("navigation")

    // --- Interactive Live Activity Launchers ---

    fun triggerDemoMusic() {
        upsertActivity(
            IslandActivity.MediaPlayback(
                title = "Sugar On My Tongue",
                artist = "Tyler, The Creator",
                ambientColorArgb = 0xFF7D2020L,
                isPlaying = true,
                positionMs = 81_000L,
                durationMs = 152_000L,
                outputLabel = "AirPods Pro"
            ),
            expandOnInsert = false
        )
    }

    fun triggerDemoPodcast() {
        upsertActivity(
            IslandActivity.MediaPlayback(
                title = "#2387 - Gregg Braden",
                artist = "The Joe Rogan Experience",
                ambientColorArgb = 0xFF28282EL,
                isPlaying = true,
                positionMs = 1_420_000L,
                durationMs = 7_550_000L,
                isPodcast = true
            ),
            expandOnInsert = true
        )
    }

    fun triggerDemoRadio() {
        upsertActivity(
            IslandActivity.MediaPlayback(
                title = "Love Radio",
                artist = "Sugar On My Tongue",
                ambientColorArgb = 0xFF1F3816L,
                isPlaying = true,
                positionMs = 45_000L,
                durationMs = 200_000L,
                isRadio = true,
                radioFreq = 98.4f
            ),
            expandOnInsert = true
        )
    }

    fun triggerDemoIncomingCall() {
        upsertActivity(
            IslandActivity.IncomingCall(callerName = "Tania Castillo", phoneLabel = "mobile"),
            expandOnInsert = false
        )
    }

    fun triggerDemoOngoingCall() {
        upsertActivity(
            IslandActivity.OngoingCall(
                callerName = "Elena Vance",
                startedAtMs = System.currentTimeMillis(),
                elapsedSec = 1202L
            ),
            expandOnInsert = false
        )
    }

    fun triggerDemoNavigation() {
        upsertActivity(
            IslandActivity.Navigation(
                distanceText = "200 m",
                streetName = "on Karl Marx Ave",
                maneuver = ManeuverType.LEFT,
                progressFraction = 0.62f
            ),
            expandOnInsert = false
        )
    }

    fun triggerDemoTimer(seconds: Long = 538L) {
        upsertActivity(
            IslandActivity.Timer(
                label = "Timer",
                totalMs = seconds * 1000L,
                remainingMs = seconds * 1000L,
                isRunning = true
            ),
            expandOnInsert = false
        )
    }

    fun triggerDemoCameraRec() {
        upsertActivity(
            IslandActivity.CameraRecording(elapsedSec = 133L, isPaused = false, zoomLabel = "1×", zoomIndex = 1),
            expandOnInsert = false
        )
    }

    fun triggerDemoVoiceMemo() {
        upsertActivity(IslandActivity.VoiceMemo(elapsedSec = 80L, isPaused = false), expandOnInsert = false)
    }

    fun triggerDemoScreenRec() {
        upsertActivity(IslandActivity.ScreenRecording(elapsedSec = 42L), expandOnInsert = false)
    }

    fun triggerDemoTwinSplit() {
        upsertActivity(
            IslandActivity.MediaPlayback(
                title = "Glow",
                artist = "Echo",
                ambientColorArgb = 0xFF4C2B6EL,
                isPlaying = true,
                positionMs = 80_000L,
                durationMs = 215_000L
            ),
            expandOnInsert = false
        )
        upsertActivity(
            IslandActivity.Timer(
                label = "Timer",
                totalMs = 90_000L,
                remainingMs = 22_000L,
                isRunning = true
            ),
            expandOnInsert = false
        )
    }

    fun triggerTransientBattery(isCharging: Boolean) {
        showTransient(
            TransientAlert.BatteryAlert(
                percent = if (isCharging) 86 else 20,
                isCharging = isCharging,
                isLow = !isCharging,
                estimatedTimeMinutes = if (isCharging) 24 else null
            )
        )
    }

    fun triggerTransientRinger(mode: RingerMode) = showTransient(TransientAlert.RingerAlert(mode = mode))
    fun triggerTransientDnd(enabled: Boolean) = showTransient(TransientAlert.DoNotDisturbAlert(enabled = enabled))
    fun triggerTransientAccessory() = showTransient(TransientAlert.AccessoryConnected(deviceName = "AirPods Pro", batteryPercent = 94))
    fun triggerTransientBiometric() = showTransient(TransientAlert.BiometricVerify(verified = true, label = "Verified"))
    fun triggerTransientAirDrop() = showTransient(TransientAlert.TransferProgress(title = "Nearby Share", subtitle = "1 photo", progress = 0.78f))
    fun triggerTransientGoldenHour() = showTransient(TransientAlert.GoldenHour(minutesRemaining = 4, progress = 0.78f))
    fun triggerDemoPayment(
        provider: NepaliPaymentProvider,
        direction: PaymentDirection,
        amountText: String,
        counterparty: String
    ) = showTransient(
        TransientAlert.PaymentAlert(
            provider = provider,
            direction = direction,
            amountText = amountText,
            counterparty = counterparty
        )
    )

    private fun syncExpansionWithActivities() {
        if (_activities.value.isEmpty() && _transientAlert.value == null) {
            _expansion.value = IslandExpansion.IDLE
        } else if (_expansion.value == IslandExpansion.IDLE) {
            _expansion.value = IslandExpansion.COMPACT
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: IslandStateManager? = null

        fun getInstance(context: Context): IslandStateManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: IslandStateManager(context).also { INSTANCE = it }
            }
        }
    }
}
