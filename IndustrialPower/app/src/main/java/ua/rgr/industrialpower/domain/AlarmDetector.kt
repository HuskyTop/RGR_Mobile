package ua.rgr.industrialpower.domain

import ua.rgr.industrialpower.data.local.EnergyReading

enum class AlarmType(val title: String) {
    UNDERVOLTAGE("Знижена напруга"),
    OVERVOLTAGE("Підвищена напруга"),
    FREQUENCY("Відхилення частоти"),
    OVERLOAD("Перевантаження"),
    LOW_POWER_FACTOR("Низький cos φ")
}

object AlarmDetector {
    const val MIN_VOLTAGE = 360.0
    const val MAX_VOLTAGE = 440.0
    const val MIN_FREQUENCY = 49.8
    const val MAX_FREQUENCY = 50.2
    const val MIN_POWER_FACTOR = 0.85
    const val POWER_LIMIT_KW = 250.0
    const val OVERLOAD_THRESHOLD_KW = POWER_LIMIT_KW * 0.9

    fun detect(r: EnergyReading): Set<AlarmType> = buildSet {
        if (r.voltage < MIN_VOLTAGE) add(AlarmType.UNDERVOLTAGE)
        if (r.voltage > MAX_VOLTAGE) add(AlarmType.OVERVOLTAGE)
        if (r.frequency !in MIN_FREQUENCY..MAX_FREQUENCY) add(AlarmType.FREQUENCY)
        if (r.power > OVERLOAD_THRESHOLD_KW) add(AlarmType.OVERLOAD)
        if (r.power > 0 && r.powerFactor < MIN_POWER_FACTOR) add(AlarmType.LOW_POWER_FACTOR)
    }
}
