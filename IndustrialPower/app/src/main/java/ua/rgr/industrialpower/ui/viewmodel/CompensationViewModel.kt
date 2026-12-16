package ua.rgr.industrialpower.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.*
import ua.rgr.industrialpower.domain.CompensationCalculator
import ua.rgr.industrialpower.domain.CompensationResult

data class CompensationState(
    val power: String = "150", val currentPf: String = "0.75", val targetPf: String = "0.95",
    val result: CompensationResult? = null, val error: String? = null
)

class CompensationViewModel : ViewModel() {
    private val _state = MutableStateFlow(CompensationState())
    val state: StateFlow<CompensationState> = _state.asStateFlow()

    fun onPower(v: String) = _state.update { it.copy(power = v, result = null, error = null) }
    fun onCurrentPf(v: String) = _state.update { it.copy(currentPf = v, result = null, error = null) }
    fun onTargetPf(v: String) = _state.update { it.copy(targetPf = v, result = null, error = null) }

    fun calculate() = _state.update { s ->
        fun parse(t: String) = t.replace(',', '.').toDoubleOrNull()
        val p = parse(s.power)
        val a = parse(s.currentPf)
        val b = parse(s.targetPf)
        if (p == null || a == null || b == null) return@update s.copy(result = null, error = "Введіть числові значення")
        try {
            s.copy(result = CompensationCalculator.calculate(p, a, b), error = null)
        } catch (e: IllegalArgumentException) {
            s.copy(result = null, error = e.message)
        }
    }
}
