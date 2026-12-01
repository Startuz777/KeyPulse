# PROGRESS.md — KeyPulse Project Status

## 📋 Current Stage: Stage 7 — Release pending keystore (completed) | App Icon fix v2 — circular reference resolved

### ✅ Implemented (Stage 1–7 Complete)

| Stage | Description |
|-------|-------------|
| **Stage 1** | Scaffold project, private repo, CI workflow setup |
| **Stage 2** | Data layer: Room entity (`ApiKeyEntity`), DAO, database, DataStore Preferences, repository |
| **Stage 3** | Network layer: Ktor OpenRouter client (`GET https://openrouter.ai/api/v1/auth/key`), concurrent requests via `Semaphore(10)`, error isolation per key |
| **Stage 4** | UI: Material 3 theme (`Color.kt`, `Theme.kt`, `Type.kt`), `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`, `DashboardScreen` + ViewModel, `SettingsScreen` + ViewModel |
| **Stage 5** | Worker: `QuotaCheckWorker`, `NotificationHelper` skeletons; PeriodicWorkRequest (≥15 min), `NetworkType.CONNECTED`, notifications via `POST_NOTIFICATIONS` on Android 13+ |
| **Stage 6** | **CI QA PASS** — GitHub Actions green (run `45854439887`): compile + `assembleRelease`, APK found (>1 MB), signature verified via `apksigner` |
| **Stage 7** | **Release v1.0.48** — keystore secrets set in GitHub; app icon (key logo) and splash screen built into resources; CI build pending |

### 📦 Build Configuration
- **AGP:** 8.7.2
- **Kotlin:** 2.0.21
- **KSP:** 2.0.21‑1.0.27
- **Compile SDK:** 35
- **Target SDK:** 35
- **Min SDK:** 26
- **Version Code:** 48
- **Version Name:** 1.0.48

### 🔐 Secrets (Stage 7 — already set in GitHub)
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

*(All stored in GitHub Secrets; never committed to repo.)*

### 📂 APK Artifacts
- **GitHub Release v1.0.35** (Latest tag): `app-release-unsigned.apk` — CI run #393 SUCCESS (v1.0.47/vc47) but icon still showed default Android robot due to circular reference in adaptive icon XML. Fix committed as v1.0.48/vc48 — foreground references `@drawable/ic_launcher_foreground` (bitmap from `@mipmap/xxxhdpi/ic_launcher`), not `@mipmap/ic_launcher` (cyclic). CI pending.
- Size: ~12.5 MB
- Debug APK: not needed — CI now produces signed release with real keystore
- All builds stored in `/var/minis/attachments/`

### 🎨 App Icon
- Source: `/var/minis/attachments/uploads/1000099425.jpg` (1024x1024, green key with pulse line on dark bg)
- Generated mipmap icons: mdpi(48), hdpi(72), xhdpi(96), xxhdpi(144), xxxhdpi(192) — both `ic_launcher.png` and `ic_launcher_round.png` (logo cropped to content box, scaled to 72% safe zone)
- Adaptive icon XML: `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml` (background: `#0B0C10`, foreground: `@drawable/ic_launcher_foreground`) — **no circular reference**
- Background drawable: `drawable/ic_launcher_background.xml` (`#0B0C10`)
- Foreground drawable: `drawable/ic_launcher_foreground.xml` (layer-list with `@mipmap/xxxhdpi/ic_launcher` bitmap)
- Manifest: `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`, `android:theme="@style/SplashTheme"`

### 🚀 Splash Screen
- `res/values/themes.xml` (all APIs): `SplashTheme` parent `Theme.Material.NoActionBar`, `windowBackground=@drawable/splash_screen_background`
- `res/drawable/splash_icon.png`: 192×192 logo cropped to content, 64% scale
- `res/drawable/splash_screen_background.xml`: layer-list with `<color android:color=#0B0C10>` + centered splash_icon

### ⚡ Startup Optimisation
- `KeyPulseApplication` implements `CoroutineScope` with `Dispatchers.IO`
- `scheduleQuotaCheck()` uses `launch { }` instead of `runBlocking { }` on main thread — no blocking operations at app open
- DataStore reads moved to background coroutine
- MainActivity.onCreate — no splash screen programmatic code, no blocking operations

### 🛠 Next Actions
1. ✅ GitHub secrets set for keystore signing (4 values).
2. ✅ App icon circular reference fixed — foreground references drawable, not mipmap.
3. ✅ Splash screen via `windowBackground` drawable — works on all API levels.
4. ✅ Removed core-splashscreen dependency and values-v31 (compilation issues).
5. ✅ Version bumped to 1.0.48/vc48.
6. **CI build pending** — wait for successful build (#394+), download APK with fixed icon.
7. **Install APK on device** and verify icon + splash screen.

### 🗂 Related Files
- `KEYPULSE_STATE.md` — operational tracker
- `PROJECT_GUIDE.md` — full project spec
- `DEV_JOURNAL.md` — engineering log
- `.github/workflows/android-build.yml` — CI workflow
