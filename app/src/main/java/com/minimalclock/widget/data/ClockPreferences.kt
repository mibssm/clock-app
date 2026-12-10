package com.minimalclock.widget.data

import android.content.Context
import android.content.SharedPreferences

class ClockPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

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
        showSecondHand = prefs.getBoolean(KEY_SHOW_SECOND_HAND, true)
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
            .apply()
    }

    fun reset(): ClockConfig {
        val defaults = ClockConfig()
        save(defaults)
        return defaults
    }

    companion object {
        private const val PREFS_NAME = "minimal_clock_prefs"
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
    }
}
