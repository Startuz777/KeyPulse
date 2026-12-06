package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border.BorderStroke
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
import com.ridmark.keypulse.ui.theme.Color as AppColor

/**
 * Экран‑справочник: HTTP‑коды ответов OpenRouter.
 * Современный дизайн Material 3: цветные карточки, баджи по типам ответов.
 * Вызывается из меню «Справочник ответов».
 */
@Composable
fun ResponseReferenceScreen(onBack: () -> Unit) {
    val items = remember {
        listOf(
            CodeInfo("200", "Успешный запрос — ключ работает", AppColor.success),
            CodeInfo("400", "Неверный запрос — сервер не понял", AppColor.warning),
            CodeInfo("401", "Ключ недействителен или удалён", AppColor.error),
            CodeInfo("402", "Кредиты исчерпаны", AppColor.error),
            CodeInfo("403", "Доступ запрещён", AppColor.error),
            CodeInfo("408", "Таймаут запроса", AppColor.warning),
            CodeInfo("429", "Лимит запросов превышен", AppColor.error),
            CodeInfo("502", "Модель не отвечает", AppColor.error),
            CodeInfo("503", "Сервис временно недоступен", AppColor.error),
            CodeInfo("—", "Нет ответа — нет интернета или ключ не проверен", AppColor.quotaUnknown)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColor.background)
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
                .fillMaxSize()
                .padding(horizontal = 16.dp),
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
        colors = CardDefaults.cardColors(containerColor = AppColor.surface),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AppColor.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Цветной бадж + код
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (code) {
                        "—" -> "?"
                        else -> code.last().toString()
                    },
                    style = MaterialTheme.typography.labelLarge.merge(
                        TextStyle(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = displayCode,
                style = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(fontWeight = FontWeight.SemiBold, color = AppColor.onSurface)
                ),
                modifier = Modifier.width(96.dp)
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.merge(
                    TextStyle(color = AppColor.onSurfaceVariant)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}