package ua.rgr.industrialpower.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ua.rgr.industrialpower.ui.viewmodel.AlarmsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlarmsScreen(viewModel: AlarmsViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val fmt = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault())
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Журнал аварій", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            TextButton(onClick = viewModel::clear, enabled = alarms.isNotEmpty()) { Text("Очистити") }
        }
        if (alarms.isEmpty()) Text("Аварій не зафіксовано")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(alarms, key = { it.id }) { a ->
                ElevatedCard {
                    ListItem(
                        leadingContent = { Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error) },
                        overlineContent = { Text(fmt.format(Date(a.timestamp))) },
                        headlineContent = { Text(a.type) },
                        supportingContent = { Text(a.description) }
                    )
                }
            }
        }
    }
}
