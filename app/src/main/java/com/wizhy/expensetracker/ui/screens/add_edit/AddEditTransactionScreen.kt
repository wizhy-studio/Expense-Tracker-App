package com.wizhy.expensetracker.ui.screens.add_edit

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.domain.calculator.DashboardCalculator
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    uiState: AddEditTransactionUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onAccountSelect: (Long) -> Unit,
    onDestinationAccountSelect: (Long) -> Unit,
    onCategorySelect: (Long) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onCreateQuickAccount: (String, AccountType, String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showDatePicker by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.savedSuccessfully) {
        if (uiState.savedSuccessfully) {
            onBack()
        }
    }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US) }
    val formattedDate = DashboardCalculator.epochToLocalDate(uiState.dateEpochMs).format(dateFormatter)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Text(
                text = if (uiState.editingId == null) "Add Transaction" else "Edit Transaction",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
        }

        if (uiState.errorMessage != null) {
            WizhyErrorBanner(message = uiState.errorMessage, onDismiss = {})
        }

        // Transaction Type Toggle
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            TransactionType.entries.forEachIndexed { index, type ->
                SegmentedButton(
                    selected = uiState.type == type,
                    onClick = { onTypeChange(type) },
                    shape = SegmentedButtonDefaults.itemShape(index, TransactionType.entries.size),
                    label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) },
                )
            }
        }

        // Amount Input
        OutlinedTextField(
            value = uiState.amountInput,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount") },
            placeholder = { Text("0.00") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineMedium,
            shape = RoundedCornerShape(14.dp),
        )

        // Account Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (uiState.type == TransactionType.TRANSFER) "From Account" else "Account",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            TextButton(onClick = { showAccountDialog = true }) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text("New Account")
            }
        }
        if (uiState.accounts.isEmpty()) {
            OutlinedButton(
                onClick = { showAccountDialog = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Create your first account (Cash, Bank, UPI...)")
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                uiState.accounts.forEach { acc ->
                    FilterChip(
                        selected = uiState.selectedAccountId == acc.id,
                        onClick = { onAccountSelect(acc.id) },
                        label = { Text(acc.name) },
                    )
                }
            }
        }

        // Destination Account (Transfers only)
        if (uiState.type == TransactionType.TRANSFER && uiState.accounts.isNotEmpty()) {
            Text(
                text = "To Account",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                uiState.accounts.forEach { acc ->
                    FilterChip(
                        selected = uiState.selectedDestinationAccountId == acc.id,
                        onClick = { onDestinationAccountSelect(acc.id) },
                        label = { Text(acc.name) },
                    )
                }
            }
        }

        // Category Selector (Expense / Income)
        if (uiState.type != TransactionType.TRANSFER) {
            val targetCatType = if (uiState.type == TransactionType.EXPENSE) CategoryType.EXPENSE else CategoryType.INCOME
            val filteredCats = uiState.categories.filter { it.type == targetCatType }
            Text(
                text = "Category",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                filteredCats.forEach { cat ->
                    FilterChip(
                        selected = uiState.selectedCategoryId == cat.id,
                        onClick = { onCategorySelect(cat.id) },
                        label = { Text(cat.name) },
                    )
                }
            }
        }

        // Description
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description") },
            placeholder = { Text("e.g., Grocery shopping, Salary") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        // Date Picker Trigger
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(WizhySpacing.minTouchTarget),
            shape = RoundedCornerShape(14.dp),
        ) {
            Icon(Icons.Outlined.CalendarToday, contentDescription = null)
            Text("  Date: $formattedDate")
        }

        // Optional Notes & Tags
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Notes (optional)") },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
        )
        OutlinedTextField(
            value = uiState.tagsInput,
            onValueChange = onTagsChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Tags (optional, comma-separated)") },
            placeholder = { Text("e.g., work, travel, reimbursable") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        Spacer(modifier = Modifier.height(WizhySpacing.sm))
        WizhyPrimaryButton(
            text = if (uiState.isSaving) "Saving..." else "Save Transaction",
            onClick = onSave,
            enabled = !uiState.isSaving,
        )
        Spacer(modifier = Modifier.height(WizhySpacing.xl))
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = uiState.dateEpochMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let(onDateChange)
                        showDatePicker = false
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAccountDialog) {
        QuickCreateAccountDialog(
            onDismiss = { showAccountDialog = false },
            onCreate = { name, type, opening ->
                onCreateQuickAccount(name, type, opening)
                showAccountDialog = false
            },
        )
    }
}

@Composable
private fun QuickCreateAccountDialog(
    onDismiss: () -> Unit,
    onCreate: (String, AccountType, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(AccountType.BANK) }
    var openingBalance by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Account") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Account Name") },
                    placeholder = { Text("e.g., HDFC Bank, Cash") },
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                ) {
                    AccountType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.displayName) },
                        )
                    }
                }
                OutlinedTextField(
                    value = openingBalance,
                    onValueChange = { openingBalance = it },
                    label = { Text("Opening Balance") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, selectedType, openingBalance) },
                enabled = name.isNotBlank(),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
