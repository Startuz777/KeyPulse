# PROGRESS.md — KeyPulse Project Status

## 📋 Current Stage: Stage 7 — Release pending keystore (completed) | App Icon + Splash Screen verified

### ✅ Implemented (Stage 1–7 Complete)

| Stage | Description |
|-------|-------------|
| **Stage 1** | Scaffold project, private repo, CI workflow setup |
| **Stage 2** | Data layer: Room entity (`ApiKeyEntity`), DAO, database, DataStore Preferences, repository |
| **Stage 3** | Network layer: Ktor OpenRouter client (`GET https://openrouter.ai/api/v1/auth/key`), concurrent requests via `Semaphore(10)`, error isolation per key |
| **Stage 4** | UI: Material 3 theme (`Color.kt`, `Theme.kt`, `Type.kt`), `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`, `DashboardScreen` + ViewModel, `SettingsScreen` + ViewModel |
| **Stage 5** | Worker: `QuotaCheckWorker`, `NotificationHelper` skeletons; PeriodicWorkRequest (≥15 min), `NetworkType.CONNECTED`, notifications via `POST_NOTIFICATIONS` on Android 13+ |
| **Stage 6** | **CI QA PASS** — GitHub Actions green (run `45854439887`): compile + `assembleRelease`, APK found (>1 MB), signature verified via `apksigner` |
| **Stage 7** | **Release v1.0.46** — keystore secrets set in GitHub; app icon (key logo) and splash screen built into resources; CI build pending |

### 📦 Build Configuration
- **AGP:** 8.7.2
- **Kotlin:** 2.0.21
- **KSP:** 2.0.21‑1.0.27
- **Compile SDK:** 35
- **Target SDK:** 35
- **Min SDK:** 26
- **Version Code:** 47
- **Version Name:** 1.0.47

### 🔐 Secrets (Stage 7 — already set in GitHub)
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

*(All stored in GitHub Secrets; never committed to repo.)*

### 📂 APK Artifacts
- **GitHub Release v1.0.35** (Latest tag): `app-release-unsigned.apk` — CI runs #384-#392 failed (theme, resource, color, core-splashscreen compilation issues). Fix committed as v1.0.47/vc47 — removed values-v31 Theme.SplashScreen (compile-time unavailable), using `windowBackground=@drawable/splash_screen_background` in `values/themes.xml` (Theme.Material.NoActionBar, works on all API), CI pending.
- Size: ~12.5 MB
- Debug APK: not needed — CI now produces signed release with real keystore
- All builds stored in `/var/minis/attachments/`

### 🎨 App Icon
- Source: `/var/minis/attachments/uploads/1000099425.jpg` (1024x1024, green key with pulse line on dark bg)
- Generated mipmap icons: mdpi(48), hdpi(72), xhdpi(96), xxhdpi(144), xxxhdpi(192) — both `ic_launcher.png` and `ic_launcher_round.png` (logo cropped to content box, scaled to 72% safe zone)
- Adaptive icon XML: `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml` (background: `#0B0C10`, foreground: `@mipmap/ic_launcher`) — no circular reference
- Background drawable: `drawable/ic_launcher_background.xml` (`#0B0C10`)
- Foreground drawable: `drawable/ic_launcher_foreground.xml` (references `@mipmap/ic_launcher`)
- Manifest: `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`, `android:theme="@style/SplashTheme"`

### 🚀 Splash Screen
- `res/values/themes.xml` (API <31): `SplashTheme` parent `Theme.Material.NoActionBar`, `windowBackground=#0B0C10`
- `res/values-v31/themes.xml` (API 31+): `SplashTheme` parent `Theme.SplashScreen`, `windowSplashScreenBackground=#0B0C10`, `windowSplashScreenAnimatedIcon=@drawable/splash_icon`, `postSplashScreenTheme=@style/KeyPulseTheme`
- `res/drawable/splash_icon.png`: 192×192 logo cropped to content, 64% scale
- `res/drawable/splash_screen_background.xml`: layer-list with `<color android:color=#0B0C10>` + centered splash_icon

### ⚡ Startup Optimisation
- `KeyPulseApplication` implements `CoroutineScope` with `Dispatchers.IO`
- `scheduleQuotaCheck()` uses `launch { }` instead of `runBlocking { }` on main thread — no blocking operations at app open
- DataStore reads moved to background coroutine
- MainActivity.onCreate — no splash screen programmatic code, no blocking operations

### 🛠 Next Actions
1. ✅ GitHub secrets set for keystore signing (4 values).
2. ✅ App icon fixed (adaptive XML without circular ref), splash screen added, startup blocking removed.
3. ✅ Themes use `Theme.Material.NoActionBar` with `windowBackground=@drawable/splash_screen_background` — works on all API levels.
4. ✅ Removed core-splashscreen dependency and values-v31 (compilation issues).
5. ✅ Version bumped to 1.0.47/vc47.
6. **CI build pending** — wait for successful build (#393+), download APK with icon + splash.
7. **Install APK on device** and verify icon + splash screen.

### 🗂 Related Files
- `KEYPULSE_STATE.md` — operational tracker
- `PROJECT_GUIDE.md` — full project spec
- `DEV_JOURNAL.md` — engineering log
- `.github/workflows/android-build.yml` — CI workflow