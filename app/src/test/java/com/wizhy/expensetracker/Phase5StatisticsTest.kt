package com.wizhy.expensetracker

import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.StatisticsCalculator
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class Phase5StatisticsTest {

    private val zone = ZoneId.of("Asia/Kolkata")
    private val today = LocalDate.of(2026, 11, 20) // Friday

    private fun epoch(date: LocalDate): Long =
        date.atStartOfDay(zone).plusHours(11).toInstant().toEpochMilli()

    private val categories = mapOf(
        10L to CategoryEntity(10L, "Food & Dining", CategoryType.EXPENSE, "restaurant", 0xFFFF7043, true, 1),
        11L to CategoryEntity(11L, "Transport", CategoryType.EXPENSE, "directions_car", 0xFF42A5F5, true, 4),
        20L to CategoryEntity(20L, "Salary", CategoryType.INCOME, "payments", 0xFF00E676, true, 1),
    )

    @Test
    fun statisticsCalculator_handlesEmptyTransactions() {
        val snapshot = StatisticsCalculator.compute(emptyList(), categories, "INR", today, zone)
        assertFalse(snapshot.hasData)
        assertTrue(snapshot.weeklyPoints.isEmpty())
        assertTrue(snapshot.insights.isEmpty())
    }

    @Test
    fun statisticsCalculator_computesWeeklyMonthlyAveragesAndInsightsAccurately() {
        val txs = listOf(
            // Current month (Nov 2026)
            TransactionEntity(1L, TransactionType.INCOME, 500_000L, "INR", 1L, null, 20L, "Salary", null, epoch(LocalDate.of(2026, 11, 1)), null, null, 0L, 0L),
            TransactionEntity(2L, TransactionType.EXPENSE, 120_000L, "INR", 1L, null, 10L, "Food", null, epoch(today), null, null, 0L, 0L),
            TransactionEntity(3L, TransactionType.EXPENSE, 80_000L, "INR", 1L, null, 11L, "Cab", null, epoch(today.minusDays(1)), null, null, 0L, 0L),
            // Transfer must be excluded
            TransactionEntity(4L, TransactionType.TRANSFER, 300_000L, "INR", 1L, 2L, null, "Transfer", null, epoch(today), null, null, 0L, 0L),
            // Previous month (Oct 2026): total 100_000 -> Nov is 200_000 (+100%)
            TransactionEntity(5L, TransactionType.EXPENSE, 100_000L, "INR", 1L, null, 10L, "Oct Food", null, epoch(LocalDate.of(2026, 10, 15)), null, null, 0L, 0L),
        )

        val snapshot = StatisticsCalculator.compute(txs, categories, "INR", today, zone)
        assertTrue(snapshot.hasData)
        assertEquals(7, snapshot.weeklyPoints.size)
        assertEquals(6, snapshot.monthlyTrend.size)

        // Current month totals
        assertEquals(500_000L, snapshot.currentMonthIncomeMinor)
        assertEquals(200_000L, snapshot.currentMonthExpenseMinor)
        assertEquals(100_000L, snapshot.previousMonthExpenseMinor)
        assertEquals(100, snapshot.monthChangePercent) // +100%

        // Average daily over 20 elapsed days: 200_000 / 20 = 10_000
        assertEquals(10_000L, snapshot.averageDailyExpenseMinor)

        // Highest category: Food & Dining (120_000 = 60%)
        assertEquals("Food & Dining", snapshot.highestSpendingCategory?.categoryName)
        assertEquals(60, snapshot.highestSpendingCategory?.percentage)

        // Weekly points check: Friday (today) = 120_000, Thursday = 80_000
        val friPoint = snapshot.weeklyPoints.first { it.date == today }
        val thuPoint = snapshot.weeklyPoints.first { it.date == today.minusDays(1) }
        assertEquals(120_000L, friPoint.expenseMinor)
        assertEquals(80_000L, thuPoint.expenseMinor)

        // Insights generated
        assertTrue(snapshot.insights.any { it.title == "Top Spending Category" })
        assertTrue(snapshot.insights.any { it.title == "Monthly Spending Up" })
        assertTrue(snapshot.insights.any { it.title == "Average Daily Expense" })
        assertTrue(snapshot.insights.any { it.title == "Category Increase" })
    }
}
