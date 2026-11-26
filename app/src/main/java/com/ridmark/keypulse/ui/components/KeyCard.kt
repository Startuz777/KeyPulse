package com.ridmark.keypulse.ui.components

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TaggedTextStyle
import androidx.compose.ui.unit.dp

/**
 * Single key card displayed in the DashboardScreen list.
 *
 * Shows: label (masked API key), mask toggle, copy button, quota metrics,
 * error badge if lastError != null, actions: Refresh / Edit / Delete.
 */
@Composable
fun KeyCard(
    keyEntity: ApiKeyEntity? = null,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val entity by keyEntity?.let { it } ?: return

    Card(
        modifier = Modifier.fillMaxSize(),
        colors = MaterialTheme.colorScheme.onSurfaceVariant,
        elevation = 2
    ) {
        Column(Modifier.padding(16.dp)) {
            // Label — use raw text without custom masking
            Text(
                text = entity.label ?: "Ключ #${entity.id + 1}",
                style = TaggedTextStyle(color = Color.White),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.padding(12.dp).align(Alignment.CENTER),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = entity.apiKey ?: "",
                    onValueChange = { apiKeyInput ->
                        entity.apiKey = apiKeyInput.trim()
                    },
                    label = { "API ключ (sk-or-v1-...)" },
                    singleLine = true,
                    modifier = Modifier.padding(8.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onEdit() },
                    modifier = Modifier.padding(8.dp),
                    text = { "Сохранить" }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onDelete() },
                    modifier = Modifier.padding(8.dp),
                    text = { "Удалить" }
                )
            }
        }
    }
}
