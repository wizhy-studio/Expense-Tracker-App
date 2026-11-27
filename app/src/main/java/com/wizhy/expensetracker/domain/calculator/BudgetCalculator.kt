package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

enum class BudgetHealthStatus {
    NORMAL,
    WARNING,
    EXCEEDED,
}

data class BudgetProgress(
    val budget: BudgetEntity,
    val categoryName: String,
    val spentMinor: Long,
    val remainingMinor: Long,
    val percentageUsed: Int,
    val status: BudgetHealthStatus,
    val triggeredThresholds: List<Int>,
    val periodStartEpochMs: Long,
    val periodEndEpochMs: Long,
)

object BudgetCalculator {

    fun parseThresholds(csv: String): List<Int> {
        return csv.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..200 }
            .distinct()
            .sorted()
    }

    fun periodRangeForBudget(
        budget: BudgetEntity,
        referenceDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): DateRange {
        return when (budget.periodType) {
            BudgetPeriodType.WEEKLY -> {
                val start = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val end = start.plusDays(6)
                DateRange(
                    start.atStartOfDay(zoneId).toInstant().toEpochMilli(),
                    end.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L,
                )
            }
            BudgetPeriodType.MONTHLY -> {
                val start = referenceDate.withDayOfMonth(1)
                val end = referenceDate.withDayOfMonth(referenceDate.lengthOfMonth())
                DateRange(
                    start.atStartOfDay(zoneId).toInstant().toEpochMilli(),
                    end.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L,
                )
            }
            BudgetPeriodType.CUSTOM -> {
                val startMs = budget.startDateEpochMs
                val endMs = budget.endDateEpochMs ?: Long.MAX_VALUE
                DateRange(startMs, endMs)
            }
        }
    }

    /**
     * Evaluates spending progress for a budget over the given date range.
     * Strictly includes only EXPENSE transactions matching the budget's currency
     * (and category, if categoryId != null). INCOME and TRANSFER are excluded.
     */
    fun evaluateProgress(
        budget: BudgetEntity,
        transactions: List<TransactionEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        referenceDate: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): BudgetProgress {
        val range = periodRangeForBudget(budget, referenceDate, zoneId)
        return evaluateProgressForRange(budget, transactions, categoriesById, range)
    }

    fun evaluateProgressForRange(
        budget: BudgetEntity,
        transactions: List<TransactionEntity>,
        categoriesById: Map<Long, CategoryEntity>,
        range: DateRange,
    ): BudgetProgress {
        var spent = 0L
        for (tx in transactions) {
            if (tx.type != TransactionType.EXPENSE) continue
            if (tx.currencyCode != budget.currencyCode) continue
            if (tx.dateEpochMs !in range.startEpochMs..range.endEpochMs) continue
            if (budget.categoryId != null && tx.categoryId != budget.categoryId) continue
            spent = MoneyCalculator.add(spent, tx.amountMinor)
        }

        val remaining = MoneyCalculator.subtract(budget.amountMinor, spent)
        val percentage = MoneyCalculator.percentage(spent, budget.amountMinor)
        val thresholds = parseThresholds(budget.alertThresholdsCsv)
        val triggered = thresholds.filter { percentage >= it }

        val status = when {
            spent > budget.amountMinor || percentage >= 100 -> BudgetHealthStatus.EXCEEDED
            triggered.isNotEmpty() -> BudgetHealthStatus.WARNING
            else -> BudgetHealthStatus.NORMAL
        }

        val catName = budget.categoryId?.let { categoriesById[it]?.name } ?: "Overall Budget"

        return BudgetProgress(
            budget = budget,
            categoryName = catName,
            spentMinor = spent,
            remainingMinor = remaining,
            percentageUsed = percentage,
            status = status,
            triggeredThresholds = triggered,
            periodStartEpochMs = range.startEpochMs,
            periodEndEpochMs = range.endEpochMs,
        )
    }
}
