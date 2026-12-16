@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package ua.rgr.industrialpower.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import ua.rgr.industrialpower.data.local.*
import ua.rgr.industrialpower.data.repository.EnergyRepository
import ua.rgr.industrialpower.ui.viewmodel.*

private class FakeRepository(val fail: Boolean = false) : EnergyRepository {
    override val readings = flowOf(emptyList<EnergyReading>())
    override val equipment = flowOf(emptyList<Equipment>())
    override val alarms = flowOf(emptyList<AlarmEvent>())
    override suspend fun seedIfEmpty() {}
    override suspend fun poll(fault: Boolean) {}
    override suspend fun setEquipmentState(id: Long, isOn: Boolean) = !fail
    override suspend fun clearAlarms() {}
    override suspend fun hourlyProfile(): List<Double> =
        if (fail) error("Немає зв'язку") else listOf(10.0, 20.0)
}

class ViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `analytics loads statistics`() {
        val vm = AnalyticsViewModel(FakeRepository())
        assertEquals(30.0, vm.state.value.stats!!.energyKwh, 0.01)
    }

    @Test fun `analytics exposes loading error`() {
        val vm = AnalyticsViewModel(FakeRepository(fail = true))
        assertEquals("Немає зв'язку", vm.state.value.error)
    }

    @Test fun `invalid tariff is rejected`() {
        val vm = AnalyticsViewModel(FakeRepository())
        vm.onTariff("abc")
        assertNull(vm.state.value.stats)
    }

    @Test fun `equipment shows limit message`() {
        val vm = EquipmentViewModel(FakeRepository(fail = true))
        vm.setState(1, true)
        assertTrue(vm.message.value!!.contains("250"))
    }

    @Test fun `compensation accepts comma`() {
        val vm = CompensationViewModel()
        vm.onCurrentPf("0,75"); vm.calculate()
        assertNotNull(vm.state.value.result)
    }

    @Test fun `compensation rejects text`() {
        val vm = CompensationViewModel()
        vm.onPower("abc"); vm.calculate()
        assertEquals("Введіть числові значення", vm.state.value.error)
    }
}
