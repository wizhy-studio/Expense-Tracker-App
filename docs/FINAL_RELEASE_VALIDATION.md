# Final Release Validation — Wizhy Expense (v1.0.0)

**Validation Date:** 2026-11-28  
**Publisher:** Wizhy Studio  
**Application ID (Provisional):** `com.wizhy.expensetracker`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Target API:** Android 16 (API 36) | **Min SDK:** Android 8.0 (API 26)

## 1. Build & Artifact Verification
- **AAB Path:** `app/build/outputs/bundle/release/app-release.aab`
- **R8 Minification & Resource Shrinking:** Enabled (`isMinifyEnabled = true`, `isShrinkResources = true`)
- **Automated Checks:**
  - `assembleDebug`: Passed
  - `assembleRelease`: Passed
  - `bundleRelease`: Passed
  - `testDebugUnitTest`: **27/27 unit tests passed** (Phases 1–8)
  - `lintDebug`: Passed (0 errors)
  - `lintVitalRelease`: Passed

## 2. Privacy, Permissions & Data Safety Consistency
- **`AndroidManifest.xml`:** Only `USE_BIOMETRIC` requested; `android:allowBackup="false"`.
- **Zero Prohibited/Unnecessary Permissions:** No `INTERNET`, no `READ_SMS`, no `READ_EXTERNAL_STORAGE`, no `WRITE_EXTERNAL_STORAGE`.
- **Logging Audit:** 0 `Log.*` or `println()` statements in production Kotlin sources.
- **Data Safety Consistency:** `PRIVACY_DATA_MAP.md`, `PRIVACY_POLICY.md`, and `PLAY_STORE_LISTING.md` all consistently declare **0 data collected** and **0 data shared** (100% offline-first).

## 3. Signing & Pre-Submission Actions Required from User
1. **Generate Upload Keystore & Sign AAB:** Follow `docs/BUILD_AND_SETUP.md` Section 3 to create your private upload keystore outside the repository, add gitignored `keystore.properties`, and re-run `.\gradlew.bat bundleRelease`.
2. **Confirm Identity:** Confirm final public App Name (`Wizhy Expense`) and Application ID (`com.wizhy.expensetracker`).
3. **Host Privacy Policy:** Publish `docs/PRIVACY_POLICY.md` at a public HTTPS URL and enter it in Play Console.
4. **Capture Visual Assets:** Capture 2–6 phone screenshots from a real device/emulator and create the 1024x500 Feature Graphic + 512x512 App Icon.

## 4. Internal & Closed Testing Instructions
1. Open Google Play Console → **Testing → Internal testing** → **Create new release**.
2. Upload the signed `app-release.aab`.
3. Add internal testers by email and share the opt-in URL.
4. Verify on a physical device:
   - Onboarding flow (skip & full setup)
   - Account creation, Expense/Income/Transfer recording, and balance reconciliation
   - Search, filters, sorting, and Today/Yesterday grouping
   - Budgets (monthly/weekly/custom) and threshold states
   - Statistics charts and local insights
   - Recurring schedule generation, CSV/PDF export, JSON backup/restore
   - App Lock (PIN + Biometric) and Delete All Local Data
5. For personal Google Play developer accounts requiring 12+ testers for 14 days in **Closed testing**, promote the verified Internal Testing release to Closed Testing and complete the required testing window before applying for Production access.

## 5. Final Production Submission Gate
- **Do not publish automatically.** Proceed to Play Console **Production** release only after all items in Section 3 & 4 are complete and explicitly approved.
