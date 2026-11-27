package com.wizhy.expensetracker.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.StatisticsCalculator
import com.wizhy.expensetracker.domain.calculator.StatisticsSnapshot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class StatisticsViewModel(
    transactionRepository: TransactionRepository,
    categoryRepository: CategoryRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<StatisticsSnapshot> = combine(
        transactionRepository.observeAll(),
        categoryRepository.observeAll(),
        preferencesRepository.preferences,
    ) { transactions, categories, prefs ->
        StatisticsCalculator.compute(
            transactions = transactions,
            categoriesById = categories.associateBy { it.id },
            currencyCode = prefs.defaultCurrencyCode,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatisticsSnapshot(
            currencyCode = "INR",
            weeklyPoints = emptyList(),
            monthlyTrend = emptyList(),
            currentMonthIncomeMinor = 0L,
            currentMonthExpenseMinor = 0L,
            previousMonthExpenseMinor = 0L,
            monthChangePercent = null,
            averageDailyExpenseMinor = 0L,
            highestSpendingCategory = null,
            categoryBreakdown = emptyList(),
            insights = emptyList(),
            hasData = false,
        ),
    )

    class Factory(
        private val transactionRepository: TransactionRepository,
        private val categoryRepository: CategoryRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatisticsViewModel(
                transactionRepository,
                categoryRepository,
                preferencesRepository,
            ) as T
        }
    }
}
