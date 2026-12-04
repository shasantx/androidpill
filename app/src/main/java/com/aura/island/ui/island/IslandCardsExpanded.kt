package com.aura.island.ui.island

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.island.model.IslandActivity
import com.aura.island.model.ManeuverType
import com.aura.island.state.IslandStateManager
import com.aura.island.util.ColorExtractor

@Composable
fun ExpandedActivityContent(
    activity: IslandActivity,
    manager: IslandStateManager
) {
    when (activity) {
        is IslandActivity.MediaPlayback -> {
            if (activity.isRadio) {
                ExpandedRadioCard(activity, manager)
            } else {
                ExpandedMusicCard(activity, manager)
            }
        }
        is IslandActivity.IncomingCall -> ExpandedIncomingCallCard(activity, manager)
        is IslandActivity.OngoingCall -> ExpandedOngoingCallCard(activity, manager)
        is IslandActivity.Navigation -> ExpandedNavigationCard(activity, manager)
        is IslandActivity.Timer -> ExpandedTimerCard(activity, manager)
        is IslandActivity.Stopwatch -> ExpandedStopwatchCard(activity, manager)
        is IslandActivity.CameraRecording -> ExpandedCameraRecCard(activity, manager)
        is IslandActivity.ScreenRecording -> ExpandedScreenRecCard(activity, manager)
        is IslandActivity.VoiceMemo -> ExpandedVoiceMemoCard(activity, manager)
        is IslandActivity.DownloadProgress -> ExpandedDownloadCard(activity, manager)
        is IslandActivity.NotificationAlert -> ExpandedNotificationCard(activity, manager)
    }
}

@Composable
private fun ExpandedMusicCard(
    media: IslandActivity.MediaPlayback,
    manager: IslandStateManager
) {
    val glowColor = Color(media.ambientColorArgb).copy(alpha = 0.55f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(glowColor, Color.Black),
                    radius = 520f
                )
            )
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Album Art + Title/Artist + Airplay/Add badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtThumb(
                    bitmap = media.albumArt,
                    fallbackColor = Color(media.ambientColorArgb),
                    sizeDp = 46,
                    cornerDp = 12
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = media.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = media.artist,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                LiveWaveform(
                    isActive = media.isPlaying,
                    barColor = Color(0xFFFF8A80),
                    barCount = 5,
                    maxHeight = 18.dp,
                    barWidth = 2.5.dp
                )
                Spacer(Modifier.width(10.dp))
                Icon(
                    imageVector = IslandIcons.Airplay,
                    contentDescription = "Output",
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Scrubber + Timecodes
            Column {
                val duration = media.durationMs.coerceAtLeast(1L)
                val fraction = (media.positionMs.toFloat() / duration).coerceIn(0f, 1f)
                Slider(
                    value = fraction,
                    onValueChange = { next -> manager.seekMedia((next * duration).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = ColorExtractor.formatDurationMs(media.positionMs),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                    Text(
                        text = "-${ColorExtractor.formatDurationMs((duration - media.positionMs).coerceAtLeast(0L))}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
            }

            // Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    IslandIcons.Shuffle,
                    contentDescription = "Shuffle",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { manager.skipMediaPrev() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.SkipPrev, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { manager.toggleMediaPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) IslandIcons.Pause else IslandIcons.Play,
                        contentDescription = "Play/Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { manager.skipMediaNext() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Icon(
                    IslandIcons.Repeat,
                    contentDescription = "Repeat",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedRadioCard(
    media: IslandActivity.MediaPlayback,
    manager: IslandStateManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("FM", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = media.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "${media.radioFreq} MHz",
                color = Color(0xFF84CC16),
                fontSize = 12.sp,
                style = IslandMotion.TabularTimerStyle
            )
        }

        // Frequency Dial Ticks
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val tickCount = 34
            val step = size.width / tickCount
            val highlightIndex = 20
            for (i in 0..tickCount) {
                val x = i * step
                val isHighlight = i == highlightIndex
                val isMajor = i % 5 == 0
                val h = when {
                    isHighlight -> size.height
                    isMajor -> size.height * 0.65f
                    else -> size.height * 0.42f
                }
                val top = (size.height - h) / 2f
                drawLine(
                    color = if (isHighlight) Color(0xFF84CC16) else Color.White.copy(alpha = if (isMajor) 0.5f else 0.25f),
                    start = Offset(x, top),
                    end = Offset(x, top + h),
                    strokeWidth = if (isHighlight) 5f else 2f,
                    cap = StrokeCap.Round
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = media.artist,
                color = Color(0xFF84CC16),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF84CC16))
                    .clickable { manager.toggleMediaPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (media.isPlaying) IslandIcons.Pause else IslandIcons.Play,
                    contentDescription = "Play/Pause",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedIncomingCallCard(
    call: IslandActivity.IncomingCall,
    manager: IslandStateManager
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            AvatarCircle(name = call.callerName, bitmap = call.avatar, sizeDp = 46)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = call.phoneLabel,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )
                Text(
                    text = call.callerName,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .clickable { manager.declineOrEndCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(IslandIcons.PhoneEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF34C759))
                    .clickable { manager.answerIncomingCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(IslandIcons.Phone, contentDescription = "Answer", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun ExpandedOngoingCallCard(
    call: IslandActivity.OngoingCall,
    manager: IslandStateManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AvatarCircle(name = call.callerName, bitmap = call.avatar, sizeDp = 38)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = call.callerName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ColorExtractor.formatTimerSec(call.elapsedSec),
                        color = Color(0xFF34C759),
                        fontSize = 12.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
            }
            LiveWaveform(
                isActive = !call.isMuted,
                barColor = Color(0xFF34C759),
                barCount = 6,
                maxHeight = 20.dp,
                barWidth = 2.5.dp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(if (call.isSpeakerOn) Color.White else Color(0xFF26262C))
                    .clickable { manager.toggleCallSpeaker() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    IslandIcons.Speaker,
                    contentDescription = "Speaker",
                    tint = if (call.isSpeakerOn) Color.Black else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(if (call.isMuted) Color.White else Color(0xFF26262C))
                    .clickable { manager.toggleCallMute() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    IslandIcons.MicOff,
                    contentDescription = "Mute",
                    tint = if (call.isMuted) Color.Black else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .clickable { manager.declineOrEndCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(IslandIcons.PhoneEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun ExpandedNavigationCard(
    nav: IslandActivity.Navigation,
    manager: IslandStateManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (nav.maneuver == ManeuverType.RIGHT) IslandIcons.TurnRight else IslandIcons.TurnLeft,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nav.distanceText,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    style = IslandMotion.TabularTimerStyle
                )
                Text(
                    text = nav.streetName,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Route Progress Dots
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val totalDots = 18
            val activeDots = (totalDots * nav.progressFraction).toInt()
            val spacing = size.width / totalDots
            for (i in 0 until totalDots) {
                drawCircle(
                    color = if (i <= activeDots) Color.White else Color.White.copy(alpha = 0.22f),
                    radius = if (i == activeDots) 5f else 3f,
                    center = Offset(i * spacing + 4f, size.height / 2f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(Color(0xFF451214))
                .clickable { manager.endNavigation() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "End Trip",
                color = Color(0xFFFF5C5C),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ExpandedTimerCard(
    timer: IslandActivity.Timer,
    manager: IslandStateManager
) {
    val totalSec = (timer.remainingMs / 1000L).coerceAtLeast(0L)
    val mins = (totalSec / 60L).toString().padStart(2, '0')
    val secs = (totalSec % 60L).toString().padStart(2, '0')

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = mins,
                color = Color(0xFF0A84FF),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                style = IslandMotion.TabularTimerStyle
            )
            Text(
                text = ":",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = secs,
                color = Color(0xFFFF9F0A),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                style = IslandMotion.TabularTimerStyle
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xFF2C2C32))
                    .clickable { manager.toggleTimer() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (timer.isRunning) "Pause" else "Resume",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xFF3A1A1A))
                    .clickable { manager.stopTimer() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Stop",
                    color = Color(0xFFFF453A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExpandedCameraRecCard(
    cam: IslandActivity.CameraRecording,
    manager: IslandStateManager
) {
    val zoomSteps = listOf("0.5×", "1×", "2×", "3×")
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Pulsing REC + Elapsed
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulsingDot(color = Color(0xFFFF3B30), size = 10.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = ColorExtractor.formatTimerSec(cam.elapsedSec),
                color = Color.White,
                fontSize = 16.sp,
                style = IslandMotion.TabularTimerStyle
            )
        }

        // Center: Zoom ruler ticks + clickable zoom label
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { manager.setCameraZoom((cam.zoomIndex + 1) % zoomSteps.size) }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            ZoomTickColumn(active = true)
            Spacer(Modifier.width(10.dp))
            Text(
                text = cam.zoomLabel,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(10.dp))
            ZoomTickColumn(active = true)
        }

        // Right: Pause + Stop circles
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF28282E))
                    .clickable { manager.toggleCameraPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (cam.isPaused) IslandIcons.Play else IslandIcons.Pause,
                    contentDescription = "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF451414))
                    .clickable { manager.stopCameraRec() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = IslandIcons.StopSquare,
                    contentDescription = "Stop",
                    tint = Color(0xFFFF3B30),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ZoomTickColumn(active: Boolean) {
    Canvas(modifier = Modifier.size(width = 14.dp, height = 40.dp)) {
        val count = 7
        val step = size.height / (count - 1)
        for (i in 0 until count) {
            val isMid = i == count / 2
            val y = i * step
            drawLine(
                color = if (isMid && active) Color(0xFFFF3B30) else Color.White.copy(alpha = 0.35f),
                start = Offset(if (isMid) 0f else 4f, y),
                end = Offset(size.width, y),
                strokeWidth = if (isMid) 3f else 1.5f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ExpandedScreenRecCard(
    rec: IslandActivity.ScreenRecording,
    manager: IslandStateManager
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PulsingDot(color = Color(0xFFFF3B30), size = 10.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Screen Recording",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = ColorExtractor.formatTimerSec(rec.elapsedSec),
                    color = Color(0xFFFF453A),
                    fontSize = 13.sp,
                    style = IslandMotion.TabularTimerStyle
                )
            }
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFF451414))
                .clickable { manager.stopScreenRec() },
            contentAlignment = Alignment.Center
        ) {
            Icon(IslandIcons.StopSquare, contentDescription = "Stop", tint = Color(0xFFFF3B30), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ExpandedVoiceMemoCard(
    memo: IslandActivity.VoiceMemo,
    manager: IslandStateManager
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Voice Memo",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(6.dp))
            LiveWaveform(
                isActive = !memo.isPaused,
                barColor = Color(0xFFFF453A),
                barCount = 12,
                maxHeight = 22.dp,
                barWidth = 3.dp,
                spacing = 3.dp
            )
        }
        Text(
            text = ColorExtractor.formatTimerSec(memo.elapsedSec),
            color = Color(0xFFFF453A),
            fontSize = 15.sp,
            style = IslandMotion.TabularTimerStyle
        )
        Spacer(Modifier.width(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF28282E))
                    .clickable { manager.toggleVoiceMemoPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (memo.isPaused) IslandIcons.Play else IslandIcons.Pause,
                    contentDescription = "Pause",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF451414))
                    .clickable { manager.stopVoiceMemo() },
                contentAlignment = Alignment.Center
            ) {
                Icon(IslandIcons.StopSquare, contentDescription = "Stop", tint = Color(0xFFFF3B30), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun ExpandedNotificationCard(
    alert: IslandActivity.NotificationAlert,
    manager: IslandStateManager
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(alert.accentColorArgb)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = alert.appName.take(1).uppercase(),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = alert.appName,
                color = Color(0xFF9CA3AF),
                fontSize = 11.sp
            )
            Text(
                text = alert.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = alert.text,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF26262C))
                .clickable { manager.removeActivity(alert.id) }
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text("Clear", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ExpandedStopwatchCard(
    sw: IslandActivity.Stopwatch,
    manager: IslandStateManager
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Stopwatch",
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp
            )
            Text(
                text = ColorExtractor.formatDurationMs(sw.elapsedMs),
                color = Color(0xFF34C759),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                style = IslandMotion.TabularTimerStyle
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xFF2C2C32))
                    .clickable { manager.toggleStopwatch() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (sw.isRunning) "Pause" else "Start",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(Color(0xFF3A1A1A))
                    .clickable { manager.stopStopwatch() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Reset",
                    color = Color(0xFFFF453A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun ExpandedDownloadCard(
    dl: IslandActivity.DownloadProgress,
    manager: IslandStateManager
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dl.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dl.subtitle,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (dl.isIndeterminate) "..." else "${(dl.progressFraction * 100).toInt()}%",
                color = Color(0xFF38BDF8),
                fontSize = 14.sp,
                style = IslandMotion.TabularTimerStyle
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.14f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(dl.progressFraction.coerceIn(0.04f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF38BDF8))
            )
        }
    }
}
