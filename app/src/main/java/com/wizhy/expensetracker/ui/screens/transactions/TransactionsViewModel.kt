package com.wizhy.expensetracker.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.calculator.TransactionDateGroup
import com.wizhy.expensetracker.domain.calculator.TransactionFilterCriteria
import com.wizhy.expensetracker.domain.calculator.TransactionQueryEngine
import com.wizhy.expensetracker.domain.calculator.TransactionSortOrder
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class TransactionsUiState(
    val criteria: TransactionFilterCriteria = TransactionFilterCriteria(),
    val groups: List<TransactionDateGroup> = emptyList(),
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val accountsById: Map<Long, AccountEntity> = emptyMap(),
    val categoriesById: Map<Long, CategoryEntity> = emptyMap(),
    val totalCount: Int = 0,
    val hasActiveFilters: Boolean = false,
)

class TransactionsViewModel(
    accountRepository: AccountRepository,
    categoryRepository: CategoryRepository,
    transactionRepository: TransactionRepository,
) : ViewModel() {

    private val criteria = MutableStateFlow(TransactionFilterCriteria())

    val uiState: StateFlow<TransactionsUiState> = combine(
        criteria,
        transactionRepository.observeAll(),
        accountRepository.observeAccountsWithBalances(includeArchived = true),
        categoryRepository.observeAll(),
    ) { filter, transactions, accountsWithBalance, categories ->
        val accounts = accountsWithBalance.map { it.account }
        val accountsMap = accounts.associateBy { it.id }
        val categoriesMap = categories.associateBy { it.id }

        val filtered = TransactionQueryEngine.filterAndSort(
            transactions = transactions,
            criteria = filter,
            accounts = accountsMap,
            categories = categoriesMap,
        )
        val groups = TransactionQueryEngine.groupByDate(filtered)
        val activeFilters = filter.query.isNotBlank() ||
            filter.type != null ||
            filter.accountId != null ||
            filter.categoryId != null ||
            filter.startEpochMs != null ||
            filter.endEpochMs != null

        TransactionsUiState(
            criteria = filter,
            groups = groups,
            accounts = accounts,
            categories = categories,
            accountsById = accountsMap,
            categoriesById = categoriesMap,
            totalCount = filtered.size,
            hasActiveFilters = activeFilters,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(),
    )

    fun setQuery(query: String) = criteria.update { it.copy(query = query) }
    fun setType(type: TransactionType?) = criteria.update { it.copy(type = type) }
    fun setAccount(accountId: Long?) = criteria.update { it.copy(accountId = accountId) }
    fun setCategory(categoryId: Long?) = criteria.update { it.copy(categoryId = categoryId) }
    fun setDateRange(startMs: Long?, endMs: Long?) =
        criteria.update { it.copy(startEpochMs = startMs, endEpochMs = endMs) }

    fun setSortOrder(order: TransactionSortOrder) = criteria.update { it.copy(sortOrder = order) }
    fun clearFilters() = criteria.value.let { current ->
        criteria.value = TransactionFilterCriteria(sortOrder = current.sortOrder)
    }

    class Factory(
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionsViewModel(accountRepository, categoryRepository, transactionRepository) as T
        }
    }
}
