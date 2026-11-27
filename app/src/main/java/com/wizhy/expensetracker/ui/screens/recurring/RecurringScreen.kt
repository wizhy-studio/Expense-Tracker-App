package com.wizhy.expensetracker.ui.screens.recurring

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wizhy.expensetracker.AppContainer
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.RecurrenceFrequency
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RecurringScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val scope = rememberCoroutineScope()
    val rules by container.recurringRepository.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val accounts by container.accountRepository.observeAccountsWithBalances(false)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val categories by container.categoryRepository.observeAll().collectAsStateWithLifecycle(initialValue = emptyList())

    var showCreateDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                    Text(
                        text = "Recurring Schedules",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                    )
                }
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add Schedule", tint = colors.accentPrimary)
                }
            }
        }

        if (statusMessage != null) {
            item {
                WizhyCard {
                    Text(statusMessage!!, color = colors.incomeMint, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val count = container.recurringRepository.processDueRules()
                        statusMessage = if (count > 0) "Generated $count due transaction(s)." else "All schedules are up to date."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Check & Generate Due Transactions Now")
            }
        }

        if (rules.isEmpty()) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.Repeat,
                    title = "No recurring schedules",
                    description = "Automate rent, salary, EMIs, or subscriptions with idempotent schedules.",
                    actionLabel = "Create Schedule",
                    onAction = { showCreateDialog = true },
                )
            }
        } else {
            items(rules, key = { it.id }) { rule ->
                val nextDate = DashboardCalculator.epochToLocalDate(rule.nextDueDateEpochMs).format(dateFormatter)
                WizhyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rule.description, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(
                                "${rule.frequency.name} • ${MoneyCalculator.format(rule.amountMinor, rule.currencyCode)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.accentPrimary,
                            )
                            Text(
                                "Next due: $nextDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = rule.isActive,
                                onCheckedChange = {
                                    scope.launch { container.recurringRepository.toggleActive(rule) }
                                },
                            )
                            IconButton(
                                onClick = {
                                    scope.launch { container.recurringRepository.deleteRule(rule.id) }
                                },
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = colors.expenseCoral)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(WizhySpacing.xl)) }
    }

    if (showCreateDialog) {
        val activeAccounts = accounts.map { it.account }
        var description by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var freq by remember { mutableStateOf(RecurrenceFrequency.MONTHLY) }
        var selectedAccId by remember { mutableStateOf(activeAccounts.firstOrNull()?.id) }
        val expenseCats = categories.filter { it.type == CategoryType.EXPENSE }
        var selectedCatId by remember { mutableStateOf(expenseCats.firstOrNull()?.id) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New Recurring Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                    ) {
                        RecurrenceFrequency.entries.forEach { f ->
                            FilterChip(selected = freq == f, onClick = { freq = f }, label = { Text(f.name) })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                    ) {
                        activeAccounts.forEach { acc ->
                            FilterChip(
                                selected = selectedAccId == acc.id,
                                onClick = { selectedAccId = acc.id },
                                label = { Text(acc.name) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                    ) {
                        expenseCats.forEach { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = { selectedCatId = cat.id },
                                label = { Text(cat.name) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val acc = activeAccounts.firstOrNull { it.id == selectedAccId } ?: return@TextButton
                        val minor = MoneyCalculator.parseToMinorUnits(amount, acc.currencyCode) ?: return@TextButton
                        scope.launch {
                            container.recurringRepository.createRule(
                                type = TransactionType.EXPENSE,
                                amountMinor = minor,
                                currencyCode = acc.currencyCode,
                                accountId = acc.id,
                                destinationAccountId = null,
                                categoryId = selectedCatId,
                                description = description,
                                frequency = freq,
                                startDateEpochMs = System.currentTimeMillis(),
                                endDateEpochMs = null,
                            )
                            showCreateDialog = false
                        }
                    },
                    enabled = description.isNotBlank() && amount.isNotBlank() && selectedAccId != null,
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }
}
