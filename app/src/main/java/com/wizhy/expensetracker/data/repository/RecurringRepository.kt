package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.RecurringDao
import com.wizhy.expensetracker.data.local.dao.TransactionDao
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.domain.calculator.RecurringCalculator
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class RecurringRepository(
    private val recurringDao: RecurringDao,
    private val transactionDao: TransactionDao,
) {
    fun observeAll(): Flow<List<RecurringRuleEntity>> = recurringDao.observeAll()

    suspend fun createRule(
        type: TransactionType,
        amountMinor: Long,
        currencyCode: String,
        accountId: Long,
        destinationAccountId: Long?,
        categoryId: Long?,
        description: String,
        frequency: RecurrenceFrequency,
        startDateEpochMs: Long,
        endDateEpochMs: Long?,
    ): Result<Long> {
        if (amountMinor <= 0L) return Result.failure(IllegalArgumentException("Amount must be positive."))
        if (description.isBlank()) return Result.failure(IllegalArgumentException("Description cannot be empty."))
        val id = recurringDao.insert(
            RecurringRuleEntity(
                type = type,
                amountMinor = amountMinor,
                currencyCode = currencyCode,
                accountId = accountId,
                destinationAccountId = destinationAccountId,
                categoryId = categoryId,
                description = description.trim(),
                frequency = frequency,
                startDateEpochMs = startDateEpochMs,
                endDateEpochMs = endDateEpochMs,
                nextDueDateEpochMs = startDateEpochMs,
                isActive = true,
            ),
        )
        return Result.success(id)
    }

    suspend fun toggleActive(rule: RecurringRuleEntity) {
        recurringDao.update(rule.copy(isActive = !rule.isActive))
    }

    suspend fun deleteRule(id: Long) {
        recurringDao.deleteById(id)
    }

    /**
     * Idempotently materializes all due recurring transactions up to today.
     */
    suspend fun processDueRules(asOfDate: LocalDate = LocalDate.now()): Int {
        val nowMs = System.currentTimeMillis()
        val dueRules = recurringDao.getDueRules(nowMs)
        if (dueRules.isEmpty()) return 0

        val existingKeys = transactionDao.getAllOnce()
            .mapNotNull { it.recurringInstanceKey }
            .toHashSet()

        var generatedCount = 0
        for (rule in dueRules) {
            val plan = RecurringCalculator.planDueOccurrences(
                rule = rule,
                asOfDate = asOfDate,
                existingKeys = existingKeys,
                nowEpochMs = nowMs,
            )
            for (occ in plan.occurrences) {
                runCatching {
                    transactionDao.insert(occ.transaction)
                    existingKeys.add(occ.instanceKey)
                    generatedCount++
                }
            }
            recurringDao.update(
                rule.copy(
                    nextDueDateEpochMs = plan.nextDueDateEpochMs,
                    isActive = plan.shouldRemainActive,
                ),
            )
        }
        return generatedCount
    }
}
