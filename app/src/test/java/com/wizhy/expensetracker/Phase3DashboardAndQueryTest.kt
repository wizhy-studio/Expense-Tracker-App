package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.calculator.DashboardPeriod
import com.wizhy.expensetracker.domain.calculator.TransactionFilterCriteria
import com.wizhy.expensetracker.domain.calculator.TransactionQueryEngine
import com.wizhy.expensetracker.domain.calculator.TransactionSortOrder
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase3DashboardAndQueryTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private val today = LocalDate.of(2026, 11, 28)

    private fun epoch(date: LocalDate): Long =
        date.atStartOfDay(zone).plusHours(10).toInstant().toEpochMilli()

    private val accounts = mapOf(
        1L to AccountEntity(1L, "HDFC Bank", AccountType.BANK, "INR", 0L, null, "bank", 0xFF2979FF, false, 0L, 0L),
        2L to AccountEntity(2L, "Cash", AccountType.CASH, "INR", 0L, null, "wallet", 0xFF00E676, false, 0L, 0L),
    )

    private val categories = mapOf(
        10L to CategoryEntity(10L, "Food & Dining", CategoryType.EXPENSE, "restaurant", 0xFFFF7043, true, 1),
        11L to CategoryEntity(11L, "Groceries", CategoryType.EXPENSE, "shopping_cart", 0xFF66BB6A, true, 2),
        20L to CategoryEntity(20L, "Salary", CategoryType.INCOME, "payments", 0xFF00E676, true, 1),
    )

    @Test
    fun dashboardSummary_reconcilesIncomeExpenseAndCategoryBreakdown_andExcludesTransfers() {
        val txs = listOf(
            TransactionEntity(1L, TransactionType.INCOME, 100_000L, "INR", 1L, null, 20L, "Monthly Salary", null, epoch(today), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 20_000L, "INR", 1L, null, 10L, "Dinner", null, epoch(today), null, null, 0L, 0L),
            TransactionEntity(3L, TransactionType.EXPENSE, 30_000L, "INR", 2L, null, 11L, "Supermarket", null, epoch(today.minusDays(1)), null, null, 0L, 0L),
            TransactionEntity(4L, TransactionType.TRANSFER, 50_000L, "INR", 1L, 2L, null, "ATM Withdrawal", null, epoch(today), null, null, 0L, 0L),
            // Outside current month
            TransactionEntity(5L, TransactionType.EXPENSE, 99_000L, "INR", 1L, null, 10L, "Last month", null, epoch(today.minusMonths(1)), null, null, 0L, 0L),
        )

        val range = DashboardCalculator.dateRangeForPeriod(DashboardPeriod.MONTH, today = today, zoneId = zone)
        val summary = DashboardCalculator.summarize(txs, categories, range, "INR")

        assertEquals(100_000L, summary.periodIncomeByCurrency["INR"])
        assertEquals(50_000L, summary.periodExpenseByCurrency["INR"])
        assertEquals(4, summary.filteredTransactions.size)
        assertEquals(2, summary.categoryBreakdown.size)
        assertEquals("Groceries", summary.categoryBreakdown[0].categoryName)
        assertEquals(60, summary.categoryBreakdown[0].percentage)
        assertEquals("Food & Dining", summary.categoryBreakdown[1].categoryName)
        assertEquals(40, summary.categoryBreakdown[1].percentage)
    }

    @Test
    fun transactionQueryEngine_filtersSortsAndGroupsByTodayYesterday() {
        val txs = listOf(
            TransactionEntity(1L, TransactionType.EXPENSE, 15_000L, "INR", 1L, null, 10L, "Coffee", "with team", epoch(today), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 45_000L, "INR", 2L, null, 11L, "Vegetables", null, epoch(today.minusDays(1)), null, null, 0L, 0L),
            TransactionEntity(3L, TransactionType.INCOME, 90_000L, "INR", 1L, null, 20L, "Bonus", null, epoch(today.minusDays(5)), null, null, 0L, 0L),
        )

        val searched = TransactionQueryEngine.filterAndSort(
            transactions = txs,
            criteria = TransactionFilterCriteria(query = "team"),
            accounts = accounts,
            categories = categories,
        )
        assertEquals(1, searched.size)
        assertEquals(1L, searched[0].id)

        val sortedByAmountDesc = TransactionQueryEngine.filterAndSort(
            transactions = txs,
            criteria = TransactionFilterCriteria(sortOrder = TransactionSortOrder.AMOUNT_DESC),
            accounts = accounts,
            categories = categories,
        )
        assertEquals(listOf(3L, 2L, 1L), sortedByAmountDesc.map { it.id })

        val grouped = TransactionQueryEngine.groupByDate(txs, today = today, zoneId = zone)
        assertEquals(listOf("Today", "Yesterday", "23 Nov 2026"), grouped.map { it.header })
    }
}
