# Progres-KeyPulse.md — проект KeyPulse

## Версия 1.1.29 (текущая)

### Изменения
- **Прозрачность прогресс-бара**: обводка (`Color.outline.copy(alpha = 0.8f)`) и трек (`surfaceVariant.copy(alpha = 0.8f)`) подняты до 80% для четкости. Обводка стала заметнее.
- **Квота**: остаток (limit − used) ПЕРЕД полосой, потрачено (used) ПОСЛЕ полосы через `| ` разделитель.
- **Убрано меню**: DropdownMenu и кнопка ⋮ удалены из карточки.
- **Кнопки Copy/Edit**: перенесены во вторую строку после баланса; оставлены только иконки (ContentCopy primary, Edit onSurfaceVariant), без текстовых подписей.
- **Метка ключа**: центрирована в Box(contentAlignment = Center).
- **Прогресс-бар**: `widthIn(min=32.dp, max=72.dp)`, height 12.dp, clip только на LinearProgressIndicator.
- **StatusBadge**: восстановлен вертикальный padding 2.dp.
- **Высота строк**: обе строки `height(30.dp)` с `verticalAlignment = CenterVertically`.
- **Версия**: `versionCode = 56`, `versionName = "1.1.29"`.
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

## Версия 1.1.25 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)` у Card (восстановлено), `verticalArrangement = Arrangement.spacedBy(2.dp)` между строками (восстановлено).
- **Высота строк**: обе строки KeyRow — фиксированная `height(30.dp)` с `verticalAlignment = CenterVertically`.
- **StatusBadge**: восстановлен вертикальный padding (0.dp → 2.dp), horizontal = 6.dp.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 52`, `versionName = "1.1.25"`.
- **Коммит**: `e8a05c4`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47177530250 — **success**.
- **APK**: `KeyPulse-1.1.25-493-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.24 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 0.dp)` у Card, `verticalArrangement = Arrangement.spacedBy(0.dp)` между строками.
- **Высота строк**: обе строки KeyRow — фиксированная `height(36.dp)` с `verticalAlignment = CenterVertically` (было 44.dp) — реальное визуальное сжатие карточки без изменения шрифта.
- **StatusBadge**: убран вертикальный padding (2.dp → 0.dp), остался только horizontal = 6.dp.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 51`, `versionName = "1.1.24"`.
- **Коммит**: `64d473e`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47173982025 — **success**.
- **APK**: `KeyPulse-1.1.24-491-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.23 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 0.dp)` у Card, `verticalArrangement = Arrangement.spacedBy(0.dp)` между строками.
- **Высота строк**: обе строки KeyRow — фиксированная `height(44.dp)` с `verticalAlignment = CenterVertically`, чтобы строки были компактными и прижатыми друг к другу без изменения размера шрифта.
- **StatusBadge**: убран вертикальный padding (2.dp → 0.dp), остался только horizontal = 6.dp.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 50`, `versionName = "1.1.23"`.
- **Коммит**: `be345ed`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47170823319 — **success**.
- **APK**: `KeyPulse-1.1.23-489-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.22 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 0.dp)` у Card, `verticalArrangement = Arrangement.spacedBy(0.dp)` между строками.
- **StatusBadge**: убран вертикальный padding (2.dp → 0.dp), остался только horizontal = 6.dp.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 49`, `versionName = "1.1.22"`.
- **Коммит**: `83ebbe1`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47169157622 — **success**.
- **APK**: `KeyPulse-1.1.22-487-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.21 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 0.dp)` у Card (убран вертикальный отступ 2.dp сверху/снизу), `verticalArrangement = Arrangement.spacedBy(0.dp)` между строками.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 48`, `versionName = "1.1.21"`.
- **Коммит**: `b00ff0e`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47167206925 — **success**.
- **APK**: `KeyPulse-1.1.21-485-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.20 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)`, `verticalArrangement = Arrangement.spacedBy(0.dp)` между строками (было 1.dp) — строки прилегают вплотную.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 47`, `versionName = "1.1.20"`.
- **Коммит**: `c3832c9`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47162224290 — **success**.
- **APK**: `KeyPulse-1.1.20-483-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.19 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)`, `verticalArrangement = Arrangement.spacedBy(1.dp)` между строками (было 2.dp).
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 46`, `versionName = "1.1.19"`.
- **Коммит**: `dc6b289`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47154535724 — **success**.
- **APK**: `KeyPulse-1.1.19-481-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.18 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)`, `verticalArrangement = Arrangement.spacedBy(2.dp)` между строками.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 45`, `versionName = "1.1.18"`.
- **Коммит**: `b06d22d`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47146062573 — **success**.
- **APK**: `KeyPulse-1.1.18-479-app-release-unsigned.apk` (13.18 MB).

---

## Версия 1.1.17 (предыдущая)

### Изменения
- **Компактная карточка**: `padding(horizontal = 8.dp, vertical = 2.dp)`, `verticalArrangement = Arrangement.spacedBy(2.dp)` между строками.
- **Интерактивные элементы**: чекбокс, кнопка «⋮», кнопка «Обновить» — `widthIn(min = 32.dp, max = 34.dp)` вместо `size(44.dp)` / `width(44.dp)`.
- **Метка ключа**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = Ellipsis — без изменений.
- **Полоса прогресса**: `widthIn(min = 32.dp, max = 64.dp)`, height 8dp — без изменений.
- **Меню**: «Копировать ключ» → «Редактировать ключ» — без изменений.
- **Версия в приложении**: `versionCode = 44`, `versionName = "1.1.17"` (в build.gradle.kts, MainActivity.kt, SettingsScreen.kt).
- **Коммит**: `c4aaf6d`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47136423785 — **success**.
- **APK**: `KeyPulse-1.1.17-9a3f27c.apk` (13.19 MB).

---

## Версия 1.1.16 (предыдущая)

### Изменения
- **Метка ключа всегда отображается**: `Modifier.weight(1f).widthIn(min = 64.dp)`, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis.
- **Полоса прогресса сужена**: `widthIn(min = 32.dp, max = 64.dp)`, убран weight, height 8dp, капсула (RoundedCornerShape(10.dp)), полупрозрачный трек с тонкой обводкой.
- Меню: «Копировать ключ» → «Редактировать ключ» (без «Удалить», без хвоста ключа).
- **Версия в приложении**: `versionCode = 44`, `versionName = "1.1.17"`.
- **Версия в UI**: строки версии `KeyPulse v1.1.16` в `MainActivity.kt` и `SettingsScreen.kt`.
- **Коммит**: `1b183e6`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47124836593 — **success**.
- **APK**: `KeyPulse-1.1.16-47120644136.apk` (13.19 MB).

---

## Версия 1.1.12 (предыдущая)

### Изменения
- **Карточка ключа (KeyRow.kt) — компактнее, крупные кнопки, увеличенные промежутки, прогресс-бар шире, меню Копировать ключ/Редактировать ключ**:
  - **Тёмная тема**: фон `#0E1116`, изумрудный акцент `#10B981` (primary).
  - **Карточка компактнее по высоте**: padding vertical 3.dp, вертикальный интервал spacedBy 3.dp — убран лишний вертикальный воздух.
  - **Кнопка «Обновить»**: Modifier.size(40.dp), иконка 20.dp — удобная зона нажатия.
  - **Кнопка «⋮»**: Modifier.size(44.dp), символ 26.sp Bold, цвет #10B981 — в конце верхней строки, открывает DropdownMenu рядом с кнопкой.
  - **Увеличенные горизонтальные промежутки**: spacedBy(10.dp) между элементами строк (метка, статус, квота, прогресс-бар, кнопки), spacedBy(8.dp) между кодом ответа и балансом.
  - **Кнопка «Обновить» выровнена по левому краю строго под чекбоксом первой строки**.
  - **Прогресс-бар увеличен**: height(8.dp), widthIn(min=48dp, max=140dp) — хорошо заметна, занимает доступное место в строке.
  - **В меню только действия**: «Копировать ключ» и «Редактировать ключ» (без «Удалить», без дублёров, без хвоста ключа).
  - **Высота карточки не увеличена** — все элементы свободно размещаются без сжатия.
- **Версия в приложении**: `versionCode = 39`, `versionName = "1.1.12"`.
- **Версия в UI**: строки версии `KeyPulse v1.1.12` в `MainActivity.kt` и `SettingsScreen.kt`.
- **Коммит**: `e1ccdee`, ветка `main`, отправлено в GitHub (Startuz777/KeyPulse).
- **CI**: run #47102431544 — **success**.
- **APK**: `KeyPulse-1.1.12-47102431544.apk` (13.19 MB).
  - **Тёмная тема**: фон `#0E1116`, изумрудный акцент `#10B981` (primary).

---

## Версия 1.1.9 (предыдущая)

### Изменения
- **Исправление иконки приложения (launcher icon) — скруглённые углы + тёмный фон**:
  - **Обычные иконки** (mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi): `ic_launcher.png` теперь имеет **встроенные скруглённые углы** (прозрачные углы в самом PNG), фон `#0B0C10`, логотип ключа с пульсом сердца.
  - **Круглые иконки**: `ic_launcher_round.png` — круглая версия с тем же фоном и логотипом.
  - **Adaptive Icon** (API 26+) в `mipmap-anydpi-v26/`:
    - `ic_launcher_background.png` — 108×108, сплошной `#0B0C10`
    - `ic_launcher_foreground.png` — 108×108, только форма логотипа с прозрачностью, 66% safe zone
    - `ic_launcher_round.png` — то же для круглой версии
  - **AndroidManifest.xml** — `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`
  - **CI run 46978601954 — SUCCESS**. APK `KeyPulse-1.1.7-441` (13.18 MB).

- **Версия в приложении**: `versionCode = 34`, `versionName = "1.1.7"`.
- **Версия в UI**: строки версии `KeyPulse v1.1.7` в `MainActivity.kt` и `SettingsScreen.kt`.

### CI / Сборка
- Последняя сборка: run **46978601954** (commit `09ceab9`) — **SUCCESS**.
- APK: `KeyPulse-1.1.7-441`, артефакт ID `15658670422`, 12.5 MB ZIP.
- APK скопирован в 4 места: attachments, Download, C6D4-CB99/KeyPulsfiles, mounts/KeyPulsfiles.

### История версий
| Версия | versionCode | Дата | Основные изменения |
|--------|-------------|------|-------------------|
| 1.1.15 | 42 | 2026-12-03 | **Pill-shaped progress bar, label min-width 40.dp, compact card (1.dp padding), refresh aligned with checkbox, menu Copy/Edit only** |
| 1.1.16 | 43 | 2026-12-03 | **Метка с widthIn(min=64.dp), прогресс-бар без weight (32-64dp)** |
| 1.1.17 | 44 | 2026-12-03 | **Компактная карточка: vertical 2dp, spacedBy 2dp, интерактивные элементы 32–34dp** |
| 1.1.14 | 41 | 2026-12-03 | **Pill-shaped progress bar, semi-transparent track, compact card, aligned refresh, wider gaps, menu Копировать ключ/Редактировать ключ**, фон #0E1116, акцент #10B981 |
| 1.1.12 | 39 | 2026-12-03 | **Компактнее, крупные кнопки, увеличенные промежутки, прогресс-бар шире, меню Копировать ключ/Редактировать ключ**, фон #0E1116, акцент #10B981 |
| 1.1.11 | 38 | 2026-12-03 | **Три точки в конце строки 1 (36.dp), меню только Копировать/Редактировать, без хвоста ключа**, фон #0E1116, акцент #10B981 |
| 1.1.10 | 37 | 2026-12-03 | **Читаемость: titleMedium/bodyMedium, заметные три точки (обводка+фон), меню без дублёра Обновить**, фон #0E1116, акцент #10B981 |
| 1.1.9 | 36 | 2026-12-03 | **Компактная двухстрочная карточка без раскрывашки**, три точки + DropdownMenu, фон #0E1116, акцент #10B981 |
| 1.1.8 | 35 | 2026-12-03 | **Компактная адаптивная карточка ключа + DropdownMenu по трём точкам**, фон #0E1116, акцент #10B981 |
| 1.1.7 | 34 | 2026-12-03 | **Иконка: скруглённые углы в PNG + тёмный фон**, APK v1.1.7-441 |
| 1.1.7 | 34 | 2026-12-03 | Тёмный фон #0B0C10, adaptive + legacy mipmap, APK v1.1.7-439 |
| 1.1.7 | 34 | 2026-12-02 | Bump версии до 1.1.7 |
| 1.1.4 | 31 | 2026-12-02 | Иконка приложения, динамическая версия в UI |
| 1.1.3 | 30 | 2026-12-02 | Исправлен баланс до 2 знаков |
| 1.1.2 | 29 | 2026-12-02 | Исправлен баланс |
| 1.1.1 | 28 | 2026-12-02 | Bump версии |
| 1.0.26 | 27 | 2026-12-01 | Базовая стабильная версия |

---

### История изменений (последовательно)

| Версия | key | Дата | Что изменилось |
|--------|-----|------|----------------|
| 1.1.11 | `66d5d30` | 2026-12-03 | **Три точки в конце строки 1 (36.dp), меню только Копировать/Редактировать, без хвоста ключа** |
| 1.1.10 | `fef7fa1` | 2026-12-03 | **Читаемость, заметные три точки, меню без дублёра Обновить** |
| 1.1.9 | `32722e8` | 2026-12-03 | **Убрана раскрывашка внутри карточки, возвращена метка, три точки + DropdownMenu** |
| 1.1.7 | `09ceab9` | 2026-12-03 | **Иконка: скруглённые углы в ic_launcher.png, тёмный фон** |
| 1.1.7 | `467160d` | 2026-12-03 | Тёмный фон #0B0C10, adaptive + legacy mipmap |
| 1.1.7 | `80106c1` | 2026-12-02 | Убрана адаптивная иконка, только legacy mipmap с прозрачным фоном |
| 1.1.7 | `9980b23` | 2026-12-02 | Cropped logo, 66% safe zone, transparent foreground |
| 1.1.7 | `072db3c` | 2026-12-02 | Transparent foreground |
| 1.1.7 | `1ded4d3` | 2026-12-02 | Bump to 1.1.7, APK v1.1.7-432 (иконка неисправлена) |
| 1.1.4 | `f32beaca` | 2026-12-02 | Иконка + динамическая версия |
| 1.1.3 | — | 2026-12-02 | Balance display fix |
| 1.1.2 | — | 2026-12-02 | Balance display fix |
| 1.1.1 | — | 2026-12-02 | Bump версии |
| 1.0.26 | `aeaab98` | 2026-12-01 | Базовая стабильная версия |

---

### ✅ ГОТОВО К УСТАНОВКЕ

**Файл:** `KeyPulse-1.1.7-441.apk` (13.18 MB)

| Путь |
|------|
| `/var/minis/mounts/KeyPulsfiles/KeyPulse-1.1.7-441.apk` |
| `/var/minis/attachments/KeyPulse-1.1.7-441.apk` |
| `/storage/emulated/0/Download/KeyPulse-1.1.7-441.apk` |
| `/storage/C6D4-CB99/KeyPulsfiles/KeyPulse-1.1.7-441.apk` |

**Что изменено:** иконка ярлыка теперь имеет **скруглённые углы** (встроены в сам PNG) и **тёмный фон** `#0B0C10`. Зелёный ключ с пульсом сердца чётко виден.

**Важно:** удалите предыдущую версию приложения перед установкой этой, чтобы лаунчер Android обновил иконку.
