# Known Issues — Wizhy Expense

No code defects yet (Phase 0).

## Open Risks / Dependencies for Future Phases
1. **Gradle Wrapper Generation (Phase 1):** `ANDROID_HOME` is not set in global environment variables, though SDK exists at `C:\Users\Ashish\AppData\Local\Android\Sdk`. Phase 1 must configure `local.properties` (`sdk.dir=...`, gitignored) so Gradle builds cleanly.
2. **Provisional Identity (Phase 9):** App name (`Wizhy Expense`) and Application ID (`com.wizhy.expensetracker`) must be confirmed before generating the release keystore and Play Store listing.
