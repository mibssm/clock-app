package com.minimalclock.widget.render

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import com.minimalclock.widget.data.ClockConfig
import java.io.File
import kotlin.math.roundToInt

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

        val dial = renderDialBitmap(config, safeSize)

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

    fun renderDialBitmap(config: ClockConfig, sizePx: Int): Bitmap {
        val dialBitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val path = config.dialImagePath ?: return dialBitmap
        val file = File(path)
        if (!file.exists()) return dialBitmap

        val source = BitmapFactory.decodeFile(file.absolutePath) ?: return dialBitmap
        val canvas = Canvas(dialBitmap)

        val clockDiameter = sizePx * config.scaleFactor.coerceIn(0.4f, 1.0f)
        val center = sizePx / 2f

        canvas.save()
        if (config.dialCircularCrop) {
            val clipPath = Path().apply {
                addCircle(center, center, clockDiameter / 2f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
        }

        // Base scale fills the clock diameter (center-crop equivalent) at zoom = 1.0
        val baseScale = maxOf(
            clockDiameter / source.width.toFloat(),
            clockDiameter / source.height.toFloat()
        )
        val totalScale = baseScale * config.dialImageZoom.coerceIn(0.5f, 5.0f)

        val panX = config.dialImageOffsetX * (clockDiameter / 2f)
        val panY = config.dialImageOffsetY * (clockDiameter / 2f)

        val matrix = Matrix().apply {
            postTranslate(-source.width / 2f, -source.height / 2f)
            postScale(totalScale, totalScale)
            postTranslate(center + panX, center + panY)
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            alpha = (config.dialImageOpacity.coerceIn(0.1f, 1.0f) * 255).roundToInt()
        }

        canvas.drawBitmap(source, matrix, paint)
        canvas.restore()
        source.recycle()

        return dialBitmap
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
