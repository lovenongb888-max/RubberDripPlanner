package com.rubber.dripplanner.calculation

data class PumpPoint(val headM: Double, val flowLpm: Double)

object PumpCurve {
    // Transcribed from the user-provided pump label. Intermediate values are interpolated only.
    val points = listOf(
        PumpPoint(1.0, 208.0), PumpPoint(20.0, 183.0),
        PumpPoint(35.0, 165.0), PumpPoint(50.0, 138.0),
        PumpPoint(60.0, 125.0), PumpPoint(70.0, 105.0),
        PumpPoint(80.0, 80.0), PumpPoint(95.0, 33.0),
        PumpPoint(105.0, 7.0)
    )

    fun interpolate(headM: Double): Double {
        if (headM <= points.first().headM) return points.first().flowLpm
        if (headM >= points.last().headM) return points.last().flowLpm
        val pair = points.zipWithNext().first { headM in it.first.headM..it.second.headM }
        val a = pair.first
        val b = pair.second
        val ratio = (headM - a.headM) / (b.headM - a.headM)
        return a.flowLpm + ratio * (b.flowLpm - a.flowLpm)
    }
}
