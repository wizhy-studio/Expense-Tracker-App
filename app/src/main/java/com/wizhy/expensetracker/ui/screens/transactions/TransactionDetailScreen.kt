package com.wizhy.expensetracker.ui.screens.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyHeroCard
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TransactionDetailScreen(
    uiState: TransactionDetailUiState,
    onEdit: (Long) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onBack()
        }
    }

    val tx = uiState.transaction
    val formatter = remember {
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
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
                    text = "Transaction Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
            }
            if (tx != null) {
                Row {
                    IconButton(onClick = { onEdit(tx.id) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit", tint = colors.accentPrimary)
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = colors.expenseCoral)
                    }
                }
            }
        }

        if (tx == null) {
            WizhyCard {
                Text("Loading transaction...", color = colors.textSecondary)
            }
        } else {
            val amountColor = when (tx.type) {
                TransactionType.INCOME -> colors.incomeMint
                TransactionType.EXPENSE -> colors.expenseCoral
                TransactionType.TRANSFER -> colors.transferCyan
            }
            WizhyHeroCard {
                Text(
                    text = tx.type.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = amountColor,
                )
                Spacer(modifier = Modifier.height(WizhySpacing.xs))
                Text(
                    text = MoneyCalculator.format(tx.amountMinor, tx.currencyCode),
                    style = MaterialTheme.typography.displaySmall,
                    color = amountColor,
                )
                Spacer(modifier = Modifier.height(WizhySpacing.sm))
                Text(
                    text = tx.description,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                )
            }

            WizhyCard {
                DetailRow("Account", uiState.account?.name ?: "Unknown")
                if (tx.type == TransactionType.TRANSFER) {
                    DetailRow("Destination Account", uiState.destinationAccount?.name ?: "Unknown")
                } else {
                    DetailRow("Category", uiState.category?.name ?: "Uncategorized")
                }
                DetailRow(
                    "Date",
                    Instant.ofEpochMilli(tx.dateEpochMs).atZone(ZoneId.systemDefault()).format(formatter),
                )
                DetailRow("Currency", tx.currencyCode)
                if (!tx.notes.isNullOrBlank()) {
                    DetailRow("Notes", tx.notes)
                }
                if (uiState.tags.isNotEmpty()) {
                    DetailRow("Tags", uiState.tags.joinToString(", "))
                }
                DetailRow(
                    "Created",
                    Instant.ofEpochMilli(tx.createdAtEpochMs).atZone(ZoneId.systemDefault()).format(formatter),
                )
                DetailRow(
                    "Last Updated",
                    Instant.ofEpochMilli(tx.updatedAtEpochMs).atZone(ZoneId.systemDefault()).format(formatter),
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete Transaction?") },
            text = { Text("This will remove the transaction and recalculate affected account balances.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) {
                    Text("Delete", color = colors.expenseCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val colors = WizhyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WizhySpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
    }
}
