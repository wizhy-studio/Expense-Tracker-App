package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.AccountDao
import com.wizhy.expensetracker.data.local.dao.TransactionDao
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.calculator.TransactionInput
import com.wizhy.expensetracker.domain.calculator.TransactionValidator
import com.wizhy.expensetracker.domain.calculator.ValidationResult
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao,
) {
    fun observeAll(): Flow<List<TransactionEntity>> = transactionDao.observeAll()

    fun observeByAccount(accountId: Long): Flow<List<TransactionEntity>> =
        transactionDao.observeByAccount(accountId)

    suspend fun getById(id: Long): TransactionEntity? = transactionDao.getById(id)

    suspend fun getTagsForTransaction(transactionId: Long): List<TagEntity> =
        transactionDao.getTagsForTransaction(transactionId)

    suspend fun recordTransaction(
        type: TransactionType,
        amountMinor: Long,
        accountId: Long,
        destinationAccountId: Long? = null,
        categoryId: Long? = null,
        description: String,
        notes: String? = null,
        dateEpochMs: Long = System.currentTimeMillis(),
        tags: List<String> = emptyList(),
        recurringRuleId: Long? = null,
        recurringInstanceKey: String? = null,
    ): Result<Long> {
        val sourceAccount = accountDao.getById(accountId)
            ?: return Result.failure(IllegalArgumentException("Source account not found."))
        val destAccount = destinationAccountId?.let { accountDao.getById(it) }
        if (type == TransactionType.TRANSFER && destAccount == null) {
            return Result.failure(IllegalArgumentException("Destination account not found."))
        }

        val validation = TransactionValidator.validate(
            TransactionInput(
                type = type,
                amountMinor = amountMinor,
                accountId = accountId,
                destinationAccountId = if (type == TransactionType.TRANSFER) destinationAccountId else null,
                categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
                description = description,
                accountCurrencyCode = sourceAccount.currencyCode,
                destinationCurrencyCode = destAccount?.currencyCode,
            ),
        )
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.reason))
        }

        val now = System.currentTimeMillis()
        val entity = TransactionEntity(
            type = type,
            amountMinor = amountMinor,
            currencyCode = sourceAccount.currencyCode,
            accountId = accountId,
            destinationAccountId = if (type == TransactionType.TRANSFER) destinationAccountId else null,
            categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
            description = description.trim(),
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            dateEpochMs = dateEpochMs,
            recurringRuleId = recurringRuleId,
            recurringInstanceKey = recurringInstanceKey,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        val id = transactionDao.insertWithTags(entity, tags)
        return Result.success(id)
    }

    suspend fun updateTransaction(
        existingId: Long,
        type: TransactionType,
        amountMinor: Long,
        accountId: Long,
        destinationAccountId: Long? = null,
        categoryId: Long? = null,
        description: String,
        notes: String? = null,
        dateEpochMs: Long,
        tags: List<String> = emptyList(),
    ): Result<Unit> {
        val existing = transactionDao.getById(existingId)
            ?: return Result.failure(IllegalArgumentException("Transaction not found."))
        val sourceAccount = accountDao.getById(accountId)
            ?: return Result.failure(IllegalArgumentException("Source account not found."))
        val destAccount = destinationAccountId?.let { accountDao.getById(it) }
        if (type == TransactionType.TRANSFER && destAccount == null) {
            return Result.failure(IllegalArgumentException("Destination account not found."))
        }

        val validation = TransactionValidator.validate(
            TransactionInput(
                type = type,
                amountMinor = amountMinor,
                accountId = accountId,
                destinationAccountId = if (type == TransactionType.TRANSFER) destinationAccountId else null,
                categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
                description = description,
                accountCurrencyCode = sourceAccount.currencyCode,
                destinationCurrencyCode = destAccount?.currencyCode,
            ),
        )
        if (validation is ValidationResult.Invalid) {
            return Result.failure(IllegalArgumentException(validation.reason))
        }

        val updated = existing.copy(
            type = type,
            amountMinor = amountMinor,
            currencyCode = sourceAccount.currencyCode,
            accountId = accountId,
            destinationAccountId = if (type == TransactionType.TRANSFER) destinationAccountId else null,
            categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
            description = description.trim(),
            notes = notes?.trim()?.takeIf { it.isNotEmpty() },
            dateEpochMs = dateEpochMs,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        transactionDao.updateWithTags(updated, tags)
        return Result.success(Unit)
    }

    suspend fun deleteTransaction(transactionId: Long): Boolean {
        return transactionDao.deleteById(transactionId) > 0
    }
}
