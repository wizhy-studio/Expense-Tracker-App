# Changelog — Wizhy Expense

All notable changes to this project will be documented in this file.

## [1.0.0-validated] - 2026-11-28 (Phase 10: Final Release Validation)
### Validated
- Verified `app-release.aab` (`4,813,391` bytes, R8-minified, resource-shrunk, `targetSdk = 36`, `versionCode = 1`, `versionName = "1.0.0"`).
- Verified consistency across `AndroidManifest.xml`, `PRIVACY_DATA_MAP.md`, `PRIVACY_POLICY.md`, and `PLAY_STORE_LISTING.md`.
- Created `docs/FINAL_RELEASE_VALIDATION.md` with internal/closed testing steps and final pre-submission checklist.

## [1.0.0] - 2026-11-28 (Phase 9: Google Play Production Preparation)
### Added & Updated
- Set `versionName = "1.0.0"` (`versionCode = 1`, `targetSdk = 36`) and configured optional `keystore.properties` release signing in `app/build.gradle.kts`.
- Added `<monochrome>` layer to adaptive launcher icons (`ic_launcher.xml`, `ic_launcher_round.xml`).
- Created `docs/PRIVACY_POLICY.md` and `docs/PLAY_STORE_LISTING.md` (ASO short/full descriptions, Data Safety, Ads, Target Audience, Content Rating, and asset specs).
- Updated `docs/BUILD_AND_SETUP.md` and `docs/PLAY_STORE_RELEASE_CHECKLIST.md`.
- Verified `bundleRelease` (`app-release.aab`), `testDebugUnitTest` (27/27), and `lintDebug`.

## [0.8.0] - 2026-11-28 (Phase 8: Comprehensive Quality Assurance)
### Added & Verified
- Added `Phase8ComprehensiveQaTest` (5 edge-case tests: edit/delete balance recalculation, tag search, exact 50%/100% budget thresholds, month-end/end-date recurring progression, and large-amount bounds).
- Completed Manifest, Permission, and Log security audit (0 `Log.*` / `println` leaks, `allowBackup="false"`, only `USE_BIOMETRIC` permission).
- Verified `assembleDebug`, `assembleRelease` (with R8 minification & resource shrinking), `testDebugUnitTest` (27/27 passed), `lintDebug`, and `lintVitalRelease`.

## [0.7.0] - 2026-11-28 (Phase 7: Onboarding, Settings & Full Integration)
### Added
- Implemented 4-step skippable `OnboardingScreen` (Welcome & privacy summary, Currency selection, Optional Account + Opening Balance, Optional PIN/Biometric App Lock).
- Implemented full Settings suite: `SettingsScreen`, `AccountsScreen` (with non-destructive archive/unarchive), `CategoriesScreen` (protected system categories + custom category CRUD), `CurrencySettingsScreen`, `AppLockSettingsScreen`, `AboutPrivacyScreen`, and confirmed "Delete All Local Data".
- Removed obsolete `ShellScreens.kt` and integrated all routes cleanly into `MainActivity` and `WizhyDestination`.

## [0.6.0] - 2026-11-28 (Phase 6: Advanced Features)
### Added
- Implemented idempotent Recurring Transactions (`RecurringCalculator`, `RecurringRepository`, `RecurringScreen`) with unique `recurringInstanceKey` deduplication and automatic processing on app startup.
- Implemented CSV and PDF Export (`ExportEngine`) via Android Storage Access Framework with sensitive-data security notice.
- Implemented versioned JSON Backup & Restore (`BackupEngine`, `BackupDao`, `BackupRepository`, `ExportBackupScreen`) with schema validation, confirmation dialog, and atomic `@Transaction` restore.
- Implemented Optional App Lock (`PinHasher` using salted `PBKDF2WithHmacSHA256`, `androidx.biometric:biometric:1.1.0`, `AppLockScreen`) gated in `MainActivity` (`FragmentActivity`).
- Added `Phase6AdvancedFeaturesTest` (4 unit tests) covering recurring idempotency, CSV escaping, backup round-trip/corruption rejection, and salted PIN hashing.

## [0.5.0] - 2026-11-28 (Phase 5: Statistics & Financial Insights)
### Added
- Implemented `StatisticsCalculator` computing weekly daily spending (Mon–Sun), 6-month income vs. expense trends, category breakdown, average daily expense, month-over-month delta, and local rule-based financial insights (excluding transfers).
- Implemented `StatisticsViewModel` and `StatisticsScreen` with custom Jetpack Compose `Canvas` bar charts, key metric cards, category progress bars, insight cards, and empty state.
- Wired `StatisticsScreen` into `MainActivity`.
- Added `Phase5StatisticsTest` (2 unit tests) verifying chart data points, averages, category ranking, and insights.

## [0.4.0] - 2026-11-28 (Phase 4: Budget Management)
### Added
- Implemented `BudgetCalculator` supporting Overall, Category-wise, Weekly, Monthly, and Custom-period budgets, configurable alert thresholds (50/75/90/100%), over-budget detection, and strict exclusion of income and transfers.
- Implemented `BudgetRepository` wired into `AppContainer`.
- Implemented `BudgetViewModel` and `BudgetScreen` with budget creation dialog (including Custom `DateRangePicker`), progress bars, remaining/over-budget status, and previous-period budget history.
- Integrated active budget progress cards onto `DashboardScreen`.
- Added `Phase4BudgetTest` (3 unit tests) covering monthly overall, weekly category boundary, and custom-period budgets.

## [0.3.0] - 2026-11-28 (Phase 3: Transaction Experience & Dashboard)
### Added
- Implemented `DashboardCalculator` (Week/Month/Year/Custom date ranges, income/expense/category breakdown reconciliation, transfer exclusion).
- Implemented `TransactionQueryEngine` (search across description/notes/category/account/tags, type/account/category/date filters, sorting, and Today/Yesterday/date grouping).
- Implemented `DashboardScreen`, `TransactionsScreen`, `AddEditTransactionScreen` (with DatePicker and quick account creation), `TransactionDetailScreen` (with edit & confirmed delete), and their ViewModels.
- Wired all Phase 3 routes into `MainActivity` and `WizhyDestination`.
- Added `Phase3DashboardAndQueryTest` (2 unit tests) verifying reconciliation and query/grouping logic.
- Fixed `Locale.forLanguageTag("en-IN")` deprecation in `Money.kt`.

## [0.2.0] - 2026-11-28 (Phase 2: Database, Accounts & Financial Core)
### Added
- Implemented Room entities (`accounts`, `categories`, `transactions`, `tags`, `transaction_tags`, `budgets`, `recurring_rules`) with foreign keys, indexes, and `Converters`.
- Implemented `AccountDao`, `CategoryDao`, `TransactionDao` (with atomic `@Transaction` tag operations), `BudgetDao`, and `RecurringDao`.
- Implemented `DefaultCategories` seeding 16 system Expense categories and 7 system Income categories on startup.
- Implemented exact `Long` minor-unit financial core: `MoneyCalculator`, `SupportedCurrencies`, `BalanceCalculator`, and `TransactionValidator`.
- Implemented `AccountRepository`, `CategoryRepository`, and `TransactionRepository` wired into `AppContainer`.
- Fixed `Icons.AutoMirrored.Outlined.ReceiptLong` deprecation warnings from Phase 1.
- Added `Phase2FinancialCoreTest` (8 unit tests) covering zero/negative/overflow amounts, multi-currency formatting, transfers, credit card balances, and validation.

## [0.1.0] - 2026-11-28 (Phase 1: Project Foundation & Design System)
### Added
- Configured Android Gradle project (`com.wizhy.expensetracker`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, JDK 17, Gradle 8.9 wrapper).
- Implemented `WizhyExpenseTheme` with Dark (default), Light, and System themes, semantic color tokens, typography (`tnum`), spacing, and shapes.
- Implemented reusable Compose UI components (`WizhyCard`, `WizhyHeroCard`, `WizhyPrimaryButton`, `WizhySectionHeader`, `WizhyEmptyState`, `WizhyErrorBanner`).
- Configured DataStore (`UserPreferencesRepository`) for persisted theme mode and default currency (`INR`), plus Room database skeleton (`AppDatabase`) and `AppErrorHandler`.
- Implemented 5-destination primary bottom navigation (`Home`, `Transactions`, `Statistics`, `Budget`, `Settings`) with Add Transaction FAB and shell screens.
- Added JVM unit tests (`Phase1FoundationTest`) and verified `assembleDebug`, `testDebugUnitTest`, and `lintDebug`.

## [0.0.0] - 2026-11-28 (Phase 0: Discovery & Specification)
### Added
- Initialized repository structure and `.gitignore` (excluding build artifacts, keystores, backups, and archives).
- Created complete Phase 0 product, architecture, data model, design system, navigation, privacy, QA, and release documentation in `docs/`.
- Established `PHASE_STATUS.md` and `DECISION_LOG.md`.
