# QA Test Plan — Wizhy Expense

## 1. Unit Tests (JVM)
- **Financial Precision:** `MoneyCalculator` (zero, negative, large values, overflow protection, currency minor-unit formatting).
- **Account Balances:** Opening balance, income, expense, transfer, credit card semantics, edit/delete recalculation.
- **Budgets:** Overall, category, weekly, custom-period, transfer exclusion, threshold crossings (50/75/90/100%).
- **Statistics & Insights:** Period aggregations, average daily spend, month-over-month deltas.
- **Recurring Transactions:** Idempotent key generation, missed app launches, timezone/date boundary handling.

## 2. Integration & Database Tests
- Room DAO CRUD, foreign key constraints, `@Transaction` atomicity, and schema migrations.
- Backup JSON validation, duplicate prevention, and rollback on corrupted input.

## 3. UI & Accessibility QA
- Dark, Light, and System themes across all screens.
- Phone (360dp, 390dp) and Tablet (768dp+) layouts, font scaling (1.0x–1.5x), TalkBack content descriptions, 48dp touch targets.

## 4. Release & Security QA
- Release build (`assembleRelease` / `bundleRelease`) with R8/ProGuard verification.
- Permission audit (no `INTERNET`, no broad storage permissions), no sensitive data in logs.
