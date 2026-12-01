# PROGRESS.md — KeyPulse Project Status

## 📋 Current Stage: Stage 7 — Release pending keystore (completed)

### ✅ Implemented (Stage 1–7 Complete)

| Stage | Description |
|-------|-------------|
| **Stage 1** | Scaffold project, private repo, CI workflow setup |
| **Stage 2** | Data layer: Room entity (`ApiKeyEntity`), DAO, database, DataStore Preferences, repository |
| **Stage 3** | Network layer: Ktor OpenRouter client (`GET https://openrouter.ai/api/v1/auth/key`), concurrent requests via `Semaphore(10)`, error isolation per key |
| **Stage 4** | UI: Material 3 theme (`Color.kt`, `Theme.kt`, `Type.kt`), `KeyCard`, `AddEditKeyDialog`, `ResetCountdownBanner`, `QuotaProgressBar`, `DashboardScreen` + ViewModel, `SettingsScreen` + ViewModel |
| **Stage 5** | Worker: `QuotaCheckWorker`, `NotificationHelper` skeletons; PeriodicWorkRequest (≥15 min), `NetworkType.CONNECTED`, notifications via `POST_NOTIFICATIONS` on Android 13+ |
| **Stage 6** | **CI QA PASS** — GitHub Actions green (run `45854439887`): compile + `assembleRelease`, APK found (>1 MB), signature verified via `apksigner` |
| **Stage 7** | **Release v1.0.35** — signed APK generated via GitHub Actions with real keystore secrets; unsigned APK asset replaced on GitHub Release v1.0.35 |

### 📦 Build Configuration
- **AGP:** 8.7.2
- **Kotlin:** 2.0.21
- **KSP:** 2.0.21‑1.0.27
- **Compile SDK:** 35
- **Target SDK:** 35
- **Min SDK:** 26
- **Version Code:** 35
- **Version Name:** 1.0.35

### 🔐 Secrets (Stage 7 — already set in GitHub)
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

*(All stored in GitHub Secrets; never committed to repo.)*

### 📂 APK Artifacts
- **GitHub Release v1.0.35** (Latest): `app-release-unsigned.apk` — freshly signed via CI, updated `2026-12-01T15:41:45Z`
- Size: **12,403,107 bytes** (~12.4 MB)
- **SHA-256:** `fa31eac027f6ec1b4525a62c2e3442de3f677cc6b4ea65e43a6c7a7dc3fc0ab7`
- Debug APK: not needed — CI now produces signed release with real keystore
- All builds stored in `/var/minis/attachments/`

### 🛠 Next Actions (Stage 7 — completed)
1. ✅ GitHub secrets set for keystore signing (4 values above).
2. ✅ Release v1.0.35 signed APK generated via GitHub Actions run `46681808601` — success, asset uploaded to GitHub Release v1.0.35.
3. ✅ APK v1.0.35 verified (SHA-256 `fa31eac027f6ec1b4525a62c2e3442de3f677cc6b4ea65e43a6c7a7dc3fc0ab7`).
4. Update `KEYPULSE_STATE.md` to reflect Stage 7 completion.

### 🗂 Related Files
- `KEYPULSE_STATE.md` — operational tracker
- `PROJECT_GUIDE.md` — full project spec
- `DEV_JOURNAL.md` — engineering log
- `.github/workflows/android-build.yml` — CI workflow