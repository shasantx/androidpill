package com.aura.island.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.island.adaptation.DeviceDisplayProfile
import com.aura.island.model.IslandActivity
import com.aura.island.model.IslandConfig
import com.aura.island.model.IslandExpansion
import com.aura.island.model.IslandPreset
import com.aura.island.model.IslandTheme
import com.aura.island.model.NepaliPaymentProvider
import com.aura.island.model.PaymentDirection
import com.aura.island.model.RingerMode
import com.aura.island.state.IslandStateManager
import com.aura.island.ui.island.IslandIcons
import com.aura.island.ui.island.IslandMotion
import com.aura.island.ui.island.PaymentProviderLogo
import kotlin.math.roundToInt

private val BgCanvas = Color(0xFF0A0A0D)
private val SurfaceCard = Color(0xFF16161B)
private val SurfaceElevated = Color(0xFF212129)
private val BorderHairline = Color(0xFF262630)
private val TextPrimary = Color(0xFFFAFAFA)
private val TextSecondary = Color(0xFF8E8E98)
private val AccentBlue = Color(0xFF0A84FF)
private val AccentIndigo = Color(0xFF6366F1)
private val AccentGreen = Color(0xFF34C759)
private val AccentAmber = Color(0xFFFF9F0A)
private val AccentRed = Color(0xFFFF453A)

@Composable
fun CompanionScreen(
    manager: IslandStateManager,
    hasOverlayPermission: Boolean,
    hasNotifListener: Boolean,
    onRequestOverlay: () -> Unit,
    onRequestNotifListener: () -> Unit,
    onToggleOverlayService: (Boolean) -> Unit
) {
    val config by manager.configStore.config.collectAsState()
    val profile by manager.displayProfile.collectAsState()
    val activities by manager.activities.collectAsState()
    val expansion by manager.expansion.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val title = when (selectedTab) {
                0 -> "AuraIsland"
                1 -> "Activities"
                else -> "Settings"
            }
            TopHeader(
                title = title,
                enabled = config.enabled,
                allReady = hasOverlayPermission && hasNotifListener,
                onToggle = onToggleOverlayService
            )

            Crossfade(
                targetState = selectedTab,
                modifier = Modifier.weight(1f),
                label = "tabCrossfade"
            ) { tab ->
                when (tab) {
                    0 -> HomeTab(
                        manager = manager,
                        config = config,
                        profile = profile,
                        activities = activities,
                        expansion = expansion,
                        hasOverlayPermission = hasOverlayPermission,
                        hasNotifListener = hasNotifListener,
                        onRequestOverlay = onRequestOverlay,
                        onRequestNotifListener = onRequestNotifListener
                    )
                    1 -> ActivitiesTab(manager = manager)
                    else -> CustomizeTab(manager = manager, config = config)
                }
            }
        }

        // Floating Pill Bottom Navigation Bar (matching reference UI)
        FloatingPillNavBar(
            selectedTab = selectedTab,
            onSelect = { selectedTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        )
    }
}

@Composable
private fun TopHeader(
    title: String,
    enabled: Boolean,
    allReady: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.6).sp
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                !enabled -> TextSecondary
                                allReady -> AccentGreen
                                else -> AccentAmber
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        !enabled -> "Paused"
                        allReady -> "Active"
                        else -> "Setup Required"
                    },
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SurfaceElevated
            )
        )
    }
}

@Composable
private fun HomeTab(
    manager: IslandStateManager,
    config: IslandConfig,
    profile: DeviceDisplayProfile?,
    activities: List<IslandActivity>,
    expansion: IslandExpansion,
    hasOverlayPermission: Boolean,
    hasNotifListener: Boolean,
    onRequestOverlay: () -> Unit,
    onRequestNotifListener: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Live Overlay Controls
        SettingsGroup {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activities.isEmpty()) "Dynamic Pill Ready" else "${activities.size} Live ${if (activities.size == 1) "Activity" else "Activities"}",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (activities.isEmpty()) {
                                "Listening for music, calls, timers & payments"
                            } else {
                                "Current state: ${expansion.name.lowercase().replaceFirstChar { it.uppercase() }}"
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    if (activities.isNotEmpty()) {
                        Text(
                            text = "Clear",
                            color = AccentRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { manager.clearAll() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActionTile(
                        label = if (expansion == IslandExpansion.EXPANDED) "Collapse" else "Expand",
                        modifier = Modifier.weight(1f),
                        enabled = activities.isNotEmpty()
                    ) { manager.toggleExpanded() }
                    ActionTile(
                        label = "Minimize",
                        modifier = Modifier.weight(1f),
                        enabled = activities.isNotEmpty()
                    ) { manager.setMinimal() }
                    ActionTile(
                        label = "Cycle",
                        modifier = Modifier.weight(1f),
                        enabled = activities.size > 1
                    ) { manager.cycleActivity(1) }
                }
            }
        }

        // System Access
        Column {
            SectionLabel("System Access")
            SettingsGroup {
                PermissionRow(
                    title = "Display Over Other Apps",
                    subtitle = "Floating Dynamic Island overlay",
                    granted = hasOverlayPermission,
                    onClick = onRequestOverlay
                )
                GroupDivider()
                PermissionRow(
                    title = "Notification & Media Access",
                    subtitle = "Spotify, calls, maps, eSewa, Khalti & alerts",
                    granted = hasNotifListener,
                    onClick = onRequestNotifListener
                )
            }
        }

        // Presets
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("Presets")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Save",
                        color = AccentIndigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { manager.configStore.saveCustomSnapshot() }
                    )
                    Text(
                        text = "Restore",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { manager.configStore.restoreCustomSnapshot() }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IslandPreset.entries.forEach { preset ->
                    val selected = config.preset == preset
                    Column(
                        modifier = Modifier
                            .width(124.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceCard)
                            .border(
                                1.5.dp,
                                if (selected) AccentIndigo else BorderHairline,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { manager.configStore.update { it.applyPreset(preset) } }
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(11.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = preset.label,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Quick Cutout Alignment
        Column {
            SectionLabel("Position & Cutout Alignment")
            SettingsGroup {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (profile != null) {
                        Text(
                            text = "${profile.cutoutPlacement.name.replace('_', ' ')} • ${profile.screenWidthDp.roundToInt()}×${profile.screenHeightDp.roundToInt()} dp",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    CalibrationSlider("Horizontal Offset", config.offsetXdp, -100f..100f, "dp") { v ->
                        manager.configStore.update { it.copy(offsetXdp = v, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Top Margin", config.offsetYdp, 0f..56f, "dp") { v ->
                        manager.configStore.update { it.copy(offsetYdp = v, preset = IslandPreset.CUSTOM) }
                    }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun ActivitiesTab(manager: IslandStateManager) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            SectionLabel("Nepali Payments (Official Themes)")
            SettingsGroup {
                PaymentActionRow(NepaliPaymentProvider.ESEWA, "eSewa Payment Sent", "Rs. 1,250 • Himalayan Java") {
                    manager.triggerDemoPayment(NepaliPaymentProvider.ESEWA, PaymentDirection.SENT, "Rs. 1,250", "Himalayan Java")
                }
                GroupDivider()
                PaymentActionRow(NepaliPaymentProvider.KHALTI, "Khalti Received", "Rs. 4,500 • Aarav Shrestha") {
                    manager.triggerDemoPayment(NepaliPaymentProvider.KHALTI, PaymentDirection.RECEIVED, "Rs. 4,500", "Aarav Shrestha")
                }
                GroupDivider()
                PaymentActionRow(NepaliPaymentProvider.IME_PAY, "IME Pay Sent", "Rs. 850 • Ncell Topup") {
                    manager.triggerDemoPayment(NepaliPaymentProvider.IME_PAY, PaymentDirection.SENT, "Rs. 850", "Ncell Topup")
                }
                GroupDivider()
                PaymentActionRow(NepaliPaymentProvider.FONEPAY, "Fonepay QR Paid", "Rs. 320 • Bhat-Bhateni") {
                    manager.triggerDemoPayment(NepaliPaymentProvider.FONEPAY, PaymentDirection.SENT, "Rs. 320", "Bhat-Bhateni")
                }
                GroupDivider()
                PaymentActionRow(NepaliPaymentProvider.CONNECT_IPS, "connectIPS Transfer", "Rs. 12,000 • Bank Transfer") {
                    manager.triggerDemoPayment(NepaliPaymentProvider.CONNECT_IPS, PaymentDirection.SENT, "Rs. 12,000", "NIC Asia Bank")
                }
            }
        }

        Column {
            SectionLabel("Media & Audio")
            SettingsGroup {
                ActivityActionRow("Music Player", "Album art glow, scrubber & controls", AccentBlue, IslandIcons.Play) {
                    manager.triggerDemoMusic()
                }
                GroupDivider()
                ActivityActionRow("Twin-Pill Split", "Music + detached Timer bubble", AccentAmber, IslandIcons.Sparkles) {
                    manager.triggerDemoTwinSplit()
                }
                GroupDivider()
                ActivityActionRow("Podcast Player", "Episode progress & playback", AccentBlue, IslandIcons.Airplay) {
                    manager.triggerDemoPodcast()
                }
                GroupDivider()
                ActivityActionRow("FM Radio Tuner", "Live frequency dial", AccentGreen, IslandIcons.Speaker) {
                    manager.triggerDemoRadio()
                }
            }
        }

        Column {
            SectionLabel("Calls & Navigation")
            SettingsGroup {
                ActivityActionRow("Incoming Call", "Answer & decline controls", AccentGreen, IslandIcons.Phone) {
                    manager.triggerDemoIncomingCall()
                }
                GroupDivider()
                ActivityActionRow("Ongoing Call", "Live timer, mute & speaker", AccentGreen, IslandIcons.Speaker) {
                    manager.triggerDemoOngoingCall()
                }
                GroupDivider()
                ActivityActionRow("Turn-by-Turn Navigation", "Maneuver arrow & route progress", AccentBlue, IslandIcons.TurnLeft) {
                    manager.triggerDemoNavigation()
                }
                GroupDivider()
                ActivityActionRow("Golden Hour", "Solar arc & countdown", AccentAmber, IslandIcons.Sparkles) {
                    manager.triggerTransientGoldenHour()
                }
            }
        }

        Column {
            SectionLabel("Timers & Recording")
            SettingsGroup {
                ActivityActionRow("Countdown Timer", "08:58 with pause & stop", AccentAmber, IslandIcons.Pause) {
                    manager.triggerDemoTimer()
                }
                GroupDivider()
                ActivityActionRow("Stopwatch", "Live elapsed counter", AccentGreen, IslandIcons.Play) {
                    manager.startStopwatch()
                }
                GroupDivider()
                ActivityActionRow("Camera Recording", "REC indicator & zoom ruler (0.5×–3×)", AccentRed, IslandIcons.CameraVideo) {
                    manager.triggerDemoCameraRec()
                }
                GroupDivider()
                ActivityActionRow("Voice Memo", "Live red audio waveform", AccentRed, IslandIcons.MicOff) {
                    manager.triggerDemoVoiceMemo()
                }
                GroupDivider()
                ActivityActionRow("Screen Recording", "Elapsed counter & stop pill", AccentRed, IslandIcons.StopSquare) {
                    manager.triggerDemoScreenRec()
                }
            }
        }

        Column {
            SectionLabel("System & Security")
            SettingsGroup {
                ActivityActionRow("Charging", "86% with bolt indicator", AccentGreen, IslandIcons.Bolt) {
                    manager.triggerTransientBattery(true)
                }
                GroupDivider()
                ActivityActionRow("Low Battery", "20% warning alert", AccentRed, IslandIcons.Bolt) {
                    manager.triggerTransientBattery(false)
                }
                GroupDivider()
                ActivityActionRow("Silent Mode", "Ringer muted indicator", AccentRed, IslandIcons.BellOff) {
                    manager.triggerTransientRinger(RingerMode.SILENT)
                }
                GroupDivider()
                ActivityActionRow("Do Not Disturb", "Focus status indicator", AccentIndigo, IslandIcons.Moon) {
                    manager.triggerTransientDnd(true)
                }
                GroupDivider()
                ActivityActionRow("Bluetooth Audio", "AirPods Pro connected", TextPrimary, IslandIcons.Headphones) {
                    manager.triggerTransientAccessory()
                }
                GroupDivider()
                ActivityActionRow("Biometric Verified", "Square unlock confirmation", AccentGreen, IslandIcons.Check) {
                    manager.triggerTransientBiometric()
                }
                GroupDivider()
                ActivityActionRow("Nearby Share", "Transfer progress ring", AccentBlue, IslandIcons.Airplay) {
                    manager.triggerTransientAirDrop()
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun CustomizeTab(
    manager: IslandStateManager,
    config: IslandConfig
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Visual Appearance Cards (matching reference Settings UI)
        Column {
            SectionLabel("Appearance")
            SettingsGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemePreviewCard(
                        label = "System",
                        theme = IslandTheme.SYSTEM,
                        selected = config.theme == IslandTheme.SYSTEM,
                        modifier = Modifier.weight(1f)
                    ) { manager.configStore.update { it.copy(theme = IslandTheme.SYSTEM, preset = IslandPreset.CUSTOM) } }

                    ThemePreviewCard(
                        label = "Pure Black",
                        theme = IslandTheme.PURE_BLACK,
                        selected = config.theme == IslandTheme.PURE_BLACK,
                        modifier = Modifier.weight(1f)
                    ) { manager.configStore.update { it.copy(theme = IslandTheme.PURE_BLACK, preset = IslandPreset.CUSTOM) } }

                    ThemePreviewCard(
                        label = "Dark",
                        theme = IslandTheme.DARK,
                        selected = config.theme == IslandTheme.DARK,
                        modifier = Modifier.weight(1f)
                    ) { manager.configStore.update { it.copy(theme = IslandTheme.DARK, preset = IslandPreset.CUSTOM) } }
                }
            }
        }

        // Dimensions
        Column {
            SectionLabel("Island Sizing")
            SettingsGroup {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalibrationSlider("Idle Width", config.idleWidthDp, 72f..170f, "dp") { v ->
                        manager.configStore.update { it.copy(idleWidthDp = v, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Compact Width", config.compactWidthDp, 136f..240f, "dp") { v ->
                        manager.configStore.update { it.copy(compactWidthDp = v, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Compact Height", config.compactHeightDp, 26f..42f, "dp") { v ->
                        manager.configStore.update { it.copy(compactHeightDp = v, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Expanded Width", config.expandedWidthDp, 280f..400f, "dp") { v ->
                        manager.configStore.update { it.copy(expandedWidthDp = v, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Corner Radius", config.cornerRadiusScale * 100f, 50f..130f, "%") { v ->
                        manager.configStore.update { it.copy(cornerRadiusScale = v / 100f, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Opacity", config.backgroundOpacity * 100f, 55f..100f, "%") { v ->
                        manager.configStore.update { it.copy(backgroundOpacity = v / 100f, preset = IslandPreset.CUSTOM) }
                    }
                }
            }
        }

        // Motion & Physics
        Column {
            SectionLabel("Motion & Physics")
            SettingsGroup {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalibrationSlider("Animation Speed", config.animationSpeed * 100f, 50f..180f, "%") { v ->
                        manager.configStore.update { it.copy(animationSpeed = v / 100f, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Spring Bounce", config.springIntensity * 100f, 30f..140f, "%") { v ->
                        manager.configStore.update { it.copy(springIntensity = v / 100f, preset = IslandPreset.CUSTOM) }
                    }
                    CalibrationSlider("Auto-Collapse Delay", config.autoCollapseDelayMs / 1000f, 0f..20f, "s") { v ->
                        manager.configStore.update { it.copy(autoCollapseDelayMs = (v.roundToInt() * 1000L), preset = IslandPreset.CUSTOM) }
                    }
                }
            }
        }

        // Behavior & Listeners
        Column {
            SectionLabel("Behavior & Listeners")
            SettingsGroup {
                ToggleRow("Follow Camera Cutout", config.followCutout) { v ->
                    manager.configStore.update { it.copy(followCutout = v) }
                }
                GroupDivider()
                ToggleRow("Show Idle Pill", config.showIdlePill) { v ->
                    manager.configStore.update { it.copy(showIdlePill = v) }
                }
                GroupDivider()
                ToggleRow("Subtle Border", config.showBorder) { v ->
                    manager.configStore.update { it.copy(showBorder = v) }
                }
                GroupDivider()
                ToggleRow("Haptic Feedback", config.hapticFeedback) { v ->
                    manager.configStore.update { it.copy(hapticFeedback = v) }
                }
                GroupDivider()
                ToggleRow("Media & Podcasts", config.enableMedia) { v ->
                    manager.configStore.update { it.copy(enableMedia = v) }
                }
                GroupDivider()
                ToggleRow("Calls", config.enableCalls) { v ->
                    manager.configStore.update { it.copy(enableCalls = v) }
                }
                GroupDivider()
                ToggleRow("Turn-by-Turn Navigation", config.enableNavigation) { v ->
                    manager.configStore.update { it.copy(enableNavigation = v) }
                }
                GroupDivider()
                ToggleRow("Notifications, Downloads & Payments", config.enableNotifications) { v ->
                    manager.configStore.update { it.copy(enableNotifications = v) }
                }
                GroupDivider()
                ToggleRow("System Alerts (Battery, DND, BT)", config.enableSystemAlerts) { v ->
                    manager.configStore.update { it.copy(enableSystemAlerts = v) }
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
private fun ThemePreviewCard(
    label: String,
    theme: IslandTheme,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    when (theme) {
                        IslandTheme.SYSTEM -> Color(0xFF282832)
                        IslandTheme.PURE_BLACK -> Color(0xFF060608)
                        else -> Color(0xFF1E1E26)
                    }
                )
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) AccentIndigo else BorderHairline,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(onClick = onClick)
        ) {
            if (theme == IslandTheme.SYSTEM) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .fillMaxHeight()
                        .background(Color(0xFFE5E7EB))
                )
            }
            // Mini Dynamic Island inside phone mockup
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .width(28.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(AccentIndigo),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (selected) TextPrimary else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun FloatingPillNavBar(
    selectedTab: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple("Home", IslandIcons.Home, 0),
        Triple("Activities", IslandIcons.Sparkles, 1),
        Triple("Settings", IslandIcons.Sliders, 2)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(31.dp))
            .background(Color(0xF018181E))
            .border(0.75.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(31.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, icon, index) ->
            val active = selectedTab == index
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (active) Color(0xFF282832) else Color.Transparent)
                    .clickable { onSelect(index) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) TextPrimary else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    color = if (active) TextPrimary else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        color = TextPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 10.dp, start = 2.dp)
    )
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(0.5.dp, BorderHairline, RoundedCornerShape(18.dp)),
        content = content
    )
}

@Composable
private fun GroupDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(0.5.dp)
            .background(BorderHairline)
    )
}

@Composable
private fun ActionTile(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) SurfaceElevated else SurfaceElevated.copy(alpha = 0.45f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.5f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (granted) AccentGreen else AccentAmber)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (granted) "Active" else "Grant",
                color = if (granted) AccentGreen else AccentBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PaymentActionRow(
    provider: NepaliPaymentProvider,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PaymentProviderLogo(provider = provider, size = 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = "Run",
            color = AccentBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ActivityActionRow(
    title: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            text = "Run",
            color = AccentBlue,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CalibrationSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    unit: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextPrimary, fontSize = 13.sp)
            Text(
                text = "${value.roundToInt()} $unit",
                color = AccentIndigo,
                fontSize = 13.sp,
                style = IslandMotion.TabularTimerStyle
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = AccentIndigo,
                inactiveTrackColor = Color(0xFF27272F)
            )
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = TextPrimary, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentIndigo,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SurfaceElevated
            )
        )
    }
}
