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

## 3. Release Signing Setup (Never Commit Secrets)
To sign `app-release.aab` locally for Google Play upload:
1. Generate a private upload keystore outside the repository:
   ```bash
   keytool -genkey -v -keystore C:\secure\wizhy-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias wizhy_upload
   ```
2. Create a gitignored `keystore.properties` in the project root:
   ```properties
   storeFile=C:\\secure\\wizhy-upload.jks
   storePassword=YOUR_STORE_PASSWORD
   keyAlias=wizhy_upload
   keyPassword=YOUR_KEY_PASSWORD
   ```
3. Run `.\gradlew.bat bundleRelease` to output the signed `app/build/outputs/bundle/release/app-release.aab`.

## 4. Backup Convention
Before modifying existing code in any phase, create a local backup directory (excluded from Git via `.gitignore`):
`backup_DD_Month_YYYY_HH-MM_b4_short_reason`
