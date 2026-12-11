package com.minimalclock.widget.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimalclock.widget.data.ClockConfig
import java.io.File
import java.util.Calendar
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

data class GridPreset(
    val label: String,
    val cols: Int,
    val rows: Int
) {
    val aspectRatio: Float get() = cols.toFloat() / rows.toFloat()
}

private val GRID_PRESETS = listOf(
    GridPreset("2×2", 2, 2),
    GridPreset("3×2", 3, 2),
    GridPreset("4×2", 4, 2),
    GridPreset("3×3", 3, 3),
    GridPreset("4×4", 4, 4)
)

@Composable
fun ClockPreview(
    config: ClockConfig,
    onDialTransformChange: (zoom: Float, offsetX: Float, offsetY: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedGridIndex by remember { mutableIntStateOf(0) }
    val selectedGrid = GRID_PRESETS[selectedGridIndex]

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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF161922),
                        Color(0xFF212736),
                        Color(0xFF12141B)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Grid Selector Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Grid Preview",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.55f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GRID_PRESETS.forEachIndexed { index, preset ->
                    val isSelected = index == selectedGridIndex
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) Color.White
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .clickable { selectedGridIndex = index }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = preset.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Fixed-height stage containing the simulated widget bounds
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(195.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(selectedGrid.aspectRatio, matchHeightConstraintsFirst = true)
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
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Subtle dashed widget boundary + cell grid lines to visualize blank space
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        size = size,
                        cornerRadius = CornerRadius(14.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect)
                    )

                    val cellW = size.width / selectedGrid.cols
                    val cellH = size.height / selectedGrid.rows
                    for (c in 1 until selectedGrid.cols) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(cellW * c, 0f),
                            end = Offset(cellW * c, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    for (r in 1 until selectedGrid.rows) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(0f, cellH * r),
                            end = Offset(size.width, cellH * r),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = (minOf(size.width, size.height) / 2f) * config.scaleFactor
                    val clockDiameter = maxRadius * 2f

                    // 1. Custom Dial Image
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
            }
        }

        // Compact footer hint
        Text(
            text = if (dialImageBitmap != null) {
                "Dashed box = ${selectedGrid.label} widget area · Pinch/drag image"
            } else {
                "Dashed box = ${selectedGrid.label} home-screen widget area"
            },
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.45f)
        )
    }
}
