package ua.rgr.industrialpower.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.rgr.industrialpower.data.local.Equipment
import ua.rgr.industrialpower.data.repository.EnergyRepository
import ua.rgr.industrialpower.domain.AlarmDetector

class EquipmentViewModel(private val repository: EnergyRepository) : ViewModel() {
    val equipment: StateFlow<List<Equipment>> =
        repository.equipment.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun setState(id: Long, isOn: Boolean) {
        viewModelScope.launch {
            _message.value = if (repository.setEquipmentState(id, isOn)) null
            else "Неможливо увімкнути: буде перевищено ліміт ${AlarmDetector.POWER_LIMIT_KW.toInt()} кВт"
        }
    }
}
