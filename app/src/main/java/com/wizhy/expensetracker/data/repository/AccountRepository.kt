package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.AccountDao
import com.wizhy.expensetracker.data.local.dao.TransactionDao
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.domain.calculator.AccountBalanceInput
import com.wizhy.expensetracker.domain.calculator.BalanceCalculator
import com.wizhy.expensetracker.domain.calculator.BalanceLedgerEntry
import com.wizhy.expensetracker.domain.model.AccountType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class AccountWithBalance(
    val account: AccountEntity,
    val currentBalanceMinor: Long,
)

class AccountRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao,
) {
    fun observeAccountsWithBalances(includeArchived: Boolean = true): Flow<List<AccountWithBalance>> {
        val accountsFlow = if (includeArchived) accountDao.observeAll() else accountDao.observeActive()
        return combine(accountsFlow, transactionDao.observeAll()) { accounts, transactions ->
            val entries = transactions.map {
                BalanceLedgerEntry(
                    type = it.type,
                    amountMinor = it.amountMinor,
                    accountId = it.accountId,
                    destinationAccountId = it.destinationAccountId,
                    currencyCode = it.currencyCode,
                )
            }
            accounts.map { account ->
                val balance = BalanceCalculator.calculateAccountBalance(
                    accountId = account.id,
                    openingBalanceMinor = account.openingBalanceMinor,
                    entries = entries,
                )
                AccountWithBalance(account = account, currentBalanceMinor = balance)
            }
        }
    }

    fun observeNetBalancesByCurrency(): Flow<Map<String, Long>> {
        return combine(accountDao.observeActive(), transactionDao.observeAll()) { accounts, transactions ->
            val inputs = accounts.map {
                AccountBalanceInput(
                    accountId = it.id,
                    currencyCode = it.currencyCode,
                    openingBalanceMinor = it.openingBalanceMinor,
                    isArchived = it.isArchived,
                )
            }
            val entries = transactions.map {
                BalanceLedgerEntry(
                    type = it.type,
                    amountMinor = it.amountMinor,
                    accountId = it.accountId,
                    destinationAccountId = it.destinationAccountId,
                    currencyCode = it.currencyCode,
                )
            }
            BalanceCalculator.calculateNetBalancesByCurrency(inputs, entries)
        }
    }

    suspend fun getAccountById(id: Long): AccountEntity? = accountDao.getById(id)

    suspend fun createAccount(
        name: String,
        type: AccountType,
        currencyCode: String,
        openingBalanceMinor: Long,
        creditLimitMinor: Long? = null,
        iconName: String = "wallet",
        colorHex: Long = 0xFF2979FF,
    ): Result<Long> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Account name cannot be empty."))
        }
        val now = System.currentTimeMillis()
        val id = accountDao.insert(
            AccountEntity(
                name = trimmed,
                type = type,
                currencyCode = currencyCode.uppercase(),
                openingBalanceMinor = openingBalanceMinor,
                creditLimitMinor = creditLimitMinor,
                iconName = iconName,
                colorHex = colorHex,
                isArchived = false,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        return Result.success(id)
    }

    suspend fun updateAccount(account: AccountEntity): Result<Unit> {
        val trimmed = account.name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Account name cannot be empty."))
        }
        accountDao.update(
            account.copy(
                name = trimmed,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
        return Result.success(Unit)
    }

    suspend fun setArchived(accountId: Long, archived: Boolean) {
        accountDao.setArchived(
            id = accountId,
            archived = archived,
            updatedAt = System.currentTimeMillis(),
        )
    }
}
