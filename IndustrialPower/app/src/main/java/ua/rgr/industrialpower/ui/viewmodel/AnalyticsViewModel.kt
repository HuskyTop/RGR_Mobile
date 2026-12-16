package ua.rgr.industrialpower.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.rgr.industrialpower.data.repository.EnergyRepository
import ua.rgr.industrialpower.domain.ConsumptionStats
import ua.rgr.industrialpower.domain.EnergyAnalytics

data class AnalyticsState(
    val hourly: List<Double> = emptyList(), val tariff: String = "8.50",
    val stats: ConsumptionStats? = null, val error: String? = null
)

class AnalyticsViewModel(private val repository: EnergyRepository) : ViewModel() {
    private val _state = MutableStateFlow(AnalyticsState())
    val state: StateFlow<AnalyticsState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                val data = repository.hourlyProfile()
                _state.update { recalc(it.copy(hourly = data)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Помилка завантаження") }
            }
        }
    }

    fun onTariff(v: String) = _state.update { recalc(it.copy(tariff = v)) }

    private fun recalc(s: AnalyticsState): AnalyticsState {
        val t = s.tariff.replace(',', '.').toDoubleOrNull()
        return if (t == null || !t.isFinite() || t < 0) s.copy(stats = null, error = "Некоректний тариф")
        else s.copy(stats = EnergyAnalytics.calculate(s.hourly, t), error = null)
    }
}
