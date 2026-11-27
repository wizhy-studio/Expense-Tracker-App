package com.wizhy.expensetracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.AccountWithBalance
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.CategorySpendingSummary
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.calculator.DashboardPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class DashboardUiState(
    val primaryCurrencyCode: String = "INR",
    val selectedPeriod: DashboardPeriod = DashboardPeriod.MONTH,
    val customStartDate: LocalDate = LocalDate.now().minusDays(29),
    val customEndDate: LocalDate = LocalDate.now(),
    val netBalanceByCurrency: Map<String, Long> = emptyMap(),
    val periodIncomeByCurrency: Map<String, Long> = emptyMap(),
    val periodExpenseByCurrency: Map<String, Long> = emptyMap(),
    val accounts: List<AccountWithBalance> = emptyList(),
    val accountsById: Map<Long, AccountEntity> = emptyMap(),
    val categoriesById: Map<Long, CategoryEntity> = emptyMap(),
    val categoryBreakdown: List<CategorySpendingSummary> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val hasAnyTransactions: Boolean = false,
)

class DashboardViewModel(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(DashboardPeriod.MONTH)
    private val customStartDate = MutableStateFlow(LocalDate.now().minusDays(29))
    private val customEndDate = MutableStateFlow(LocalDate.now())

    private val periodConfig = combine(selectedPeriod, customStartDate, customEndDate) { p, s, e ->
        Triple(p, s, e)
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        preferencesRepository.preferences,
        accountRepository.observeAccountsWithBalances(includeArchived = false),
        accountRepository.observeNetBalancesByCurrency(),
        categoryRepository.observeAll(),
        transactionRepository.observeAll(),
        periodConfig,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val prefs = values[0] as com.wizhy.expensetracker.data.preferences.UserPreferences
        @Suppress("UNCHECKED_CAST")
        val accounts = values[1] as List<AccountWithBalance>
        @Suppress("UNCHECKED_CAST")
        val netBalances = values[2] as Map<String, Long>
        @Suppress("UNCHECKED_CAST")
        val categories = values[3] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val transactions = values[4] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val periodTriple = values[5] as Triple<DashboardPeriod, LocalDate, LocalDate>
        val (period, start, end) = periodTriple

        val categoriesMap = categories.associateBy { it.id }
        val accountsMap = accounts.associate { it.account.id to it.account }
        val range = DashboardCalculator.dateRangeForPeriod(
            period = period,
            customStart = start,
            customEnd = end,
        )
        val summary = DashboardCalculator.summarize(
            transactions = transactions,
            categories = categoriesMap,
            range = range,
            primaryCurrencyCode = prefs.defaultCurrencyCode,
        )

        DashboardUiState(
            primaryCurrencyCode = prefs.defaultCurrencyCode,
            selectedPeriod = period,
            customStartDate = start,
            customEndDate = end,
            netBalanceByCurrency = netBalances,
            periodIncomeByCurrency = summary.periodIncomeByCurrency,
            periodExpenseByCurrency = summary.periodExpenseByCurrency,
            accounts = accounts,
            accountsById = accountsMap,
            categoriesById = categoriesMap,
            categoryBreakdown = summary.categoryBreakdown,
            recentTransactions = summary.filteredTransactions.take(5),
            hasAnyTransactions = transactions.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    fun selectPeriod(period: DashboardPeriod) {
        selectedPeriod.value = period
    }

    fun setCustomRange(start: LocalDate, end: LocalDate) {
        customStartDate.value = start
        customEndDate.value = end
        selectedPeriod.value = DashboardPeriod.CUSTOM
    }

    class Factory(
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(
                accountRepository,
                categoryRepository,
                transactionRepository,
                preferencesRepository,
            ) as T
        }
    }
}
