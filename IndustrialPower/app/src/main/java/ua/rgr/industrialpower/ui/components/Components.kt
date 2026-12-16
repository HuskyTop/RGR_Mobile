package ua.rgr.industrialpower.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ValueCard(title: String, value: String, modifier: Modifier = Modifier) {
    ElevatedCard(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun LineChart(values: List<Double>, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val max = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0) * 1.1
    Column(modifier) {
        Text("max %.0f кВт".format(max), style = MaterialTheme.typography.labelSmall)
        Canvas(Modifier.fillMaxWidth().height(180.dp)) {
            for (i in 0..4) {
                val y = size.height * i / 4
                drawLine(grid, Offset(0f, y), Offset(size.width, y))
            }
            if (values.size < 2) return@Canvas
            val path = Path()
            values.forEachIndexed { i, v ->
                val x = size.width * i / (values.size - 1)
                val y = size.height * (1 - (v / max).toFloat())
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color, style = Stroke(width = 2.dp.toPx()))
        }
    }
}

@Composable
fun BarChart(values: List<Double>, highlight: Int, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val peak = MaterialTheme.colorScheme.secondary
    val max = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(200.dp)) {
            if (values.isEmpty()) return@Canvas
            val slot = size.width / values.size
            values.forEachIndexed { i, v ->
                val h = size.height * (v / max).toFloat()
                drawRect(
                    if (i == highlight) peak else color,
                    topLeft = Offset(i * slot + slot * 0.15f, size.height - h),
                    size = Size(slot * 0.7f, h)
                )
            }
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("0", "6", "12", "18").forEach {
                Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}