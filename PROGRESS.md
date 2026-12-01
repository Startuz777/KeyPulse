# KeyPulse — прогресс разработки

## 🎯 Текущая цель
Мониторинг квот OpenRouter API-ключей с уведомлениями.

---

## 📊 Статус проекта

| Этап | Статус | Описание |
|------|--------|----------|
| **1. Core API** | ✅ Готово | Ktor + OkHttp, OpenRouter endpoints |
| **2. Room DB** | ✅ Готово | ApiKeyEntity, DAO, v2 schema (http_code, balance_usd) |
| **3. Settings** | ✅ Готово | DataStore: interval, threshold, monitoring toggle |
| **4. Worker** | ✅ Готово | WorkManager + NotificationHelper, 15-min dedup |
| **5. UI** | ✅ Готово | Compose Material3 dark theme, KeyPulseDialog, CompactBottomBar, NetworkIndicator |
| **6. CI QA** | ✅ Готово | GitHub Actions: compile + assembleRelease + APK verify |
| **7. Release v1.0.51** | 🔄 В процессе | Keystore secrets set; icon (key logo) + splash screen; CI build pending |

---

## 🎨 App Icon (KeyPulse key logo)

- **Source:** `/var/minis/attachments/uploads/1000099425.jpg` (1024×1024 key with pulse line)
- **Approach:** Legacy mipmap PNGs (no adaptive icon XML — avoids circular reference issues)
- **Files:** `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` + `ic_launcher_round.png`
- **Manifest:** `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`
- **Splash:** `SplashTheme` (parent `Theme.Material.NoActionBar`, `windowBackground=@drawable/splash_screen_background` = #0B0C10 + splash_icon)

---

## 🔧 Стек
- Kotlin 2.0.21, Compose 1.7.2, Material3 1.2.0-rc01, AGP 8.7.2
- Ktor 3.0.1, Room (KSP), WorkManager, DataStore, Navigation Compose
- Manual DI (`AppContainer`)

---

## 📂 APK Artifacts
- **GitHub Release v1.0.35** (Latest tag): `app-release-unsigned.apk` — CI runs #384-#397 failed (icon, theme, core-splashscreen, adaptive XML issues). Fix: legacy mipmap PNGs only (no adaptive XML), SplashTheme with windowBackground.
- **CI run #393 SUCCESS** (v1.0.47/vc47) — earlier build without final icon fix.

---

## 🛠 Next Actions
1. ✅ GitHub secrets set for keystore signing (4 values).
2. ✅ App icon circular reference fixed — legacy mipmap PNGs only (no adaptive XML).
3. ✅ Splash screen via SplashTheme (windowBackground, no API-specific code).
4. ✅ MainActivity.onCreate clean — no blocking operations.
5. ✅ Version bumped to 1.0.51/vc51.
6. **CI build pending** — wait for successful build (#398+), download APK.
7. **Install APK on device** and verify icon + splash screen.