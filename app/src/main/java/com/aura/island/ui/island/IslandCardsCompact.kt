package com.aura.island.ui.island

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.island.model.IslandActivity
import com.aura.island.model.ManeuverType
import com.aura.island.model.PaymentDirection
import com.aura.island.model.RingerMode
import com.aura.island.model.TransientAlert
import com.aura.island.state.IslandStateManager
import com.aura.island.util.ColorExtractor

@Composable
fun CompactActivityContent(
    activity: IslandActivity,
    manager: IslandStateManager
) {
    when (activity) {
        is IslandActivity.MediaPlayback -> {
            val accent = Color(activity.ambientColorArgb).copy(alpha = 1f)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AlbumArtThumb(
                    bitmap = activity.albumArt,
                    fallbackColor = accent,
                    sizeDp = 22
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                LiveWaveform(
                    isActive = activity.isPlaying,
                    barColor = Color(0xFFFF6B81),
                    barCount = 5,
                    maxHeight = 14.dp,
                    barWidth = 2.dp
                )
            }
        }

        is IslandActivity.IncomingCall -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(name = activity.callerName, bitmap = activity.avatar, sizeDp = 26)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.phoneLabel,
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        lineHeight = 11.sp
                    )
                    Text(
                        text = activity.callerName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30))
                        .clickable { manager.declineOrEndCall() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.PhoneEnd, contentDescription = "Decline", tint = Color.White, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF34C759))
                        .clickable { manager.answerIncomingCall() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.Phone, contentDescription = "Answer", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }

        is IslandActivity.OngoingCall -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        IslandIcons.Phone,
                        contentDescription = null,
                        tint = Color(0xFF34C759),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = ColorExtractor.formatTimerSec(activity.elapsedSec),
                        color = Color(0xFF34C759),
                        fontSize = 13.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
                LiveWaveform(
                    isActive = !activity.isMuted,
                    barColor = Color(0xFF34C759),
                    barCount = 6,
                    maxHeight = 14.dp,
                    barWidth = 2.dp
                )
            }
        }

        is IslandActivity.Timer -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val progress = (activity.remainingMs.toFloat() / activity.totalMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
                    Canvas(modifier = Modifier.size(18.dp)) {
                        drawCircle(Color(0xFFFF9F0A).copy(alpha = 0.25f), style = Stroke(width = 3.5f))
                        drawArc(
                            color = Color(0xFFFF9F0A),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = activity.label,
                        color = Color(0xFFFF9F0A),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = ColorExtractor.formatDurationMs(activity.remainingMs),
                    color = Color(0xFFFF9F0A),
                    fontSize = 14.sp,
                    style = IslandMotion.TabularTimerStyle
                )
            }
        }

        is IslandActivity.Navigation -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = if (activity.maneuver == ManeuverType.RIGHT) IslandIcons.TurnRight else IslandIcons.TurnLeft,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activity.streetName,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = activity.distanceText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = IslandMotion.TabularTimerStyle
                )
            }
        }

        is IslandActivity.CameraRecording -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingDot(color = Color(0xFFFF3B30), size = 9.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activity.isPaused) "PAUSED" else "REC",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }
                Icon(
                    IslandIcons.CameraVideo,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        is IslandActivity.ScreenRecording -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulsingDot(color = Color(0xFFFF3B30), size = 8.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = ColorExtractor.formatTimerSec(activity.elapsedSec),
                        color = Color(0xFFFF453A),
                        fontSize = 12.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3A1A1A))
                        .clickable { manager.stopScreenRec() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFFF3B30))
                    )
                }
            }
        }

        is IslandActivity.VoiceMemo -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiveWaveform(
                    isActive = !activity.isPaused,
                    barColor = Color(0xFFFF453A),
                    barCount = 8,
                    maxHeight = 16.dp,
                    barWidth = 2.dp
                )
                Text(
                    text = ColorExtractor.formatTimerSec(activity.elapsedSec),
                    color = Color(0xFFFF453A),
                    fontSize = 13.sp,
                    style = IslandMotion.TabularTimerStyle
                )
            }
        }

        is IslandActivity.Stopwatch -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Stopwatch",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = ColorExtractor.formatDurationMs(activity.elapsedMs),
                    color = Color(0xFF34C759),
                    fontSize = 14.sp,
                    style = IslandMotion.TabularTimerStyle
                )
            }
        }

        is IslandActivity.DownloadProgress -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.25f), style = Stroke(width = 3.5f))
                    drawArc(
                        color = Color(0xFF38BDF8),
                        startAngle = -90f,
                        sweepAngle = 360f * activity.progressFraction.coerceIn(0.05f, 1f),
                        useCenter = false,
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )
                }
            }
        }

        is IslandActivity.NotificationAlert -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(activity.accentColorArgb)),
                    contentAlignment = Alignment.Center
                ) {
                    if (activity.icon != null) {
                        Image(
                            bitmap = activity.icon.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = activity.appName.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activity.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activity.text,
                        color = Color(0xFF9CA3AF),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SecondaryBubbleContent(activity: IslandActivity) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (activity) {
            is IslandActivity.Timer -> {
                val progress = (activity.remainingMs.toFloat() / activity.totalMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
                Canvas(modifier = Modifier.size(20.dp)) {
                    drawCircle(Color(0xFFFF9F0A).copy(alpha = 0.25f), style = Stroke(width = 3.5f))
                    drawArc(
                        color = Color(0xFFFF9F0A),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )
                }
            }
            is IslandActivity.MediaPlayback -> {
                LiveWaveform(
                    isActive = activity.isPlaying,
                    barColor = Color(0xFFFF6B81),
                    barCount = 4,
                    maxHeight = 14.dp,
                    barWidth = 2.dp
                )
            }
            is IslandActivity.OngoingCall -> {
                Icon(IslandIcons.Phone, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(16.dp))
            }
            is IslandActivity.CameraRecording, is IslandActivity.ScreenRecording -> {
                PulsingDot(color = Color(0xFFFF3B30), size = 10.dp)
            }
            is IslandActivity.Navigation -> {
                Icon(IslandIcons.TurnLeft, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
            }
            else -> {
                PulsingDot(color = Color(0xFF60A5FA), size = 8.dp)
            }
        }
    }
}

@Composable
fun TransientAlertContent(alert: TransientAlert) {
    when (alert) {
        is TransientAlert.BatteryAlert -> {
            val accent = if (alert.isLow) Color(0xFFFF453A) else Color(0xFF34C759)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (alert.isLow) "Low Battery" else "Charging",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${alert.percent}%",
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = IslandMotion.TabularTimerStyle
                    )
                    if (alert.isCharging) {
                        Spacer(Modifier.width(4.dp))
                        Icon(IslandIcons.Bolt, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        is TransientAlert.RingerAlert -> {
            val isSilent = alert.mode == RingerMode.SILENT
            val accent = if (isSilent) Color(0xFFFF453A) else Color(0xFF34C759)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IslandIcons.BellOff, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                }
                Text(
                    text = when (alert.mode) {
                        RingerMode.SILENT -> "Silent"
                        RingerMode.VIBRATE -> "Vibrate"
                        RingerMode.NORMAL -> "Ring"
                    },
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        is TransientAlert.DoNotDisturbAlert -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6366F1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(IslandIcons.Moon, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Do Not Disturb",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = if (alert.enabled) "On" else "Off",
                    color = Color(0xFF818CF8),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        is TransientAlert.AccessoryConnected -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(IslandIcons.Headphones, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Connected",
                            color = Color(0xFF9CA3AF),
                            fontSize = 10.sp
                        )
                        Text(
                            text = alert.deviceName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (alert.batteryPercent != null) {
                    Text(
                        text = "${alert.batteryPercent}%",
                        color = Color(0xFF34C759),
                        fontSize = 12.sp,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
            }
        }

        is TransientAlert.BiometricVerify -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF34C759).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        IslandIcons.Check,
                        contentDescription = null,
                        tint = Color(0xFF34C759),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = alert.label,
                    color = Color(0xFF34C759),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        is TransientAlert.TransferProgress -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = alert.title,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = alert.subtitle,
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
                Canvas(modifier = Modifier.size(22.dp)) {
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.25f), style = Stroke(width = 4f))
                    drawArc(
                        color = Color(0xFF38BDF8),
                        startAngle = -90f,
                        sweepAngle = 360f * alert.progress,
                        useCenter = false,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }
            }
        }

        is TransientAlert.GoldenHour -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GoldenHourArc(
                    progress = alert.progress,
                    modifier = Modifier.size(width = 44.dp, height = 22.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Golden hour in ",
                        color = Color(0xFFFBBF24),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${alert.minutesRemaining}m",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        style = IslandMotion.TabularTimerStyle
                    )
                }
            }
        }

        is TransientAlert.LiveJoinAlert -> {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircle(name = alert.personName, bitmap = null, sizeDp = 22)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${alert.personName} ${alert.actionText}",
                    color = Color.White,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        is TransientAlert.PaymentAlert -> {
            val brand = Color(alert.provider.brandColorArgb)
            val isReceived = alert.direction == PaymentDirection.RECEIVED
            val statusColor = if (isReceived) Color(0xFF34C759) else brand
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(brand.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(brand),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alert.provider.shortCode,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${alert.provider.displayName} • ${if (isReceived) "Received" else "Paid"}",
                                color = statusColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = alert.counterparty,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${if (isReceived) "+" else "-"}${alert.amountText}",
                            color = if (isReceived) Color(0xFF34C759) else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            style = IslandMotion.TabularTimerStyle
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = IslandIcons.Check,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumArtThumb(
    bitmap: android.graphics.Bitmap?,
    fallbackColor: Color,
    sizeDp: Int,
    cornerDp: Int = 6
) {
    if (bitmap != null && !bitmap.isRecycled) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(cornerDp.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(cornerDp.dp))
                .background(
                    Brush.linearGradient(
                        listOf(fallbackColor, Color(0xFF1F1F28))
                    )
                )
        )
    }
}

@Composable
fun AvatarCircle(
    name: String,
    bitmap: android.graphics.Bitmap?,
    sizeDp: Int
) {
    if (bitmap != null && !bitmap.isRecycled) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(Color(0xFF2C2C34)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                color = Color.White,
                fontSize = (sizeDp * 0.44f).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
