# Architecture — Wizhy Expense

## 1. Architectural Pattern
Wizhy Expense follows **Clean MVVM + Repository** architecture with unidirectional data flow (UDF):
- **UI Layer (Jetpack Compose + Material 3):** Stateless/state-hoisted screens observing `StateFlow<UiState>` from ViewModels. Zero financial calculations inside composables.
- **ViewModel Layer:** Lifecycle-aware `ViewModel` classes managing UI state, user intents, validation, and invoking domain use cases / repositories via `viewModelScope`.
- **Domain / Business Logic Layer:** Pure Kotlin, unit-testable calculators and use cases (e.g., `MoneyCalculator`, `AccountBalanceCalculator`, `BudgetProgressCalculator`, `InsightsEngine`, `RecurringGenerator`).
- **Data / Repository Layer:** Single source of truth repositories coordinating Room DAOs and DataStore preferences.

## 2. Package Structure (`com.wizhy.expensetracker`)
```text
com.wizhy.expensetracker
├── data
│   ├── local
│   │   ├── db (AppDatabase, Converters, Migrations)
│   │   ├── dao (AccountDao, CategoryDao, TransactionDao, BudgetDao, RecurringDao, TagDao)
│   │   └── entity (AccountEntity, CategoryEntity, TransactionEntity, BudgetEntity, RecurringEntity, TagEntity, TransactionTagCrossRef)
│   ├── preferences (UserPreferencesRepository, DataStore keys)
│   └── repository (AccountRepository, TransactionRepository, CategoryRepository, BudgetRepository, RecurringRepository, BackupRepository)
├── domain
│   ├── model (Money, CurrencyInfo, AccountType, TransactionType, BudgetPeriod, Insight)
│   ├── calculator (MoneyCalculator, BalanceCalculator, BudgetCalculator, StatisticsCalculator)
│   └── usecase (RecordTransactionUseCase, ProcessRecurringUseCase, ExportCsvUseCase, ExportPdfUseCase, BackupRestoreUseCase)
├── security (PinHasher, BiometricHelper, AppLockManager)
├── ui
│   ├── theme (Color, Type, Shape, Spacing, WizhyTheme)
│   ├── components (BalanceCard, TransactionRow, CategoryChip, BudgetProgressBar, EmptyState, Charts)
│   ├── navigation (WizhyNavHost, Screen, BottomNavBar)
│   └── screens (onboarding, dashboard, transactions, add_edit, statistics, budget, settings, accounts, categories, recurring, export_backup, applock)
└── MainActivity.kt / WizhyApplication.kt
```

## 3. Financial Precision Strategy (Mandatory)
- **No `Float` or `Double`:** Monetary values are never stored or calculated using floating-point types.
- **Integer Minor Units:** All amounts are stored as `Long` in the currency's smallest minor unit (e.g., **paise** for INR where `100` = `₹1.00`, scale `2`; `0` scale for JPY; `3` scale for KWD).
- **`Money` Value Class:** Wraps `amountMinor: Long` and `currencyCode: String` (ISO 4217).
- **Overflow & Bounds:** Checked arithmetic (`Math.addExact` / `Math.subtractExact` or bounded validation up to `999_999_999_999L` minor units) prevents silent overflow.
- **Formatting:** Dedicated `MoneyFormatter` uses `java.text.NumberFormat` / `Currency` with the transaction's ISO 4217 code and minor-unit scale.

## 4. Concurrency & Database Integrity
- Kotlin Coroutines + `Flow` / `StateFlow` for reactive queries.
- Room `@Transaction` for all multi-table or multi-step financial mutations (e.g., recording a transfer, updating/deleting transactions, restoring backups).
- `Export` and `Backup/Restore` run on `Dispatchers.IO` with structured error handling.
