package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.ridmark.keypulse.ui.theme.Color as AppColor

/**
 * Экран‑справочник HTTP‑кодов ответов OpenRouter.
 * Дизайн: тёмная тема Material 3, группировка по категориям, цветные баджи.
 */
@Composable
fun ResponseReferenceScreen(onBack: () -> Unit) {
    val items = remember {
        listOf(
            CodeSection("Успех", listOf(
                CodeItem("200", "Успешный запрос — ключ работает", AppColor.success)
            )),
            CodeSection("Ошибки клиента (4xx)", listOf(
                CodeItem("400", "Неверный запрос — сервер не понял", AppColor.warning),
                CodeItem("401", "Ключ недействителен или удалён", AppColor.error),
                CodeItem("402", "Кредиты исчерпаны", AppColor.error),
                CodeItem("403", "Доступ запрещён", AppColor.error),
                CodeItem("408", "Таймаут запроса", AppColor.warning),
                CodeItem("429", "Лимит запросов превышен", AppColor.error)
            )),
            CodeSection("Ошибки сервера (5xx)", listOf(
                CodeItem("502", "Модель не отвечает", AppColor.error),
                CodeItem("503", "Сервис временно недоступен", AppColor.error)
            )),
            CodeSection("Прочее", listOf(
                CodeItem("—", "Нет ответа — нет интернета или ключ не проверен", AppColor.quotaUnknown)
            ))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .background(AppColor.background)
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
                    tint = AppColor.onSurface
                )
            }
            Text(
                text = "Справочник ответов",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                color = AppColor.onSurface
            )
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEachIndexed { index, section ->
                // Заголовок раздела
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMedium.merge(
                        TextStyle(fontWeight = FontWeight.Bold, color = AppColor.primary)
                    ),
                    modifier = Modifier.padding(top = if (index == 0) 0.dp else 8.dp)
                )

                Spacer(Modifier.height(6.dp))

                section.items.forEach { item ->
                    CodeCard(item)
                }
            }
        }
    }
}

/**
 * Заголовок раздела кода ответов.
 */
data class CodeSection(val title: String, val items: List<CodeItem>)

/**
 * Один код ответа.
 */
data class CodeItem(val code: String, val description: String, val color: Color)

/**
 * Карточка одного кода ответа.
 */
@Composable
private fun CodeCard(item: CodeItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AppColor.surface),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, AppColor.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Цветной бадж с кодом
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(item.color.copy(alpha = 0.18f), CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.code,
                    style = MaterialTheme.typography.labelLarge.merge(
                        TextStyle(fontWeight = FontWeight.Bold, color = item.color)
                    )
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (item.code == "—") "нет ответа" else "HTTP ${item.code}",
                    style = MaterialTheme.typography.bodyMedium.merge(
                        TextStyle(fontWeight = FontWeight.SemiBold, color = AppColor.onSurface)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall.merge(
                        TextStyle(color = AppColor.onSurfaceVariant)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
