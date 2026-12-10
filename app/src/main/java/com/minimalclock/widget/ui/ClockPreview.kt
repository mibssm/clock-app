package com.minimalclock.widget.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimalclock.widget.data.ClockConfig
import java.io.File
import java.util.Calendar
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun ClockPreview(
    config: ClockConfig,
    onDialTransformChange: (zoom: Float, offsetX: Float, offsetY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val currentConfig by rememberUpdatedState(config)
    val currentOnTransform by rememberUpdatedState(onDialTransformChange)

    val dialImageBitmap = remember(config.dialImagePath) {
        config.dialImagePath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            } else null
        }
    }

    LaunchedEffect(config.smoothSweepPreview) {
        if (config.smoothSweepPreview) {
            while (true) {
                withFrameNanos {
                    nowMillis = System.currentTimeMillis()
                }
            }
        } else {
            while (true) {
                nowMillis = System.currentTimeMillis()
                val remainder = 1000L - (nowMillis % 1000L)
                delay(remainder.coerceAtLeast(16L))
            }
        }
    }

    val calendar = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }

    val millis = calendar.get(Calendar.MILLISECOND)
    val seconds = calendar.get(Calendar.SECOND) +
        if (config.smoothSweepPreview) millis / 1000f else 0f
    val minutes = calendar.get(Calendar.MINUTE) + seconds / 60f
    val hours = (calendar.get(Calendar.HOUR) % 12) + minutes / 60f

    val secondAngle = seconds * 6f
    val minuteAngle = minutes * 6f
    val hourAngle = hours * 30f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.25f)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF161922),
                        Color(0xFF232938),
                        Color(0xFF12141B)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .pointerInput(dialImageBitmap != null) {
                if (dialImageBitmap != null) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val cfg = currentConfig
                        val maxRadius = (minOf(size.width, size.height) / 2f) * cfg.scaleFactor
                        if (maxRadius > 0f) {
                            val newZoom = (cfg.dialImageZoom * zoom).coerceIn(0.5f, 5.0f)
                            val newOffsetX = (cfg.dialImageOffsetX + pan.x / maxRadius).coerceIn(-2.0f, 2.0f)
                            val newOffsetY = (cfg.dialImageOffsetY + pan.y / maxRadius).coerceIn(-2.0f, 2.0f)
                            currentOnTransform(newZoom, newOffsetX, newOffsetY)
                        }
                    }
                }
            }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (minOf(size.width, size.height) / 2f) * config.scaleFactor
            val clockDiameter = maxRadius * 2f

            // 1. Custom Dial Image (rendered underneath the hands, identical to widget)
            if (dialImageBitmap != null) {
                val baseScale = maxOf(
                    clockDiameter / dialImageBitmap.width.toFloat(),
                    clockDiameter / dialImageBitmap.height.toFloat()
                )
                val totalScale = baseScale * config.dialImageZoom
                val drawWidth = (dialImageBitmap.width * totalScale).roundToInt()
                val drawHeight = (dialImageBitmap.height * totalScale).roundToInt()

                val panX = config.dialImageOffsetX * maxRadius
                val panY = config.dialImageOffsetY * maxRadius

                val topLeftX = (center.x + panX - drawWidth / 2f).roundToInt()
                val topLeftY = (center.y + panY - drawHeight / 2f).roundToInt()

                val drawImageBlock: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
                    drawImage(
                        image = dialImageBitmap,
                        dstOffset = IntOffset(topLeftX, topLeftY),
                        dstSize = IntSize(drawWidth, drawHeight),
                        alpha = config.dialImageOpacity
                    )
                }

                if (config.dialCircularCrop) {
                    val clipCircle = Path().apply {
                        addOval(
                            Rect(
                                left = center.x - maxRadius,
                                top = center.y - maxRadius,
                                right = center.x + maxRadius,
                                bottom = center.y + maxRadius
                            )
                        )
                    }
                    clipPath(clipCircle) {
                        drawImageBlock()
                    }
                } else {
                    drawImageBlock()
                }
            }

            // 2. Hour hand
            rotate(degrees = hourAngle, pivot = center) {
                drawLine(
                    color = Color(config.hourColor),
                    start = center,
                    end = Offset(center.x, center.y - maxRadius * config.hourLengthRatio),
                    strokeWidth = config.hourThicknessDp.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. Minute hand
            rotate(degrees = minuteAngle, pivot = center) {
                drawLine(
                    color = Color(config.minuteColor),
                    start = center,
                    end = Offset(center.x, center.y - maxRadius * config.minuteLengthRatio),
                    strokeWidth = config.minuteThicknessDp.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 4. Second hand
            if (config.showSecondHand) {
                rotate(degrees = secondAngle, pivot = center) {
                    drawLine(
                        color = Color(config.secondColor),
                        start = Offset(center.x, center.y + maxRadius * config.secondTailRatio),
                        end = Offset(center.x, center.y - maxRadius * config.secondLengthRatio),
                        strokeWidth = config.secondThicknessDp.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        if (dialImageBitmap != null) {
            Text(
                text = "Pinch to zoom · Drag to position",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
