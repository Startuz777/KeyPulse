package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Main dashboard screen showing total monitored keys and individual cards.
 */
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "KeyPulse",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.padding(16.dp)) {
            items(viewModel.keyList) { keyEntity ->
                KeyCard(
                    keyEntity = keyEntity,
                    onRefresh = { viewModel.refreshKey() },
                    onEdit = { viewModel.editKey(keyEntity) },
                    onDelete = { viewModel.deleteKey(keyEntity) }
                )
            }
        }
    }
}