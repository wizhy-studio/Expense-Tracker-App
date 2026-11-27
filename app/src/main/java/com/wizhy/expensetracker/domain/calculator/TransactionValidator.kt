package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val reason: String) : ValidationResult()
}

data class TransactionInput(
    val type: TransactionType,
    val amountMinor: Long,
    val accountId: Long,
    val destinationAccountId: Long?,
    val categoryId: Long?,
    val description: String,
    val accountCurrencyCode: String,
    val destinationCurrencyCode: String? = null,
)

object TransactionValidator {

    fun validate(input: TransactionInput): ValidationResult {
        if (input.amountMinor <= 0L) {
            return ValidationResult.Invalid("Amount must be greater than zero.")
        }
        if (input.amountMinor > MoneyCalculator.MAX_AMOUNT_MINOR) {
            return ValidationResult.Invalid("Amount exceeds the maximum supported limit.")
        }
        if (input.accountId <= 0L) {
            return ValidationResult.Invalid("Please select a valid account.")
        }
        if (input.description.isBlank()) {
            return ValidationResult.Invalid("Description cannot be empty.")
        }

        return when (input.type) {
            TransactionType.EXPENSE, TransactionType.INCOME -> {
                if (input.categoryId == null || input.categoryId <= 0L) {
                    ValidationResult.Invalid("Please select a category.")
                } else if (input.destinationAccountId != null) {
                    ValidationResult.Invalid("Non-transfer transactions cannot have a destination account.")
                } else {
                    ValidationResult.Valid
                }
            }
            TransactionType.TRANSFER -> {
                val destId = input.destinationAccountId
                if (destId == null || destId <= 0L) {
                    ValidationResult.Invalid("Please select a destination account for the transfer.")
                } else if (destId == input.accountId) {
                    ValidationResult.Invalid("Source and destination accounts must be different.")
                } else if (input.destinationCurrencyCode != null &&
                    input.destinationCurrencyCode != input.accountCurrencyCode
                ) {
                    ValidationResult.Invalid("Cross-currency transfers require matching account currencies in V1.")
                } else {
                    ValidationResult.Valid
                }
            }
        }
    }
}
