package com.minimalclock.widget.data

data class ClockConfig(
    val hourColor: Int = DEFAULT_HOUR_COLOR,
    val minuteColor: Int = DEFAULT_MINUTE_COLOR,
    val secondColor: Int = DEFAULT_SECOND_COLOR,
    val hourThicknessDp: Float = DEFAULT_HOUR_THICKNESS,
    val minuteThicknessDp: Float = DEFAULT_MINUTE_THICKNESS,
    val secondThicknessDp: Float = DEFAULT_SECOND_THICKNESS,
    val hourLengthRatio: Float = DEFAULT_HOUR_LENGTH,
    val minuteLengthRatio: Float = DEFAULT_MINUTE_LENGTH,
    val secondLengthRatio: Float = DEFAULT_SECOND_LENGTH,
    val secondTailRatio: Float = DEFAULT_SECOND_TAIL,
    val scaleFactor: Float = DEFAULT_SCALE_FACTOR,
    val smoothSweepPreview: Boolean = true,
    val showSecondHand: Boolean = true,
    val dialImagePath: String? = null,
    val dialImageZoom: Float = 1.0f,
    val dialImageOffsetX: Float = 0.0f,
    val dialImageOffsetY: Float = 0.0f,
    val dialImageOpacity: Float = 1.0f,
    val dialCircularCrop: Boolean = true
) {
    companion object {
        const val DEFAULT_HOUR_COLOR = 0xFFFFFFFF.toInt()
        const val DEFAULT_MINUTE_COLOR = 0xFFFFFFFF.toInt()
        const val DEFAULT_SECOND_COLOR = 0xFFFF3B30.toInt()

        const val DEFAULT_HOUR_THICKNESS = 4.5f
        const val DEFAULT_MINUTE_THICKNESS = 3.0f
        const val DEFAULT_SECOND_THICKNESS = 1.5f

        const val DEFAULT_HOUR_LENGTH = 0.52f
        const val DEFAULT_MINUTE_LENGTH = 0.80f
        const val DEFAULT_SECOND_LENGTH = 0.90f
        const val DEFAULT_SECOND_TAIL = 0.16f

        const val DEFAULT_SCALE_FACTOR = 0.92f
    }
}
