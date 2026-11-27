package com.wizhy.expensetracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyHeroCard
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.theme.ThemeMode
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun HomeShellScreen(
    currencyCode: String,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Wizhy Expense",
            subtitle = "Private, offline-first personal finance",
        )

        WizhyHeroCard {
            Text(
                text = "Total Balance",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                text = if (currencyCode == "INR") "₹0.00" else "$currencyCode 0.00",
                style = MaterialTheme.typography.displaySmall,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Income",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = if (currencyCode == "INR") "₹0.00" else "$currencyCode 0.00",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.incomeMint,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Expenses",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = if (currencyCode == "INR") "₹0.00" else "$currencyCode 0.00",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.expenseCoral,
                    )
                }
            }
        }

        WizhyEmptyState(
            icon = Icons.Outlined.AccountBalanceWallet,
            title = "Ready to track your finances",
            description = "Your accounts, transactions, and budgets will appear here once Phase 2 & 3 connect the financial core.",
            actionLabel = "Add Transaction",
            onAction = onAddTransactionClick,
        )
    }
}

@Composable
fun TransactionsShellScreen(
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Transactions",
            subtitle = "Search, filter, and review every entry",
        )
        WizhyEmptyState(
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            title = "No transactions yet",
            description = "Record expenses, income, or account transfers to build your ledger.",
            actionLabel = "Add Transaction",
            onAction = onAddTransactionClick,
        )
    }
}

@Composable
fun StatisticsShellScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Statistics",
            subtitle = "Spending trends and category insights",
        )
        WizhyEmptyState(
            icon = Icons.Outlined.BarChart,
            title = "No spending data yet",
            description = "Charts and local rule-based insights will populate as you record transactions.",
        )
    }
}

@Composable
fun BudgetShellScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Budgets",
            subtitle = "Monthly and category spending limits",
        )
        WizhyEmptyState(
            icon = Icons.Outlined.AccountBalanceWallet,
            title = "No budgets configured",
            description = "Set overall or category budgets to track limits and spending thresholds.",
        )
    }
}

@Composable
fun SettingsShellScreen(
    currentThemeMode: ThemeMode,
    currencyCode: String,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onOpenRecurring: () -> Unit = {},
    onOpenExportBackup: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Settings",
            subtitle = "Appearance, currency, and privacy controls",
        )

        WizhyCard {
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            Column(modifier = Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WizhySpacing.minTouchTarget)
                            .selectable(
                                selected = mode == currentThemeMode,
                                onClick = { onThemeModeSelected(mode) },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = mode == currentThemeMode,
                            onClick = null,
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(start = WizhySpacing.sm),
                        )
                    }
                }
            }
        }

        WizhyCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Default Currency",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "ISO 4217 code",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Text(
                    text = currencyCode,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.accentPrimary,
                )
            }
        }

        WizhyCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = colors.incomeMint,
                )
                Column {
                    Text(
                        text = "Offline-First Privacy",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "All financial records stay locally on your device. No ads, no cloud sync.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        WizhyPrimaryButton(
            text = "Recurring Transactions",
            onClick = onOpenRecurring,
        )
        WizhyPrimaryButton(
            text = "Export & Local Backup",
            onClick = onOpenExportBackup,
        )
    }
}

@Composable
fun AddTransactionShellScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Add Transaction",
            subtitle = "Expense • Income • Transfer",
        )
        WizhyEmptyState(
            icon = Icons.Outlined.Add,
            title = "Transaction Entry Shell",
            description = "Full Expense, Income, and Transfer entry with Room persistence will be enabled in Phase 2 & 3.",
        )
        WizhyPrimaryButton(
            text = "Back",
            onClick = onBack,
        )
    }
}
