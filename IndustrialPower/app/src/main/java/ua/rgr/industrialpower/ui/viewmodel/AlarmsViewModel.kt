package ua.rgr.industrialpower.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ua.rgr.industrialpower.data.local.AlarmEvent
import ua.rgr.industrialpower.data.repository.EnergyRepository

class AlarmsViewModel(private val repository: EnergyRepository) : ViewModel() {
    val alarms: StateFlow<List<AlarmEvent>> =
        repository.alarms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clear() {
        viewModelScope.launch { repository.clearAlarms() }
    }
}
