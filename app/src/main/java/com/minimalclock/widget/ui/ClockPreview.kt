package com.minimalclock.widget.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.minimalclock.widget.data.ClockConfig
import java.util.Calendar
import kotlinx.coroutines.delay

@Composable
fun ClockPreview(
    config: ClockConfig,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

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
            .aspectRatio(1.35f)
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
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = (minOf(size.width, size.height) / 2f) * config.scaleFactor

            // Hour hand
            rotate(degrees = hourAngle, pivot = center) {
                drawLine(
                    color = Color(config.hourColor),
                    start = center,
                    end = Offset(center.x, center.y - maxRadius * config.hourLengthRatio),
                    strokeWidth = config.hourThicknessDp.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Minute hand
            rotate(degrees = minuteAngle, pivot = center) {
                drawLine(
                    color = Color(config.minuteColor),
                    start = center,
                    end = Offset(center.x, center.y - maxRadius * config.minuteLengthRatio),
                    strokeWidth = config.minuteThicknessDp.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Second hand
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
