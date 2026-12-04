package com.aura.island.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.aura.island.R
import com.aura.island.model.RingerMode
import com.aura.island.model.TransientAlert
import com.aura.island.state.IslandStateManager
import com.aura.island.ui.MainActivity
import com.aura.island.ui.island.DynamicIslandHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class IslandOverlayService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private lateinit var windowManager: WindowManager
    private lateinit var stateManager: IslandStateManager
    private var overlayView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var lastChargingState: Boolean? = null
    private var lowBatteryNotified = false
    private var lastRingerMode: Int? = null
    private var lastInterruptionFilter: Int? = null

    private val systemReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    val pct = (level * 100) / scale

                    if (lastChargingState != null && lastChargingState != isCharging && isCharging) {
                        val bm = getSystemService(BatteryManager::class.java)
                        val estMin = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val remMs = bm.computeChargeTimeRemaining()
                            if (remMs > 0L) (remMs / 60_000L).toInt().coerceAtLeast(1) else null
                        } else null
                        stateManager.showTransient(
                            TransientAlert.BatteryAlert(
                                percent = pct,
                                isCharging = true,
                                isLow = false,
                                estimatedTimeMinutes = estMin
                            )
                        )
                    }
                    lastChargingState = isCharging

                    if (!isCharging && pct <= 20 && !lowBatteryNotified) {
                        lowBatteryNotified = true
                        stateManager.showTransient(
                            TransientAlert.BatteryAlert(percent = pct, isCharging = false, isLow = true)
                        )
                    } else if (pct > 25) {
                        lowBatteryNotified = false
                    }
                }

                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    val mode = intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, AudioManager.RINGER_MODE_NORMAL)
                    if (lastRingerMode != null && lastRingerMode != mode) {
                        val mapped = when (mode) {
                            AudioManager.RINGER_MODE_SILENT -> RingerMode.SILENT
                            AudioManager.RINGER_MODE_VIBRATE -> RingerMode.VIBRATE
                            else -> RingerMode.NORMAL
                        }
                        stateManager.showTransient(TransientAlert.RingerAlert(mode = mapped))
                    }
                    lastRingerMode = mode
                }

                NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED -> {
                    val nm = getSystemService(NotificationManager::class.java)
                    val filter = nm.currentInterruptionFilter
                    if (lastInterruptionFilter != null && lastInterruptionFilter != filter) {
                        val dndEnabled = filter != NotificationManager.INTERRUPTION_FILTER_ALL
                        stateManager.showTransient(TransientAlert.DoNotDisturbAlert(enabled = dndEnabled))
                    }
                    lastInterruptionFilter = filter
                }

                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val name = try {
                        device?.name ?: "Bluetooth Audio"
                    } catch (_: SecurityException) {
                        "Bluetooth Audio"
                    }
                    stateManager.showTransient(TransientAlert.AccessoryConnected(deviceName = name))
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        stateManager = IslandStateManager.getInstance(this)
        windowManager = getSystemService(WindowManager::class.java)

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildForegroundNotification())

        if (Settings.canDrawOverlays(this)) {
            attachOverlay()
        }
        registerSystemReceivers()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlayView == null && Settings.canDrawOverlays(this)) {
            attachOverlay()
        }
        return START_STICKY
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOverlay() {
        if (overlayView != null) return

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = dpToPx(stateManager.configStore.config.value.offsetXdp)
            y = 0
            windowAnimations = 0
        }
        layoutParams = params

        val view = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@IslandOverlayService)
            setViewTreeViewModelStoreOwner(this@IslandOverlayService)
            setViewTreeSavedStateRegistryOwner(this@IslandOverlayService)

            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE) {
                    stateManager.collapseToCompact()
                }
                false
            }

            setContent {
                val cfg by stateManager.configStore.config.collectAsState()
                if (cfg.enabled) {
                    Box(
                        modifier = Modifier.wrapContentSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        DynamicIslandHost(manager = stateManager, config = cfg)
                    }
                }
            }
        }

        overlayView = view
        windowManager.addView(view, params)

        serviceScope.launch {
            stateManager.configStore.config.collect { cfg ->
                updateOverlayPosition()
            }
        }
        serviceScope.launch {
            stateManager.displayProfile.collect {
                updateOverlayPosition()
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        stateManager.refreshDisplayProfile(this)
        updateOverlayPosition()
    }

    private fun updateOverlayPosition() {
        val lp = layoutParams ?: return
        val cfg = stateManager.configStore.config.value
        val profile = stateManager.displayProfile.value
        val resolvedXdp = profile?.resolveOverlayOffsetXdp(
            pillWidthDp = cfg.idleWidthDp,
            userOffsetXdp = cfg.offsetXdp,
            followCutout = cfg.followCutout
        ) ?: cfg.offsetXdp
        val targetX = dpToPx(resolvedXdp)
        if (lp.x != targetX) {
            lp.x = targetX
            overlayView?.let { v ->
                if (v.isAttachedToWindow) {
                    windowManager.updateViewLayout(v, lp)
                }
            }
        }
    }

    private fun registerSystemReceivers() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(systemReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(systemReceiver, filter)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.overlay_channel_name),
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = getString(R.string.overlay_channel_desc)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_island_launcher)
            .setContentTitle("AuraIsland Active")
            .setContentText("Dynamic Island overlay is running")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(pending)
            .build()
    }

    private fun dpToPx(dp: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics).toInt()

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        try {
            unregisterReceiver(systemReceiver)
        } catch (_: IllegalArgumentException) {
        }
        overlayView?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        overlayView = null
        serviceScope.cancel()
        store.clear()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "aura_island_overlay"
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, IslandOverlayService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, IslandOverlayService::class.java))
        }
    }
}
