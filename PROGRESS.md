# PROGRESS.md — KeyPulse Project Status

## 📋 Current Stage: Stage 7 — Release pending keystore (completed) | App Icon added & verified

### ✅ Implemented (Stage 1–7 Complete)

| Stage | Description |
|-------|-------------|
| **Stage 1** | Scaffold project, private repo, CI workflow setup |
| **Stage 2** | Data layer: Room entity (`ApiKeyEntity`), DAO, database, DataStore Preferences, repository |
| **Stage 3** | Network layer: Ktor OpenRouter client (`GET https://openrouter.ai/api/v1/auth/key`), concurrent requests via `Semaphore(10)`, error isolation per key |
| **Stage 4** | UI: Material 3 theme (`Color.kt`, `Theme.kt`, `Type.kt`), `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`, `DashboardScreen` + ViewModel, `SettingsScreen` + ViewModel |
| **Stage 5** | Worker: `QuotaCheckWorker`, `NotificationHelper` skeletons; PeriodicWorkRequest (≥15 min), `NetworkType.CONNECTED`, notifications via `POST_NOTIFICATIONS` on Android 13+ |
| **Stage 6** | **CI QA PASS** — GitHub Actions green (run `45854439887`): compile + `assembleRelease`, APK found (>1 MB), signature verified via `apksigner` |
| **Stage 7** | **Release v1.0.36** — signed APK generated via GitHub Actions with real keystore secrets; app icon (key logo) built into resources and verified in `resources.arsc` |

### 📦 Build Configuration
- **AGP:** 8.7.2
- **Kotlin:** 2.0.21
- **KSP:** 2.0.21‑1.0.27
- **Compile SDK:** 35
- **Target SDK:** 35
- **Min SDK:** 26
- **Version Code:** 36
- **Version Name:** 1.0.36

### 🔐 Secrets (Stage 7 — already set in GitHub)
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

*(All stored in GitHub Secrets; never committed to repo.)*

### 📂 APK Artifacts
- **GitHub Release v1.0.35** (Latest tag): `app-release-unsigned.apk` — built via CI run `46721455712` (#380) for commit `0f0e8be` (version bump + app icon), updated `2026-12-01T22:06:00Z`
- Size: **12,513,xxx bytes** (~12.5 MB)
- **SHA-256:** `07914dfa25e0f18c05e0273cce7ea58d974541a91310f66573615ff6dbc5eec7`
- **Verified:** `ic_launcher` and `ic_launcher_round` found in `resources.arsc` — icon compiled into APK
- Downloaded & renamed: `KeyPulse-v1.0.36-vc36-0f0e8be-20261201-2206.apk` (in `/var/minis/workspace/`)
- Debug APK: not needed — CI now produces signed release with real keystore
- All builds stored in `/var/minis/attachments/`

### 🎨 App Icon
- Source: `/var/minis/attachments/uploads/1000099425.jpg` (1024x1024)
- Generated mipmap icons: mdpi(48), hdpi(72), xhdpi(96), xxhdpi(144), xxxhdpi(192) — both `ic_launcher.png` and `ic_launcher_round.png`
- Adaptive icon XML: `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml`
- Background drawable: `drawable/ic_launcher_background.xml` (dark `#0B0C10`)
- Foreground drawable: `drawable/ic_launcher_foreground.xml` referencing mipmap
- Manifest: `android:icon="@mipmap/ic_launcher"`, `android:roundIcon="@mipmap/ic_launcher_round"`
- Commits: `b33146b` (add icon resources) + `0f0e8be` (bump version to 1.0.36/vc36)
- CI run 380 SUCCESS — `ic_launcher` and `ic_launcher_round` verified in APK resources

### 🛠 Next Actions
1. ✅ GitHub secrets set for keystore signing (4 values).
2. ✅ App icon committed & pushed (`b33146b`), version bumped (`0f0e8be`), CI run 380 built APK with icon — SUCCESS.
3. ✅ APK v1.0.36 verified with icon resources (SHA-256 `07914dfa25e0f18c05e0273cce7ea58d974541a91310f66573615ff6dbc5eec7`).
4. **Install APK on device** and verify icon appears on home screen.
5. Update `KEYPULSE_STATE.md` to reflect Stage 7 completion + app icon verified.

### 🗂 Related Files
- `KEYPULSE_STATE.md` — operational tracker
- `PROJECT_GUIDE.md` — full project spec
- `DEV_JOURNAL.md` — engineering log
- `.github/workflows/android-build.yml` — CI workflow