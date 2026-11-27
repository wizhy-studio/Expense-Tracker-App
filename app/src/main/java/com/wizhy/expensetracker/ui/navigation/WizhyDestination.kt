package com.wizhy.expensetracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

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
        const val ADD_TRANSACTION_ROUTE = "transaction/add"
    }
}
