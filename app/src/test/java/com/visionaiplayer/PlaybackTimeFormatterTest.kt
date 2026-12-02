package com.visionaiplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackTimeFormatterTest {
    @Test
    fun formatsZeroAndSubMinuteDurations() {
        assertEquals("0:00", formatPlaybackTime(0L))
        assertEquals("0:01", formatPlaybackTime(1_000L))
        assertEquals("0:59", formatPlaybackTime(59_999L))
    }

    @Test
    fun formatsMinutesAndHours() {
        assertEquals("1:00", formatPlaybackTime(60_000L))
        assertEquals("59:59", formatPlaybackTime(3_599_000L))
        assertEquals("1:00:00", formatPlaybackTime(3_600_000L))
        assertEquals("2:03:04", formatPlaybackTime(7_384_000L))
    }

    @Test
    fun clampsNegativePositionsToZero() {
        assertEquals("0:00", formatPlaybackTime(-1L))
    }
}
