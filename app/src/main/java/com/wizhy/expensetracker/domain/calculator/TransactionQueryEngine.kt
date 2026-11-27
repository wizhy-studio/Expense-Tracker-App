package com.wizhy.expensetracker.domain.calculator

import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.TransactionType
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TransactionSortOrder(val label: String) {
    DATE_DESC("Newest First"),
    DATE_ASC("Oldest First"),
    AMOUNT_DESC("Highest Amount"),
    AMOUNT_ASC("Lowest Amount"),
}

data class TransactionFilterCriteria(
    val query: String = "",
    val type: TransactionType? = null,
    val accountId: Long? = null,
    val categoryId: Long? = null,
    val startEpochMs: Long? = null,
    val endEpochMs: Long? = null,
    val sortOrder: TransactionSortOrder = TransactionSortOrder.DATE_DESC,
)

data class TransactionDateGroup(
    val header: String,
    val transactions: List<TransactionEntity>,
)

object TransactionQueryEngine {

    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)

    fun filterAndSort(
        transactions: List<TransactionEntity>,
        criteria: TransactionFilterCriteria,
        accounts: Map<Long, AccountEntity>,
        categories: Map<Long, CategoryEntity>,
        tagsByTransactionId: Map<Long, List<String>> = emptyMap(),
    ): List<TransactionEntity> {
        val q = criteria.query.trim().lowercase()
        val filtered = transactions.filter { tx ->
            if (criteria.type != null && tx.type != criteria.type) return@filter false
            if (criteria.accountId != null &&
                tx.accountId != criteria.accountId &&
                tx.destinationAccountId != criteria.accountId
            ) {
                return@filter false
            }
            if (criteria.categoryId != null && tx.categoryId != criteria.categoryId) return@filter false
            if (criteria.startEpochMs != null && tx.dateEpochMs < criteria.startEpochMs) return@filter false
            if (criteria.endEpochMs != null && tx.dateEpochMs > criteria.endEpochMs) return@filter false

            if (q.isNotEmpty()) {
                val descMatch = tx.description.lowercase().contains(q)
                val notesMatch = tx.notes?.lowercase()?.contains(q) == true
                val catMatch = tx.categoryId?.let { categories[it]?.name?.lowercase()?.contains(q) } == true
                val accMatch = accounts[tx.accountId]?.name?.lowercase()?.contains(q) == true ||
                    tx.destinationAccountId?.let { accounts[it]?.name?.lowercase()?.contains(q) } == true
                val tagMatch = tagsByTransactionId[tx.id]?.any { it.lowercase().contains(q) } == true
                if (!descMatch && !notesMatch && !catMatch && !accMatch && !tagMatch) {
                    return@filter false
                }
            }
            true
        }

        return when (criteria.sortOrder) {
            TransactionSortOrder.DATE_DESC -> filtered.sortedWith(
                compareByDescending<TransactionEntity> { it.dateEpochMs }.thenByDescending { it.id },
            )
            TransactionSortOrder.DATE_ASC -> filtered.sortedWith(
                compareBy<TransactionEntity> { it.dateEpochMs }.thenBy { it.id },
            )
            TransactionSortOrder.AMOUNT_DESC -> filtered.sortedWith(
                compareByDescending<TransactionEntity> { it.amountMinor }.thenByDescending { it.dateEpochMs },
            )
            TransactionSortOrder.AMOUNT_ASC -> filtered.sortedWith(
                compareBy<TransactionEntity> { it.amountMinor }.thenByDescending { it.dateEpochMs },
            )
        }
    }

    fun groupByDate(
        transactions: List<TransactionEntity>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<TransactionDateGroup> {
        val yesterday = today.minusDays(1)
        return transactions
            .groupBy { DashboardCalculator.epochToLocalDate(it.dateEpochMs, zoneId) }
            .entries
            .map { (date, items) ->
                val label = when (date) {
                    today -> "Today"
                    yesterday -> "Yesterday"
                    else -> date.format(dateFormatter)
                }
                TransactionDateGroup(header = label, transactions = items)
            }
    }
}
