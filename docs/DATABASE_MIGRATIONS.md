# Database Migrations — Wizhy Expense

## Policy
- **Never** use `fallbackToDestructiveMigration()` in production or release builds.
- Every Room schema change must increment `version` in `@Database` and provide an explicit `Migration(oldVersion, newVersion)`.
- Export Room schemas (`exportSchema = true`) to `app/schemas/` and commit them to version control for migration testing.
- Test every migration with `MigrationTestHelper` before release.

## Version History
| Version | Phase | Summary |
|---|---|---|
| `1` | Phase 1/2 (Planned) | Initial schema: `accounts`, `categories`, `transactions`, `tags`, `transaction_tags`, `budgets`, `recurring_rules` |
