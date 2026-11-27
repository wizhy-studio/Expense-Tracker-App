package com.wizhy.expensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.local.entity.TransactionTagCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY dateEpochMs DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE accountId = :accountId OR destinationAccountId = :accountId
        ORDER BY dateEpochMs DESC, id DESC
        """,
    )
    fun observeByAccount(accountId: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT * FROM transactions ORDER BY dateEpochMs DESC, id DESC")
    suspend fun getAllOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTransactionTagCrossRef(crossRef: TransactionTagCrossRef)

    @Query("DELETE FROM transaction_tags WHERE transactionId = :transactionId")
    suspend fun clearTagsForTransaction(transactionId: Long)

    @Query(
        """
        SELECT t.* FROM tags t
        INNER JOIN transaction_tags tt ON t.id = tt.tagId
        WHERE tt.transactionId = :transactionId
        ORDER BY t.name ASC
        """,
    )
    suspend fun getTagsForTransaction(transactionId: Long): List<TagEntity>

    @Transaction
    suspend fun insertWithTags(transaction: TransactionEntity, tagNames: List<String>): Long {
        val id = insert(transaction)
        replaceTagsInternal(id, tagNames)
        return id
    }

    @Transaction
    suspend fun updateWithTags(transaction: TransactionEntity, tagNames: List<String>) {
        update(transaction)
        replaceTagsInternal(transaction.id, tagNames)
    }

    private suspend fun replaceTagsInternal(transactionId: Long, tagNames: List<String>) {
        clearTagsForTransaction(transactionId)
        val normalized = tagNames.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
        for (name in normalized) {
            val existing = getTagByName(name)
            val tagId = existing?.id ?: insertTag(TagEntity(name = name))
            val resolvedId = if (tagId > 0L) tagId else (getTagByName(name)?.id ?: continue)
            insertTransactionTagCrossRef(TransactionTagCrossRef(transactionId, resolvedId))
        }
    }
}
