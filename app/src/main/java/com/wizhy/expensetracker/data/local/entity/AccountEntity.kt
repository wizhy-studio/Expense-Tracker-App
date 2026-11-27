package com.wizhy.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wizhy.expensetracker.domain.model.AccountType

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val currencyCode: String = "INR",
    val openingBalanceMinor: Long = 0L,
    val creditLimitMinor: Long? = null,
    val iconName: String = "wallet",
    val colorHex: Long = 0xFF2979FF,
    val isArchived: Boolean = false,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)
