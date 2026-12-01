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
| **5. UI** | ✅ Готово | Compose Material3 dark theme, KeyPulseDialog, CompactBottomBar |
| **6. CI QA** | ✅ Готово | GitHub Actions: compile + assembleRelease |
| **7. Release v1.0.51** | ✅ Готово | CI run #398 SUCCESS, APK built with icon |

---

## 🎨 App Icon (KeyPulse key logo)

- **Source:** `/var/minis/attachments/uploads/1000099425.jpg` (1024×1024 key with pulse line)
- **Approach:** Legacy mipmap PNGs (no adaptive icon XML — avoids circular reference)
- **Files:** `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` + `ic_launcher_round.png`
- **Manifest:** `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`
- **Splash:** `SplashTheme` (parent `Theme.Material.NoActionBar`, `windowBackground=@drawable/splash_screen_background` = #0B0C10 + splash_icon)

---

## 📂 APK Artifacts

### Latest: v1.0.51 / vc51 (commit `8208e9c`)
- **CI run #398:** SUCCESS
- **Filename:** `KeyPulse-v1.0.51-vc51-8208e9c-20261202-0005.apk`
- **SHA-256:** `658155d31af20227f53a9814aa42687f07ca5843d829dc992416633dbb3dd4e0`
- **Size:** ~12.5 MB
- **Path:** `/var/minis/workspace/KeyPulse-v1.0.51-vc51-8208e9c-20261202-0005.apk`
- **Icon verified:** `ic_launcher` + `ic_launcher_round` present in resources.arsc

---

## 🛠 Next Actions
1. **Install APK on device** and verify icon + splash screen