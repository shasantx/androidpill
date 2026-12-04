package com.aura.island.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aura.island.adaptation.DeviceDisplayProfile
import com.aura.island.model.IslandActivity
import com.aura.island.model.IslandConfig
import com.aura.island.model.IslandExpansion
import com.aura.island.model.IslandTheme
import com.aura.island.model.TransientAlert
import com.aura.island.state.IslandStateManager
import kotlin.math.min
import kotlin.math.roundToInt

private data class PillDimensions(
    val width: Dp,
    val height: Dp,
    val cornerRadius: Dp
)

private data class IslandRenderState(
    val key: String,
    val expansion: IslandExpansion,
    val primary: IslandActivity?,
    val transient: TransientAlert?
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DynamicIslandHost(
    manager: IslandStateManager,
    config: IslandConfig,
    modifier: Modifier = Modifier
) {
    val activities by manager.activities.collectAsState()
    val transient by manager.transientAlert.collectAsState()
    val expansion by manager.expansion.collectAsState()
    val activeIndex by manager.activeIndex.collectAsState()
    val profile by manager.displayProfile.collectAsState()

    val context = LocalContext.current
    val systemScale = remember(context) { IslandMotion.systemAnimatorScale(context) }
    val haptic = LocalHapticFeedback.current

    val primaryActivity = activities.getOrNull(activeIndex.coerceIn(0, (activities.size - 1).coerceAtLeast(0)))
    val secondaryActivity = if (activities.size > 1 && transient == null && expansion == IslandExpansion.COMPACT) {
        val secIdx = if (activeIndex == 0) 1 else 0
        activities.getOrNull(secIdx)
    } else null

    val targetDims = resolvePillDimensions(
        config = config,
        profile = profile,
        expansion = expansion,
        primary = primaryActivity,
        transient = transient,
        hasSecondary = secondaryActivity != null
    )

    val isExpanding = expansion == IslandExpansion.EXPANDED || transient != null
    val dimSpec = if (isExpanding) {
        IslandMotion.expandSpring<Dp>(config.animationSpeed, config.springIntensity, systemScale)
    } else {
        IslandMotion.collapseSpring<Dp>(config.animationSpeed, systemScale)
    }

    val animWidth by animateDpAsState(targetValue = targetDims.width, animationSpec = dimSpec, label = "pillWidth")
    val animHeight by animateDpAsState(targetValue = targetDims.height, animationSpec = dimSpec, label = "pillHeight")
    val animCorner by animateDpAsState(targetValue = targetDims.cornerRadius, animationSpec = dimSpec, label = "pillCorner")

    if (expansion == IslandExpansion.IDLE && !config.showIdlePill && transient == null) {
        return
    }

    val containerBg = resolveThemeBackground(config, isSystemInDarkTheme())
    val borderAlpha = if (!config.showBorder) 0f else if (expansion == IslandExpansion.EXPANDED) 0.16f else 0.09f
    val shadowDp = ((if (expansion == IslandExpansion.EXPANDED) 22f else 10f) * config.shadowIntensity).dp

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var liveDragOffsetY by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier
            .padding(top = config.offsetYdp.dp.coerceAtLeast(0.dp))
            .offset { IntOffset(0, (liveDragOffsetY * 0.25f).roundToInt().coerceIn(-18, 24)) },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pillShape = RoundedCornerShape(animCorner)
        Box(
            modifier = Modifier
                .width(animWidth)
                .height(animHeight)
                .shadow(
                    elevation = shadowDp,
                    shape = pillShape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black
                )
                .clip(pillShape)
                .background(containerBg)
                .then(
                    if (borderAlpha > 0f) {
                        Modifier.border(0.75.dp, Color.White.copy(alpha = borderAlpha), pillShape)
                    } else Modifier
                )
                .pointerInput(expansion, activities.size, config.gestureSensitivity) {
                    val thresholdY = 48f / config.gestureSensitivity.coerceIn(0.5f, 2f)
                    val thresholdX = 60f / config.gestureSensitivity.coerceIn(0.5f, 2f)
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                            liveDragOffsetY = 0f
                        },
                        onDragCancel = { liveDragOffsetY = 0f },
                        onDragEnd = {
                            liveDragOffsetY = 0f
                            if (dragAccumY < -thresholdY && expansion == IslandExpansion.EXPANDED) {
                                manager.collapseToCompact()
                            } else if (dragAccumY > thresholdY && (expansion == IslandExpansion.COMPACT || expansion == IslandExpansion.MINIMAL)) {
                                manager.toggleExpanded()
                            } else if (kotlin.math.abs(dragAccumX) > thresholdX && activities.size > 1) {
                                manager.cycleActivity(if (dragAccumX > 0) 1 else -1)
                            }
                        },
                        onDrag = { _, dragAmount ->
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                            liveDragOffsetY = dragAccumY
                        }
                    )
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = primaryActivity != null && transient == null,
                    onClick = {
                        if (config.hapticFeedback) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        manager.toggleExpanded()
                    },
                    onLongClick = {
                        if (config.hapticFeedback) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        if (expansion == IslandExpansion.COMPACT) {
                            manager.setMinimal()
                        } else {
                            manager.toggleExpanded()
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            val renderKey = when {
                transient != null -> "transient_${transient!!.id}"
                primaryActivity != null -> "${expansion.name}_${primaryActivity.id}"
                else -> "IDLE"
            }
            val renderState = IslandRenderState(
                key = renderKey,
                expansion = expansion,
                primary = primaryActivity,
                transient = transient
            )

            AnimatedContent(
                targetState = renderState,
                contentKey = { it.key },
                transitionSpec = {
                    val enterSpec = IslandMotion.expandSpring<Float>(config.animationSpeed, config.springIntensity, systemScale)
                    val exitSpec = IslandMotion.collapseSpring<Float>(config.animationSpeed, systemScale)
                    (fadeIn(enterSpec) + scaleIn(initialScale = 0.92f, animationSpec = enterSpec))
                        .togetherWith(fadeOut(exitSpec) + scaleOut(targetScale = 0.92f, animationSpec = exitSpec))
                },
                label = "islandContent"
            ) { state ->
                val stateTransient = state.transient
                val statePrimary = state.primary
                when {
                    stateTransient != null -> {
                        TransientAlertContent(alert = stateTransient)
                    }
                    statePrimary != null && state.expansion == IslandExpansion.MINIMAL -> {
                        SecondaryBubbleContent(activity = statePrimary)
                    }
                    statePrimary != null && state.expansion == IslandExpansion.EXPANDED -> {
                        ExpandedActivityContent(activity = statePrimary, manager = manager)
                    }
                    statePrimary != null && state.expansion == IslandExpansion.COMPACT -> {
                        CompactActivityContent(activity = statePrimary, manager = manager)
                    }
                    else -> {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = secondaryActivity != null,
            enter = fadeIn(IslandMotion.bubbleSpring(config.animationSpeed, systemScale)) +
                scaleIn(initialScale = 0.4f, animationSpec = IslandMotion.bubbleSpring(config.animationSpeed, systemScale)),
            exit = fadeOut(IslandMotion.collapseSpring(config.animationSpeed, systemScale)) +
                scaleOut(targetScale = 0.4f, animationSpec = IslandMotion.collapseSpring(config.animationSpeed, systemScale))
        ) {
            if (secondaryActivity != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(shadowDp, CircleShape)
                            .clip(CircleShape)
                            .background(containerBg)
                            .then(
                                if (config.showBorder) {
                                    Modifier.border(0.75.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                                } else Modifier
                            )
                            .clickable {
                                if (config.hapticFeedback) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                manager.focusSecondaryActivity()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        SecondaryBubbleContent(activity = secondaryActivity)
                    }
                }
            }
        }
    }
}

@Composable
private fun resolveThemeBackground(config: IslandConfig, systemDark: Boolean): Color {
    val base = when (config.theme) {
        IslandTheme.PURE_BLACK -> Color.Black
        IslandTheme.DARK -> Color(0xFF141418)
        IslandTheme.LIGHT -> Color(0xFF22222A) // keeps white foreground contrast crisp
        IslandTheme.TRANSPARENT -> Color(0xCC0A0A0E)
        IslandTheme.SYSTEM -> if (systemDark) Color.Black else Color(0xFF1A1A20)
        IslandTheme.CUSTOM -> Color(config.customBgColorArgb)
    }
    return base.copy(alpha = config.backgroundOpacity.coerceIn(0.45f, 1f))
}

private fun resolvePillDimensions(
    config: IslandConfig,
    profile: DeviceDisplayProfile?,
    expansion: IslandExpansion,
    primary: IslandActivity?,
    transient: TransientAlert?,
    hasSecondary: Boolean
): PillDimensions {
    val maxExpanded = profile?.maxSafeExpandedWidthDp() ?: 388f
    val maxCompact = (maxExpanded - if (hasSecondary) 52f else 16f).coerceAtLeast(160f)

    if (transient != null) {
        val raw = when (transient) {
            is TransientAlert.BiometricVerify -> PillDimensions(96.dp, 96.dp, 28.dp)
            is TransientAlert.RingerAlert -> PillDimensions(196.dp, 38.dp, 19.dp)
            is TransientAlert.BatteryAlert -> PillDimensions(238.dp, 38.dp, 19.dp)
            is TransientAlert.DoNotDisturbAlert -> PillDimensions(256.dp, 44.dp, 22.dp)
            is TransientAlert.AccessoryConnected -> PillDimensions(258.dp, 48.dp, 24.dp)
            is TransientAlert.TransferProgress -> PillDimensions(254.dp, 54.dp, 27.dp)
            is TransientAlert.GoldenHour -> PillDimensions(274.dp, 46.dp, 23.dp)
            is TransientAlert.LiveJoinAlert -> PillDimensions(228.dp, 40.dp, 20.dp)
            is TransientAlert.PaymentAlert -> PillDimensions(304.dp, 56.dp, 28.dp)
        }
        return raw.copy(
            width = min(raw.width.value, maxCompact).dp,
            cornerRadius = (raw.cornerRadius.value * config.cornerRadiusScale).dp
        )
    }

    if (primary == null || expansion == IslandExpansion.IDLE) {
        return PillDimensions(
            width = config.idleWidthDp.dp,
            height = config.idleHeightDp.dp,
            cornerRadius = ((config.idleHeightDp / 2f) * config.cornerRadiusScale).dp
        )
    }

    if (expansion == IslandExpansion.MINIMAL) {
        return PillDimensions(
            width = 46.dp,
            height = 36.dp,
            cornerRadius = (18f * config.cornerRadiusScale).dp
        )
    }

    if (expansion == IslandExpansion.COMPACT) {
        val desiredW = when (primary) {
            is IslandActivity.IncomingCall -> min(294f, maxCompact)
            is IslandActivity.CameraRecording -> min(212f, maxCompact)
            is IslandActivity.ScreenRecording -> min(196f, maxCompact)
            is IslandActivity.Timer, is IslandActivity.Stopwatch -> min(if (hasSecondary) 196f else config.compactWidthDp, maxCompact)
            is IslandActivity.Navigation -> min(244f, maxCompact)
            else -> min(if (hasSecondary) 210f else config.compactWidthDp, maxCompact)
        }
        val desiredH = when (primary) {
            is IslandActivity.IncomingCall -> 48f
            else -> config.compactHeightDp
        }
        return PillDimensions(
            width = desiredW.dp,
            height = desiredH.dp,
            cornerRadius = ((desiredH / 2f) * config.cornerRadiusScale).dp
        )
    }

    val targetExpW = min(config.expandedWidthDp, maxExpanded)
    val expH = when (primary) {
        is IslandActivity.MediaPlayback -> if (primary.isRadio) 154f else 196f
        is IslandActivity.IncomingCall -> 96f
        is IslandActivity.OngoingCall -> 132f
        is IslandActivity.Navigation -> 148f
        is IslandActivity.Timer, is IslandActivity.Stopwatch -> 92f
        is IslandActivity.CameraRecording -> 88f
        is IslandActivity.ScreenRecording -> 84f
        is IslandActivity.VoiceMemo -> 92f
        is IslandActivity.DownloadProgress -> 86f
        is IslandActivity.NotificationAlert -> 96f
    }
    val expCorner = when (primary) {
        is IslandActivity.MediaPlayback -> 40f
        is IslandActivity.OngoingCall, is IslandActivity.CameraRecording -> 38f
        else -> 34f
    } * config.cornerRadiusScale

    return PillDimensions(targetExpW.dp, expH.dp, expCorner.dp)
}
