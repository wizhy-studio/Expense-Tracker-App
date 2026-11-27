# Privacy Data Map — Wizhy Expense

## 1. Core Privacy Guarantee
Wizhy Expense is **100% offline-first**. No financial data, personal identifiers, or usage telemetry ever leaves the user's device automatically.

## 2. Data Inventory & Storage Locations
| Data Category | Storage Location | Leaves Device? |
|---|---|---|
| Accounts, Transactions, Categories, Budgets, Tags, Recurring Rules | Local Room SQLite DB (`wizhy_expense.db` in app-private internal storage) | **No** (unless user manually exports/backs up) |
| Theme, Default Currency, Onboarding state, Budget alert preferences | Local Jetpack DataStore (`user_prefs.preferences_pb` in app-private storage) | **No** |
| App Lock PIN | Salted cryptographic hash stored in `EncryptedSharedPreferences` / Android Keystore-backed storage (never plaintext) | **No** |

## 3. Permissions Used (V1)
- **Biometric (`USE_BIOMETRIC`):** Optional, only used when user enables Biometric App Lock.
- **Notifications (`POST_NOTIFICATIONS` on Android 13+):** Optional, requested *only* if the user enables budget threshold alerts.
- **No `INTERNET` permission.**
- **No `READ_SMS`, `READ_CONTACTS`, `READ_EXTERNAL_STORAGE`, or `WRITE_EXTERNAL_STORAGE` permissions.** Exports and backups use Android's Storage Access Framework (SAF).

## 4. Export & Backup Behavior
- **CSV / PDF Export:** Generated locally on demand and saved/shared via user-selected SAF destination or Android Share Sheet. User is warned that exported files are unencrypted sensitive financial records.
- **Local Backup / Restore:** User chooses destination via SAF. No cloud upload.

## 5. Data Deletion
- Users can delete individual transactions/accounts or use **Settings -> Delete All Local Data** (with explicit confirmation) to wipe the Room database and DataStore preferences completely. Uninstalling the app also removes all app-private data.
