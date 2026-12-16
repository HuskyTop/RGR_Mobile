package ua.rgr.industrialpower.domain

data class ConsumptionStats(
    val energyKwh: Double, val averageKw: Double,
    val peakKw: Double, val peakHour: Int, val cost: Double
)

object EnergyAnalytics {
    /** hourlyKw[i] — середня потужність за i-ту годину, тому W = Σ P_i · 1 год. */
    fun calculate(hourlyKw: List<Double>, tariff: Double): ConsumptionStats {
        require(tariff >= 0) { "Тариф не може бути від'ємним" }
        if (hourlyKw.isEmpty()) return ConsumptionStats(0.0, 0.0, 0.0, 0, 0.0)
        val energy = hourlyKw.sum()
        val peak = hourlyKw.max()
        return ConsumptionStats(energy, energy / hourlyKw.size, peak, hourlyKw.indexOf(peak), energy * tariff)
    }
}
