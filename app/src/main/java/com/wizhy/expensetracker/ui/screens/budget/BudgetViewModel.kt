package com.wizhy.expensetracker.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.BudgetEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.BudgetRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.BudgetCalculator
import com.wizhy.expensetracker.domain.calculator.BudgetProgress
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class BudgetUiState(
    val primaryCurrencyCode: String = "INR",
    val activeBudgets: List<BudgetProgress> = emptyList(),
    val previousPeriodHistory: List<BudgetProgress> = emptyList(),
    val expenseCategories: List<CategoryEntity> = emptyList(),
    val errorMessage: String? = null,
)

class BudgetViewModel(
    private val budgetRepository: BudgetRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val errorFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BudgetUiState> = combine(
        budgetRepository.observeAll(),
        categoryRepository.observeByType(CategoryType.EXPENSE),
        transactionRepository.observeAll(),
        preferencesRepository.preferences,
        errorFlow,
    ) { budgets, expenseCategories, transactions, prefs, error ->
        val categoriesMap = expenseCategories.associateBy { it.id }
        val today = LocalDate.now()

        val activeProgress = budgets
            .filter { it.isActive }
            .map { budget ->
                BudgetCalculator.evaluateProgress(
                    budget = budget,
                    transactions = transactions,
                    categoriesById = categoriesMap,
                    referenceDate = today,
                )
            }

        val historyProgress = budgets
            .filter { it.periodType != BudgetPeriodType.CUSTOM || !it.isActive }
            .map { budget ->
                val prevRef = when (budget.periodType) {
                    BudgetPeriodType.WEEKLY -> today.minusWeeks(1)
                    BudgetPeriodType.MONTHLY -> today.minusMonths(1)
                    BudgetPeriodType.CUSTOM -> today
                }
                BudgetCalculator.evaluateProgress(
                    budget = budget,
                    transactions = transactions,
                    categoriesById = categoriesMap,
                    referenceDate = prevRef,
                )
            }

        BudgetUiState(
            primaryCurrencyCode = prefs.defaultCurrencyCode,
            activeBudgets = activeProgress,
            previousPeriodHistory = historyProgress,
            expenseCategories = expenseCategories,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BudgetUiState(),
    )

    fun createBudget(
        name: String,
        categoryId: Long?,
        periodType: BudgetPeriodType,
        amountInput: String,
        currencyCode: String,
        startEpochMs: Long,
        endEpochMs: Long?,
        thresholdsCsv: String,
    ) {
        val amountMinor = MoneyCalculator.parseToMinorUnits(amountInput, currencyCode)
        if (amountMinor == null) {
            errorFlow.value = "Enter a valid positive budget amount."
            return
        }
        viewModelScope.launch {
            budgetRepository.createBudget(
                name = name,
                categoryId = categoryId,
                periodType = periodType,
                amountMinor = amountMinor,
                currencyCode = currencyCode,
                startDateEpochMs = startEpochMs,
                endDateEpochMs = endEpochMs,
                alertThresholdsCsv = thresholdsCsv,
            ).onSuccess {
                errorFlow.value = null
            }.onFailure { err ->
                errorFlow.value = err.message ?: "Unable to save budget."
            }
        }
    }

    fun updateBudget(budget: BudgetEntity, newAmountInput: String, newThresholdsCsv: String) {
        val amountMinor = MoneyCalculator.parseToMinorUnits(newAmountInput, budget.currencyCode)
        if (amountMinor == null) {
            errorFlow.value = "Enter a valid positive budget amount."
            return
        }
        viewModelScope.launch {
            budgetRepository.updateBudget(
                budget.copy(
                    amountMinor = amountMinor,
                    alertThresholdsCsv = newThresholdsCsv.ifBlank { "50,75,90,100" },
                ),
            ).onFailure { err ->
                errorFlow.value = err.message ?: "Unable to update budget."
            }
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(id)
        }
    }

    fun clearError() {
        errorFlow.value = null
    }

    class Factory(
        private val budgetRepository: BudgetRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BudgetViewModel(
                budgetRepository,
                categoryRepository,
                transactionRepository,
                preferencesRepository,
            ) as T
        }
    }
}
