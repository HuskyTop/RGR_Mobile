package ua.rgr.industrialpower.domain

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.tan

data class CompensationResult(
    val capacitorKvar: Double,
    val capacitancePerPhaseUf: Double,
    val currentBefore: Double,
    val currentAfter: Double
) {
    val currentReductionPercent: Double
        get() = (1 - currentAfter / currentBefore) * 100
}

object CompensationCalculator {
    /** Qc = P · (tg φ1 − tg φ2); для з'єднання трикутником C = Qc / (3 · 2πf · U²). */
    fun calculate(
        powerKw: Double, currentPf: Double, targetPf: Double,
        voltage: Double = 400.0, frequency: Double = 50.0
    ): CompensationResult {
        require(powerKw.isFinite() && powerKw > 0) { "Потужність має бути більшою за 0" }
        require(currentPf > 0 && currentPf <= 1) { "Поточний cos φ має бути в межах (0; 1]" }
        require(targetPf > 0 && targetPf <= 1) { "Цільовий cos φ має бути в межах (0; 1]" }
        require(targetPf > currentPf) { "Цільовий cos φ має бути більшим за поточний" }
        val qc = powerKw * (tan(acos(currentPf)) - tan(acos(targetPf)))
        val c = qc * 1000 / (3 * 2 * PI * frequency * voltage * voltage)
        return CompensationResult(
            qc, c * 1e6,
            PowerCalculator.lineCurrent(powerKw, voltage, currentPf),
            PowerCalculator.lineCurrent(powerKw, voltage, targetPf)
        )
    }
}
