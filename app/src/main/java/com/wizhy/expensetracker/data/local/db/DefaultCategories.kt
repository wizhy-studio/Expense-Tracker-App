package com.wizhy.expensetracker.data.local.db

import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.domain.model.CategoryType

object DefaultCategories {
    val expenseCategories: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food & Dining", type = CategoryType.EXPENSE, iconName = "restaurant", colorHex = 0xFFFF7043, isSystem = true, sortOrder = 1),
        CategoryEntity(name = "Groceries", type = CategoryType.EXPENSE, iconName = "shopping_cart", colorHex = 0xFF66BB6A, isSystem = true, sortOrder = 2),
        CategoryEntity(name = "Shopping", type = CategoryType.EXPENSE, iconName = "shopping_bag", colorHex = 0xFFAB47BC, isSystem = true, sortOrder = 3),
        CategoryEntity(name = "Transport", type = CategoryType.EXPENSE, iconName = "directions_car", colorHex = 0xFF42A5F5, isSystem = true, sortOrder = 4),
        CategoryEntity(name = "Fuel", type = CategoryType.EXPENSE, iconName = "local_gas_station", colorHex = 0xFFFFA726, isSystem = true, sortOrder = 5),
        CategoryEntity(name = "Bills & Utilities", type = CategoryType.EXPENSE, iconName = "receipt_long", colorHex = 0xFF26C6DA, isSystem = true, sortOrder = 6),
        CategoryEntity(name = "Rent", type = CategoryType.EXPENSE, iconName = "home", colorHex = 0xFF5C6BC0, isSystem = true, sortOrder = 7),
        CategoryEntity(name = "Healthcare", type = CategoryType.EXPENSE, iconName = "medical_services", colorHex = 0xFFEF5350, isSystem = true, sortOrder = 8),
        CategoryEntity(name = "Education", type = CategoryType.EXPENSE, iconName = "school", colorHex = 0xFF29B6F6, isSystem = true, sortOrder = 9),
        CategoryEntity(name = "Entertainment", type = CategoryType.EXPENSE, iconName = "movie", colorHex = 0xFFEC407A, isSystem = true, sortOrder = 10),
        CategoryEntity(name = "Travel", type = CategoryType.EXPENSE, iconName = "flight", colorHex = 0xFF26A69A, isSystem = true, sortOrder = 11),
        CategoryEntity(name = "Personal Care", type = CategoryType.EXPENSE, iconName = "spa", colorHex = 0xFFD4E157, isSystem = true, sortOrder = 12),
        CategoryEntity(name = "EMI & Loan", type = CategoryType.EXPENSE, iconName = "account_balance", colorHex = 0xFF8D6E63, isSystem = true, sortOrder = 13),
        CategoryEntity(name = "Investments", type = CategoryType.EXPENSE, iconName = "trending_up", colorHex = 0xFF00E676, isSystem = true, sortOrder = 14),
        CategoryEntity(name = "Subscriptions", type = CategoryType.EXPENSE, iconName = "subscriptions", colorHex = 0xFF7E57C2, isSystem = true, sortOrder = 15),
        CategoryEntity(name = "Other", type = CategoryType.EXPENSE, iconName = "category", colorHex = 0xFF78909C, isSystem = true, sortOrder = 16),
    )

    val incomeCategories: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Salary", type = CategoryType.INCOME, iconName = "payments", colorHex = 0xFF00E676, isSystem = true, sortOrder = 1),
        CategoryEntity(name = "Business", type = CategoryType.INCOME, iconName = "business_center", colorHex = 0xFF2979FF, isSystem = true, sortOrder = 2),
        CategoryEntity(name = "Freelance", type = CategoryType.INCOME, iconName = "laptop_mac", colorHex = 0xFF00B0FF, isSystem = true, sortOrder = 3),
        CategoryEntity(name = "Interest", type = CategoryType.INCOME, iconName = "savings", colorHex = 0xFF66BB6A, isSystem = true, sortOrder = 4),
        CategoryEntity(name = "Gifts", type = CategoryType.INCOME, iconName = "card_giftcard", colorHex = 0xFFEC407A, isSystem = true, sortOrder = 5),
        CategoryEntity(name = "Refund", type = CategoryType.INCOME, iconName = "replay", colorHex = 0xFFFFB300, isSystem = true, sortOrder = 6),
        CategoryEntity(name = "Other Income", type = CategoryType.INCOME, iconName = "add_circle", colorHex = 0xFF78909C, isSystem = true, sortOrder = 7),
    )

    val all: List<CategoryEntity> = expenseCategories + incomeCategories
}
