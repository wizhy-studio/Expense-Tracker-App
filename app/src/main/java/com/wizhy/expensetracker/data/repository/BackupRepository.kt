package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.BackupDao
import com.wizhy.expensetracker.domain.usecase.BackupEngine
import com.wizhy.expensetracker.domain.usecase.BackupPayload

class BackupRepository(
    private val backupDao: BackupDao,
) {
    suspend fun createBackupJson(): String {
        val payload = BackupPayload(
            schemaVersion = BackupEngine.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            accounts = backupDao.getAllAccounts(),
            categories = backupDao.getAllCategories(),
            transactions = backupDao.getAllTransactions(),
            tags = backupDao.getAllTags(),
            transactionTags = backupDao.getAllTransactionTags(),
            budgets = backupDao.getAllBudgets(),
            recurringRules = backupDao.getAllRecurringRules(),
        )
        return BackupEngine.serialize(payload)
    }

    suspend fun restoreFromJson(json: String): Result<BackupPayload> {
        val parsed = BackupEngine.deserializeAndValidate(json)
        return parsed.fold(
            onSuccess = { payload ->
                runCatching {
                    backupDao.replaceAllData(payload)
                    payload
                }
            },
            onFailure = { Result.failure(it) },
        )
    }

    suspend fun deleteAllUserData() {
        backupDao.deleteAllUserData()
    }
}
