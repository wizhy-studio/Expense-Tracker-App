package com.wizhy.expensetracker.data.repository

import com.wizhy.expensetracker.data.local.dao.CategoryDao
import com.wizhy.expensetracker.data.local.db.DefaultCategories
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.domain.model.CategoryType
import kotlinx.coroutines.flow.Flow

class CategoryRepository(
    private val categoryDao: CategoryDao,
) {
    fun observeAll(): Flow<List<CategoryEntity>> = categoryDao.observeAll()

    fun observeByType(type: CategoryType): Flow<List<CategoryEntity>> = categoryDao.observeByType(type)

    suspend fun ensureDefaultCategoriesSeeded() {
        if (categoryDao.countAll() == 0) {
            categoryDao.insertAll(DefaultCategories.all)
        }
    }

    suspend fun addCustomCategory(
        name: String,
        type: CategoryType,
        iconName: String = "category",
        colorHex: Long = 0xFF2979FF,
    ): Result<Long> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Category name cannot be empty."))
        }
        val id = categoryDao.insert(
            CategoryEntity(
                name = trimmed,
                type = type,
                iconName = iconName,
                colorHex = colorHex,
                isSystem = false,
                sortOrder = 100,
            ),
        )
        return Result.success(id)
    }

    suspend fun updateCustomCategory(category: CategoryEntity): Result<Unit> {
        if (category.isSystem) {
            return Result.failure(IllegalStateException("System categories cannot be modified destructively."))
        }
        val trimmed = category.name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Category name cannot be empty."))
        }
        categoryDao.update(category.copy(name = trimmed))
        return Result.success(Unit)
    }

    suspend fun deleteCustomCategory(categoryId: Long): Result<Unit> {
        val existing = categoryDao.getById(categoryId)
            ?: return Result.failure(IllegalArgumentException("Category not found."))
        if (existing.isSystem) {
            return Result.failure(IllegalStateException("System categories cannot be deleted."))
        }
        categoryDao.deleteCustomCategory(categoryId)
        return Result.success(Unit)
    }
}
