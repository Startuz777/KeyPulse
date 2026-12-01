# PROGRESS.md — KeyPulse Project Status

## 📋 Current Stage: Stage 7 — Release pending keystore

### ✅ Implemented (Stage 1–6 Complete)

| Stage | Description |
|-------|-------------|
| **Stage 1** | Scaffold project, private repo, CI workflow setup |
| **Stage 2** | Data layer: Room entity (`ApiKeyEntity`), DAO, database, DataStore Preferences, repository |
| **Stage 3** | Network layer: Ktor OpenRouter client (`GET https://openrouter.ai/api/v1/auth/key`), concurrent requests via `Semaphore(10)`, error isolation per key |
| **Stage 4** | UI: Material 3 theme (`Color.kt`, `Theme.kt`, `Type.kt`), `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`, `DashboardScreen` + ViewModel, `SettingsScreen` + ViewModel |
| **Stage 5** | Worker: `QuotaCheckWorker`, `NotificationHelper` skeletons; PeriodicWorkRequest (≥15 min), `NetworkType.CONNECTED`, notifications via `POST_NOTIFICATIONS` on Android 13+ |
| **Stage 6** | **CI QA PASS** — GitHub Actions green (run `45854439887`): compile + `assembleRelease`, APK found (>1 MB), signature verified via `apksigner` |

### 📦 Build Configuration
- **AGP:** 8.7.2
- **Kotlin:** 2.0.21
- **KSP:** 2.0.21‑1.0.27
- **Compile SDK:** 35
- **Target SDK:** 35
- **Min SDK:** 26
- **Version Code:** 35
- **Version Name:** 1.0.35

### 🔐 Secrets Required (Stage 7)
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

*(All stored in GitHub Secrets; never committed to repo.)*

### 📂 APK Artifacts
- Latest release APK: `app-release-unsigned.apk` (v1.0.35, 13.5 MB, SHA‑256 `e92e103bb7e9b987e3381f7aca9d298642e987b36eee37d265b5cffaa3705540`)
- Debug APK available from last GitHub Actions run: `KeyPulse-debug-720ee5f.apk` (17.8 MB)
- All builds stored in `/var/minis/attachments/`
- **APK v1.0.35 verified** (downloaded from GitHub Release v1.0.35): SHA‑256 `e92e103bb7e9b987e3381f7aca9d298642e987b36eee37d265b5cffaa3705540`, size 13,051,871 bytes.

### 🛠 Next Actions (Stage 7)
1. **Set GitHub secrets** for keystore signing (4 values above).
2. **Release v1.0.35** (unsigned) already created via CI run `46678632761` — completed; asset `app-release-unsigned.apk` published on GitHub Release v1.0.35.
3. **Download APK to device** and verify installation.
4. Update `KEYPULSE_STATE.md` to reflect Stage 7 completion.

### 🗂 Related Files
- `KEYPULSE_STATE.md` — operational tracker
- `PROJECT_GUIDE.md` — full project spec
- `DEV_JOURNAL.md` — engineering log
- `.github/workflows/android-build.yml` — CI workflow