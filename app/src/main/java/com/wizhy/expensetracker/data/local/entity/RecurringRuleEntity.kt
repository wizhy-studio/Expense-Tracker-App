package com.wizhy.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType

@Entity(tableName = "recurring_rules")
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amountMinor: Long,
    val currencyCode: String,
    val accountId: Long,
    val destinationAccountId: Long? = null,
    val categoryId: Long? = null,
    val description: String,
    val frequency: RecurrenceFrequency,
    val startDateEpochMs: Long,
    val endDateEpochMs: Long? = null,
    val nextDueDateEpochMs: Long,
    val isActive: Boolean = true,
)
