package com.wizhy.expensetracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.wizhy.expensetracker.domain.model.TransactionType

enum class WizhyDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    HOME("home", "Home", Icons.Outlined.Home),
    TRANSACTIONS("transactions", "Transactions", Icons.AutoMirrored.Outlined.ReceiptLong),
    STATISTICS("statistics", "Statistics", Icons.Outlined.BarChart),
    BUDGET("budget", "Budget", Icons.Outlined.AccountBalanceWallet),
    SETTINGS("settings", "Settings", Icons.Outlined.Settings);

    companion object {
        val bottomNavItems: List<WizhyDestination> = entries
        const val ADD_TRANSACTION_ROUTE = "transaction/add?type={type}"
        const val EDIT_TRANSACTION_ROUTE = "transaction/edit/{transactionId}"
        const val DETAIL_TRANSACTION_ROUTE = "transaction/detail/{transactionId}"
        const val RECURRING_ROUTE = "recurring"
        const val EXPORT_BACKUP_ROUTE = "export_backup"
        const val ACCOUNTS_ROUTE = "accounts"
        const val CATEGORIES_ROUTE = "categories"
        const val CURRENCY_SETTINGS_ROUTE = "currency_settings"
        const val APP_LOCK_SETTINGS_ROUTE = "app_lock_settings"
        const val ABOUT_PRIVACY_ROUTE = "about_privacy"

        fun addTransactionRoute(type: TransactionType = TransactionType.EXPENSE): String =
            "transaction/add?type=${type.name}"

        fun editTransactionRoute(transactionId: Long): String =
            "transaction/edit/$transactionId"

        fun detailTransactionRoute(transactionId: Long): String =
            "transaction/detail/$transactionId"
    }
}
