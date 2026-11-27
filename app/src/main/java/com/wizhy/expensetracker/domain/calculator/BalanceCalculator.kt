package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType

data class BalanceLedgerEntry(
    val type: TransactionType,
    val amountMinor: Long,
    val accountId: Long,
    val destinationAccountId: Long?,
    val currencyCode: String,
)

data class AccountBalanceInput(
    val accountId: Long,
    val currencyCode: String,
    val openingBalanceMinor: Long,
    val isArchived: Boolean,
)

object BalanceCalculator {

    /**
     * Computes exact current balance for a single account:
     * opening + income - expense + transfersIn - transfersOut
     */
    fun calculateAccountBalance(
        accountId: Long,
        openingBalanceMinor: Long,
        entries: List<BalanceLedgerEntry>,
    ): Long {
        var balance = openingBalanceMinor
        for (entry in entries) {
            when (entry.type) {
                TransactionType.INCOME -> {
                    if (entry.accountId == accountId) {
                        balance = MoneyCalculator.add(balance, entry.amountMinor)
                    }
                }
                TransactionType.EXPENSE -> {
                    if (entry.accountId == accountId) {
                        balance = MoneyCalculator.subtract(balance, entry.amountMinor)
                    }
                }
                TransactionType.TRANSFER -> {
                    if (entry.accountId == accountId) {
                        balance = MoneyCalculator.subtract(balance, entry.amountMinor)
                    }
                    if (entry.destinationAccountId == accountId) {
                        balance = MoneyCalculator.add(balance, entry.amountMinor)
                    }
                }
            }
        }
        return balance
    }

    /**
     * Computes total net balance per currency across all non-archived accounts.
     * Never combines different currencies into a single sum.
     */
    fun calculateNetBalancesByCurrency(
        accounts: List<AccountBalanceInput>,
        entries: List<BalanceLedgerEntry>,
    ): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        for (account in accounts) {
            if (account.isArchived) continue
            val current = calculateAccountBalance(
                accountId = account.accountId,
                openingBalanceMinor = account.openingBalanceMinor,
                entries = entries,
            )
            val prev = result[account.currencyCode] ?: 0L
            result[account.currencyCode] = MoneyCalculator.add(prev, current)
        }
        return result
    }

    /**
     * Computes total income for a list of entries, grouped by currency.
     * Strictly excludes EXPENSE and TRANSFER.
     */
    fun totalIncomeByCurrency(entries: List<BalanceLedgerEntry>): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        for (entry in entries) {
            if (entry.type == TransactionType.INCOME) {
                val prev = result[entry.currencyCode] ?: 0L
                result[entry.currencyCode] = MoneyCalculator.add(prev, entry.amountMinor)
            }
        }
        return result
    }

    /**
     * Computes total expense for a list of entries, grouped by currency.
     * Strictly excludes INCOME and TRANSFER.
     */
    fun totalExpenseByCurrency(entries: List<BalanceLedgerEntry>): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        for (entry in entries) {
            if (entry.type == TransactionType.EXPENSE) {
                val prev = result[entry.currencyCode] ?: 0L
                result[entry.currencyCode] = MoneyCalculator.add(prev, entry.amountMinor)
            }
        }
        return result
    }
}
