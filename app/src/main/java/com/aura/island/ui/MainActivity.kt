package com.aura.island.ui

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.aura.island.service.IslandNotificationListener
import com.aura.island.service.IslandOverlayService
import com.aura.island.state.IslandStateManager

class MainActivity : ComponentActivity() {

    private lateinit var stateManager: IslandStateManager
    private var hasOverlayPermission by mutableStateOf(false)
    private var hasNotifListener by mutableStateOf(false)

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled on resume */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        stateManager = IslandStateManager.getInstance(this)
        refreshPermissions()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (hasOverlayPermission && stateManager.configStore.config.value.enabled) {
            IslandOverlayService.start(this)
        }

        setContent {
            CompanionScreen(
                manager = stateManager,
                hasOverlayPermission = hasOverlayPermission,
                hasNotifListener = hasNotifListener,
                onRequestOverlay = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                },
                onRequestNotifListener = {
                    startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                },
                onToggleOverlayService = { enabled ->
                    stateManager.configStore.update { it.copy(enabled = enabled) }
                    if (enabled && Settings.canDrawOverlays(this)) {
                        IslandOverlayService.start(this)
                    } else {
                        IslandOverlayService.stop(this)
                    }
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
        if (hasOverlayPermission && stateManager.configStore.config.value.enabled) {
            IslandOverlayService.start(this)
        }
    }

    private fun refreshPermissions() {
        hasOverlayPermission = Settings.canDrawOverlays(this)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: ""
        val cn = ComponentName(this, IslandNotificationListener::class.java).flattenToString()
        hasNotifListener = flat.contains(cn)
    }
}
