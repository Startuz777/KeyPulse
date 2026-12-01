# KeyPulse — прогресс разработки

## 🎯 Текущая цель
Мониторинг квот OpenRouter API-ключей с уведомлениями.

---

## 📊 Статус проекта

| Этап | Статус | Описание |
|------|--------|----------|
| **1. Core API** | ✅ Готово | Ktor + OkHttp, OpenRouter endpoints |
| **2. Room DB** | ✅ Готово | ApiKeyEntity, DAO, v2 schema |
| **3. Settings** | ✅ Готово | DataStore: interval, threshold, monitoring toggle |
| **4. Worker** | ✅ Готово | WorkManager + NotificationHelper |
| **5. UI** | 🔄 В процессе | Compose Material3 dark theme, KeyPulseDialog, CompactBottomBar — **KeyRow переработан (компактная карточка)** |
| **6. CI QA** | ✅ Готово | GitHub Actions: compile + assembleRelease |
| **7. Release v1.0.53** | 🔄 В процессе | CI build pending |

---

## 🎨 App Icon (KeyPulse key logo)

- **Source:** `/var/minis/attachments/uploads/1000099425.jpg` (1024×1024 key with pulse line)
- **Approach:** Legacy mipmap PNGs (no adaptive icon XML — avoids circular reference)
- **Files:** `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` + `ic_launcher_round.png`
- **Manifest:** `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`
- **Splash:** `SplashTheme` (parent `Theme.Material.NoActionBar`, `windowBackground=@drawable/splash_screen_background` = #0B0C10 + splash_icon)

---

## 📱 KeyRow — компактная карточка ключа (v1.0.52)

**Что изменено:**
- **Одна строка вместо трёх** — убран развёрнутый подраздел (expanded state) с дублями balance/HTTP кода
- **Тонкая полоса прогресса** 2dp вместо 4dp, цветная по статусу квоты (зелёная/жёлтая/красная)
- **Баланс убран из карточки** — общий для аккаунта, не дублируется в каждой карточке
- **Чекбокс оставлен** — для будущего массового выделения
- **Кнопки действий** — компактные иконки 24dp (↻ 📋 ✎ 🗑), всегда видны справа
- **Статус-бейдж + чип квоты** — компактные pill-элементы
- **HTTP код** — цветной, в конце строки перед действиями

---

## 📂 APK Artifacts

### Previous: v1.0.51 / vc51 (commit `8208e9c`)
- **CI run #398:** SUCCESS
- **Filename:** `KeyPulse-v1.0.51-vc51-8208e9c-20261202-0005.apk`
- **SHA-256:** `658155d31af20227f53a9814aa42687f07ca5843d829dc992416633dbb3dd4e0`
- **Size:** ~12.5 MB

### Latest: v1.0.53 / vc53 (commit pending)
- **CI build:** pending (after this commit)
- **Filename:** `KeyPulse-v1.0.53-vc53-<hash>-<timestamp>.apk`
- **SHA-256:** TBD

---

## 🛠 Next Actions
1. **CI build** — wait for successful build (#401+), download APK
2. **Install APK on device** and verify compact KeyRow design