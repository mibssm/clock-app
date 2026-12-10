package com.minimalclock.widget

import com.minimalclock.widget.render.ClockHandRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockHandRendererTest {

    @Test
    fun computeTargetPixelSize_usesMinimumDimensionToPreventStretching() {
        val px = ClockHandRenderer.computeTargetPixelSize(
            minWidthDp = 300,
            minHeightDp = 120,
            density = 2.0f
        )
        assertEquals(240, px)
    }

    @Test
    fun computeTargetPixelSize_clampsExtremeBounds() {
        val tooSmall = ClockHandRenderer.computeTargetPixelSize(10, 10, 1.0f)
        val tooLarge = ClockHandRenderer.computeTargetPixelSize(1000, 1000, 3.0f)

        assertEquals(192, tooSmall)
        assertEquals(768, tooLarge)
        assertTrue(tooSmall < tooLarge)
    }
}
