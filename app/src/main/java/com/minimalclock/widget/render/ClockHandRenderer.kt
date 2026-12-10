package com.minimalclock.widget.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import com.minimalclock.widget.data.ClockConfig
import kotlin.math.roundToInt

/**
 * Generates square, transparent bitmaps with each clock hand pointing straight up (12 o'clock)
 * from the exact center pivot (size / 2, size / 2).
 *
 * Android's AnalogClock rotates each hand drawable around its center pivot automatically.
 * Using a square bitmap matched to the widget's minimum dimension guarantees zero stretching
 * or aspect-ratio distortion on any launcher grid size.
 */
object ClockHandRenderer {

    data class HandBitmaps(
        val dial: Bitmap,
        val hour: Bitmap,
        val minute: Bitmap,
        val second: Bitmap
    )

    fun renderAll(config: ClockConfig, sizePx: Int, density: Float): HandBitmaps {
        val safeSize = sizePx.coerceIn(128, 1024)
        val radius = (safeSize / 2f) * config.scaleFactor.coerceIn(0.4f, 1.0f)

        val dial = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)

        val hour = renderHandBitmap(
            sizePx = safeSize,
            color = config.hourColor,
            strokeWidthPx = (config.hourThicknessDp * density).coerceAtLeast(2f),
            forwardLengthPx = radius * config.hourLengthRatio.coerceIn(0.25f, 0.85f),
            tailLengthPx = 0f
        )

        val minute = renderHandBitmap(
            sizePx = safeSize,
            color = config.minuteColor,
            strokeWidthPx = (config.minuteThicknessDp * density).coerceAtLeast(1.5f),
            forwardLengthPx = radius * config.minuteLengthRatio.coerceIn(0.40f, 0.98f),
            tailLengthPx = 0f
        )

        val second = if (config.showSecondHand) {
            renderHandBitmap(
                sizePx = safeSize,
                color = config.secondColor,
                strokeWidthPx = (config.secondThicknessDp * density).coerceAtLeast(1f),
                forwardLengthPx = radius * config.secondLengthRatio.coerceIn(0.45f, 1.0f),
                tailLengthPx = radius * config.secondTailRatio.coerceIn(0f, 0.35f)
            )
        } else {
            Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        }

        return HandBitmaps(
            dial = dial,
            hour = hour,
            minute = minute,
            second = second
        )
    }

    fun renderHandBitmap(
        sizePx: Int,
        color: Int,
        strokeWidthPx: Float,
        forwardLengthPx: Float,
        tailLengthPx: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val center = sizePx / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.strokeWidth = strokeWidthPx
            this.style = Paint.Style.STROKE
            this.strokeCap = Paint.Cap.ROUND
        }

        val startY = center + tailLengthPx
        val endY = (center - forwardLengthPx).coerceAtLeast(strokeWidthPx)

        canvas.drawLine(center, startY, center, endY, paint)
        return bitmap
    }

    fun computeTargetPixelSize(minWidthDp: Int, minHeightDp: Int, density: Float): Int {
        val minDimDp = minOf(
            minWidthDp.takeIf { it > 0 } ?: 180,
            minHeightDp.takeIf { it > 0 } ?: 180
        )
        return (minDimDp * density).roundToInt().coerceIn(192, 768)
    }
}
