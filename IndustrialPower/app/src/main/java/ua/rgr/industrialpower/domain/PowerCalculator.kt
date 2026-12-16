package ua.rgr.industrialpower.domain

import ua.rgr.industrialpower.data.local.Equipment
import kotlin.math.acos
import kotlin.math.sqrt
import kotlin.math.tan

data class LoadSummary(val activeKw: Double, val reactiveKvar: Double) {
    val apparentKva: Double get() = sqrt(activeKw * activeKw + reactiveKvar * reactiveKvar)
    val powerFactor: Double get() = if (apparentKva == 0.0) 1.0 else activeKw / apparentKva
}

object PowerCalculator {
    /** Сумарне навантаження: P та Q додаються окремо, cos φ = P / S. */
    fun summarize(equipment: List<Equipment>): LoadSummary {
        val active = equipment.filter { it.isOn }
        return LoadSummary(
            activeKw = active.sumOf { it.powerKw },
            reactiveKvar = active.sumOf { it.powerKw * tan(acos(it.powerFactor)) }
        )
    }

    /** Струм трифазної мережі, А: I = P / (√3 · U · cos φ). */
    fun lineCurrent(powerKw: Double, voltage: Double, powerFactor: Double): Double {
        require(voltage > 0) { "Напруга має бути > 0" }
        require(powerFactor > 0 && powerFactor <= 1) { "cos φ має бути в межах (0; 1]" }
        return powerKw * 1000 / (sqrt(3.0) * voltage * powerFactor)
    }
}
