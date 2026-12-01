package com.visionaiplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaTimeFormatterTest {
    @Test
    fun formatsZero() {
        assertEquals("0:00", formatPlaybackTime(0L))
    }

    @Test
    fun formatsSecondsAndMinutes() {
        assertEquals("0:09", formatPlaybackTime(9_000L))
        assertEquals("1:05", formatPlaybackTime(65_000L))
        assertEquals("59:59", formatPlaybackTime(3_599_000L))
    }

    @Test
    fun formatsHoursWithoutLosingMinutes() {
        assertEquals("1:00:00", formatPlaybackTime(3_600_000L))
        assertEquals("2:03:04", formatPlaybackTime(7_384_000L))
    }

    @Test
    fun clampsNegativeDurationToZero() {
        assertEquals("0:00", formatPlaybackTime(-10L))
    }
}
