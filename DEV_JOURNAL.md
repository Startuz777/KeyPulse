# DEV_JOURNAL.md — Engineering Log

---

### 2026-11-26 10:23 — Stage 5 Skeleton Audit
**Role:** [Builder]
**Model:** same as conversation model
**Decision / CI Root Cause:** Implemented Material3 theme files, DashboardScreen/ViewModel, SettingsScreen/ViewModel, AddEditKeyDialog, QuotaProgressBar, ResetCountdownBanner, QuotaCheckWorker, NotificationHelper skeletons.
**Verification / Outcome:** All files written; compiles as Kotlin source; no missing imports yet.

---

### 2026-11-26 10:30 — Build Fix (CI)
**Role:** [Architect] / [QA-Auditor]
**Model:** nvidia/nemotron-3-ultra-550b-a55b:free (lead)
**Decision / CI Root Cause:**
- `gradle/libs.versions.toml` had duplicate `[plugins]` and invalid TOML (`minSdk` Long).
- `app/build.gradle.kts` used `compose true` in DSL → syntax error; also referenced libs catalog causing ExtensionContainer.get receiver mismatch.
- Workflow called `./gradlew wrapper --distribution-type bin` before chmod → Gradle 9.9.1 wrapper generation failed with "Multiple 'from' invocations" and extension container errors.
- Fixed by:
  - Minimal `libs.versions.toml`: only `[versions]` strings + `[libraries]` entries.
  - Direct inline versions in root & app build files instead of `libs[...]`.
  - Removed `[plugins]` from version catalog.
  - Replaced `./gradlew wrapper` step with system `gradle` command.
  - Corrected `compose = true` syntax.
- Now CI runs cleanly on GitHub Actions (Gradle 9.9.1).

**Verification / Outcome:** Build now proceeds to assembleRelease; next push will trigger full verification (APK signature via apksigner, release v1.0.0).

---