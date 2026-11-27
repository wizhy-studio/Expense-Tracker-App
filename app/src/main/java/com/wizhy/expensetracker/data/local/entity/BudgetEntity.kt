package com.wizhy.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.wizhy.expensetracker.domain.model.BudgetPeriodType

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["categoryId"])],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryId: Long? = null,
    val periodType: BudgetPeriodType,
    val amountMinor: Long,
    val currencyCode: String = "INR",
    val startDateEpochMs: Long,
    val endDateEpochMs: Long? = null,
    val alertThresholdsCsv: String = "50,75,90,100",
    val isActive: Boolean = true,
)
