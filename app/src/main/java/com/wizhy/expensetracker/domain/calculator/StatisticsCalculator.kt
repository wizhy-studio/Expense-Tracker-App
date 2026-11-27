package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class DailySpendingPoint(
    val date: LocalDate,
    val label: String,
    val expenseMinor: Long,
)

data class MonthlyFlowPoint(
    val yearMonth: YearMonth,
    val label: String,
    val incomeMinor: Long,
    val expenseMinor: Long,
)

data class InsightItem(
    val title: String,
    val detail: String,
    val isPositive: Boolean,
)

data class StatisticsSnapshot(
    val currencyCode: String,
    val weeklyPoints: List<DailySpendingPoint>,
    val monthlyTrend: List<MonthlyFlowPoint>,
    val currentMonthIncomeMinor: Long,
    val currentMonthExpenseMinor: Long,
    val previousMonthExpenseMinor: Long,
    val monthChangePercent: Int?,
    val averageDailyExpenseMinor: Long,
    val highestSpendingCategory: CategorySpendingSummary?,
    val categoryBreakdown: List<CategorySpendingSummary>,
    val insights: List<InsightItem>,
    val hasData: Boolean,
)

object StatisticsCalculator {

    fun compute(
        transactions: List<TransactionEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        currencyCode: String,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): StatisticsSnapshot {
        val currencyTxs = transactions.filter {
            it.currencyCode == currencyCode && it.type != TransactionType.TRANSFER
        }
        if (currencyTxs.isEmpty()) {
            return StatisticsSnapshot(
                currencyCode = currencyCode,
                weeklyPoints = emptyList(),
                monthlyTrend = emptyList(),
                currentMonthIncomeMinor = 0L,
                currentMonthExpenseMinor = 0L,
                previousMonthExpenseMinor = 0L,
                monthChangePercent = null,
                averageDailyExpenseMinor = 0L,
                highestSpendingCategory = null,
                categoryBreakdown = emptyList(),
                insights = emptyList(),
                hasData = false,
            )
        }

        // 1. Weekly daily spending (Mon..Sun of current week)
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weeklyPoints = (0L..6L).map { offset ->
            val day = monday.plusDays(offset)
            val dayTotal = currencyTxs
                .filter {
                    it.type == TransactionType.EXPENSE &&
                        DashboardCalculator.epochToLocalDate(it.dateEpochMs, zoneId) == day
                }
                .fold(0L) { acc, tx -> MoneyCalculator.add(acc, tx.amountMinor) }
            DailySpendingPoint(
                date = day,
                label = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US),
                expenseMinor = dayTotal,
            )
        }

        // 2. Last 6 months income vs expense
        val currentYm = YearMonth.from(today)
        val monthlyTrend = (5L downTo 0L).map { monthsAgo ->
            val ym = currentYm.minusMonths(monthsAgo)
            var inc = 0L
            var exp = 0L
            for (tx in currencyTxs) {
                val txYm = YearMonth.from(DashboardCalculator.epochToLocalDate(tx.dateEpochMs, zoneId))
                if (txYm == ym) {
                    if (tx.type == TransactionType.INCOME) inc = MoneyCalculator.add(inc, tx.amountMinor)
                    if (tx.type == TransactionType.EXPENSE) exp = MoneyCalculator.add(exp, tx.amountMinor)
                }
            }
            MonthlyFlowPoint(
                yearMonth = ym,
                label = ym.month.getDisplayName(TextStyle.SHORT, Locale.US),
                incomeMinor = inc,
                expenseMinor = exp,
            )
        }

        val currentMonthFlow = monthlyTrend.last()
        val prevMonthFlow = monthlyTrend[monthlyTrend.size - 2]

        val monthChangePercent = if (prevMonthFlow.expenseMinor > 0L) {
            val delta = currentMonthFlow.expenseMinor - prevMonthFlow.expenseMinor
            ((delta * 100L) / prevMonthFlow.expenseMinor).toInt()
        } else {
            null
        }

        val elapsedDays = today.dayOfMonth.coerceAtLeast(1)
        val avgDaily = currentMonthFlow.expenseMinor / elapsedDays

        // 3. Category breakdown for current month
        val monthRange = DashboardCalculator.dateRangeForPeriod(DashboardPeriod.MONTH, today, zoneId)
        val monthSummary = DashboardCalculator.summarize(currencyTxs, categoriesById, monthRange, currencyCode)
        val highestCat = monthSummary.categoryBreakdown.firstOrNull()

        // 4. Local rule-based insights
        val insights = buildInsights(
            currencyCode = currencyCode,
            currentMonthExpense = currentMonthFlow.expenseMinor,
            prevMonthExpense = prevMonthFlow.expenseMinor,
            monthChangePercent = monthChangePercent,
            avgDaily = avgDaily,
            highestCategory = highestCat,
            currencyTxs = currencyTxs,
            categoriesById = categoriesById,
            currentYm = currentYm,
            zoneId = zoneId,
        )

        return StatisticsSnapshot(
            currencyCode = currencyCode,
            weeklyPoints = weeklyPoints,
            monthlyTrend = monthlyTrend,
            currentMonthIncomeMinor = currentMonthFlow.incomeMinor,
            currentMonthExpenseMinor = currentMonthFlow.expenseMinor,
            previousMonthExpenseMinor = prevMonthFlow.expenseMinor,
            monthChangePercent = monthChangePercent,
            averageDailyExpenseMinor = avgDaily,
            highestSpendingCategory = highestCat,
            categoryBreakdown = monthSummary.categoryBreakdown,
            insights = insights,
            hasData = true,
        )
    }

    private fun buildInsights(
        currencyCode: String,
        currentMonthExpense: Long,
        prevMonthExpense: Long,
        monthChangePercent: Int?,
        avgDaily: Long,
        highestCategory: CategorySpendingSummary?,
        currencyTxs: List<TransactionEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        currentYm: YearMonth,
        zoneId: ZoneId,
    ): List<InsightItem> {
        val list = mutableListOf<InsightItem>()

        if (highestCategory != null) {
            list.add(
                InsightItem(
                    title = "Top Spending Category",
                    detail = "${highestCategory.categoryName} accounts for ${highestCategory.percentage}% (${MoneyCalculator.format(highestCategory.amountMinor, currencyCode)}) of this month's expenses.",
                    isPositive = false,
                ),
            )
        }

        if (monthChangePercent != null && prevMonthExpense > 0L) {
            if (monthChangePercent > 0) {
                list.add(
                    InsightItem(
                        title = "Monthly Spending Up",
                        detail = "Expenses this month are $monthChangePercent% higher than last month (${MoneyCalculator.format(prevMonthExpense, currencyCode)}).",
                        isPositive = false,
                    ),
                )
            } else if (monthChangePercent < 0) {
                list.add(
                    InsightItem(
                        title = "Monthly Spending Down",
                        detail = "Expenses this month are ${-monthChangePercent}% lower than last month (${MoneyCalculator.format(prevMonthExpense, currencyCode)}).",
                        isPositive = true,
                    ),
                )
            }
        }

        if (currentMonthExpense > 0L) {
            list.add(
                InsightItem(
                    title = "Average Daily Expense",
                    detail = "You have spent an average of ${MoneyCalculator.format(avgDaily, currencyCode)} per day so far this month.",
                    isPositive = true,
                ),
            )
        }

        // Category with biggest month-over-month increase
        val prevYm = currentYm.minusMonths(1)
        val currByCat = mutableMapOf<Long, Long>()
        val prevByCat = mutableMapOf<Long, Long>()
        for (tx in currencyTxs) {
            if (tx.type != TransactionType.EXPENSE || tx.categoryId == null) continue
            val ym = YearMonth.from(DashboardCalculator.epochToLocalDate(tx.dateEpochMs, zoneId))
            if (ym == currentYm) {
                currByCat[tx.categoryId] = MoneyCalculator.add(currByCat[tx.categoryId] ?: 0L, tx.amountMinor)
            } else if (ym == prevYm) {
                prevByCat[tx.categoryId] = MoneyCalculator.add(prevByCat[tx.categoryId] ?: 0L, tx.amountMinor)
            }
        }
        val biggestJump = currByCat.entries
            .mapNotNull { (catId, currAmt) ->
                val prevAmt = prevByCat[catId] ?: 0L
                val delta = currAmt - prevAmt
                if (prevAmt > 0L && delta > 0L) catId to delta else null
            }
            .maxByOrNull { it.second }

        if (biggestJump != null) {
            val catName = categoriesById[biggestJump.first]?.name ?: "Other"
            list.add(
                InsightItem(
                    title = "Category Increase",
                    detail = "$catName spending increased by ${MoneyCalculator.format(biggestJump.second, currencyCode)} compared to last month.",
                    isPositive = false,
                ),
            )
        }

        return list
    }
}
