package com.visionaiplayer

/**
 * Canonical values for the player's persisted display preferences.
 *
 * Invalid or stale preference values are normalized before they reach the UI.
 */
internal object PlayerDisplaySettings {
    fun normalizeScaleMode(value: String?): String = when (value?.uppercase()) {
        "FILL" -> "FILL"
        "ZOOM" -> "ZOOM"
        else -> "FIT"
    }

    fun normalizeOrientationMode(value: String?): String = when (value?.uppercase()) {
        "PORTRAIT" -> "PORTRAIT"
        "LANDSCAPE" -> "LANDSCAPE"
        else -> "AUTO"
    }

    fun scaleFactor(value: String?): Float =
        if (normalizeScaleMode(value) == "ZOOM") 1.25f else 1f
}
