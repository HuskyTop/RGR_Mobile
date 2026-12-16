package ua.rgr.industrialpower.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = Color(0xFF1F4E79),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4F0),
    onPrimaryContainer = Color(0xFF0B2A45),
    secondary = Color(0xFFC77700),
    secondaryContainer = Color(0xFFFFE3B8),
    error = Color(0xFFB3261E)
)

@Composable
fun IndustrialTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, content = content)
