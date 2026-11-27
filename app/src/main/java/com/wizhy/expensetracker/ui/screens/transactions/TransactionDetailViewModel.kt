package com.wizhy.expensetracker.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionDetailUiState(
    val transaction: TransactionEntity? = null,
    val account: AccountEntity? = null,
    val destinationAccount: AccountEntity? = null,
    val category: CategoryEntity? = null,
    val tags: List<String> = emptyList(),
    val isDeleted: Boolean = false,
)

class TransactionDetailViewModel(
    private val transactionId: Long,
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionDetailUiState())
    val uiState: StateFlow<TransactionDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val tx = transactionRepository.getById(transactionId) ?: return@launch
            val account = accountRepository.getAccountById(tx.accountId)
            val destAccount = tx.destinationAccountId?.let { accountRepository.getAccountById(it) }
            val categories = categoryRepository.observeAll().first()
            val category = tx.categoryId?.let { cid -> categories.firstOrNull { it.id == cid } }
            val tags = transactionRepository.getTagsForTransaction(tx.id).map { it.name }
            _uiState.update {
                it.copy(
                    transaction = tx,
                    account = account,
                    destinationAccount = destAccount,
                    category = category,
                    tags = tags,
                )
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            if (transactionRepository.deleteTransaction(transactionId)) {
                _uiState.update { it.copy(isDeleted = true) }
            }
        }
    }

    class Factory(
        private val transactionId: Long,
        private val transactionRepository: TransactionRepository,
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionDetailViewModel(
                transactionId,
                transactionRepository,
                accountRepository,
                categoryRepository,
            ) as T
        }
    }
}
