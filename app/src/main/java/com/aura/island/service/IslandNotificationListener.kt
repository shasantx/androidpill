package com.aura.island.service

import android.app.Notification
import android.content.ComponentName
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.aura.island.model.IslandActivity
import com.aura.island.model.ManeuverType
import com.aura.island.model.NepaliPaymentParser
import com.aura.island.state.IslandStateManager
import com.aura.island.util.ColorExtractor

class IslandNotificationListener : NotificationListenerService() {

    private lateinit var stateManager: IslandStateManager
    private var mediaSessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null
    private var lastSyncedKey: String = ""
    private var lastSyncedPlaying: Boolean? = null
    private var lastSyncedPosMs: Long = -1L

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncMediaFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncMediaFromController(activeController)
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachPrimaryMediaController(controllers.orEmpty())
    }

    override fun onCreate() {
        super.onCreate()
        stateManager = IslandStateManager.getInstance(this)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        stateManager.notificationDismissHandler = { sbnKey ->
            runCatching { cancelNotification(sbnKey) }
        }
        mediaSessionManager = getSystemService(MediaSessionManager::class.java)
        val component = ComponentName(this, IslandNotificationListener::class.java)
        try {
            mediaSessionManager?.addOnActiveSessionsChangedListener(sessionsListener, component)
            val controllers = mediaSessionManager?.getActiveSessions(component).orEmpty()
            attachPrimaryMediaController(controllers)
        } catch (_: SecurityException) {
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        } catch (_: Exception) {
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        stateManager.mediaTransportHandler = null
        stateManager.notificationDismissHandler = null
    }

    private fun attachPrimaryMediaController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = chosen
            chosen?.registerCallback(controllerCallback)
        }

        if (chosen != null) {
            stateManager.mediaTransportHandler = object : IslandStateManager.MediaTransportHandler {
                override fun togglePlayPause() {
                    val isPlaying = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
                    if (isPlaying) chosen.transportControls.pause() else chosen.transportControls.play()
                }

                override fun skipNext() = chosen.transportControls.skipToNext()
                override fun skipPrevious() = chosen.transportControls.skipToPrevious()
                override fun seekTo(positionMs: Long) = chosen.transportControls.seekTo(positionMs)
                override fun openSourceApp() {
                    val launchIntent = packageManager.getLaunchIntentForPackage(chosen.packageName)
                    launchIntent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (launchIntent != null) startActivity(launchIntent)
                }
            }
            syncMediaFromController(chosen)
        } else {
            stateManager.mediaTransportHandler = null
        }
    }

    private fun syncMediaFromController(controller: MediaController?) {
        if (controller == null || !stateManager.configStore.config.value.enableMedia) return
        val state = controller.playbackState ?: return
        val metadata = controller.metadata ?: return

        val isPlaying = state.state == PlaybackState.STATE_PLAYING || state.state == PlaybackState.STATE_BUFFERING
        if (state.state == PlaybackState.STATE_STOPPED || state.state == PlaybackState.STATE_NONE) {
            stateManager.removeActivity("media")
            return
        }

        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE) ?: return
        val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: "Unknown Artist"

        val cacheKey = "${controller.packageName}|$title|$artist"
        var art: Bitmap? = stateManager.artworkCache.get(cacheKey)
        if (art == null || art.isRecycled) {
            art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
            if (art != null) {
                stateManager.artworkCache.put(cacheKey, art)
            }
        }

        val ambient = stateManager.ambientColorCache.get(cacheKey) ?: run {
            val extracted = ColorExtractor.extractAmbientColor(art)
            stateManager.ambientColorCache.put(cacheKey, extracted)
            extracted
        }

        val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(1L)
        val position = state.position.coerceIn(0L, duration)

        // Skip redundant StateFlow emissions when track, play state, and position haven't meaningfully changed
        val posDelta = kotlin.math.abs(position - lastSyncedPosMs)
        if (cacheKey == lastSyncedKey && isPlaying == lastSyncedPlaying && posDelta < 900L) {
            return
        }
        lastSyncedKey = cacheKey
        lastSyncedPlaying = isPlaying
        lastSyncedPosMs = position

        stateManager.upsertActivity(
            IslandActivity.MediaPlayback(
                id = "media",
                packageName = controller.packageName,
                title = title,
                artist = artist,
                albumArt = art,
                ambientColorArgb = ambient,
                isPlaying = isPlaying,
                positionMs = position,
                durationMs = duration
            ),
            expandOnInsert = false
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName == packageName) return
        val cfg = stateManager.configStore.config.value
        if (sbn.packageName in cfg.blockedPackages) return

        val notif = sbn.notification ?: return
        val extras = notif.extras ?: return

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return

        // 1. Calls
        if (cfg.enableCalls && notif.category == Notification.CATEGORY_CALL) {
            stateManager.upsertActivity(
                IslandActivity.IncomingCall(
                    id = "call_incoming",
                    callerName = title.ifBlank { "Incoming Call" },
                    phoneLabel = text.ifBlank { "mobile" }
                ),
                expandOnInsert = false
            )
            return
        }

        // 2. Navigation (Google Maps / Waze)
        if (cfg.enableNavigation && (sbn.packageName == "com.google.android.apps.maps" || sbn.packageName == "com.waze")) {
            val maneuver = when {
                text.contains("right", ignoreCase = true) || title.contains("right", ignoreCase = true) -> ManeuverType.RIGHT
                text.contains("straight", ignoreCase = true) -> ManeuverType.STRAIGHT
                else -> ManeuverType.LEFT
            }
            stateManager.upsertActivity(
                IslandActivity.Navigation(
                    id = "navigation",
                    distanceText = title.ifBlank { "200 m" },
                    streetName = text.ifBlank { "Continue ahead" },
                    maneuver = maneuver
                ),
                expandOnInsert = false
            )
            return
        }

        // 3. Nepali Payment Notifications (eSewa, Khalti, IME Pay, Fonepay, connectIPS)
        NepaliPaymentParser.parseNotification(sbn.packageName, title, text)?.let { paymentAlert ->
            val iconBmp = loadAppIconBitmap(sbn.packageName)
            stateManager.showTransient(paymentAlert.copy(appIcon = iconBmp))
            return
        }

        // 4. Downloads & App Updates (EXTRA_PROGRESS)
        val maxProgress = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0)
        val progress = extras.getInt(Notification.EXTRA_PROGRESS, -1)
        val indeterminate = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
        if (maxProgress > 0 && progress in 0..maxProgress) {
            val fraction = progress.toFloat() / maxProgress.toFloat()
            stateManager.upsertActivity(
                IslandActivity.DownloadProgress(
                    id = "dl_${sbn.key}",
                    packageName = sbn.packageName,
                    title = title.ifBlank { "Downloading" },
                    subtitle = text.ifBlank { "${(fraction * 100).toInt()}%" },
                    progressFraction = fraction,
                    isIndeterminate = indeterminate
                ),
                expandOnInsert = false
            )
            return
        }

        // 4. Standard notifications (avoid duplicating media/ongoing noise)
        if (cfg.enableNotifications && !sbn.isOngoing && notif.category != Notification.CATEGORY_TRANSPORT) {
            val appLabel = try {
                val appInfo = packageManager.getApplicationInfo(sbn.packageName, 0)
                packageManager.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                sbn.packageName
            }
            stateManager.upsertActivity(
                IslandActivity.NotificationAlert(
                    id = "notif_${sbn.key}",
                    sbnKey = sbn.key,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title,
                    text = text
                ),
                expandOnInsert = false
            )
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.notification?.category == Notification.CATEGORY_CALL) {
            stateManager.removeActivity("call_incoming")
        }
        if (sbn.packageName == "com.google.android.apps.maps" || sbn.packageName == "com.waze") {
            stateManager.removeActivity("navigation")
        }
        stateManager.removeActivity("dl_${sbn.key}")
        stateManager.removeActivity("notif_${sbn.key}")
    }

    private fun loadAppIconBitmap(pkg: String): Bitmap? {
        return runCatching {
            val drawable = packageManager.getApplicationIcon(pkg)
            val w = drawable.intrinsicWidth.coerceIn(48, 128)
            val h = drawable.intrinsicHeight.coerceIn(48, 128)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bmp)
            drawable.setBounds(0, 0, w, h)
            drawable.draw(canvas)
            bmp
        }.getOrNull()
    }
}
