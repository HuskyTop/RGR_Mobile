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
import ua.rgr.industrialpower.ui.components.ValueCard
import ua.rgr.industrialpower.ui.viewmodel.CompensationViewModel

@Composable
fun CompensationScreen(viewModel: CompensationViewModel) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Компенсація реактивної потужності", style = MaterialTheme.typography.headlineSmall)
        NumberField("Активна потужність P, кВт", s.power, viewModel::onPower)
        NumberField("Поточний cos φ₁", s.currentPf, viewModel::onCurrentPf)
        NumberField("Цільовий cos φ₂", s.targetPf, viewModel::onTargetPf)
        Button(onClick = viewModel::calculate, modifier = Modifier.fillMaxWidth()) { Text("Розрахувати") }
        s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        s.result?.let { r ->
            val w = Modifier.fillMaxWidth()
            ValueCard("Потужність батареї Qc", "%.1f квар".format(r.capacitorKvar), w)
            ValueCard("Ємність на фазу (трикутник, 400 В)", "%.0f мкФ".format(r.capacitancePerPhaseUf), w)
            ValueCard("Струм до компенсації", "%.1f А".format(r.currentBefore), w)
            ValueCard("Струм після компенсації", "%.1f А".format(r.currentAfter), w)
            ValueCard("Зниження струму", "%.1f %%".format(r.currentReductionPercent), w)
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}
