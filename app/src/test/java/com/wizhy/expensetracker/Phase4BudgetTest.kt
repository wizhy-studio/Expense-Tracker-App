package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.BudgetCalculator
import com.wizhy.expensetracker.domain.calculator.BudgetHealthStatus
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase4BudgetTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private val refDate = LocalDate.of(2026, 11, 28) // Saturday

    private fun epoch(date: LocalDate): Long =
        date.atStartOfDay(zone).plusHours(12).toInstant().toEpochMilli()

    private val categories = mapOf(
        10L to CategoryEntity(10L, "Food & Dining", CategoryType.EXPENSE, "restaurant", 0xFFFF7043, true, 1),
        11L to CategoryEntity(11L, "Transport", CategoryType.EXPENSE, "directions_car", 0xFF42A5F5, true, 4),
    )

    @Test
    fun monthlyOverallBudget_excludesTransfersAndIncome_andTracksThresholds() {
        val budget = BudgetEntity(
            id = 1L,
            name = "Monthly Overall",
            categoryId = null,
            periodType = BudgetPeriodType.MONTHLY,
            amountMinor = 100_000L, // ₹1,000.00
            currencyCode = "INR",
            startDateEpochMs = 0L,
            alertThresholdsCsv = "50,75,90,100",
        )
        val txs = listOf(
            TransactionEntity(1L, TransactionType.EXPENSE, 60_000L, "INR", 1L, null, 10L, "Dinner", null, epoch(refDate), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 20_000L, "INR", 1L, null, 11L, "Cab", null, epoch(refDate.withDayOfMonth(1)), null, null, 0L, 0L),
            // Must be excluded:
            TransactionEntity(3L, TransactionType.INCOME, 500_000L, "INR", 1L, null, 20L, "Salary", null, epoch(refDate), null, null, 0L, 0L),
            TransactionEntity(4L, TransactionType.TRANSFER, 50_000L, "INR", 1L, 2L, null, "Transfer", null, epoch(refDate), null, null, 0L, 0L),
            // Previous month (excluded):
            TransactionEntity(5L, TransactionType.EXPENSE, 90_000L, "INR", 1L, null, 10L, "Old", null, epoch(refDate.minusMonths(1)), null, null, 0L, 0L),
        )

        val progress = BudgetCalculator.evaluateProgress(budget, txs, categories, refDate, zone)
        assertEquals(80_000L, progress.spentMinor)
        assertEquals(20_000L, progress.remainingMinor)
        assertEquals(80, progress.percentageUsed)
        assertEquals(BudgetHealthStatus.WARNING, progress.status)
        assertEquals(listOf(50, 75), progress.triggeredThresholds)
    }

    @Test
    fun categoryWeeklyBudget_detectsOverBudgetStateAcrossWeekBoundary() {
        val budget = BudgetEntity(
            id = 2L,
            name = "Weekly Food",
            categoryId = 10L,
            periodType = BudgetPeriodType.WEEKLY,
            amountMinor = 50_000L, // ₹500.00
            currencyCode = "INR",
            startDateEpochMs = 0L,
            alertThresholdsCsv = "50,75,90,100",
        )
        // Monday of refDate week (2026-11-28 is Saturday -> Monday is 2026-11-23)
        val monday = LocalDate.of(2026, 11, 23)
        val sundayBefore = LocalDate.of(2026, 11, 22)

        val txs = listOf(
            TransactionEntity(1L, TransactionType.EXPENSE, 35_000L, "INR", 1L, null, 10L, "Lunch", null, epoch(monday), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 25_000L, "INR", 1L, null, 10L, "Dinner", null, epoch(refDate), null, null, 0L, 0L),
            // Different category (excluded):
            TransactionEntity(3L, TransactionType.EXPENSE, 40_000L, "INR", 1L, null, 11L, "Fuel", null, epoch(refDate), null, null, 0L, 0L),
            // Prior week (excluded):
            TransactionEntity(4L, TransactionType.EXPENSE, 90_000L, "INR", 1L, null, 10L, "Last week", null, epoch(sundayBefore), null, null, 0L, 0L),
        )

        val progress = BudgetCalculator.evaluateProgress(budget, txs, categories, refDate, zone)
        assertEquals("Food & Dining", progress.categoryName)
        assertEquals(60_000L, progress.spentMinor)
        assertEquals(-10_000L, progress.remainingMinor)
        assertEquals(120, progress.percentageUsed)
        assertEquals(BudgetHealthStatus.EXCEEDED, progress.status)
        assertEquals(listOf(50, 75, 90, 100), progress.triggeredThresholds)
    }

    @Test
    fun customPeriodBudget_respectsExactStartAndEndDates() {
        val start = epoch(LocalDate.of(2026, 11, 10))
        val end = epoch(LocalDate.of(2026, 11, 20))
        val budget = BudgetEntity(
            id = 3L,
            name = "Trip Budget",
            categoryId = null,
            periodType = BudgetPeriodType.CUSTOM,
            amountMinor = 200_000L,
            currencyCode = "INR",
            startDateEpochMs = start,
            endDateEpochMs = end,
        )
        val txs = listOf(
            TransactionEntity(1L, TransactionType.EXPENSE, 50_000L, "INR", 1L, null, 10L, "Hotel", null, epoch(LocalDate.of(2026, 11, 15)), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 80_000L, "INR", 1L, null, 10L, "Before trip", null, epoch(LocalDate.of(2026, 11, 5)), null, null, 0L, 0L),
        )

        val progress = BudgetCalculator.evaluateProgress(budget, txs, categories, refDate, zone)
        assertEquals(50_000L, progress.spentMinor)
        assertEquals(150_000L, progress.remainingMinor)
        assertEquals(25, progress.percentageUsed)
        assertEquals(BudgetHealthStatus.NORMAL, progress.status)
    }
}
