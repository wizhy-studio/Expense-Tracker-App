# Google Play Store Release Checklist — Wizhy Expense

- [ ] Confirm final public App Name and Application ID (`com.wizhy.expensetracker` provisional)
- [x] Confirm `versionCode` (`1`) and `versionName` (`1.0.0`)
- [x] Verify `targetSdk` meets current Google Play requirement (API 36 / Android 16+)
- [x] Adaptive App Icon (`ic_launcher`, `ic_launcher_round`, `<monochrome>`)
- [ ] Release keystore generated & `keystore.properties` configured locally outside repository
- [x] Android App Bundle (`app-release.aab`) built & R8 verified (`bundleRelease` passed; awaiting user's release keystore for final upload signing)
- [x] Privacy Policy content prepared (`docs/PRIVACY_POLICY.md`) — host at public URL before Play Console submission
- [x] Data Safety declaration verified against `PRIVACY_DATA_MAP.md` (`docs/PLAY_STORE_LISTING.md`)
- [x] Permission audit completed (only `USE_BIOMETRIC`, no `INTERNET`, no `READ_SMS`, no storage permissions)
- [x] Content rating, Target audience, and Ads declaration ("No ads") documented (`docs/PLAY_STORE_LISTING.md`)
- [x] Store listing: Short description, Full description, Category (Finance), Release notes (`docs/PLAY_STORE_LISTING.md`)
- [ ] Real device screenshots & Feature Graphic (1024x500) captured and uploaded
- [ ] Internal / Closed testing completed
- [ ] Explicit user approval obtained before Play Console submission
