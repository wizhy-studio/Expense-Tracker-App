package com.wizhy.expensetracker.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.wizhy.expensetracker.data.local.dao.AccountDao
import com.wizhy.expensetracker.data.local.dao.BackupDao
import com.wizhy.expensetracker.data.local.dao.BudgetDao
import com.wizhy.expensetracker.data.local.dao.CategoryDao
import com.wizhy.expensetracker.data.local.dao.RecurringDao
import com.wizhy.expensetracker.data.local.dao.TransactionDao
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.RecurringRuleEntity
import com.wizhy.expensetracker.data.local.entity.TagEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.local.entity.TransactionTagCrossRef

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        TagEntity::class,
        TransactionTagCrossRef::class,
        BudgetEntity::class,
        RecurringRuleEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun recurringDao(): RecurringDao
    abstract fun backupDao(): BackupDao

    companion object {
        private const val DB_NAME = "wizhy_expense.db"

        fun create(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME,
            ).build()
        }
    }
}
