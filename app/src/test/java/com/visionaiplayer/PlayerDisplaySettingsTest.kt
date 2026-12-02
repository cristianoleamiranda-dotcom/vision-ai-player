package com.visionaiplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerDisplaySettingsTest {
    @Test
    fun defaultsUnknownScaleModesToFit() {
        assertEquals("FIT", PlayerDisplaySettings.normalizeScaleMode(null))
        assertEquals("FIT", PlayerDisplaySettings.normalizeScaleMode("unknown"))
    }

    @Test
    fun acceptsSupportedScaleModesCaseInsensitively() {
        assertEquals("FIT", PlayerDisplaySettings.normalizeScaleMode("fit"))
        assertEquals("FILL", PlayerDisplaySettings.normalizeScaleMode("fill"))
        assertEquals("ZOOM", PlayerDisplaySettings.normalizeScaleMode("zoom"))
    }

    @Test
    fun defaultsUnknownOrientationModesToAuto() {
        assertEquals("AUTO", PlayerDisplaySettings.normalizeOrientationMode(null))
        assertEquals("AUTO", PlayerDisplaySettings.normalizeOrientationMode("sideways"))
    }

    @Test
    fun acceptsSupportedOrientationModes() {
        assertEquals("AUTO", PlayerDisplaySettings.normalizeOrientationMode("auto"))
        assertEquals("PORTRAIT", PlayerDisplaySettings.normalizeOrientationMode("portrait"))
        assertEquals("LANDSCAPE", PlayerDisplaySettings.normalizeOrientationMode("landscape"))
    }

    @Test
    fun zoomAddsMagnificationWithoutChangingFitOrFill() {
        assertEquals(1f, PlayerDisplaySettings.scaleFactor("FIT"))
        assertEquals(1f, PlayerDisplaySettings.scaleFactor("FILL"))
        assertEquals(1.25f, PlayerDisplaySettings.scaleFactor("ZOOM"))
        assertEquals(1f, PlayerDisplaySettings.scaleFactor("invalid"))
    }
}
