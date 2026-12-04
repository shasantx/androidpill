package com.aura.island.ui.island

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Cohesive Tabler-inspired 24dp vector icon set with uniform 2dp stroke & rounded caps.
 */
object IslandIcons {

    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private val stroke = SolidColor(Color.White)

    val Play: ImageVector by lazy {
        icon("Play") {
            path(fill = stroke) {
                moveTo(7f, 4.8f)
                curveTo(7f, 4.1f, 7.8f, 3.7f, 8.4f, 4.1f)
                lineTo(19.2f, 11.3f)
                curveTo(19.7f, 11.6f, 19.7f, 12.4f, 19.2f, 12.7f)
                lineTo(8.4f, 19.9f)
                curveTo(7.8f, 20.3f, 7f, 19.9f, 7f, 19.2f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        icon("Pause") {
            path(fill = stroke) {
                moveTo(6.5f, 5f)
                horizontalLineTo(10f)
                verticalLineTo(19f)
                horizontalLineTo(6.5f)
                close()
                moveTo(14f, 5f)
                horizontalLineTo(17.5f)
                verticalLineTo(19f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val StopSquare: ImageVector by lazy {
        icon("StopSquare") {
            path(fill = stroke) {
                moveTo(6.5f, 6.5f)
                horizontalLineTo(17.5f)
                verticalLineTo(17.5f)
                horizontalLineTo(6.5f)
                close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        icon("SkipNext") {
            path(fill = stroke) {
                moveTo(4f, 5.5f)
                lineTo(14.5f, 12f)
                lineTo(4f, 18.5f)
                close()
                moveTo(17f, 5f)
                horizontalLineTo(19.5f)
                verticalLineTo(19f)
                horizontalLineTo(17f)
                close()
            }
        }
    }

    val SkipPrev: ImageVector by lazy {
        icon("SkipPrev") {
            path(fill = stroke) {
                moveTo(20f, 5.5f)
                lineTo(9.5f, 12f)
                lineTo(20f, 18.5f)
                close()
                moveTo(4.5f, 5f)
                horizontalLineTo(7f)
                verticalLineTo(19f)
                horizontalLineTo(4.5f)
                close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        icon("Shuffle") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 4f)
                lineTo(21f, 7f)
                lineTo(18f, 10f)
                moveTo(18f, 14f)
                lineTo(21f, 17f)
                lineTo(18f, 20f)
                moveTo(3f, 7f)
                horizontalLineTo(7f)
                lineTo(15f, 17f)
                horizontalLineTo(21f)
                moveTo(3f, 17f)
                horizontalLineTo(7f)
                lineTo(9.5f, 14f)
                moveTo(14.5f, 10f)
                lineTo(16f, 7f)
                horizontalLineTo(21f)
            }
        }
    }

    val Repeat: ImageVector by lazy {
        icon("Repeat") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 12f)
                verticalLineTo(9f)
                arcTo(3f, 3f, 0f, false, true, 7f, 6f)
                horizontalLineTo(20f)
                moveTo(17f, 3f)
                lineTo(20f, 6f)
                lineTo(17f, 9f)
                moveTo(20f, 12f)
                verticalLineTo(15f)
                arcTo(3f, 3f, 0f, false, true, 17f, 18f)
                horizontalLineTo(4f)
                moveTo(7f, 21f)
                lineTo(4f, 18f)
                lineTo(7f, 15f)
            }
        }
    }

    val Phone: ImageVector by lazy {
        icon("Phone") {
            path(fill = stroke) {
                moveTo(5f, 4f)
                horizontalLineTo(9f)
                lineTo(11f, 9f)
                lineTo(8.5f, 10.5f)
                arcTo(11f, 11f, 0f, false, false, 13.5f, 15.5f)
                lineTo(15f, 13f)
                lineTo(20f, 15f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 18f, 21f)
                arcTo(16f, 16f, 0f, false, true, 3f, 6f)
                arcTo(2f, 2f, 0f, false, true, 5f, 4f)
                close()
            }
        }
    }

    val PhoneEnd: ImageVector by lazy {
        icon("PhoneEnd") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val MicOff: ImageVector by lazy {
        icon("MicOff") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                moveTo(9f, 5f)
                arcTo(3f, 3f, 0f, false, true, 15f, 5f)
                verticalLineTo(10f)
                moveTo(5f, 10f)
                arcTo(7f, 7f, 0f, false, false, 16.5f, 15.3f)
                moveTo(12f, 17f)
                verticalLineTo(21f)
                moveTo(8f, 21f)
                horizontalLineTo(16f)
            }
        }
    }

    val Speaker: ImageVector by lazy {
        icon("Speaker") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15f, 8f)
                arcTo(5f, 5f, 0f, false, true, 15f, 16f)
                moveTo(17.7f, 5f)
                arcTo(9f, 9f, 0f, false, true, 17.7f, 19f)
                moveTo(6f, 15f)
                horizontalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 3f, 14f)
                verticalLineTo(10f)
                arcTo(1f, 1f, 0f, false, true, 4f, 9f)
                horizontalLineTo(6f)
                lineTo(11f, 5f)
                verticalLineTo(19f)
                close()
            }
        }
    }

    val TurnLeft: ImageVector by lazy {
        icon("TurnLeft") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16f, 20f)
                verticalLineTo(11f)
                arcTo(3f, 3f, 0f, false, false, 13f, 8f)
                horizontalLineTo(5f)
                moveTo(9f, 4f)
                lineTo(5f, 8f)
                lineTo(9f, 12f)
            }
        }
    }

    val TurnRight: ImageVector by lazy {
        icon("TurnRight") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 20f)
                verticalLineTo(11f)
                arcTo(3f, 3f, 0f, false, true, 11f, 8f)
                horizontalLineTo(19f)
                moveTo(15f, 4f)
                lineTo(19f, 8f)
                lineTo(15f, 12f)
            }
        }
    }

    val CameraVideo: ImageVector by lazy {
        icon("CameraVideo") {
            path(fill = stroke) {
                moveTo(4f, 7f)
                arcTo(2f, 2f, 0f, false, true, 6f, 5f)
                horizontalLineTo(14f)
                arcTo(2f, 2f, 0f, false, true, 16f, 7f)
                verticalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 14f, 19f)
                horizontalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 4f, 17f)
                close()
                moveTo(17f, 10f)
                lineTo(21f, 7.5f)
                verticalLineTo(16.5f)
                lineTo(17f, 14f)
                close()
            }
        }
    }

    val BellOff: ImageVector by lazy {
        icon("BellOff") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                moveTo(17f, 17f)
                horizontalLineTo(4f)
                arcTo(4f, 4f, 0f, false, false, 6f, 14f)
                verticalLineTo(10f)
                arcTo(6f, 6f, 0f, false, true, 16.5f, 6.2f)
                moveTo(18f, 10f)
                verticalLineTo(13f)
                moveTo(9f, 17f)
                verticalLineTo(18f)
                arcTo(3f, 3f, 0f, false, false, 15f, 18f)
                verticalLineTo(17f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(fill = stroke) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, true, false, 21f, 14.5f)
                arcTo(7f, 7f, 0f, false, true, 12f, 3f)
                close()
            }
        }
    }

    val Headphones: ImageVector by lazy {
        icon("Headphones") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 13f)
                horizontalLineTo(7f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                close()
                moveTo(17f, 13f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                horizontalLineTo(17f)
                close()
                moveTo(4f, 13f)
                verticalLineTo(11f)
                arcTo(8f, 8f, 0f, false, true, 20f, 11f)
                verticalLineTo(13f)
            }
        }
    }

    val Bolt: ImageVector by lazy {
        icon("Bolt") {
            path(fill = stroke) {
                moveTo(13f, 2f)
                lineTo(5f, 13f)
                horizontalLineTo(12f)
                lineTo(11f, 22f)
                lineTo(19f, 11f)
                horizontalLineTo(12f)
                close()
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                lineTo(10f, 17f)
                lineTo(19f, 7f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        icon("Plus") {
            path(
                stroke = stroke,
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Airplay: ImageVector by lazy {
        icon("Airplay") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 17f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, false, true, 2f, 15f)
                verticalLineTo(6f)
                arcTo(2f, 2f, 0f, false, true, 4f, 4f)
                horizontalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 22f, 6f)
                verticalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 20f, 17f)
                horizontalLineTo(19f)
                moveTo(12f, 15f)
                lineTo(17f, 21f)
                horizontalLineTo(7f)
                close()
            }
        }
    }

    val Home: ImageVector by lazy {
        icon("Home") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f)
                horizontalLineTo(3f)
                lineTo(12f, 3f)
                lineTo(21f, 12f)
                horizontalLineTo(19f)
                moveTo(5f, 12f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, false, 7f, 21f)
                horizontalLineTo(17f)
                arcTo(2f, 2f, 0f, false, false, 19f, 19f)
                verticalLineTo(12f)
                moveTo(9f, 21f)
                verticalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 11f, 13f)
                horizontalLineTo(13f)
                arcTo(2f, 2f, 0f, false, true, 15f, 15f)
                verticalLineTo(21f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        icon("Sparkles") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(14.2f, 8.8f)
                lineTo(20f, 11f)
                lineTo(14.2f, 13.2f)
                lineTo(12f, 19f)
                lineTo(9.8f, 13.2f)
                lineTo(4f, 11f)
                lineTo(9.8f, 8.8f)
                close()
            }
        }
    }

    val Sliders: ImageVector by lazy {
        icon("Sliders") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 8f)
                horizontalLineTo(10f)
                moveTo(14f, 8f)
                horizontalLineTo(20f)
                moveTo(10f, 6f)
                verticalLineTo(10f)
                moveTo(4f, 16f)
                horizontalLineTo(14f)
                moveTo(18f, 16f)
                horizontalLineTo(20f)
                moveTo(14f, 14f)
                verticalLineTo(18f)
            }
        }
    }
}
