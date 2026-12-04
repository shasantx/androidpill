package com.aura.island.ui.island

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aura.island.model.NepaliPaymentProvider

/**
 * Renders the official installed app icon if available from PackageManager,
 * or a crisp vector recreation of the Nepali payment provider's official logo.
 */
@Composable
fun PaymentProviderLogo(
    provider: NepaliPaymentProvider,
    appIcon: Bitmap? = null,
    size: Dp = 28.dp
) {
    val shape = RoundedCornerShape(size * 0.28f)
    if (appIcon != null && !appIcon.isRecycled) {
        Image(
            bitmap = appIcon.asImageBitmap(),
            contentDescription = provider.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape)
        )
        return
    }

    when (provider) {
        NepaliPaymentProvider.ESEWA -> {
            // Official eSewa green circle + white 'e-' mark
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize(0.82f)) {
                    val c = Color(0xFF60BB46)
                    drawCircle(color = c)
                    val w = this.size.width
                    val h = this.size.height
                    // Clean 'e' arc + crossbar
                    drawArc(
                        color = Color.White,
                        startAngle = 25f,
                        sweepAngle = 295f,
                        useCenter = false,
                        topLeft = Offset(w * 0.26f, h * 0.26f),
                        size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.48f),
                        style = Stroke(width = w * 0.13f, cap = StrokeCap.Round)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.28f, h * 0.50f),
                        end = Offset(w * 0.78f, h * 0.50f),
                        strokeWidth = w * 0.12f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        NepaliPaymentProvider.KHALTI -> {
            // Official Khalti deep-navy/purple tile with white geometric K & amber corner accent
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color(0xFF14245C)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    // White geometric K
                    val kPath = Path().apply {
                        moveTo(w * 0.25f, h * 0.22f)
                        lineTo(w * 0.40f, h * 0.22f)
                        lineTo(w * 0.40f, h * 0.46f)
                        lineTo(w * 0.62f, h * 0.22f)
                        lineTo(w * 0.78f, h * 0.22f)
                        lineTo(w * 0.53f, h * 0.50f)
                        lineTo(w * 0.78f, h * 0.78f)
                        lineTo(w * 0.60f, h * 0.78f)
                        lineTo(w * 0.40f, h * 0.56f)
                        lineTo(w * 0.40f, h * 0.78f)
                        lineTo(w * 0.25f, h * 0.78f)
                        close()
                    }
                    drawPath(kPath, color = Color.White)
                    // Signature orange/amber corner fold
                    val fold = Path().apply {
                        moveTo(w * 0.58f, h * 0.20f)
                        lineTo(w * 0.76f, h * 0.20f)
                        lineTo(w * 0.76f, h * 0.38f)
                        close()
                    }
                    drawPath(fold, color = Color(0xFFF59E0B))
                }
            }
        }

        NepaliPaymentProvider.IME_PAY -> {
            // Official IME Pay white tile with crimson paper-plane mark
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val plane = Path().apply {
                        moveTo(w * 0.20f, h * 0.46f)
                        lineTo(w * 0.78f, h * 0.24f)
                        lineTo(w * 0.58f, h * 0.78f)
                        lineTo(w * 0.44f, h * 0.56f)
                        close()
                    }
                    drawPath(plane, color = Color(0xFFE11D48))
                    drawCircle(
                        color = Color(0xFFE11D48),
                        radius = w * 0.08f,
                        center = Offset(w * 0.34f, h * 0.70f)
                    )
                }
            }
        }

        NepaliPaymentProvider.FONEPAY -> {
            // Official Fonepay crimson tile with clean white f-curve
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color(0xFFDC2626)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    val path = Path().apply {
                        moveTo(w * 0.44f, h * 0.78f)
                        lineTo(w * 0.44f, h * 0.36f)
                        quadraticTo(w * 0.44f, h * 0.22f, w * 0.64f, h * 0.22f)
                        moveTo(w * 0.32f, h * 0.48f)
                        lineTo(w * 0.62f, h * 0.48f)
                    }
                    drawPath(
                        path = path,
                        color = Color.White,
                        style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }

        NepaliPaymentProvider.CONNECT_IPS -> {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(shape)
                    .background(Color(0xFF0284C7)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.24f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = w * 0.12f)
                    )
                    drawCircle(
                        color = Color(0xFF38BDF8),
                        radius = w * 0.09f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )
                }
            }
        }
    }
}
