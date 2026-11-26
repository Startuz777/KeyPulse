package com.ridmark.keypulse.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SurfaceIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TaggedTextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp as dpUnit

/**
 * Main dashboard screen showing total monitored keys and individual cards.
 *
 * Uses [DashboardViewModel] reactive key list (`collectAsStateWithLifecycle()`).
 */
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    MaterialTheme {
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
}