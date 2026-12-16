package ua.rgr.industrialpower

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import ua.rgr.industrialpower.data.local.EnergyReading
import ua.rgr.industrialpower.ui.screens.MonitoringContent
import ua.rgr.industrialpower.ui.theme.IndustrialTheme
import ua.rgr.industrialpower.ui.viewmodel.MonitoringState

class MonitoringScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun dashboardDisplaysData() {
        val reading = EnergyReading(1, 0, 149.0, 400.0, 250.0, 50.0, 0.86)
        rule.setContent {
            IndustrialTheme { MonitoringContent(MonitoringState(listOf(reading))) {} }
        }
        rule.onNodeWithText("Активна потужність").assertIsDisplayed()
        rule.onNodeWithText("Напруга").assertIsDisplayed()
    }
}
