package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.BudgetDao
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val budgetDao: BudgetDao,
) {
    fun observeActive(): Flow<List<BudgetEntity>> = budgetDao.observeActive()

    fun observeAll(): Flow<List<BudgetEntity>> = budgetDao.observeAll()

    suspend fun createBudget(
        name: String,
        categoryId: Long?,
        periodType: BudgetPeriodType,
        amountMinor: Long,
        currencyCode: String,
        startDateEpochMs: Long,
        endDateEpochMs: Long?,
        alertThresholdsCsv: String,
    ): Result<Long> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Budget name cannot be empty."))
        }
        if (amountMinor <= 0L) {
            return Result.failure(IllegalArgumentException("Budget amount must be greater than zero."))
        }
        if (periodType == BudgetPeriodType.CUSTOM && (endDateEpochMs == null || endDateEpochMs < startDateEpochMs)) {
            return Result.failure(IllegalArgumentException("Custom budget requires a valid end date on or after start date."))
        }
        val id = budgetDao.insert(
            BudgetEntity(
                name = trimmed,
                categoryId = categoryId,
                periodType = periodType,
                amountMinor = amountMinor,
                currencyCode = currencyCode.uppercase(),
                startDateEpochMs = startDateEpochMs,
                endDateEpochMs = endDateEpochMs,
                alertThresholdsCsv = alertThresholdsCsv.ifBlank { "50,75,90,100" },
                isActive = true,
            ),
        )
        return Result.success(id)
    }

    suspend fun updateBudget(budget: BudgetEntity): Result<Unit> {
        if (budget.name.isBlank()) {
            return Result.failure(IllegalArgumentException("Budget name cannot be empty."))
        }
        if (budget.amountMinor <= 0L) {
            return Result.failure(IllegalArgumentException("Budget amount must be greater than zero."))
        }
        budgetDao.update(budget)
        return Result.success(Unit)
    }

    suspend fun deleteBudget(id: Long) {
        budgetDao.deleteById(id)
    }
}
