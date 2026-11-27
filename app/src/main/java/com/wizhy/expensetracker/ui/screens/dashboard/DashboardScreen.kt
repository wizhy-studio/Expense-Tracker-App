package com.wizhy.expensetracker.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.calculator.DashboardPeriod
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.TransactionListRow
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyHeroCard
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.screens.budget.BudgetProgressCard
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSelectPeriod: (DashboardPeriod) -> Unit,
    onSelectCustomRange: (java.time.LocalDate, java.time.LocalDate) -> Unit,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onTransactionClick: (Long) -> Unit,
    onViewAllTransactions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showDateRangePicker by remember { mutableStateOf(false) }

    val primaryCurrency = uiState.primaryCurrencyCode
    val totalBalance = uiState.netBalanceByCurrency[primaryCurrency] ?: 0L
    val periodIncome = uiState.periodIncomeByCurrency[primaryCurrency] ?: 0L
    val periodExpense = uiState.periodExpenseByCurrency[primaryCurrency] ?: 0L

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        item {
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            WizhySectionHeader(
                title = "Wizhy Expense",
                subtitle = "Financial Overview",
            )
        }

        // Period selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                DashboardPeriod.entries.forEach { period ->
                    val selected = period == uiState.selectedPeriod
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (period == DashboardPeriod.CUSTOM) {
                                showDateRangePicker = true
                            } else {
                                onSelectPeriod(period)
                            }
                        },
                        label = { Text(period.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.accentPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        // Hero Balance Card
        item {
            WizhyHeroCard {
                Text(
                    text = "Total Balance ($primaryCurrency)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(WizhySpacing.xs))
                Text(
                    text = MoneyCalculator.format(totalBalance, primaryCurrency),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                )
                if (uiState.netBalanceByCurrency.size > 1) {
                    Spacer(modifier = Modifier.height(WizhySpacing.xs))
                    val otherCurrencies = uiState.netBalanceByCurrency
                        .filterKeys { it != primaryCurrency }
                        .entries
                        .joinToString("  •  ") { (code, amt) -> MoneyCalculator.format(amt, code) }
                    Text(
                        text = "Other: $otherCurrencies",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
                Spacer(modifier = Modifier.height(WizhySpacing.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "${uiState.selectedPeriod.label} Income",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = MoneyCalculator.format(periodIncome, primaryCurrency),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.incomeMint,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${uiState.selectedPeriod.label} Expenses",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = MoneyCalculator.format(periodExpense, primaryCurrency),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.expenseCoral,
                        )
                    }
                }
                if (periodIncome > 0L || periodExpense > 0L) {
                    Spacer(modifier = Modifier.height(WizhySpacing.md))
                    val totalFlow = (periodIncome + periodExpense).coerceAtLeast(1L)
                    val incomeRatio = (periodIncome.toFloat() / totalFlow.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { incomeRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = colors.incomeMint,
                        trackColor = colors.expenseCoral,
                    )
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                Button(
                    onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                    modifier = Modifier
                        .weight(1f)
                        .height(WizhySpacing.minTouchTarget),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.expenseCoral.copy(alpha = 0.16f),
                        contentColor = colors.expenseCoral,
                    ),
                ) {
                    Icon(Icons.Outlined.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(WizhySpacing.xs))
                    Text("Add Expense")
                }
                Button(
                    onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                    modifier = Modifier
                        .weight(1f)
                        .height(WizhySpacing.minTouchTarget),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.incomeMint.copy(alpha = 0.16f),
                        contentColor = colors.incomeMint,
                    ),
                ) {
                    Icon(Icons.Outlined.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(WizhySpacing.xs))
                    Text("Add Income")
                }
            }
        }

        // Accounts Strip (when accounts exist)
        if (uiState.accounts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                    Text(
                        text = "Accounts",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                    ) {
                        uiState.accounts.forEach { acc ->
                            WizhyCard(modifier = Modifier.width(170.dp)) {
                                Text(
                                    text = acc.account.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = acc.account.type.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(WizhySpacing.sm))
                                Text(
                                    text = MoneyCalculator.format(
                                        acc.currentBalanceMinor,
                                        acc.account.currencyCode,
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (acc.currentBalanceMinor >= 0) colors.textPrimary else colors.expenseCoral,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Spending Breakdown by Category
        if (uiState.categoryBreakdown.isNotEmpty()) {
            item {
                WizhyCard {
                    Text(
                        text = "Spending Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(WizhySpacing.md))
                    Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.md)) {
                        uiState.categoryBreakdown.take(5).forEach { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(item.colorHex)),
                                        )
                                        Spacer(modifier = Modifier.width(WizhySpacing.sm))
                                        Text(
                                            text = item.categoryName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textPrimary,
                                        )
                                    }
                                    Text(
                                        text = "${MoneyCalculator.format(item.amountMinor, primaryCurrency)} (${item.percentage}%)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Color(item.colorHex),
                                    trackColor = colors.surfaceElevated,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Budget Progress Summary
        if (uiState.budgetSummaries.isNotEmpty()) {
            item {
                Text(
                    text = "Budget Progress",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            }
            items(uiState.budgetSummaries, key = { "dash_budget_${it.budget.id}" }) { progress ->
                BudgetProgressCard(progress = progress)
            }
        }

        // Recent Transactions or Empty State
        if (!uiState.hasAnyTransactions) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "No transactions yet",
                    description = "Add your first expense or income to see real-time balances, category breakdowns, and insights.",
                    actionLabel = "Add First Transaction",
                    onAction = { onQuickAddTransaction(TransactionType.EXPENSE) },
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                    TextButton(onClick = onViewAllTransactions) {
                        Text("See all", color = colors.accentPrimary)
                    }
                }
            }
            if (uiState.recentTransactions.isEmpty()) {
                item {
                    WizhyCard {
                        Text(
                            text = "No transactions in this ${uiState.selectedPeriod.label.lowercase()} period.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                    }
                }
            } else {
                items(uiState.recentTransactions, key = { it.id }) { tx ->
                    TransactionListRow(
                        transaction = tx,
                        category = tx.categoryId?.let { uiState.categoriesById[it] },
                        account = uiState.accountsById[tx.accountId],
                        destinationAccount = tx.destinationAccountId?.let { uiState.accountsById[it] },
                        onClick = { onTransactionClick(tx.id) },
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(WizhySpacing.xxl)) }
    }

    if (showDateRangePicker) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val startMs = state.selectedStartDateMillis
                        val endMs = state.selectedEndDateMillis ?: startMs
                        if (startMs != null && endMs != null) {
                            val zone = ZoneId.systemDefault()
                            val start = Instant.ofEpochMilli(startMs).atZone(zone).toLocalDate()
                            val end = Instant.ofEpochMilli(endMs).atZone(zone).toLocalDate()
                            onSelectCustomRange(start, end)
                        }
                        showDateRangePicker = false
                    },
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Cancel")
                }
            },
        ) {
            DateRangePicker(state = state)
        }
    }
}
