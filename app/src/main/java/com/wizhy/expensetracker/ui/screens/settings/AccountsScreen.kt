package com.wizhy.expensetracker.ui.screens.settings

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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wizhy.expensetracker.AppContainer
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

@Composable
fun AccountsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val scope = rememberCoroutineScope()
    val accounts by container.accountRepository.observeAccountsWithBalances(includeArchived = true)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val prefs by container.preferencesRepository.preferences
        .collectAsStateWithLifecycle(initialValue = UserPreferences())
    var showAddDialog by remember { mutableStateOf(false) }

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
                    Text("Accounts", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add Account", tint = colors.accentPrimary)
                }
            }
        }

        if (accounts.isEmpty()) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "No accounts yet",
                    description = "Create accounts for Cash, Bank, UPI, or Credit Cards. Archiving preserves historical transactions.",
                    actionLabel = "Add Account",
                    onAction = { showAddDialog = true },
                )
            }
        } else {
            items(accounts, key = { it.account.id }) { item ->
                WizhyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.account.name + if (item.account.isArchived) " (Archived)" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (item.account.isArchived) colors.textSecondary else colors.textPrimary,
                            )
                            Text(
                                text = "${item.account.type.displayName} • ${item.account.currencyCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(WizhySpacing.xs))
                            Text(
                                text = MoneyCalculator.format(item.currentBalanceMinor, item.account.currencyCode),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (item.currentBalanceMinor >= 0) colors.incomeMint else colors.expenseCoral,
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    container.accountRepository.setArchived(item.account.id, !item.account.isArchived)
                                }
                            },
                        ) {
                            Icon(
                                imageVector = if (item.account.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (item.account.isArchived) "Unarchive" else "Archive",
                                tint = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(WizhySpacing.xl)) }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(AccountType.BANK) }
        var opening by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Account (${prefs.defaultCurrencyCode})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Account Name") },
                        singleLine = true,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                    ) {
                        AccountType.entries.forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.displayName) })
                        }
                    }
                    OutlinedTextField(
                        value = opening,
                        onValueChange = { opening = it },
                        label = { Text("Opening Balance") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val minor = MoneyCalculator.parseToMinorUnits(
                            opening.ifBlank { "0" },
                            prefs.defaultCurrencyCode,
                            allowZero = true,
                            allowNegative = type == AccountType.CREDIT_CARD,
                        ) ?: 0L
                        scope.launch {
                            container.accountRepository.createAccount(
                                name = name,
                                type = type,
                                currencyCode = prefs.defaultCurrencyCode,
                                openingBalanceMinor = minor,
                            )
                            showAddDialog = false
                        }
                    },
                    enabled = name.isNotBlank(),
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } },
        )
    }
}
