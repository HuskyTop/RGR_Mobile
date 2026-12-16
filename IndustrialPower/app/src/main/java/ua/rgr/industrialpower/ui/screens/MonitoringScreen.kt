package ua.rgr.industrialpower.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.rgr.industrialpower.ui.components.LineChart
import ua.rgr.industrialpower.ui.components.ValueCard
import ua.rgr.industrialpower.ui.viewmodel.MonitoringState
import ua.rgr.industrialpower.ui.viewmodel.MonitoringViewModel

@Composable
fun MonitoringScreen(viewModel: MonitoringViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MonitoringContent(state, viewModel::toggleFault)
}

@Composable
fun MonitoringContent(state: MonitoringState, onToggleFault: () -> Unit) {
    val r = state.readings.lastOrNull()
    fun fmt(pattern: String, v: Double?) = v?.let { pattern.format(it) } ?: "—"
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Моніторинг параметрів", style = MaterialTheme.typography.headlineSmall)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        ValueCard("Активна потужність", fmt("%.1f кВт", r?.power), Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ValueCard("Напруга", fmt("%.1f В", r?.voltage), Modifier.weight(1f))
            ValueCard("Струм", fmt("%.1f А", r?.current), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ValueCard("Частота", fmt("%.2f Гц", r?.frequency), Modifier.weight(1f))
            ValueCard("cos φ", fmt("%.2f", r?.powerFactor), Modifier.weight(1f))
        }
        Text("Потужність, останні вимірювання", style = MaterialTheme.typography.titleMedium)
        LineChart(state.readings.map { it.power }, Modifier.fillMaxWidth())
        Button(
            onClick = onToggleFault, modifier = Modifier.fillMaxWidth(),
            colors = if (state.fault) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            else ButtonDefaults.buttonColors()
        ) { Text(if (state.fault) "Зупинити симуляцію аварії" else "Симулювати аварію мережі") }
    }
}
