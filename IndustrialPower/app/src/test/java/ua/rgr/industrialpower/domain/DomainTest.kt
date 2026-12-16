package ua.rgr.industrialpower.domain

import org.junit.Assert.*
import org.junit.Test
import ua.rgr.industrialpower.data.local.EnergyReading
import ua.rgr.industrialpower.data.local.Equipment

class DomainTest {
    private fun reading(p: Double = 100.0, u: Double = 400.0, f: Double = 50.0, pf: Double = 0.95) =
        EnergyReading(timestamp = 0, power = p, voltage = u, current = 0.0, frequency = f, powerFactor = pf)

    @Test fun `line current is calculated`() =
        assertEquals(144.34, PowerCalculator.lineCurrent(100.0, 400.0, 1.0), 0.01)

    @Test fun `disabled equipment is ignored`() {
        val s = PowerCalculator.summarize(listOf(
            Equipment(1, "a", 80.0, 0.8, true), Equipment(2, "b", 50.0, 0.7, false)))
        assertEquals(80.0, s.activeKw, 0.01)
        assertEquals(60.0, s.reactiveKvar, 0.01)
        assertEquals(0.8, s.powerFactor, 0.001)
    }

    @Test fun `capacitor bank is calculated`() {
        val r = CompensationCalculator.calculate(150.0, 0.75, 0.95)
        assertEquals(82.99, r.capacitorKvar, 0.1)
        assertTrue(r.currentAfter < r.currentBefore)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `target below current is rejected`() {
        CompensationCalculator.calculate(150.0, 0.95, 0.75)
    }

    @Test fun `normal reading has no alarms`() =
        assertTrue(AlarmDetector.detect(reading()).isEmpty())

    @Test fun `undervoltage is detected`() =
        assertEquals(setOf(AlarmType.UNDERVOLTAGE), AlarmDetector.detect(reading(u = 340.0)))

    @Test fun `overload is detected`() =
        assertEquals(setOf(AlarmType.OVERLOAD), AlarmDetector.detect(reading(p = 240.0)))

    @Test fun `frequency deviation is detected`() =
        assertEquals(setOf(AlarmType.FREQUENCY), AlarmDetector.detect(reading(f = 49.5)))

    @Test fun `consumption statistics are correct`() {
        val s = EnergyAnalytics.calculate(listOf(10.0, 30.0, 20.0), 5.0)
        assertEquals(60.0, s.energyKwh, 0.01)
        assertEquals(20.0, s.averageKw, 0.01)
        assertEquals(1, s.peakHour)
        assertEquals(300.0, s.cost, 0.01)
    }
}
