package ua.rgr.industrialpower

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ua.rgr.industrialpower.ui.AppNavigation
import ua.rgr.industrialpower.ui.theme.IndustrialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as App).repository
        setContent { IndustrialTheme { AppNavigation(repository) } }
    }
}
