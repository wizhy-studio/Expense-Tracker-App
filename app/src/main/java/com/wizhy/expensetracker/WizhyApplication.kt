package com.wizhy.expensetracker

import android.app.Application
import android.content.Context
import com.wizhy.expensetracker.data.local.db.AppDatabase
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    val errorHandler: AppErrorHandler = AppErrorHandler()
}

class WizhyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
