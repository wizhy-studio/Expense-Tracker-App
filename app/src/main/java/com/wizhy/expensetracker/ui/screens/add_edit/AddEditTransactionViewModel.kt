package com.wizhy.expensetracker.ui.screens.add_edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.preferences.UserPreferencesRepository
import com.wizhy.expensetracker.data.repository.AccountRepository
import com.wizhy.expensetracker.data.repository.CategoryRepository
import com.wizhy.expensetracker.data.repository.TransactionRepository
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.SupportedCurrencies
import com.wizhy.expensetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class AddEditTransactionUiState(
    val editingId: Long? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val selectedAccountId: Long? = null,
    val selectedDestinationAccountId: Long? = null,
    val selectedCategoryId: Long? = null,
    val description: String = "",
    val notes: String = "",
    val tagsInput: String = "",
    val dateEpochMs: Long = System.currentTimeMillis(),
    val accounts: List<AccountEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val defaultCurrencyCode: String = "INR",
    val errorMessage: String? = null,
    val isSaving: Boolean = false,
    val savedSuccessfully: Boolean = false,
)

class AddEditTransactionViewModel(
    private val editingTransactionId: Long?,
    initialType: TransactionType,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddEditTransactionUiState(
            editingId = editingTransactionId,
            type = initialType,
        ),
    )
    val uiState: StateFlow<AddEditTransactionUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            categoryRepository.ensureDefaultCategoriesSeeded()
            val accounts = accountRepository.observeAccountsWithBalances(includeArchived = false)
                .first()
                .map { it.account }
            val categories = categoryRepository.observeAll().first()

            val existing = editingTransactionId?.let { transactionRepository.getById(it) }
            val existingTags = editingTransactionId?.let {
                transactionRepository.getTagsForTransaction(it).joinToString(", ") { t -> t.name }
            } ?: ""

            if (existing != null) {
                val scale = SupportedCurrencies.byCode(existing.currencyCode).minorUnitDigits
                val amountStr = BigDecimal(existing.amountMinor)
                    .movePointLeft(scale)
                    .stripTrailingZeros()
                    .toPlainString()
                _uiState.update {
                    it.copy(
                        type = existing.type,
                        amountInput = amountStr,
                        selectedAccountId = existing.accountId,
                        selectedDestinationAccountId = existing.destinationAccountId,
                        selectedCategoryId = existing.categoryId,
                        description = existing.description,
                        notes = existing.notes.orEmpty(),
                        tagsInput = existingTags,
                        dateEpochMs = existing.dateEpochMs,
                        accounts = accounts,
                        categories = categories,
                        defaultCurrencyCode = prefs.defaultCurrencyCode,
                    )
                }
            } else {
                val defaultCat = defaultCategoryForType(_uiState.value.type, categories)
                _uiState.update {
                    it.copy(
                        accounts = accounts,
                        categories = categories,
                        selectedAccountId = accounts.firstOrNull()?.id,
                        selectedDestinationAccountId = accounts.getOrNull(1)?.id,
                        selectedCategoryId = defaultCat,
                        defaultCurrencyCode = prefs.defaultCurrencyCode,
                    )
                }
            }
        }
    }

    fun setType(type: TransactionType) {
        _uiState.update { state ->
            val nextCat = if (type == TransactionType.TRANSFER) {
                null
            } else {
                defaultCategoryForType(type, state.categories)
            }
            state.copy(type = type, selectedCategoryId = nextCat, errorMessage = null)
        }
    }

    fun setAmount(input: String) = _uiState.update { it.copy(amountInput = input, errorMessage = null) }
    fun setAccount(id: Long) = _uiState.update { it.copy(selectedAccountId = id, errorMessage = null) }
    fun setDestinationAccount(id: Long) = _uiState.update { it.copy(selectedDestinationAccountId = id, errorMessage = null) }
    fun setCategory(id: Long) = _uiState.update { it.copy(selectedCategoryId = id, errorMessage = null) }
    fun setDescription(desc: String) = _uiState.update { it.copy(description = desc, errorMessage = null) }
    fun setNotes(notes: String) = _uiState.update { it.copy(notes = notes) }
    fun setTags(tags: String) = _uiState.update { it.copy(tagsInput = tags) }
    fun setDate(epochMs: Long) = _uiState.update { it.copy(dateEpochMs = epochMs) }

    fun createQuickAccount(name: String, type: AccountType, openingBalanceInput: String) {
        viewModelScope.launch {
            val currency = _uiState.value.defaultCurrencyCode
            val openingMinor = if (openingBalanceInput.isBlank()) {
                0L
            } else {
                MoneyCalculator.parseToMinorUnits(
                    rawInput = openingBalanceInput,
                    currencyCode = currency,
                    allowZero = true,
                    allowNegative = type == AccountType.CREDIT_CARD,
                ) ?: run {
                    _uiState.update { it.copy(errorMessage = "Invalid opening balance amount.") }
                    return@launch
                }
            }
            val result = accountRepository.createAccount(
                name = name,
                type = type,
                currencyCode = currency,
                openingBalanceMinor = openingMinor,
            )
            result.onSuccess { newId ->
                val updatedAccounts = accountRepository.observeAccountsWithBalances(includeArchived = false)
                    .first()
                    .map { it.account }
                _uiState.update { state ->
                    state.copy(
                        accounts = updatedAccounts,
                        selectedAccountId = state.selectedAccountId ?: newId,
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Unable to create account.") }
            }
        }
    }

    fun save() {
        val state = _uiState.value
        val account = state.accounts.firstOrNull { it.id == state.selectedAccountId }
        if (account == null) {
            _uiState.update { it.copy(errorMessage = "Please create or select an account first.") }
            return
        }
        val amountMinor = MoneyCalculator.parseToMinorUnits(
            rawInput = state.amountInput,
            currencyCode = account.currencyCode,
        )
        if (amountMinor == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid positive amount for ${account.currencyCode}.") }
            return
        }

        val parsedTags = state.tagsInput
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (state.editingId == null) {
                transactionRepository.recordTransaction(
                    type = state.type,
                    amountMinor = amountMinor,
                    accountId = account.id,
                    destinationAccountId = state.selectedDestinationAccountId,
                    categoryId = state.selectedCategoryId,
                    description = state.description,
                    notes = state.notes,
                    dateEpochMs = state.dateEpochMs,
                    tags = parsedTags,
                ).map { Unit }
            } else {
                transactionRepository.updateTransaction(
                    existingId = state.editingId,
                    type = state.type,
                    amountMinor = amountMinor,
                    accountId = account.id,
                    destinationAccountId = state.selectedDestinationAccountId,
                    categoryId = state.selectedCategoryId,
                    description = state.description,
                    notes = state.notes,
                    dateEpochMs = state.dateEpochMs,
                    tags = parsedTags,
                )
            }
            result.onSuccess {
                _uiState.update { it.copy(isSaving = false, savedSuccessfully = true) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = err.message ?: "Failed to save transaction.")
                }
            }
        }
    }

    private fun defaultCategoryForType(type: TransactionType, categories: List<CategoryEntity>): Long? {
        val catType = when (type) {
            TransactionType.EXPENSE -> CategoryType.EXPENSE
            TransactionType.INCOME -> CategoryType.INCOME
            TransactionType.TRANSFER -> return null
        }
        return categories.firstOrNull { it.type == catType }?.id
    }

    class Factory(
        private val editingTransactionId: Long?,
        private val initialType: TransactionType,
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
        private val transactionRepository: TransactionRepository,
        private val preferencesRepository: UserPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddEditTransactionViewModel(
                editingTransactionId,
                initialType,
                accountRepository,
                categoryRepository,
                transactionRepository,
                preferencesRepository,
            ) as T
        }
    }
}
