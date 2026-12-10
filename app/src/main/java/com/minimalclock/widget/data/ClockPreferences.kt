package com.minimalclock.widget.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

class ClockPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ClockConfig = ClockConfig(
        hourColor = prefs.getInt(KEY_HOUR_COLOR, ClockConfig.DEFAULT_HOUR_COLOR),
        minuteColor = prefs.getInt(KEY_MINUTE_COLOR, ClockConfig.DEFAULT_MINUTE_COLOR),
        secondColor = prefs.getInt(KEY_SECOND_COLOR, ClockConfig.DEFAULT_SECOND_COLOR),
        hourThicknessDp = prefs.getFloat(KEY_HOUR_THICKNESS, ClockConfig.DEFAULT_HOUR_THICKNESS),
        minuteThicknessDp = prefs.getFloat(KEY_MINUTE_THICKNESS, ClockConfig.DEFAULT_MINUTE_THICKNESS),
        secondThicknessDp = prefs.getFloat(KEY_SECOND_THICKNESS, ClockConfig.DEFAULT_SECOND_THICKNESS),
        hourLengthRatio = prefs.getFloat(KEY_HOUR_LENGTH, ClockConfig.DEFAULT_HOUR_LENGTH),
        minuteLengthRatio = prefs.getFloat(KEY_MINUTE_LENGTH, ClockConfig.DEFAULT_MINUTE_LENGTH),
        secondLengthRatio = prefs.getFloat(KEY_SECOND_LENGTH, ClockConfig.DEFAULT_SECOND_LENGTH),
        secondTailRatio = prefs.getFloat(KEY_SECOND_TAIL, ClockConfig.DEFAULT_SECOND_TAIL),
        scaleFactor = prefs.getFloat(KEY_SCALE_FACTOR, ClockConfig.DEFAULT_SCALE_FACTOR),
        smoothSweepPreview = prefs.getBoolean(KEY_SMOOTH_SWEEP, true),
        showSecondHand = prefs.getBoolean(KEY_SHOW_SECOND_HAND, true),
        dialImagePath = prefs.getString(KEY_DIAL_IMAGE_PATH, null)?.takeIf { File(it).exists() },
        dialImageZoom = prefs.getFloat(KEY_DIAL_IMAGE_ZOOM, 1.0f),
        dialImageOffsetX = prefs.getFloat(KEY_DIAL_IMAGE_OFFSET_X, 0.0f),
        dialImageOffsetY = prefs.getFloat(KEY_DIAL_IMAGE_OFFSET_Y, 0.0f),
        dialImageOpacity = prefs.getFloat(KEY_DIAL_IMAGE_OPACITY, 1.0f),
        dialCircularCrop = prefs.getBoolean(KEY_DIAL_CIRCULAR_CROP, true)
    )

    fun save(config: ClockConfig) {
        prefs.edit()
            .putInt(KEY_HOUR_COLOR, config.hourColor)
            .putInt(KEY_MINUTE_COLOR, config.minuteColor)
            .putInt(KEY_SECOND_COLOR, config.secondColor)
            .putFloat(KEY_HOUR_THICKNESS, config.hourThicknessDp)
            .putFloat(KEY_MINUTE_THICKNESS, config.minuteThicknessDp)
            .putFloat(KEY_SECOND_THICKNESS, config.secondThicknessDp)
            .putFloat(KEY_HOUR_LENGTH, config.hourLengthRatio)
            .putFloat(KEY_MINUTE_LENGTH, config.minuteLengthRatio)
            .putFloat(KEY_SECOND_LENGTH, config.secondLengthRatio)
            .putFloat(KEY_SECOND_TAIL, config.secondTailRatio)
            .putFloat(KEY_SCALE_FACTOR, config.scaleFactor)
            .putBoolean(KEY_SMOOTH_SWEEP, config.smoothSweepPreview)
            .putBoolean(KEY_SHOW_SECOND_HAND, config.showSecondHand)
            .putString(KEY_DIAL_IMAGE_PATH, config.dialImagePath)
            .putFloat(KEY_DIAL_IMAGE_ZOOM, config.dialImageZoom)
            .putFloat(KEY_DIAL_IMAGE_OFFSET_X, config.dialImageOffsetX)
            .putFloat(KEY_DIAL_IMAGE_OFFSET_Y, config.dialImageOffsetY)
            .putFloat(KEY_DIAL_IMAGE_OPACITY, config.dialImageOpacity)
            .putBoolean(KEY_DIAL_CIRCULAR_CROP, config.dialCircularCrop)
            .apply()
    }

    fun importDialImage(uri: Uri): String? {
        return try {
            val rawBitmap = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            // Downscale huge camera photos to max 1080px to keep widget RemoteViews IPC fast
            val maxDim = maxOf(rawBitmap.width, rawBitmap.height)
            val scaled = if (maxDim > 1080) {
                val ratio = 1080f / maxDim
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (rawBitmap.width * ratio).toInt().coerceAtLeast(1),
                    (rawBitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBitmap
            }

            val outFile = File(appContext.filesDir, DIAL_IMAGE_FILENAME)
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()

            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteDialImage() {
        val outFile = File(appContext.filesDir, DIAL_IMAGE_FILENAME)
        if (outFile.exists()) outFile.delete()
    }

    fun reset(): ClockConfig {
        deleteDialImage()
        val defaults = ClockConfig()
        save(defaults)
        return defaults
    }

    companion object {
        private const val PREFS_NAME = "minimal_clock_prefs"
        private const val DIAL_IMAGE_FILENAME = "custom_dial_image.png"

        private const val KEY_HOUR_COLOR = "hour_color"
        private const val KEY_MINUTE_COLOR = "minute_color"
        private const val KEY_SECOND_COLOR = "second_color"
        private const val KEY_HOUR_THICKNESS = "hour_thickness"
        private const val KEY_MINUTE_THICKNESS = "minute_thickness"
        private const val KEY_SECOND_THICKNESS = "second_thickness"
        private const val KEY_HOUR_LENGTH = "hour_length"
        private const val KEY_MINUTE_LENGTH = "minute_length"
        private const val KEY_SECOND_LENGTH = "second_length"
        private const val KEY_SECOND_TAIL = "second_tail"
        private const val KEY_SCALE_FACTOR = "scale_factor"
        private const val KEY_SMOOTH_SWEEP = "smooth_sweep"
        private const val KEY_SHOW_SECOND_HAND = "show_second_hand"
        private const val KEY_DIAL_IMAGE_PATH = "dial_image_path"
        private const val KEY_DIAL_IMAGE_ZOOM = "dial_image_zoom"
        private const val KEY_DIAL_IMAGE_OFFSET_X = "dial_image_offset_x"
        private const val KEY_DIAL_IMAGE_OFFSET_Y = "dial_image_offset_y"
        private const val KEY_DIAL_IMAGE_OPACITY = "dial_image_opacity"
        private const val KEY_DIAL_CIRCULAR_CROP = "dial_circular_crop"
    }
}
