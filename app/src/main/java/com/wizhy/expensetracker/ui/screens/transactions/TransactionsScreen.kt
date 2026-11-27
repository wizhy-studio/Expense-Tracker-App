package com.wizhy.expensetracker.ui.screens.transactions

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.domain.calculator.TransactionSortOrder
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.TransactionListRow
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onQueryChange: (String) -> Unit,
    onTypeSelected: (TransactionType?) -> Unit,
    onAccountSelected: (Long?) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onSortSelected: (TransactionSortOrder) -> Unit,
    onClearFilters: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showSortMenu by remember { mutableStateOf(false) }
    var showAccountMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = WizhySpacing.lg),
    ) {
        Spacer(modifier = Modifier.height(WizhySpacing.lg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WizhySectionHeader(
                title = "Transactions",
                subtitle = "${uiState.totalCount} entries",
                modifier = Modifier.weight(1f),
            )
            if (uiState.hasActiveFilters) {
                TextButton(onClick = onClearFilters) {
                    Text("Clear", color = colors.accentPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(WizhySpacing.md))

        OutlinedTextField(
            value = uiState.criteria.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search description, notes, category, account...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
            trailingIcon = {
                if (uiState.criteria.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        Spacer(modifier = Modifier.height(WizhySpacing.sm))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
        ) {
            TransactionType.entries.forEach { type ->
                val selected = uiState.criteria.type == type
                FilterChip(
                    selected = selected,
                    onClick = { onTypeSelected(if (selected) null else type) },
                    label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) },
                )
            }

            // Account filter
            FilterChip(
                selected = uiState.criteria.accountId != null,
                onClick = { showAccountMenu = true },
                label = {
                    val name = uiState.criteria.accountId?.let { uiState.accountsById[it]?.name }
                    Text(name ?: "Account")
                },
            )
            DropdownMenu(expanded = showAccountMenu, onDismissRequest = { showAccountMenu = false }) {
                DropdownMenuItem(
                    text = { Text("All Accounts") },
                    onClick = {
                        onAccountSelected(null)
                        showAccountMenu = false
                    },
                )
                uiState.accounts.forEach { acc ->
                    DropdownMenuItem(
                        text = { Text(acc.name) },
                        onClick = {
                            onAccountSelected(acc.id)
                            showAccountMenu = false
                        },
                    )
                }
            }

            // Category filter
            FilterChip(
                selected = uiState.criteria.categoryId != null,
                onClick = { showCategoryMenu = true },
                label = {
                    val name = uiState.criteria.categoryId?.let { uiState.categoriesById[it]?.name }
                    Text(name ?: "Category")
                },
            )
            DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                DropdownMenuItem(
                    text = { Text("All Categories") },
                    onClick = {
                        onCategorySelected(null)
                        showCategoryMenu = false
                    },
                )
                uiState.categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat.name) },
                        onClick = {
                            onCategorySelected(cat.id)
                            showCategoryMenu = false
                        },
                    )
                }
            }

            // Sort selector
            FilterChip(
                selected = true,
                onClick = { showSortMenu = true },
                label = { Text(uiState.criteria.sortOrder.label) },
            )
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                TransactionSortOrder.entries.forEach { order ->
                    DropdownMenuItem(
                        text = { Text(order.label) },
                        onClick = {
                            onSortSelected(order)
                            showSortMenu = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(WizhySpacing.md))

        if (uiState.groups.isEmpty()) {
            WizhyEmptyState(
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                title = if (uiState.hasActiveFilters) "No matching transactions" else "No transactions yet",
                description = if (uiState.hasActiveFilters) {
                    "Try clearing or adjusting your search and filter criteria."
                } else {
                    "Tap Add Transaction to record your first expense, income, or transfer."
                },
                actionLabel = if (uiState.hasActiveFilters) "Clear Filters" else "Add Transaction",
                onAction = if (uiState.hasActiveFilters) onClearFilters else onAddTransactionClick,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                uiState.groups.forEach { group ->
                    item(key = "header_${group.header}") {
                        Text(
                            text = group.header,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(top = WizhySpacing.sm, bottom = WizhySpacing.xs),
                        )
                    }
                    items(group.transactions, key = { it.id }) { tx ->
                        TransactionListRow(
                            transaction = tx,
                            category = tx.categoryId?.let { uiState.categoriesById[it] },
                            account = uiState.accountsById[tx.accountId],
                            destinationAccount = tx.destinationAccountId?.let { uiState.accountsById[it] },
                            onClick = { onTransactionClick(tx.id) },
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}
