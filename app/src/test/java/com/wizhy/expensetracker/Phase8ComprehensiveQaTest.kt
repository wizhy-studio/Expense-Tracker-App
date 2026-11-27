package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.AccountBalanceInput
import com.wizhy.expensetracker.domain.calculator.BalanceCalculator
import com.wizhy.expensetracker.domain.calculator.BalanceLedgerEntry
import com.wizhy.expensetracker.domain.calculator.BudgetCalculator
import com.wizhy.expensetracker.domain.calculator.BudgetHealthStatus
import com.wizhy.expensetracker.domain.calculator.RecurringCalculator
import com.wizhy.expensetracker.domain.calculator.TransactionFilterCriteria
import com.wizhy.expensetracker.domain.calculator.TransactionQueryEngine
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase8ComprehensiveQaTest {

    private val zone = ZoneId.of("Asia/Kolkata")

    @Test
    fun editAndDeleteTransactionSimulation_recalculatesAccountBalancesAccurately() {
        val accounts = listOf(
            AccountBalanceInput(1L, "INR", 100_000L, false),
            AccountBalanceInput(2L, "INR", 50_000L, false),
        )
        val initialEntries = listOf(
            BalanceLedgerEntry(TransactionType.EXPENSE, 20_000L, 1L, null, "INR"),
            BalanceLedgerEntry(TransactionType.TRANSFER, 30_000L, 1L, 2L, "INR"),
        )
        val initialNet = BalanceCalculator.calculateNetBalancesByCurrency(accounts, initialEntries)
        // 100k - 20k - 30k = 50k; 50k + 30k = 80k -> net = 130k
        assertEquals(130_000L, initialNet["INR"])
        assertEquals(50_000L, BalanceCalculator.calculateAccountBalance(1L, 100_000L, initialEntries))
        assertEquals(80_000L, BalanceCalculator.calculateAccountBalance(2L, 50_000L, initialEntries))

        // Simulate editing expense from 20_000 to 10_000
        val editedEntries = listOf(
            BalanceLedgerEntry(TransactionType.EXPENSE, 10_000L, 1L, null, "INR"),
            BalanceLedgerEntry(TransactionType.TRANSFER, 30_000L, 1L, 2L, "INR"),
        )
        assertEquals(60_000L, BalanceCalculator.calculateAccountBalance(1L, 100_000L, editedEntries))
        assertEquals(140_000L, BalanceCalculator.calculateNetBalancesByCurrency(accounts, editedEntries)["INR"])

        // Simulate deleting the transfer
        val afterDelete = listOf(
            BalanceLedgerEntry(TransactionType.EXPENSE, 10_000L, 1L, null, "INR"),
        )
        assertEquals(90_000L, BalanceCalculator.calculateAccountBalance(1L, 100_000L, afterDelete))
        assertEquals(50_000L, BalanceCalculator.calculateAccountBalance(2L, 50_000L, afterDelete))
    }

    @Test
    fun transactionQueryEngine_searchesByTagsCaseInsensitively() {
        val accounts = mapOf(1L to AccountEntity(1L, "Bank", AccountType.BANK, "INR", 0L, null, "bank", 0L, false, 0L, 0L))
        val categories = mapOf(10L to CategoryEntity(10L, "Travel", CategoryType.EXPENSE, "flight", 0L, true, 1))
        val tx = TransactionEntity(99L, TransactionType.EXPENSE, 45_000L, "INR", 1L, null, 10L, "Flight", null, 1000L, null, null, 0L, 0L)

        val res = TransactionQueryEngine.filterAndSort(
            transactions = listOf(tx),
            criteria = TransactionFilterCriteria(query = "REIMBURSABLE"),
            accounts = accounts,
            categories = categories,
            tagsByTransactionId = mapOf(99L to listOf("work", "reimbursable")),
        )
        assertEquals(1, res.size)
        assertEquals(99L, res[0].id)
    }

    @Test
    fun budgetThresholdExactBoundaries_triggerCorrectStatuses() {
        val ref = LocalDate.of(2026, 11, 15)
        val ts = ref.atStartOfDay(zone).plusHours(10).toInstant().toEpochMilli()
        val budget = BudgetEntity(1L, "Test", null, BudgetPeriodType.MONTHLY, 100_000L, "INR", 0L, null, "50,75,90,100", true)

        val at50 = BudgetCalculator.evaluateProgress(
            budget,
            listOf(TransactionEntity(1L, TransactionType.EXPENSE, 50_000L, "INR", 1L, null, 10L, "A", null, ts, null, null, 0L, 0L)),
            emptyMap(),
            ref,
            zone,
        )
        assertEquals(BudgetHealthStatus.WARNING, at50.status)
        assertEquals(listOf(50), at50.triggeredThresholds)

        val at100 = BudgetCalculator.evaluateProgress(
            budget,
            listOf(TransactionEntity(1L, TransactionType.EXPENSE, 100_000L, "INR", 1L, null, 10L, "A", null, ts, null, null, 0L, 0L)),
            emptyMap(),
            ref,
            zone,
        )
        assertEquals(BudgetHealthStatus.EXCEEDED, at100.status)
        assertEquals(listOf(50, 75, 90, 100), at100.triggeredThresholds)
    }

    @Test
    fun recurringMonthly_handlesMonthEndAndRespectsEndDate() {
        val jan31 = LocalDate.of(2026, 1, 31)
        val feb28 = RecurringCalculator.nextDate(jan31, RecurrenceFrequency.MONTHLY)
        assertEquals(LocalDate.of(2026, 2, 28), feb28)

        val startMs = LocalDate.of(2026, 11, 1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = LocalDate.of(2026, 11, 2).atStartOfDay(zone).toInstant().toEpochMilli()
        val rule = RecurringRuleEntity(
            id = 7L,
            type = TransactionType.EXPENSE,
            amountMinor = 5_000L,
            currencyCode = "INR",
            accountId = 1L,
            categoryId = 10L,
            description = "Limited",
            frequency = RecurrenceFrequency.DAILY,
            startDateEpochMs = startMs,
            endDateEpochMs = endMs,
            nextDueDateEpochMs = startMs,
            isActive = true,
        )
        val plan = RecurringCalculator.planDueOccurrences(rule, LocalDate.of(2026, 11, 5), emptySet(), zone)
        assertEquals(2, plan.occurrences.size)
        assertTrue(!plan.shouldRemainActive)
    }

    @Test
    fun moneyCalculator_handlesLargeAmountsSafely() {
        val max = MoneyCalculator.MAX_AMOUNT_MINOR
        val formatted = MoneyCalculator.format(max, "INR")
        assertEquals("₹9,999,999,999.99", formatted)
        assertEquals(max, MoneyCalculator.parseToMinorUnits("9,999,999,999.99", "INR"))
        assertEquals(null, MoneyCalculator.parseToMinorUnits("10,000,000,000.00", "INR"))
    }
}
