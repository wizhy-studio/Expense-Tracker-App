package com.wizhy.expensetracker

import android.app.Application
import android.content.Context
import com.wizhy.expensetracker.data.local.db.AppDatabase
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.BackupRepository
import com.wizhy.expensetracker.data.repository.BudgetRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.RecurringRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppErrorHandler {
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun reportError(message: String) {
        _errorMessage.value = message
    }

    fun clearError() {
        _errorMessage.value = null
    }
}

class AppContainer(context: Context) {
    val database: AppDatabase by lazy { AppDatabase.create(context) }
    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }
    val accountRepository: AccountRepository by lazy {
        AccountRepository(database.accountDao(), database.transactionDao())
    }
    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }
    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database.transactionDao(), database.accountDao())
    }
    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(database.budgetDao())
    }
    val recurringRepository: RecurringRepository by lazy {
        RecurringRepository(database.recurringDao(), database.transactionDao())
    }
    val backupRepository: BackupRepository by lazy {
        BackupRepository(database.backupDao())
    }
    val errorHandler: AppErrorHandler = AppErrorHandler()
}

class WizhyApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            runCatching {
                container.categoryRepository.ensureDefaultCategoriesSeeded()
                container.recurringRepository.processDueRules()
            }.onFailure {
                container.errorHandler.reportError("Failed to initialize application data.")
            }
        }
    }
}
