package com.theoplayer.android.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackTimeFormatTest {
    @Test
    fun truncatesFractionalSecondsAndPreservesSign() {
        assertEquals("00:59", formatPlaybackTime(59.99))
        assertEquals("01:00", formatPlaybackTime(60.0))
        assertEquals("-00:00", formatPlaybackTime(-0.5))
        assertEquals("-00:00", formatPlaybackTime(0.0, preferNegative = true))
        assertEquals("00:00", formatPlaybackTime(-0.0))
        assertEquals("00:01", formatPlaybackTime(1.5, preferNegative = true))
    }

    @Test
    fun timeAndGuideDetermineHourAndMinutePadding() {
        assertEquals("59:59", formatPlaybackTime(3599.99))
        assertEquals("1:00:00", formatPlaybackTime(3600.0))
        assertEquals("0:01:05", formatPlaybackTime(65.0, guide = 3600.0))
        assertEquals("1:05", formatPlaybackTime(65.0, guide = -60.0))
    }

    @Test
    fun unknownAndLiveTimesUsePlaceholders() {
        assertEquals("--:--", formatPlaybackTime(Double.NaN))
        assertEquals("--:--", formatPlaybackTime(Double.POSITIVE_INFINITY))
        assertEquals("---:--:--", formatPlaybackTime(Double.NEGATIVE_INFINITY, 3600.0))
        assertEquals("0:00:00", formatPlaybackTime(0.0, guide = Double.POSITIVE_INFINITY))
    }
}
