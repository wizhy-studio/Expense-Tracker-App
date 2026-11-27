package com.wizhy.expensetracker.ui.screens.budget

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.domain.calculator.BudgetHealthStatus
import com.wizhy.expensetracker.domain.calculator.BudgetProgress
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun BudgetScreen(
    uiState: BudgetUiState,
    onCreateBudget: (String, Long?, BudgetPeriodType, String, String, Long, Long?, String) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        item {
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WizhySectionHeader(
                    title = "Budgets",
                    subtitle = "Spending limits & thresholds",
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Create Budget",
                        tint = colors.accentPrimary,
                    )
                }
            }
        }

        if (uiState.errorMessage != null) {
            item {
                WizhyErrorBanner(
                    message = uiState.errorMessage,
                    onDismiss = onDismissError,
                )
            }
        }

        if (uiState.activeBudgets.isEmpty()) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "No budgets configured",
                    description = "Set overall monthly, weekly, or category budgets to track spending limits and alerts.",
                    actionLabel = "Create Budget",
                    onAction = { showCreateDialog = true },
                )
            }
        } else {
            items(uiState.activeBudgets, key = { it.budget.id }) { progress ->
                BudgetProgressCard(
                    progress = progress,
                    onDelete = { onDeleteBudget(progress.budget.id) },
                )
            }

            if (uiState.previousPeriodHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "Previous Period History",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                    )
                }
                items(uiState.previousPeriodHistory, key = { "hist_${it.budget.id}" }) { hist ->
                    WizhyCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = hist.budget.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "${hist.categoryName} • ${hist.budget.periodType.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${MoneyCalculator.format(hist.spentMinor, hist.budget.currencyCode)} / ${MoneyCalculator.format(hist.budget.amountMinor, hist.budget.currencyCode)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (hist.status == BudgetHealthStatus.EXCEEDED) colors.expenseCoral else colors.textPrimary,
                                )
                                Text(
                                    text = "${hist.percentageUsed}% used",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(WizhySpacing.xxl)) }
    }

    if (showCreateDialog) {
        CreateBudgetDialog(
            currencyCode = uiState.primaryCurrencyCode,
            categories = uiState.expenseCategories,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, catId, period, amount, start, end, thresholds ->
                onCreateBudget(
                    name,
                    catId,
                    period,
                    amount,
                    uiState.primaryCurrencyCode,
                    start,
                    end,
                    thresholds,
                )
                showCreateDialog = false
            },
        )
    }
}

@Composable
fun BudgetProgressCard(
    progress: BudgetProgress,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val statusColor = when (progress.status) {
        BudgetHealthStatus.NORMAL -> colors.incomeMint
        BudgetHealthStatus.WARNING -> colors.warningAmber
        BudgetHealthStatus.EXCEEDED -> colors.expenseCoral
    }
    val currency = progress.budget.currencyCode

    WizhyCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = progress.budget.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
                Text(
                    text = "${progress.categoryName} • ${progress.budget.periodType.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete Budget",
                        tint = colors.textSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(WizhySpacing.sm))

        LinearProgressIndicator(
            progress = { (progress.percentageUsed / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = statusColor,
            trackColor = colors.surfaceElevated,
        )

        Spacer(modifier = Modifier.height(WizhySpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Spent: ${MoneyCalculator.format(progress.spentMinor, currency)}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
            )
            Text(
                text = "Limit: ${MoneyCalculator.format(progress.budget.amountMinor, currency)}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        Spacer(modifier = Modifier.height(WizhySpacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val remainingText = if (progress.remainingMinor >= 0) {
                "Remaining: ${MoneyCalculator.format(progress.remainingMinor, currency)}"
            } else {
                "Over budget by ${MoneyCalculator.format(-progress.remainingMinor, currency)}"
            }
            Text(
                text = remainingText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = statusColor,
            )
            Text(
                text = "${progress.percentageUsed}%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = statusColor,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateBudgetDialog(
    currencyCode: String,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, Long?, BudgetPeriodType, String, Long, Long?, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedPeriod by remember { mutableStateOf(BudgetPeriodType.MONTHLY) }
    var thresholds by remember { mutableStateOf("50,75,90,100") }
    var customStartMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var customEndMs by remember { mutableStateOf<Long?>(null) }
    var showRangePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Budget ($currencyCode)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Budget Name") },
                    placeholder = { Text("e.g., Monthly Overall, Food Limit") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Limit Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                ) {
                    BudgetPeriodType.entries.forEach { period ->
                        FilterChip(
                            selected = selectedPeriod == period,
                            onClick = { selectedPeriod = period },
                            label = { Text(period.name) },
                        )
                    }
                }
                if (selectedPeriod == BudgetPeriodType.CUSTOM) {
                    OutlinedButton(
                        onClick = { showRangePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (customEndMs != null) "Custom Dates Selected" else "Select Date Range")
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                ) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("Overall") },
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                        )
                    }
                }
                OutlinedTextField(
                    value = thresholds,
                    onValueChange = { thresholds = it },
                    label = { Text("Alert Thresholds (%)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onCreate(
                        name,
                        selectedCategoryId,
                        selectedPeriod,
                        amount,
                        customStartMs,
                        customEndMs,
                        thresholds,
                    )
                },
                enabled = name.isNotBlank() && amount.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )

    if (showRangePicker) {
        val state = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val s = state.selectedStartDateMillis
                        val e = state.selectedEndDateMillis ?: s
                        if (s != null && e != null) {
                            customStartMs = s
                            customEndMs = e + 86_399_999L
                        }
                        showRangePicker = false
                    },
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) { Text("Cancel") }
            },
        ) {
            DateRangePicker(state = state)
        }
    }
}
