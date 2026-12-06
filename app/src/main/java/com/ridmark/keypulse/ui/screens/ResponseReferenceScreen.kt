package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.ui.theme.Color

/**
 * Экран‑справочник: HTTP‑коды ответов OpenRouter.
 * Современный дизайн Material 3: цветные карточки, баджи по типам ответов,
 * человеческим языком описание.
 * Вызывается из меню «Справочник ответов».
 */
@Composable
fun ResponseReferenceScreen(onBack: () -> Unit) {
    // Данные: код → (описание, семантический цвет)
    val items = remember {
        listOf(
            CodeInfo("200", "Успешный запрос — ключ работает", Color.success),
            CodeInfo("400", "Неверный запрос — сервер не понял", Color.warning),
            CodeInfo("401", "Ключ недействителен или удалён", Color.error),
            CodeInfo("402", "Кредиты исчерпаны", Color.error),
            CodeInfo("403", "Доступ запрещён", Color.error),
            CodeInfo("408", "Таймаут запроса", Color.warning),
            CodeInfo("429", "Лимит запросов превышен", Color.error),
            CodeInfo("502", "Модель не отвечает", Color.error),
            CodeInfo("503", "Сервис временно недоступен", Color.error),
            CodeInfo("—", "Нет ответа — нет интернета или ключ не проверен", Color.quotaUnknown)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.background)
    ) {
        // Заголовок с кнопкой Назад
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
                    tint = Color.onSurface
                )
            }
            Text(
                text = "Справочник ответов",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                color = Color.onSurface
            )
        }

        Spacer(Modifier.height(16.dp))

        // Список карточек
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { info ->
                CodeRow(
                    code = info.code,
                    description = info.description,
                    accentColor = info.accentColor
                )
            }
        }
    }
}

/** Один элемент справочника: код + описание + цвет */
data class CodeInfo(
    val code: String,
    val description: String,
    val accentColor: Color
)

/** Карточка одного кода ответа */
@Composable
private fun CodeRow(code: String, description: String, accentColor: Color) {
    val displayCode = when (code) {
        "—" -> "нет ответа"
        else -> "HTTP $code"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.surface),
        shape = MaterialTheme.shapes.medium,
        elevation = 0.dp,
        border = BorderStroke(1.dp, Color.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Цветной бадж + код
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(accentColor.copy(alpha = 0.15f))
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (code) {
                            "—" -> "?"
                            else -> code.last().toString()
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    )
                }
                Text(
                    text = displayCode,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.onSurface
                    )
                )
            }
            // Описание
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.onSurfaceVariant
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}