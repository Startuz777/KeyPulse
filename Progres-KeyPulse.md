# Progres-KeyPulse.md — проект KeyPulse

## Версия 1.1.34 (текущая)

### Изменения
- **Row 1 (первая строка карточки)**: height = 30.dp (как было), progress bar сдвинут вниз на 6dp от верхней границы карточки через `Modifier.offset(y = 6.dp)`, общий размер карточки не изменился.
- **После StatusBadge (Лимит)**: значение 0 (остаток квоты), затем отступ 2dp, затем символы `>>`.
- **Перед `>>` и полосой прогресса**: отступ 2dp (Arrangement.spacedBy(2.dp) в Row квоты).
- **Полоса прогресса удлинена влево** к символам `>>` (начинается сразу после 2dp от `>>`).
- **Прогресс-бар: цветная заливка** (красный/зелёный/жёлтый) теперь заполняет всю ширину по мере заполнения — заменён `LinearProgressIndicator` на `Box` с `Modifier.fillMaxWidth(fraction = frac)` и `background(quotaColor(frac))`. Убран `trackColor`, убирая эффект «только половина заполнена».
- **MassActionsBar (меню массовых действий)**: все кнопки (Отмена, Обновить, Скачать, Удалить) теперь имеют явную обводку `border(1.dp, color, RoundedCornerShape(8.dp))`. Размер меню не увеличился (padding 6/10dp сохранён).
- **Версия**: `versionCode = 62`, `versionName = "1.1.34"`.
- **Коммит**: (текущий)

---

## Версия 1.1.33 (предыдущая)

### Изменения
- **Полоса прогресса**: высота увеличена с 12dp до 18dp (толще, объёмнее), центрирована между остатком и потраченным.
- **Убран разделитель `| `** перед значением потраченного (52).
- **Значение 0 (остаток)**: отодвинуто от лимитов, добавлен Spacer(6.dp) после StatusBadge.
- **Фильтр "Все"**: перекрашен в сиреневый (#A855F7).
- **Кнопка "Скачать" в массовых действиях**: перекрашена в сиреневый (#A855F7).
- **Верхний блок (KeyPulse Free + индикатор сети)**: высота поднята с 20dp до 30dp (+10dp).
- **Исправлены конфликты импортов Color** во всех файлах.
- **Версия**: `versionCode = 61`, `versionName = "1.1.33"`.
- **Коммит**: `d3bd21d`, CI run #47267037382 — **success**.
- **APK**: `KeyPulse-1.1.29-507-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.28 (предыдущая)

### Изменения
- **Удалён меню «⋮» и DropdownMenu**: удалено `var menuOpen`, весь Box с IconButton и DropdownMenu из строки 1, сохранён IconButton для Refresh в строке 2. Убран импорт DropdownMenu, DropdownMenuItem.
- **Кнопки «Копировать ключ» / «Редактировать ключ»** перенесены во вторую строку после блока баланса (0.00 USD): каждая кнопка — IconButton + Text в Row с иконкой 18.dp и текстом bodyMedium. Копировать: ContentCopy (primary), текст "Копировать ключ", onClick → clipboard.setText(AnnotatedString(key.apiKey)); Редактировать: Edit (onSurfaceVariant), текст "Редактировать ключ", onClick → onEdit(). Разрыв между кнопками Arrangement.spacedBy(8.dp), padding start=4.dp.
- **Метка ключа**: обёрнута в Box(contentAlignment = Alignment.Center) с modifier = Modifier.weight(1f).widthIn(min = 64.dp).
- **Полоса прогресса**: ширина 32–72.dp (widthIn(min=32.dp, max=72.dp)), высота 12.dp, убрана внешняя clip (оставлена только на внутреннем Box и LinearProgressIndicator).
- **Логика отображения квоты**:
  - Первое число (до полосы) = остаток = limit - used (quotaRemaining(key)).
  - Второе число (после полосы через разделитель "|") = потрачано = used (quotaUsed(key)).
  - Добавлены приватные функции `quotaRemaining(key)` и `quotaUsed(key)` после `quotaColor`.
  - В Row(квота): Text(quotaRemaining) ПЕРЕД полосой, Text("| " + quotaUsed) ПОСЛЕ полосы. Оба Text имеют widthIn(min=36.dp).
- **Тёмная тема**: фон #0E1116, акцент #10B981 (primary), цвета StatusBadge и т.д.
- **Версия в приложении**: versionCode = 53, versionName = "1.1.26" в build.gradle.kts, MainActivity.kt, SettingsScreen.kt.
- **Коммит**: feat: KeyRow v1.1.26 — квота до/после полосы, кнопки Copy/Edit, прогресс-бар 72/12dp, центрирование метки

## Версия 1.1.32 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)` у Card (восстановлено), `verticalArrangement = Arrangement.spacedBy(2.dp)` между строками (восстановлено).
- **Высота строк**: обе строки KeyRow — фиксированная `height(30.dp)` с `verticalAlignment = CenterVertically`.
- **StatusBadge**: восстановлен вертикальный padding (0.dp → 2.dp), horizontal = 6.dp.