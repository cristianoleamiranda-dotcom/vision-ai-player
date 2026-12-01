package com.visionaiplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerConfigTest {
    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("1:05", formatPlaybackTime(65_000L))
    }

    @Test
    fun formatsHoursMinutesAndSeconds() {
        assertEquals("1:02:03", formatPlaybackTime(3_723_000L))
    }

    @Test
    fun clampsNegativePositionsToZero() {
        assertEquals("0:00", formatPlaybackTime(-500L))
    }
}
