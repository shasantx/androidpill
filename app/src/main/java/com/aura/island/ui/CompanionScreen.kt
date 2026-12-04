package com.aura.island.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.island.model.IslandPreset
import com.aura.island.model.IslandTheme
import com.aura.island.model.NepaliPaymentProvider
import com.aura.island.model.PaymentDirection
import com.aura.island.model.RingerMode
import com.aura.island.state.IslandStateManager
import com.aura.island.ui.island.DynamicIslandHost
import com.aura.island.ui.island.IslandMotion
import kotlin.math.roundToInt

private val BgCanvas = Color(0xFF09090B)
private val SurfaceCard = Color(0xFF121216)
private val BorderHairline = Color(0xFF22222A)
private val TextPrimary = Color(0xFFFAFAFA)
private val TextSecondary = Color(0xFF9CA3AF)
private val AccentBlue = Color(0xFF0A84FF)
private val AccentGreen = Color(0xFF34C759)
private val AccentAmber = Color(0xFFFF9F0A)

@OptIn(ExperimentalLayoutApi::class)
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
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AuraIsland",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = profile?.let {
                        "${it.cutoutPlacement.name.replace('_', ' ')} • ${it.screenWidthDp.roundToInt()}×${it.screenHeightDp.roundToInt()} dp"
                    } ?: "Dynamic Pill Studio & System Bridge",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = config.enabled,
                onCheckedChange = onToggleOverlayService,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = AccentGreen,
                    uncheckedTrackColor = Color(0xFF27272F)
                )
            )
        }

        Spacer(Modifier.height(16.dp))

        // Live Interactive Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF16161C))
                .border(1.dp, BorderHairline, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "Tap to expand • Long-press to minimize • Swipe up/side",
                color = TextSecondary.copy(alpha = 0.65f),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
            DynamicIslandHost(
                manager = manager,
                config = config.copy(offsetYdp = 14f)
            )
        }

        Spacer(Modifier.height(18.dp))

        // Presets Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("Presets")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Save Custom",
                    color = AccentBlue,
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
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IslandPreset.entries.forEach { preset ->
                val selected = config.preset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) AccentBlue else SurfaceCard)
                        .border(1.dp, if (selected) AccentBlue else BorderHairline, RoundedCornerShape(14.dp))
                        .clickable { manager.configStore.update { it.applyPreset(preset) } }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = preset.label,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // System Permissions
        SectionHeader("System Access")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
        ) {
            PermissionRow(
                title = "Display Over Other Apps",
                subtitle = "Required for floating Dynamic Island",
                granted = hasOverlayPermission,
                onClick = onRequestOverlay
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(BorderHairline))
            PermissionRow(
                title = "Notification & Media Access",
                subtitle = "Live music, calls, maps, downloads & alerts",
                granted = hasNotifListener,
                onClick = onRequestNotifListener
            )
        }

        Spacer(Modifier.height(22.dp))

        // Live Activities
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("Live Activity Triggers")
            Text(
                text = "Clear All",
                color = AccentBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { manager.clearAll() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TriggerChip("Music", AccentBlue) { manager.triggerDemoMusic() }
            TriggerChip("Podcast", AccentBlue) { manager.triggerDemoPodcast() }
            TriggerChip("FM Radio", AccentGreen) { manager.triggerDemoRadio() }
            TriggerChip("Twin Split", AccentAmber) { manager.triggerDemoTwinSplit() }
            TriggerChip("Incoming Call", AccentGreen) { manager.triggerDemoIncomingCall() }
            TriggerChip("Ongoing Call", AccentGreen) { manager.triggerDemoOngoingCall() }
            TriggerChip("Navigation", AccentBlue) { manager.triggerDemoNavigation() }
            TriggerChip("Timer 08:58", AccentAmber) { manager.triggerDemoTimer() }
            TriggerChip("Stopwatch", AccentGreen) { manager.startStopwatch() }
            TriggerChip("Camera REC", Color(0xFFFF3B30)) { manager.triggerDemoCameraRec() }
            TriggerChip("Voice Memo", Color(0xFFFF453A)) { manager.triggerDemoVoiceMemo() }
            TriggerChip("Screen REC", Color(0xFFFF453A)) { manager.triggerDemoScreenRec() }
            TriggerChip("Charging 86%", AccentGreen) { manager.triggerTransientBattery(true) }
            TriggerChip("Low Battery 20%", Color(0xFFFF453A)) { manager.triggerTransientBattery(false) }
            TriggerChip("Silent Mode", Color(0xFFFF453A)) { manager.triggerTransientRinger(RingerMode.SILENT) }
            TriggerChip("Do Not Disturb", Color(0xFF818CF8)) { manager.triggerTransientDnd(true) }
            TriggerChip("Bluetooth", TextPrimary) { manager.triggerTransientAccessory() }
            TriggerChip("Verified", AccentGreen) { manager.triggerTransientBiometric() }
            TriggerChip("Nearby Share", AccentBlue) { manager.triggerTransientAirDrop() }
            TriggerChip("Golden Hour", AccentAmber) { manager.triggerTransientGoldenHour() }
            TriggerChip("eSewa Paid", Color(0xFF60BB46)) {
                manager.triggerDemoPayment(NepaliPaymentProvider.ESEWA, PaymentDirection.SENT, "Rs. 1,250", "Himalayan Java")
            }
            TriggerChip("Khalti Received", Color(0xFF5C2D91)) {
                manager.triggerDemoPayment(NepaliPaymentProvider.KHALTI, PaymentDirection.RECEIVED, "Rs. 4,500", "Aarav Shrestha")
            }
            TriggerChip("IME Pay Paid", Color(0xFFE11D48)) {
                manager.triggerDemoPayment(NepaliPaymentProvider.IME_PAY, PaymentDirection.SENT, "Rs. 850", "Ncell Topup")
            }
            TriggerChip("Fonepay QR", Color(0xFFDC2626)) {
                manager.triggerDemoPayment(NepaliPaymentProvider.FONEPAY, PaymentDirection.SENT, "Rs. 320", "Bhat-Bhateni")
            }
        }

        Spacer(Modifier.height(22.dp))

        // Theme Selector
        SectionHeader("Theme")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IslandTheme.entries.forEach { theme ->
                val selected = config.theme == theme
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color.White else SurfaceCard)
                        .border(1.dp, if (selected) Color.White else BorderHairline, RoundedCornerShape(14.dp))
                        .clickable { manager.configStore.update { it.copy(theme = theme, preset = IslandPreset.CUSTOM) } }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = theme.label,
                        color = if (selected) Color.Black else TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Appearance & Cutout Calibration
        SectionHeader("Geometry & Cutout Calibration")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalibrationSlider("Horizontal Offset", config.offsetXdp, -100f..100f, "dp") { v ->
                manager.configStore.update { it.copy(offsetXdp = v, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Top Margin", config.offsetYdp, 0f..56f, "dp") { v ->
                manager.configStore.update { it.copy(offsetYdp = v, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Idle Width", config.idleWidthDp, 72f..190f, "dp") { v ->
                manager.configStore.update { it.copy(idleWidthDp = v, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Compact Width", config.compactWidthDp, 160f..300f, "dp") { v ->
                manager.configStore.update { it.copy(compactWidthDp = v, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Expanded Width", config.expandedWidthDp, 280f..400f, "dp") { v ->
                manager.configStore.update { it.copy(expandedWidthDp = v, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Corner Radius Scale", config.cornerRadiusScale * 100f, 50f..130f, "%") { v ->
                manager.configStore.update { it.copy(cornerRadiusScale = v / 100f, preset = IslandPreset.CUSTOM) }
            }
            CalibrationSlider("Background Opacity", config.backgroundOpacity * 100f, 50f..100f, "%") { v ->
                manager.configStore.update { it.copy(backgroundOpacity = v / 100f, preset = IslandPreset.CUSTOM) }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Motion & Physics
        SectionHeader("Motion & Physics")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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

        Spacer(Modifier.height(22.dp))

        // Module & Content Toggles
        SectionHeader("Behavior & Active Listeners")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard)
                .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
        ) {
            ToggleRow("Follow Camera Cutout", config.followCutout) { v ->
                manager.configStore.update { it.copy(followCutout = v) }
            }
            ToggleRow("Show Idle Pill", config.showIdlePill) { v ->
                manager.configStore.update { it.copy(showIdlePill = v) }
            }
            ToggleRow("Show Border", config.showBorder) { v ->
                manager.configStore.update { it.copy(showBorder = v) }
            }
            ToggleRow("Haptic Feedback", config.hapticFeedback) { v ->
                manager.configStore.update { it.copy(hapticFeedback = v) }
            }
            ToggleRow("Media & Podcasts", config.enableMedia) { v ->
                manager.configStore.update { it.copy(enableMedia = v) }
            }
            ToggleRow("Calls", config.enableCalls) { v ->
                manager.configStore.update { it.copy(enableCalls = v) }
            }
            ToggleRow("Turn-by-Turn Navigation", config.enableNavigation) { v ->
                manager.configStore.update { it.copy(enableNavigation = v) }
            }
            ToggleRow("Notifications & Downloads", config.enableNotifications) { v ->
                manager.configStore.update { it.copy(enableNotifications = v) }
            }
            ToggleRow("System Alerts (Battery, DND, BT)", config.enableSystemAlerts) { v ->
                manager.configStore.update { it.copy(enableSystemAlerts = v) }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = TextSecondary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
    )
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
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (granted) AccentGreen else AccentAmber)
            )
            Spacer(Modifier.width(8.dp))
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
private fun TriggerChip(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(1.dp, BorderHairline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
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
                color = AccentBlue,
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
                activeTrackColor = AccentBlue,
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
                checkedTrackColor = AccentBlue,
                uncheckedTrackColor = Color(0xFF27272F)
            )
        )
    }
}
