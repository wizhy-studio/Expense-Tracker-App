# Navigation Flow — Wizhy Expense

## 1. Primary Bottom Navigation (5 Destinations)
1. **Home** (`route = "home"`) — Financial overview, hero balance card, period selector, category breakdown, budget progress, recent transactions.
2. **Transactions** (`route = "transactions"`) — Searchable, filterable, sortable, date-grouped ledger.
3. **Statistics** (`route = "statistics"`) — Weekly/monthly charts, income vs. expense, category breakdown, local insights.
4. **Budget** (`route = "budget"`) — Overall & category budgets, progress bars, thresholds, budget history.
5. **Settings** (`route = "settings"`) — Theme, currency, accounts, categories, recurring, export, backup/restore, app lock, privacy, about.

## 2. Primary Action
- A prominent, unobtrusive **Floating Action Button (`+`)** on Home and Transactions opens the **Add Transaction** flow (`route = "transaction/add?type={type}"`), supporting **Expense**, **Income**, and **Transfer** tabs.

## 3. Complete Route Map
```text
AppLockGate (if enabled)
  └── Onboarding (first launch only, skippable)
        └── MainScaffold (BottomNavBar)
              ├── home
              ├── transactions
              ├── statistics
              ├── budget
              └── settings
                    ├── accounts
                    │     └── account_detail/{accountId}
                    ├── categories
                    ├── recurring
                    ├── export_backup
                    ├── app_lock_settings
                    ├── currency_settings
                    ├── theme_settings
                    └── about_privacy

Shared Modal / Detail Routes (hide BottomNavBar):
  ├── transaction/add?type={EXPENSE|INCOME|TRANSFER}
  ├── transaction/edit/{transactionId}
  └── transaction/detail/{transactionId}
```
