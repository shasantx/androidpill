package com.aura.island.ui.island

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Apple-inspired spring physics constants, tunable via user customization
 * and respectful of Android's system animator duration scale.
 */
object IslandMotion {

    fun systemAnimatorScale(context: Context): Float {
        return runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }

    fun <T> expandSpring(
        speed: Float = 1.0f,
        springIntensity: Float = 1.0f,
        systemScale: Float = 1.0f
    ): FiniteAnimationSpec<T> {
        if (systemScale <= 0.01f) return snap()
        // Higher springIntensity = slightly lower dampingRatio (more organic bounce), clamped safely
        val damping = (0.88f - 0.16f * springIntensity.coerceIn(0.3f, 1.5f)).coerceIn(0.62f, 0.94f)
        val stiffness = (380f * speed.coerceIn(0.5f, 2.0f) / systemScale.coerceIn(0.5f, 2.0f))
        return spring(dampingRatio = damping, stiffness = stiffness)
    }

    fun <T> collapseSpring(
        speed: Float = 1.0f,
        systemScale: Float = 1.0f
    ): FiniteAnimationSpec<T> {
        if (systemScale <= 0.01f) return snap()
        val stiffness = (460f * speed.coerceIn(0.5f, 2.0f) / systemScale.coerceIn(0.5f, 2.0f))
        return spring(dampingRatio = 0.88f, stiffness = stiffness)
    }

    fun <T> bubbleSpring(
        speed: Float = 1.0f,
        systemScale: Float = 1.0f
    ): FiniteAnimationSpec<T> {
        if (systemScale <= 0.01f) return snap()
        val stiffness = (420f * speed.coerceIn(0.5f, 2.0f) / systemScale.coerceIn(0.5f, 2.0f))
        return spring(dampingRatio = 0.70f, stiffness = stiffness)
    }

    val TabularTimerStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = "tnum",
        letterSpacing = (-0.3).sp
    )
}

@Composable
fun LiveWaveform(
    isActive: Boolean,
    barColor: Color,
    barCount: Int = 6,
    maxHeight: Dp = 18.dp,
    barWidth: Dp = 2.5.dp,
    spacing: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val offsets = listOf(0.0f, 1.1f, 2.3f, 0.7f, 1.9f, 2.8f, 0.4f, 1.5f)
        for (i in 0 until barCount) {
            val factor = if (isActive) {
                val raw = kotlin.math.sin(phase + offsets[i % offsets.size])
                0.28f + 0.72f * ((raw + 1f) * 0.5f)
            } else {
                0.2f
            }
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(maxHeight * factor)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun PulsingDot(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun GoldenHourArc(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val yMid = h * 0.65f
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(0f, yMid),
            end = Offset(w, yMid),
            strokeWidth = 2f
        )
        val sunX = w * progress.coerceIn(0.1f, 0.9f)
        val sunY = h * 0.3f
        drawLine(
            color = Color(0xFFFFB300),
            start = Offset(0f, h * 0.85f),
            end = Offset(sunX, sunY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFFFCC00),
            radius = 5f,
            center = Offset(sunX, sunY)
        )
    }
}
