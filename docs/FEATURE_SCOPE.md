# V1 Feature Scope & Exclusions

## Included in V1
1. **Onboarding Flow:** Welcome, privacy summary, currency selection (INR default), optional opening balance/account setup, optional App Lock setup, skip support.
2. **Dashboard (Home):** Total balance, period income/expense, available balance, category spending breakdown, monthly budget progress, recent transactions, quick Expense/Income actions, period selector (Week/Month/Year/Custom), empty state.
3. **Transactions:** Expense, Income, Transfer; add, edit, delete, view details; search; multi-criteria filters; sorting; date grouping.
4. **Accounts & Payment Methods:** Cash, Bank, Credit Card, Debit Card, UPI, Digital Wallet, Custom; opening balance, live balance, archive without deleting history.
5. **Categories:** 16 Expense + 7 Income protected system defaults; custom categories with icon/color picker.
6. **Budgets:** Overall monthly, category-wise, weekly, custom-period; configurable thresholds (50/75/90/100%); over-budget indicators; budget history.
7. **Statistics & Insights:** Weekly/monthly spending charts, income vs. expense chart, category breakdown, monthly comparison, average daily spend, rule-based local insights.
8. **Recurring Transactions:** Daily/Weekly/Monthly/Yearly schedules, start & optional end date, idempotent generation.
9. **Notes & Tags:** Optional notes and tags with search/filter support.
10. **Export:** CSV and PDF export via SAF/share with sensitive-data warning.
11. **Local Backup & Restore:** Versioned local backup, pre-restore validation, atomic restore, confirmation dialog.
12. **App Lock:** Optional Biometric + secure PIN fallback.
13. **Themes & Accessibility:** Dark (default), Light, System theme; TalkBack labels; font scaling; 48dp touch targets.

## Explicitly Excluded from V1
- **Receipt Attachments / Image Storage:** Deferred to V2 (architecture remains extensible via nullable metadata column or future attachment table; no broad storage permissions requested in V1).
- **Cloud Sync / Online Accounts:** Excluded (100% offline-first).
- **Bank / UPI Auto-Fetch / SMS Reading:** Excluded (privacy-first).
- **AI / Cloud Analytics:** Excluded (rule-based local insights only).
- **Automatic Live Exchange Rates:** Excluded (no internet dependency).
- **Advertisements & Paid Subscriptions:** Excluded in V1.
