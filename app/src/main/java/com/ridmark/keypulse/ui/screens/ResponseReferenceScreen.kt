package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.ui.theme.Color as AppColor

/**
 * Справочник HTTP-кодов ответов OpenRouter.
 * Плоский список: код + пояснение. Без групп и без кружков.
 */
@Composable
fun ResponseReferenceScreen(onBack: () -> Unit) {
    val items = remember {
        listOf(
            CodeItem("200", "Успешный запрос — ключ работает", AppColor.success),
            CodeItem("400", "Неверный запрос — сервер не понял", AppColor.warning),
            CodeItem("401", "Ключ недействителен или удалён", AppColor.error),
            CodeItem("402", "Кредиты исчерпаны", AppColor.error),
            CodeItem("403", "Доступ запрещён", AppColor.error),
            CodeItem("408", "Таймаут запроса", AppColor.warning),
            CodeItem("429", "Лимит запросов превышен", AppColor.error),
            CodeItem("502", "Модель не отвечает", AppColor.error),
            CodeItem("503", "Сервис временно недоступен", AppColor.error),
            CodeItem("—", "Нет ответа — нет интернета или ключ не проверен", AppColor.onSurfaceVariant)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColor.background)
    ) {
        // Шапка
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(AppColor.surface)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = AppColor.onSurface
                )
            }
            Text(
                text = "Справочник ответов HTTP",
                style = MaterialTheme.typography.titleLarge,
                color = AppColor.onSurface
            )
        }

        // Плоский список
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.code == "—") "нет" else "HTTP ${item.code}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = item.color,
                        modifier = Modifier.width(84.dp)
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColor.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = AppColor.outline.copy(alpha = 0.5f),
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}

/** Один код ответа. */
private data class CodeItem(val code: String, val description: String, val color: Color)
