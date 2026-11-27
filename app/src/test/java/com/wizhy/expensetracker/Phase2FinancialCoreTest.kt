package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.db.DefaultCategories
import com.wizhy.expensetracker.domain.calculator.AccountBalanceInput
import com.wizhy.expensetracker.domain.calculator.BalanceCalculator
import com.wizhy.expensetracker.domain.calculator.BalanceLedgerEntry
import com.wizhy.expensetracker.domain.calculator.TransactionInput
import com.wizhy.expensetracker.domain.calculator.TransactionValidator
import com.wizhy.expensetracker.domain.calculator.ValidationResult
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2FinancialCoreTest {

    @Test
    fun moneyParser_rejectsZeroNegativeAndInvalidInputs() {
        assertNull(MoneyCalculator.parseToMinorUnits("0", "INR"))
        assertNull(MoneyCalculator.parseToMinorUnits("0.00", "INR"))
        assertNull(MoneyCalculator.parseToMinorUnits("-100", "INR"))
        assertNull(MoneyCalculator.parseToMinorUnits("abc", "INR"))
        assertNull(MoneyCalculator.parseToMinorUnits("", "INR"))
        assertNull(MoneyCalculator.parseToMinorUnits("10.123", "INR")) // >2 decimals
        assertNull(MoneyCalculator.parseToMinorUnits("10.5", "JPY"))   // >0 decimals
    }

    @Test
    fun moneyParser_parsesValidAmountsAcrossCurrencies() {
        assertEquals(125050L, MoneyCalculator.parseToMinorUnits("1,250.50", "INR"))
        assertEquals(500L, MoneyCalculator.parseToMinorUnits("500", "JPY"))
        assertEquals(12345L, MoneyCalculator.parseToMinorUnits("12.345", "KWD"))
        assertEquals(0L, MoneyCalculator.parseToMinorUnits("0", "INR", allowZero = true))
        assertEquals(-50000L, MoneyCalculator.parseToMinorUnits("-500", "INR", allowNegative = true))
    }

    @Test(expected = ArithmeticException::class)
    fun moneyCalculator_throwsOnOverflow() {
        MoneyCalculator.add(Long.MAX_VALUE, 1L)
    }

    @Test
    fun moneyFormatter_formatsCurrenciesCorrectly() {
        assertEquals("₹1,250.50", MoneyCalculator.format(125050L, "INR"))
        assertEquals("-₹500.00", MoneyCalculator.format(-50000L, "INR"))
        assertEquals("¥500", MoneyCalculator.format(500L, "JPY"))
        assertEquals("KD12.345", MoneyCalculator.format(12345L, "KWD"))
    }

    @Test
    fun balanceCalculator_handlesOpeningIncomeExpenseTransferAndCreditCard() {
        val accounts = listOf(
            AccountBalanceInput(accountId = 1L, currencyCode = "INR", openingBalanceMinor = 100_000L, isArchived = false), // Bank: ₹1,000.00
            AccountBalanceInput(accountId = 2L, currencyCode = "INR", openingBalanceMinor = 20_000L, isArchived = false),  // Cash: ₹200.00
            AccountBalanceInput(accountId = 3L, currencyCode = "INR", openingBalanceMinor = 0L, isArchived = false),       // Credit Card: ₹0.00
        )
        val entries = listOf(
            BalanceLedgerEntry(TransactionType.INCOME, 500_000L, accountId = 1L, destinationAccountId = null, currencyCode = "INR"), // +₹5,000 to Bank
            BalanceLedgerEntry(TransactionType.EXPENSE, 150_000L, accountId = 1L, destinationAccountId = null, currencyCode = "INR"), // -₹1,500 from Bank
            BalanceLedgerEntry(TransactionType.TRANSFER, 100_000L, accountId = 1L, destinationAccountId = 2L, currencyCode = "INR"), // ₹1,000 Bank -> Cash
            BalanceLedgerEntry(TransactionType.EXPENSE, 50_000L, accountId = 3L, destinationAccountId = null, currencyCode = "INR"), // ₹500 on Credit Card
            BalanceLedgerEntry(TransactionType.TRANSFER, 30_000L, accountId = 1L, destinationAccountId = 3L, currencyCode = "INR"), // ₹300 Bank -> Pay Credit Card
        )

        // Bank: 1000 + 5000 - 1500 - 1000 - 300 = 3200.00 -> 320_000
        assertEquals(320_000L, BalanceCalculator.calculateAccountBalance(1L, 100_000L, entries))
        // Cash: 200 + 1000 = 1200.00 -> 120_000
        assertEquals(120_000L, BalanceCalculator.calculateAccountBalance(2L, 20_000L, entries))
        // Credit Card: 0 - 500 + 300 = -200.00 -> -20_000
        assertEquals(-20_000L, BalanceCalculator.calculateAccountBalance(3L, 0L, entries))

        // Net balance: 320_000 + 120_000 - 20_000 = 420_000
        val net = BalanceCalculator.calculateNetBalancesByCurrency(accounts, entries)
        assertEquals(420_000L, net["INR"])

        // Transfers excluded from income & expense totals
        assertEquals(500_000L, BalanceCalculator.totalIncomeByCurrency(entries)["INR"])
        assertEquals(200_000L, BalanceCalculator.totalExpenseByCurrency(entries)["INR"])
    }

    @Test
    fun balanceCalculator_neverCombinesDifferentCurrencies() {
        val accounts = listOf(
            AccountBalanceInput(1L, "INR", 100_00L, false),
            AccountBalanceInput(2L, "USD", 50_00L, false),
        )
        val net = BalanceCalculator.calculateNetBalancesByCurrency(accounts, emptyList())
        assertEquals(2, net.size)
        assertEquals(100_00L, net["INR"])
        assertEquals(50_00L, net["USD"])
    }

    @Test
    fun transactionValidator_enforcesFinancialRules() {
        val validExpense = TransactionValidator.validate(
            TransactionInput(
                type = TransactionType.EXPENSE,
                amountMinor = 25000L,
                accountId = 1L,
                destinationAccountId = null,
                categoryId = 1L,
                description = "Lunch",
                accountCurrencyCode = "INR",
            ),
        )
        assertTrue(validExpense is ValidationResult.Valid)

        val sameAccountTransfer = TransactionValidator.validate(
            TransactionInput(
                type = TransactionType.TRANSFER,
                amountMinor = 10000L,
                accountId = 1L,
                destinationAccountId = 1L,
                categoryId = null,
                description = "Self transfer",
                accountCurrencyCode = "INR",
                destinationCurrencyCode = "INR",
            ),
        )
        assertTrue(sameAccountTransfer is ValidationResult.Invalid)

        val missingCategory = TransactionValidator.validate(
            TransactionInput(
                type = TransactionType.INCOME,
                amountMinor = 10000L,
                accountId = 1L,
                destinationAccountId = null,
                categoryId = null,
                description = "Bonus",
                accountCurrencyCode = "INR",
            ),
        )
        assertTrue(missingCategory is ValidationResult.Invalid)
    }

    @Test
    fun defaultCategories_containsExpectedSystemDefaults() {
        assertEquals(16, DefaultCategories.expenseCategories.size)
        assertEquals(7, DefaultCategories.incomeCategories.size)
        assertTrue(DefaultCategories.all.all { it.isSystem })
    }
}
