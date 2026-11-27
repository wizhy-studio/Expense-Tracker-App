# Product Requirements Document (PRD) — Wizhy Expense

**Publisher:** Wizhy Studio  
**Internal Project Name:** Wizhy Expense (provisional)  
**Application ID:** `com.wizhy.expensetracker` (provisional until release confirmation)  
**Platform:** Native Android (Kotlin, Jetpack Compose, Material 3)  
**Target API:** Android 16 (API 36)  
**Monetization:** Free, no advertisements in V1  

## 1. Product Vision
Wizhy Expense is a polished, offline-first personal finance application that helps individuals record daily expenses, income, and account transfers, manage multi-account balances (cash, bank, UPI, cards, wallets), set budgets, and understand their spending patterns privately on their own device.

> **Disclaimer:** Wizhy Expense is a personal finance tracking utility. It is not a bank, financial institution, tax adviser, or investment adviser.

## 2. Core Principles
1. **Data Accuracy:** Exact integer minor-unit arithmetic (no `Float`/`Double` for money). Transfers never inflate income or expenses.
2. **Financial Data Integrity:** Atomic Room database transactions (`@Transaction`), referential integrity, and non-destructive migrations.
3. **Privacy-First:** 100% offline-first. No mandatory account, no cloud sync, no SMS reading, no bank scraping, no ads, no analytics SDKs, and no unnecessary `INTERNET` permission.
4. **Usability & Polish:** Inspired by modern dark-mode fintech interfaces (Sleek Expense Tracker reference), with full Dark, Light, and System themes, accessible contrast, TalkBack support, and font scaling.

## 3. Target Users
- Individuals in India and globally (INR default, configurable ISO 4217 currencies) who want fast, private, reliable daily expense and budget tracking without cloud lock-in or ads.

## 4. Functional Requirements Summary
- **Dashboard:** Real-time total balance, period income/expense totals, available balance, spending breakdown chart, monthly budget progress, recent transactions, quick add actions, and period selector (Week, Month, Year, Custom).
- **Transactions:** Expense, Income, Transfer; add/edit/delete/detail; search (description, notes, category, account, tags); filters (type, account, category, date range, amount range); sorting (date, amount); date-grouped list (Today, Yesterday, earlier).
- **Accounts:** Cash, Bank, Credit Card, Debit Card, UPI, Digital Wallet, Custom. Opening balance, live calculated balance, account transaction history, transfers, and non-destructive archiving.
- **Categories:** 16 default Expense categories, 7 default Income categories, plus custom categories with icon/color selection. System categories protected from deletion.
- **Currency:** INR default (`₹`, scale 2 / paise). Configurable ISO 4217 currency in settings. Transactions preserve their recorded currency; no unverified auto-conversion.
- **Budgets:** Overall monthly, category-wise, weekly, and custom-period budgets. Progress indicators, configurable alert thresholds (50%, 75%, 90%, 100%), over-budget states, excluding transfers/income.
- **Statistics & Insights:** Weekly/monthly expense charts, income vs. expense comparison, category breakdown, highest spending category, average daily spending, and local rule-based insights.
- **Recurring Transactions:** Daily, Weekly, Monthly, Yearly schedules with start/optional end dates and idempotent generation.
- **Notes & Tags:** Optional notes and tags on transactions with tag search/filter.
- **Export:** CSV and PDF export via Storage Access Framework / Share sheet with sensitive-data warning.
- **Local Backup & Restore:** Versioned JSON backup format, validation before restore, duplicate prevention, atomic rollback on failure, and explicit user confirmation before overwriting.
- **App Lock:** Optional Biometric + secure hashed/salted PIN fallback (never plaintext), with documented recovery path.
- **Onboarding & Data Reset:** Short skip-friendly onboarding (welcome, currency, opening balance, account, optional lock) and a confirmed "Delete all local data" option.

## 5. Technical Risks & Ambiguities Identified in Phase 0
1. **Android Studio / Gradle Wrapper:** Workspace starts empty; Phase 1 must generate a clean Gradle wrapper (`gradle-wrapper.jar` / `gradlew`) targeting `compileSdk = 36` / `targetSdk = 36` and `minSdk = 26`.
2. **Multi-currency totals:** If a user changes currency mid-way, historical transactions retain their original currency. Totals must group by currency or require an explicit user-entered rate rather than summing disparate currencies.
3. **Credit Card balance semantics:** Documented clearly in `DATA_MODEL.md` so users understand whether credit card balances represent available credit or amount owed (liability).
4. **Notification permission (Android 13+):** `POST_NOTIFICATIONS` must only be requested when the user explicitly enables budget threshold notifications.
