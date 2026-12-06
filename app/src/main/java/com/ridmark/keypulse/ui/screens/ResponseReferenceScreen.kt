package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Экран‑справочник: HTTP‑коды ответов OpenRouter.
 * Современный дизайн Material 3: цветные карточки, баджи по типам ответов.
 */
@Composable
fun ResponseReferenceScreen(onBack: () -> Unit) {
    val items = remember {
        listOf(
            CodeInfo("200", "Успешный запрос — ключ работает", com.ridmark.keypulse.ui.theme.Color.success),
            CodeInfo("400", "Неверный запрос — сервер не понял", com.ridmark.keypulse.ui.theme.Color.warning),
            CodeInfo("401", "Ключ недействителен или удалён", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("402", "Кредиты исчерпаны", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("403", "Доступ запрещён", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("408", "Таймаут запроса", com.ridmark.keypulse.ui.theme.Color.warning),
            CodeInfo("429", "Лимит запросов превышен", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("502", "Модель не отвечает", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("503", "Сервис временно недоступен", com.ridmark.keypulse.ui.theme.Color.error),
            CodeInfo("—", "Нет ответа — нет интернета или ключ не проверен", com.ridmark.keypulse.ui.theme.Color.quotaUnknown)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(com.ridmark.keypulse.ui.theme.Color.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color(0xFF0E1116))
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = com.ridmark.keypulse.ui.theme.Color.onSurface
                )
            }
            Text(
                text = "Справочник ответов",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                color = com.ridmark.keypulse.ui.theme.Color.onSurface
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { info ->
                CodeRow(info.code, info.description, info.accentColor)
            }
        }
    }
}

data class CodeInfo(
    val code: String,
    val description: String,
    val accentColor: Color
)

@Composable
private fun CodeRow(code: String, description: String, accentColor: Color) {
    val displayCode = if (code == "—") "нет ответа" else "HTTP $code"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = com.ridmark.keypulse.ui.theme.Color.surface),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, com.ridmark.keypulse.ui.theme.Color.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (code == "—") "?" else code.last().toString(),
                    style = MaterialTheme.typography.labelLarge.merge(
                        TextStyle(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = displayCode,
                style = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(fontWeight = FontWeight.SemiBold, color = com.ridmark.keypulse.ui.theme.Color.onSurface)
                ),
                modifier = Modifier.width(96.dp)
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.merge(
                    TextStyle(color = com.ridmark.keypulse.ui.theme.Color.onSurfaceVariant)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}