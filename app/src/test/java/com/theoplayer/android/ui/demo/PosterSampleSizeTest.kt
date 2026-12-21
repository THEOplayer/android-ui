package com.theoplayer.android.ui.demo

import com.theoplayer.android.ui.demo.tv.posterSampleSize
import org.junit.Assert.assertEquals
import org.junit.Test

class PosterSampleSizeTest {
    @Test
    fun samplesLargePostersToFitTheSlide() {
        assertEquals(2, posterSampleSize(1920, 1080, 900, 450))
        assertEquals(4, posterSampleSize(1920, 1080, 400, 200))
    }

    @Test
    fun keepsBothDimensionsLargeEnoughForCropping() {
        assertEquals(1, posterSampleSize(1920, 698, 900, 400))
        assertEquals(1, posterSampleSize(853, 480, 1600, 900))
    }
}
