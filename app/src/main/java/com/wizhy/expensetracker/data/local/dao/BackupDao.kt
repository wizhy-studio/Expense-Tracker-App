package com.wizhy.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.local.entity.TransactionTagCrossRef
import com.wizhy.expensetracker.domain.usecase.BackupPayload

@Dao
interface BackupDao {
    @Query("SELECT * FROM accounts")
    suspend fun getAllAccounts(): List<AccountEntity>

    @Query("SELECT * FROM categories")
    suspend fun getAllCategories(): List<CategoryEntity>

    @Query("SELECT * FROM transactions")
    suspend fun getAllTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM tags")
    suspend fun getAllTags(): List<TagEntity>

    @Query("SELECT * FROM transaction_tags")
    suspend fun getAllTransactionTags(): List<TransactionTagCrossRef>

    @Query("SELECT * FROM budgets")
    suspend fun getAllBudgets(): List<BudgetEntity>

    @Query("SELECT * FROM recurring_rules")
    suspend fun getAllRecurringRules(): List<RecurringRuleEntity>

    @Query("DELETE FROM transaction_tags")
    suspend fun clearTransactionTags()

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    @Query("DELETE FROM recurring_rules")
    suspend fun clearRecurringRules()

    @Query("DELETE FROM tags")
    suspend fun clearTags()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(items: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTags(items: List<TagEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactionTags(items: List<TransactionTagCrossRef>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudgets(items: List<BudgetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringRules(items: List<RecurringRuleEntity>)

    @Transaction
    suspend fun replaceAllData(payload: BackupPayload) {
        clearTransactionTags()
        clearTransactions()
        clearBudgets()
        clearRecurringRules()
        clearTags()
        clearCategories()
        clearAccounts()

        insertAccounts(payload.accounts)
        insertCategories(payload.categories)
        insertRecurringRules(payload.recurringRules)
        insertTransactions(payload.transactions)
        insertTags(payload.tags)
        insertTransactionTags(payload.transactionTags)
        insertBudgets(payload.budgets)
    }

    @Transaction
    suspend fun deleteAllUserData() {
        clearTransactionTags()
        clearTransactions()
        clearBudgets()
        clearRecurringRules()
        clearTags()
        clearAccounts()
    }
}
