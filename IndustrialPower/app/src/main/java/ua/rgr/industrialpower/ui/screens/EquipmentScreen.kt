package ua.rgr.industrialpower.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.rgr.industrialpower.domain.AlarmDetector
import ua.rgr.industrialpower.domain.PowerCalculator
import ua.rgr.industrialpower.ui.viewmodel.EquipmentViewModel

@Composable
fun EquipmentScreen(viewModel: EquipmentViewModel) {
    val items by viewModel.equipment.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val load = PowerCalculator.summarize(items)
    val limit = AlarmDetector.POWER_LIMIT_KW
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text("Управління обладнанням", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Text("Навантаження: %.0f з %.0f кВт, cos φ = %.2f".format(load.activeKw, limit, load.powerFactor))
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (load.activeKw / limit).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            message?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
        items(items, key = { it.id }) { e ->
            ElevatedCard {
                ListItem(
                    headlineContent = { Text(e.name) },
                    supportingContent = { Text("%.0f кВт · cos φ %.2f".format(e.powerKw, e.powerFactor)) },
                    trailingContent = {
                        Switch(checked = e.isOn, onCheckedChange = { viewModel.setState(e.id, it) })
                    }
                )
            }
        }
    }
}
