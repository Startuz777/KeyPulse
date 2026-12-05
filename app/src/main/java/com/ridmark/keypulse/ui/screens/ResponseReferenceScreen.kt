package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/**
 * Экран‑справочник: таблица HTTP‑кодов ответов OpenRouter
 * с кратким понятным описанием на человеческом языке.
 * Вызывается из меню («Справочник ответов»).
 */
@Composable
fun ResponseReferenceScreen() {
    // Данные: код → описание
    val items = remember {
        listOf(
            "200" to "Успешный запрос: ключ работает",
            "400" to "Неверный запрос: сервер не понял",
            "401" to "Ключ недействителен или удалён",
            "402" to "Кредиты исчерпаны",
            "403" to "Доступ запрещён",
            "408" to "Таймаут запроса",
            "429" to "Лимит запросов превышен",
            "502" to "Модель не отвечает",
            "503" to "Сервис временно недоступен",
            "—" to "Нет ответа (нет интернета или ключ не проверен)"
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text("Справочник ответов", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(onClick = { /* закрыть экран или вернуться */ }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF23272F)
            )
        )

        // Таблица
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Заголовок таблицы
            item {
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Код",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Что это значит",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Divider()

            // Строки
            itemsIndexed(items) { index, (code, desc) ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (code) { "—" -> "нет ответа"; else -> "HTTP $code" },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}