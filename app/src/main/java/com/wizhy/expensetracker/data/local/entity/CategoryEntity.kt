package com.wizhy.expensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wizhy.expensetracker.domain.model.CategoryType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: CategoryType,
    val iconName: String,
    val colorHex: Long,
    val isSystem: Boolean = false,
    val sortOrder: Int = 0,
)
