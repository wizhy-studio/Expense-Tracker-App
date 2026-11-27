# Development Roadmap — Wizhy Expense

The project is executed sequentially across 11 phases (Phase 0 through Phase 10). Only one phase is executed per `PROCEED` command.

| Phase | Name | Key Deliverables |
|---|---|---|
| **0** | Project Discovery & Product Specification | Workspace audit, Sleek design analysis, PRD, Architecture, Data Model, Design System, Navigation Flow, Privacy Map, Docs |
| **1** | Project Foundation & Design System | Gradle setup (API 36), `com.wizhy.expensetracker`, MVVM skeleton, Room/DataStore wiring, WizhyTheme (Dark/Light/System), BottomNav, shell screens |
| **2** | Database, Accounts & Financial Core | Room entities, DAOs, Repositories, exact `Long` minor-unit math, Accounts, Categories, Expense/Income/Transfer CRUD, unit tests |
| **3** | Transaction Experience & Dashboard | Live Dashboard, Add/Edit/Detail Transaction screens, Search, Filters, Sorting, Date Grouping, Period Selector, reconciliation tests |
| **4** | Budget Management | Overall/Category/Weekly/Custom budgets, progress bars, configurable thresholds, over-budget states, budget history, boundary tests |
| **5** | Statistics & Financial Insights | Weekly/Monthly charts, Income vs Expense, Category breakdown, trends, average daily spend, local rule-based insights |
| **6** | Advanced Features | Recurring transactions (idempotent), Notes & Tags, CSV & PDF Export, Local Backup & Restore, Optional PIN & Biometric App Lock |
| **7** | Onboarding, Settings & Full Integration | Skippable Onboarding flow, full Settings screens, Delete all local data, end-to-end navigation & preference persistence |
| **8** | Comprehensive Quality Assurance | Functional, Data, UI/Accessibility, Security, Lint, Debug & Release build verification, `QA_REPORTS.md` |
| **9** | Google Play Production Preparation | App ID/versioning confirmation, Adaptive icon, Release signing config, Signed AAB, Privacy Policy, Data Safety, Store listing assets |
| **10** | Final Release Validation | Final AAB verification, signing/version/permission/Data Safety audit, testing & production submission checklist |
