package com.rubber.dripplanner.calculation

data class IrrigationResult(
    val pumpLpm: Double,
    val requiredLpm: Double,
    val demandPercent: Double,
    val withinCurve: Boolean
)

object IrrigationCalculator {
    fun calculate(rows: Int, treesPerRow: Int, emitterLph: Double, pumpLpm: Double): IrrigationResult {
        val demandLpm = rows.coerceAtLeast(0) * treesPerRow.coerceAtLeast(0) *
            emitterLph.coerceAtLeast(0.0) / 60.0
        val percent = if (pumpLpm > 0) demandLpm / pumpLpm * 100.0 else Double.POSITIVE_INFINITY
        return IrrigationResult(pumpLpm, demandLpm, percent, demandLpm <= pumpLpm)
    }
}
