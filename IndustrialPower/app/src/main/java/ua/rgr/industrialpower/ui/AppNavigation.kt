package ua.rgr.industrialpower.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ua.rgr.industrialpower.data.repository.EnergyRepository
import ua.rgr.industrialpower.ui.screens.*
import ua.rgr.industrialpower.ui.viewmodel.*

private enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    MONITORING("monitoring", "Монітор", Icons.Filled.Speed),
    EQUIPMENT("equipment", "Обладн.", Icons.Filled.Settings),
    COMPENSATION("compensation", "cos φ", Icons.Filled.Bolt),
    ALARMS("alarms", "Аварії", Icons.Filled.Warning),
    ANALYTICS("analytics", "Аналітика", Icons.Filled.BarChart)
}

@Composable
fun AppNavigation(repository: EnergyRepository) {
    val nav = rememberNavController()
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    // Створюється на рівні Activity: опитування датчиків триває на всіх вкладках
    val monitoring: MonitoringViewModel =
        viewModel(factory = viewModelFactory { initializer { MonitoringViewModel(repository) } })

    Scaffold(bottomBar = {
        NavigationBar {
            Destination.values().forEach { d ->
                NavigationBarItem(
                    selected = current == d.route,
                    onClick = {
                        nav.navigate(d.route) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(d.icon, contentDescription = d.label) },
                    label = { Text(d.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }) { padding ->
        NavHost(
            nav, startDestination = Destination.MONITORING.route,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn() }, exitTransition = { fadeOut() }
        ) {
            composable(Destination.MONITORING.route) { MonitoringScreen(monitoring) }
            composable(Destination.EQUIPMENT.route) {
                EquipmentScreen(viewModel(factory = viewModelFactory { initializer { EquipmentViewModel(repository) } }))
            }
            composable(Destination.COMPENSATION.route) { CompensationScreen(viewModel()) }
            composable(Destination.ALARMS.route) {
                AlarmsScreen(viewModel(factory = viewModelFactory { initializer { AlarmsViewModel(repository) } }))
            }
            composable(Destination.ANALYTICS.route) {
                AnalyticsScreen(viewModel(factory = viewModelFactory { initializer { AnalyticsViewModel(repository) } }))
            }
        }
    }
}
