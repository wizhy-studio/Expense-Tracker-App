package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

enum class DashboardPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year"),
    CUSTOM("Custom"),
}

data class DateRange(
    val startEpochMs: Long,
    val endEpochMs: Long,
)

data class CategorySpendingSummary(
    val categoryId: Long,
    val categoryName: String,
    val colorHex: Long,
    val amountMinor: Long,
    val percentage: Int,
)

data class DashboardSummary(
    val periodIncomeByCurrency: Map<String, Long>,
    val periodExpenseByCurrency: Map<String, Long>,
    val categoryBreakdown: List<CategorySpendingSummary>,
    val filteredTransactions: List<TransactionEntity>,
)

object DashboardCalculator {

    fun dateRangeForPeriod(
        period: DashboardPeriod,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
        customStart: LocalDate? = null,
        customEnd: LocalDate? = null,
    ): DateRange {
        val (startDate, endDate) = when (period) {
            DashboardPeriod.WEEK -> {
                val start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                start to today
            }
            DashboardPeriod.MONTH -> {
                val start = today.withDayOfMonth(1)
                val end = today.withDayOfMonth(today.lengthOfMonth())
                start to end
            }
            DashboardPeriod.YEAR -> {
                val start = today.withDayOfYear(1)
                val end = today.withDayOfYear(today.lengthOfYear())
                start to end
            }
            DashboardPeriod.CUSTOM -> {
                val s = customStart ?: today.minusDays(29)
                val e = customEnd ?: today
                if (s.isAfter(e)) e to s else s to e
            }
        }
        val startMs = startDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endMs = endDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L
        return DateRange(startMs, endMs)
    }

    fun summarize(
        transactions: List<TransactionEntity>,
        categories: Map<Long, CategoryEntity>,
        range: DateRange,
        primaryCurrencyCode: String,
    ): DashboardSummary {
        val inRange = transactions.filter { it.dateEpochMs in range.startEpochMs..range.endEpochMs }

        val incomeMap = mutableMapOf<String, Long>()
        val expenseMap = mutableMapOf<String, Long>()
        val categoryTotals = mutableMapOf<Long, Long>()
        var primaryExpenseTotal = 0L

        for (tx in inRange) {
            when (tx.type) {
                TransactionType.INCOME -> {
                    incomeMap[tx.currencyCode] = MoneyCalculator.add(
                        incomeMap[tx.currencyCode] ?: 0L,
                        tx.amountMinor,
                    )
                }
                TransactionType.EXPENSE -> {
                    expenseMap[tx.currencyCode] = MoneyCalculator.add(
                        expenseMap[tx.currencyCode] ?: 0L,
                        tx.amountMinor,
                    )
                    if (tx.currencyCode == primaryCurrencyCode && tx.categoryId != null) {
                        categoryTotals[tx.categoryId] = MoneyCalculator.add(
                            categoryTotals[tx.categoryId] ?: 0L,
                            tx.amountMinor,
                        )
                        primaryExpenseTotal = MoneyCalculator.add(primaryExpenseTotal, tx.amountMinor)
                    }
                }
                TransactionType.TRANSFER -> Unit // Transfers never count as income or expense
            }
        }

        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (catId, amount) ->
                val cat = categories[catId]
                CategorySpendingSummary(
                    categoryId = catId,
                    categoryName = cat?.name ?: "Other",
                    colorHex = cat?.colorHex ?: 0xFF78909C,
                    amountMinor = amount,
                    percentage = MoneyCalculator.percentage(amount, primaryExpenseTotal),
                )
            }

        return DashboardSummary(
            periodIncomeByCurrency = incomeMap,
            periodExpenseByCurrency = expenseMap,
            categoryBreakdown = breakdown,
            filteredTransactions = inRange,
        )
    }

    fun epochToLocalDate(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(epochMs).atZone(zoneId).toLocalDate()
    }
}
