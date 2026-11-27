package com.wizhy.expensetracker.domain.model

enum class AccountType(val displayName: String) {
    CASH("Cash"),
    BANK("Bank Account"),
    CREDIT_CARD("Credit Card"),
    DEBIT_CARD("Debit Card"),
    UPI("UPI"),
    WALLET("Digital Wallet"),
    CUSTOM("Custom"),
}

enum class CategoryType {
    EXPENSE,
    INCOME,
}

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER,
}

enum class BudgetPeriodType {
    WEEKLY,
    MONTHLY,
    CUSTOM,
}

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
}
