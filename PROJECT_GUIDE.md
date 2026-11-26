# PROJECT_GUIDE.md — KeyPulse

## 1. О проекте
**KeyPulse** — нативное Android-приложение для мониторинга API-ключей OpenRouter и их квот.

- **Имя приложения:** KeyPulse
- **Package:** `com.ridmark.keypulse`
- **Минимальный SDK:** 26
- **Целевой SDK:** 35
- **Архитектура:** シングル `:app` модуль, Jetpack Compose + Material 3, Room (KSP), DataStore Preferences, WorkManager

---

## 2. Архитектура

### Пакеты (base package `com.ridmark.keypulse`)
- `di/` — `AppContainer` (ручной DI), `KeyPulseApplication`
- `model/` — DTO (`@Serializable`) OpenRouter ответа, `KeyUiState`
- `data/local/` — Room DB, `ApiKeyEntity`, `ApiKeyDao`, `KeyPulseDatabase`, `SettingsDataStore`
- `data/remote/` — `OpenRouterApiClient` (Ktor OkHttp)
- `data/repository/` — `KeyRepository`
- `ui/theme/` — Material 3 тема (`Color.kt`, `Theme.kt`, `Type.kt`)
- `ui/components/` — `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`
- `ui/screens/` — `DashboardScreen`, `DashboardViewModel`, `SettingsScreen`, `SettingsViewModel`
- `worker/` — `QuotaCheckWorker`, `NotificationHelper`

### Зависимости (источник правды — `gradle/libs.versions.toml`)
| Библиотека | Версия |
|------------|--------|
| AGP | 8.7.2 |
| Kotlin | 2.0.21 |
| KSP | 2.0.21-1.0.27 |
| Compose BOM | 2024.10.01 |
| Ktor | 3.0.1 |
| kotlinx-serialization-json | 1.7.3 |
| Room | 2.6.1 |
| DataStore Preferences | 1.1.1 |
| WorkManager | 2.10.0 |

---

## 3. Ключевые решения
- **DI:** ручной контейнер `AppContainer`, без Hilt/Dagger/Koin, без `kapt`.
- **Room:** схема экспортируется в `schemas/`, версия 1, `fallbackToDestructiveMigration()` для итераций.
- **Сеть:** `GET https://openrouter.ai/api/v1/auth/key`, конкурентность через `Semaphore(10)`, изоляция ошибок по ключу (`runCatching` / `try-catch`).
- **UI:** Jetpack Compose, `collectAsStateWithLifecycle()` для реактивности, direct raw `String` binding в `OutlinedTextField`, визуальное маскирование только через `PasswordVisualTransformation`.
- **Фон:** WorkManager с `PeriodicWorkRequest` (интервал ≥ 15 мин), `NetworkType.CONNECTED`, нотификации через `NotificationChannel` (`POST_NOTIFICATIONS` на Android 13+).

---

## 4. CI/CD (GitHub Actions)
- Рабочий файл: `.github/workflows/android-build.yml`
- Сборка только в облаке (не локально на устройстве).
- Release подписывается keystore, секреты `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` через GitHub Secrets (никогда не перезаписываются).
- Проверка подписи: `apksigner verify --verbose`.
- Релизы публикуются в `Startuz777/KeyPulse` (private repo), тег `v1.0.0` и последующие.
- APK скачивается в `Download` устройства.

---

## 5. Пользовательские инструкции (RU)
1. Установите `KeyPulse-v1.0.0.apk` на устройство (разрешить установку из неизвестных источников).
2. При первом запуске нажмите «Добавить ключ» на главном экране.
3. Вставьте OpenRouter API-ключ (формат `sk-or-v1-...`) и нажмите «Сохранить». Ключ сохранится в Room, после чего мгновенно появится в списке.
4. Список ключей обновляется реактивно — новые карточки появляются без перезапуска приложения.
5. Нажмите «Обновить сейчас» для ручной проверки квот всех ключей.
6. В настройках («Настройки») можно включить фоновый мониторинг, выбрать интервал проверки и порог уведомления о низкой квоте.

---

## 6. Secrets & безопасность
- Никаких токенов/паролей в репозитории (`.gitignore` блокирует `.env`, `*.jks`, `*.keystore`).
- Ключи OpenRouter в Logcat маскируются (первые 6 / последние 4 символа).
- `POST_NOTIFICATIONS` запрашивается только на Android 13+.
