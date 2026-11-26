package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.ui.unit.dp

/**
 * Settings screen placeholder.
 *
 * Displays title and back arrow placeholder.
 */
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = viewModel()) {
    MaterialTheme {
        Column(
            modifier = androidx.compose.ui.Modifier.fillMaxSize(),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.ui.verticalArrangement.Center
        ) {
            Text(
                text = "Настройки",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(androidx.compose.ui.graphics.Color.White)
            )
            Spacer(modifier = androidx.compose.foundation.layout.padding(top = 16.dp))
        }
    }
}