# Build & Setup — Wizhy Expense

## 1. Environment Requirements
- **JDK:** OpenJDK 17 LTS (verified: `17.0.20.1`)
- **Android SDK:** `C:\Users\Ashish\AppData\Local\Android\Sdk` (verified: `android-36` installed)
- **Target / Compile SDK:** API 36 (Android 16)
- **Min SDK:** API 26 (Android 8.0)

## 2. Build Commands (Available from Phase 1+)
```bash
# Debug build
./gradlew assembleDebug

# Unit tests
./gradlew testDebugUnitTest

# Lint
./gradlew lintDebug

# Release AAB (Phase 9+)
./gradlew bundleRelease
```

## 3. Backup Convention
Before modifying existing code in any phase, create a local backup directory (excluded from Git via `.gitignore`):
`backup_DD_Month_YYYY_HH-MM_b4_short_reason`
