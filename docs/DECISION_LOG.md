# Decision Log — Wizhy Expense

| ID | Date | Phase | Decision | Rationale |
|---|---|---|---|---|
| DEC-001 | 2026-11-28 | 0 | Provisional Application ID set to `com.wizhy.expensetracker` | Clean Wizhy Studio namespace; will be confirmed in Phase 9 before Play Store release. |
| DEC-002 | 2026-11-28 | 0 | Monetary precision via `Long` minor units + ISO 4217 currency metadata | Prevents floating-point rounding errors; fast, exact integer math in Kotlin and SQLite. |
| DEC-003 | 2026-11-28 | 0 | `minSdk = 26` (Android 8.0), `compileSdk = 36`, `targetSdk = 36` | Covers modern Android security/biometric/Storage Access Framework APIs while meeting Android 16 Play target API requirement. |
| DEC-004 | 2026-11-28 | 0 | Manual lightweight DI (AppContainer) instead of Hilt unless needed | Avoids KAPT/KSP build-time overhead and keeps architecture transparent and simple; can be revisited if complexity grows. |
| DEC-005 | 2026-11-28 | 0 | Dark theme as initial default, with Light and System options | Matches Sleek fintech visual direction while respecting user/system preferences. |
| DEC-006 | 2026-11-28 | 0 | No `INTERNET` permission in V1 | Reinforces 100% offline-first privacy guarantee; zero external network calls. |
| DEC-007 | 2026-11-28 | 1 | Skip local `backup_*` folder creation per phase; rely on Git commit history | User explicitly requested skipping local backup folders since Git tracks every phase on GitHub. |
