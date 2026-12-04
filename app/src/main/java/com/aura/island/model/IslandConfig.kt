package com.aura.island.model

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class IslandTheme(val label: String) {
    PURE_BLACK("Pure Black"),
    DARK("Dark"),
    LIGHT("Light"),
    TRANSPARENT("Translucent"),
    SYSTEM("System"),
    CUSTOM("Custom")
}

enum class IslandPreset(val label: String) {
    CLASSIC("Classic Island"),
    MINIMAL("Minimal Island"),
    ULTRA_COMPACT("Ultra Compact"),
    MUSIC_FOCUS("Music Focus"),
    PRODUCTIVITY("Productivity"),
    CUSTOM("Custom")
}

@Immutable
data class IslandConfig(
    val enabled: Boolean = true,
    val preset: IslandPreset = IslandPreset.CLASSIC,
    val theme: IslandTheme = IslandTheme.PURE_BLACK,
    val customBgColorArgb: Long = 0xFF101218L,
    val backgroundOpacity: Float = 1.0f,
    val showBorder: Boolean = true,
    val shadowIntensity: Float = 0.7f,
    val followCutout: Boolean = true,
    val offsetXdp: Float = 0f,
    val offsetYdp: Float = 8f,
    val idleWidthDp: Float = 124f,
    val idleHeightDp: Float = 36f,
    val compactWidthDp: Float = 238f,
    val compactHeightDp: Float = 40f,
    val expandedWidthDp: Float = 356f,
    val cornerRadiusScale: Float = 1.0f,
    val animationSpeed: Float = 1.0f,
    val springIntensity: Float = 1.0f,
    val gestureSensitivity: Float = 1.0f,
    val autoCollapseDelayMs: Long = 0L,
    val hapticFeedback: Boolean = true,
    val showIdlePill: Boolean = true,
    val showAlbumArt: Boolean = true,
    val showIcons: Boolean = true,
    val showText: Boolean = true,
    val enableMedia: Boolean = true,
    val enableCalls: Boolean = true,
    val enableNavigation: Boolean = true,
    val enableNotifications: Boolean = true,
    val enableSystemAlerts: Boolean = true,
    val blockedPackages: Set<String> = emptySet()
) {
    fun applyPreset(target: IslandPreset): IslandConfig = when (target) {
        IslandPreset.CLASSIC -> copy(
            preset = target,
            theme = IslandTheme.PURE_BLACK,
            backgroundOpacity = 1.0f,
            showBorder = true,
            idleWidthDp = 124f,
            idleHeightDp = 36f,
            compactWidthDp = 238f,
            compactHeightDp = 40f,
            expandedWidthDp = 356f,
            cornerRadiusScale = 1.0f,
            animationSpeed = 1.0f,
            springIntensity = 1.0f,
            showAlbumArt = true,
            showIcons = true,
            showText = true
        )
        IslandPreset.MINIMAL -> copy(
            preset = target,
            theme = IslandTheme.PURE_BLACK,
            backgroundOpacity = 0.94f,
            showBorder = false,
            idleWidthDp = 104f,
            idleHeightDp = 32f,
            compactWidthDp = 196f,
            compactHeightDp = 34f,
            expandedWidthDp = 328f,
            cornerRadiusScale = 1.0f,
            animationSpeed = 1.15f,
            springIntensity = 0.7f,
            showAlbumArt = true,
            showIcons = true,
            showText = false
        )
        IslandPreset.ULTRA_COMPACT -> copy(
            preset = target,
            theme = IslandTheme.PURE_BLACK,
            backgroundOpacity = 1.0f,
            showBorder = true,
            idleWidthDp = 88f,
            idleHeightDp = 28f,
            compactWidthDp = 178f,
            compactHeightDp = 32f,
            expandedWidthDp = 316f,
            cornerRadiusScale = 1.0f,
            animationSpeed = 1.25f,
            springIntensity = 0.8f
        )
        IslandPreset.MUSIC_FOCUS -> copy(
            preset = target,
            theme = IslandTheme.PURE_BLACK,
            backgroundOpacity = 1.0f,
            showBorder = true,
            compactWidthDp = 256f,
            compactHeightDp = 42f,
            expandedWidthDp = 364f,
            animationSpeed = 0.95f,
            springIntensity = 1.15f,
            showAlbumArt = true,
            showIcons = true,
            showText = true,
            enableMedia = true
        )
        IslandPreset.PRODUCTIVITY -> copy(
            preset = target,
            theme = IslandTheme.DARK,
            backgroundOpacity = 0.96f,
            showBorder = true,
            compactWidthDp = 246f,
            compactHeightDp = 40f,
            expandedWidthDp = 356f,
            animationSpeed = 1.2f,
            springIntensity = 0.65f,
            autoCollapseDelayMs = 6000L,
            enableMedia = true,
            enableCalls = true,
            enableNavigation = true,
            enableNotifications = true
        )
        IslandPreset.CUSTOM -> copy(preset = target)
    }
}

class IslandConfigStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("aura_island_config", Context.MODE_PRIVATE)

    private val _config = MutableStateFlow(load())
    val config: StateFlow<IslandConfig> = _config.asStateFlow()

    private fun load(): IslandConfig {
        val presetName = prefs.getString("preset", IslandPreset.CLASSIC.name) ?: IslandPreset.CLASSIC.name
        val themeName = prefs.getString("theme", IslandTheme.PURE_BLACK.name) ?: IslandTheme.PURE_BLACK.name
        return IslandConfig(
            enabled = prefs.getBoolean("enabled", true),
            preset = runCatching { IslandPreset.valueOf(presetName) }.getOrDefault(IslandPreset.CLASSIC),
            theme = runCatching { IslandTheme.valueOf(themeName) }.getOrDefault(IslandTheme.PURE_BLACK),
            customBgColorArgb = prefs.getLong("customBgColorArgb", 0xFF101218L),
            backgroundOpacity = prefs.getFloat("backgroundOpacity", 1.0f).coerceIn(0.45f, 1.0f),
            showBorder = prefs.getBoolean("showBorder", true),
            shadowIntensity = prefs.getFloat("shadowIntensity", 0.7f).coerceIn(0f, 1f),
            followCutout = prefs.getBoolean("followCutout", true),
            offsetXdp = prefs.getFloat("offsetXdp", 0f).coerceIn(-120f, 120f),
            offsetYdp = prefs.getFloat("offsetYdp", 8f).coerceIn(0f, 72f),
            idleWidthDp = prefs.getFloat("idleWidthDp", 124f).coerceIn(72f, 200f),
            idleHeightDp = prefs.getFloat("idleHeightDp", 36f).coerceIn(24f, 52f),
            compactWidthDp = prefs.getFloat("compactWidthDp", 238f).coerceIn(150f, 320f),
            compactHeightDp = prefs.getFloat("compactHeightDp", 40f).coerceIn(28f, 54f),
            expandedWidthDp = prefs.getFloat("expandedWidthDp", 356f).coerceIn(260f, 420f),
            cornerRadiusScale = prefs.getFloat("cornerRadiusScale", 1.0f).coerceIn(0.4f, 1.4f),
            animationSpeed = prefs.getFloat("animationSpeed", 1.0f).coerceIn(0.5f, 2.0f),
            springIntensity = prefs.getFloat("springIntensity", 1.0f).coerceIn(0.3f, 1.5f),
            gestureSensitivity = prefs.getFloat("gestureSensitivity", 1.0f).coerceIn(0.5f, 2.0f),
            autoCollapseDelayMs = prefs.getLong("autoCollapseDelayMs", 0L).coerceIn(0L, 30_000L),
            hapticFeedback = prefs.getBoolean("hapticFeedback", true),
            showIdlePill = prefs.getBoolean("showIdlePill", true),
            showAlbumArt = prefs.getBoolean("showAlbumArt", true),
            showIcons = prefs.getBoolean("showIcons", true),
            showText = prefs.getBoolean("showText", true),
            enableMedia = prefs.getBoolean("enableMedia", true),
            enableCalls = prefs.getBoolean("enableCalls", true),
            enableNavigation = prefs.getBoolean("enableNavigation", true),
            enableNotifications = prefs.getBoolean("enableNotifications", true),
            enableSystemAlerts = prefs.getBoolean("enableSystemAlerts", true),
            blockedPackages = prefs.getStringSet("blockedPackages", emptySet()) ?: emptySet()
        )
    }

    fun update(transform: (IslandConfig) -> IslandConfig) {
        _config.update { current ->
            val next = transform(current)
            save(next)
            next
        }
    }

    fun saveCustomSnapshot() {
        val c = _config.value
        prefs.edit()
            .putFloat("saved_idleW", c.idleWidthDp)
            .putFloat("saved_compactW", c.compactWidthDp)
            .putFloat("saved_expandedW", c.expandedWidthDp)
            .putFloat("saved_opacity", c.backgroundOpacity)
            .putFloat("saved_animSpeed", c.animationSpeed)
            .putFloat("saved_spring", c.springIntensity)
            .putString("saved_theme", c.theme.name)
            .apply()
    }

    fun restoreCustomSnapshot() {
        val savedTheme = prefs.getString("saved_theme", IslandTheme.PURE_BLACK.name) ?: IslandTheme.PURE_BLACK.name
        update {
            it.copy(
                preset = IslandPreset.CUSTOM,
                idleWidthDp = prefs.getFloat("saved_idleW", it.idleWidthDp),
                compactWidthDp = prefs.getFloat("saved_compactW", it.compactWidthDp),
                expandedWidthDp = prefs.getFloat("saved_expandedW", it.expandedWidthDp),
                backgroundOpacity = prefs.getFloat("saved_opacity", it.backgroundOpacity),
                animationSpeed = prefs.getFloat("saved_animSpeed", it.animationSpeed),
                springIntensity = prefs.getFloat("saved_spring", it.springIntensity),
                theme = runCatching { IslandTheme.valueOf(savedTheme) }.getOrDefault(it.theme)
            )
        }
    }

    private fun save(c: IslandConfig) {
        prefs.edit()
            .putBoolean("enabled", c.enabled)
            .putString("preset", c.preset.name)
            .putString("theme", c.theme.name)
            .putLong("customBgColorArgb", c.customBgColorArgb)
            .putFloat("backgroundOpacity", c.backgroundOpacity)
            .putBoolean("showBorder", c.showBorder)
            .putFloat("shadowIntensity", c.shadowIntensity)
            .putBoolean("followCutout", c.followCutout)
            .putFloat("offsetXdp", c.offsetXdp)
            .putFloat("offsetYdp", c.offsetYdp)
            .putFloat("idleWidthDp", c.idleWidthDp)
            .putFloat("idleHeightDp", c.idleHeightDp)
            .putFloat("compactWidthDp", c.compactWidthDp)
            .putFloat("compactHeightDp", c.compactHeightDp)
            .putFloat("expandedWidthDp", c.expandedWidthDp)
            .putFloat("cornerRadiusScale", c.cornerRadiusScale)
            .putFloat("animationSpeed", c.animationSpeed)
            .putFloat("springIntensity", c.springIntensity)
            .putFloat("gestureSensitivity", c.gestureSensitivity)
            .putLong("autoCollapseDelayMs", c.autoCollapseDelayMs)
            .putBoolean("hapticFeedback", c.hapticFeedback)
            .putBoolean("showIdlePill", c.showIdlePill)
            .putBoolean("showAlbumArt", c.showAlbumArt)
            .putBoolean("showIcons", c.showIcons)
            .putBoolean("showText", c.showText)
            .putBoolean("enableMedia", c.enableMedia)
            .putBoolean("enableCalls", c.enableCalls)
            .putBoolean("enableNavigation", c.enableNavigation)
            .putBoolean("enableNotifications", c.enableNotifications)
            .putBoolean("enableSystemAlerts", c.enableSystemAlerts)
            .putStringSet("blockedPackages", c.blockedPackages)
            .apply()
    }
}
