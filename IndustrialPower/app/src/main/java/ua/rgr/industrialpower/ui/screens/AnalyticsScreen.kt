package ua.rgr.industrialpower.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.rgr.industrialpower.ui.components.BarChart
import ua.rgr.industrialpower.ui.components.ValueCard
import ua.rgr.industrialpower.ui.viewmodel.AnalyticsViewModel

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Аналітика за добу", style = MaterialTheme.typography.headlineSmall)
        BarChart(s.hourly, s.stats?.peakHour ?: -1, Modifier.fillMaxWidth())
        OutlinedTextField(
            value = s.tariff, onValueChange = viewModel::onTariff,
            label = { Text("Тариф, грн/кВт·год") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        s.stats?.let { t ->
            val w = Modifier.fillMaxWidth()
            ValueCard("Спожито за добу", "%.0f кВт·год".format(t.energyKwh), w)
            ValueCard("Середня потужність", "%.1f кВт".format(t.averageKw), w)
            ValueCard("Пікове навантаження", "%.1f кВт о %02d:00".format(t.peakKw, t.peakHour), w)
            ValueCard("Вартість за добу", "%.2f грн".format(t.cost), w)
        }
        OutlinedButton(onClick = viewModel::load, modifier = Modifier.fillMaxWidth()) { Text("Оновити дані") }
    }
}
