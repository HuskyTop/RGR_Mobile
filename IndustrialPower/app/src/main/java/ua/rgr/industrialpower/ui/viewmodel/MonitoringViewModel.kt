package ua.rgr.industrialpower.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ua.rgr.industrialpower.data.local.EnergyReading
import ua.rgr.industrialpower.data.repository.EnergyRepository

data class MonitoringState(
    val readings: List<EnergyReading> = emptyList(),
    val fault: Boolean = false,
    val error: String? = null
)

class MonitoringViewModel(private val repository: EnergyRepository) : ViewModel() {
    private val _state = MutableStateFlow(MonitoringState())
    val state: StateFlow<MonitoringState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.readings
                .catch { e -> _state.update { it.copy(error = e.message) } }
                .collect { list -> _state.update { it.copy(readings = list) } }
        }
        viewModelScope.launch {
            repository.seedIfEmpty()
            while (isActive) {
                try {
                    repository.poll(_state.value.fault)
                    _state.update { it.copy(error = null) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _state.update { it.copy(error = e.message ?: "Помилка отримання даних") }
                }
                delay(2000)
            }
        }
    }

    fun toggleFault() = _state.update { it.copy(fault = !it.fault) }
}
