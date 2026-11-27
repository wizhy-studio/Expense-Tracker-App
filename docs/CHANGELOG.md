# Changelog — Wizhy Expense

All notable changes to this project will be documented in this file.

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
