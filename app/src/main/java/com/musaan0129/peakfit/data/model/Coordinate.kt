package com.musaan0129.peakfit.data.model

import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.tan

data class Coordinate(
    val lat: Double = 0.0,
    val lon: Double = 0.0
) {
    val xScale: Double
        get() = (lon + 180.0) / 360.0

    val yScale: Double
        get() {
            val latRad = Math.toRadians(lat)
            return (1.0 - ln(tan(latRad) + 1 / cos(latRad)) / Math.PI) / 2.0
        }
}