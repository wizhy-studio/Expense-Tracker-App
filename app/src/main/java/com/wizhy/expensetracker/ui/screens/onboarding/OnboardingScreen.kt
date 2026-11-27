package com.wizhy.expensetracker.ui.screens.onboarding

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.AppContainer
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.SupportedCurrencies
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    container: AppContainer,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(0) }
    var selectedCurrency by remember { mutableStateOf("INR") }
    var accountName by remember { mutableStateOf("Cash Wallet") }
    var accountType by remember { mutableStateOf(AccountType.CASH) }
    var openingBalance by remember { mutableStateOf("0") }
    var pinInput by remember { mutableStateOf("") }
    var enableBiometric by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.backgroundPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(WizhySpacing.xl),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Step ${step + 1} of 4",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentPrimary,
                    )
                    TextButton(
                        onClick = {
                            scope.launch {
                                container.preferencesRepository.setDefaultCurrency(selectedCurrency)
                                container.preferencesRepository.setOnboardingCompleted(true)
                                onCompleted()
                            }
                        },
                    ) {
                        Text("Skip", color = colors.textSecondary)
                    }
                }

                when (step) {
                    0 -> {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                            modifier = Modifier.size(56.dp),
                        )
                        Text(
                            text = "Welcome to Wizhy Expense",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Track daily expenses, income, transfers, accounts, and budgets with precision.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                        )
                        WizhyCard {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
                            ) {
                                Icon(Icons.Outlined.Security, contentDescription = null, tint = colors.incomeMint)
                                Column {
                                    Text("100% Offline-First Privacy", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                    Spacer(modifier = Modifier.height(WizhySpacing.xs))
                                    Text(
                                        "No account required, no cloud sync, no SMS reading, and no ads. Your financial records stay exclusively on your device.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "Choose Default Currency",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "You can change this anytime in Settings. Each transaction preserves its recorded currency.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                            SupportedCurrencies.all.forEach { info ->
                                FilterChip(
                                    selected = selectedCurrency == info.code,
                                    onClick = { selectedCurrency = info.code },
                                    label = { Text("${info.symbol}  ${info.code} — ${info.displayName}") },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = "Set Up First Account (Optional)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Start with a Cash, Bank, or UPI account and an opening balance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        OutlinedTextField(
                            value = accountName,
                            onValueChange = { accountName = it },
                            label = { Text("Account Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
                        ) {
                            AccountType.entries.forEach { t ->
                                FilterChip(
                                    selected = accountType == t,
                                    onClick = { accountType = t },
                                    label = { Text(t.displayName) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = openingBalance,
                            onValueChange = { openingBalance = it },
                            label = { Text("Opening Balance ($selectedCurrency)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                        )
                    }

                    3 -> {
                        Text(
                            text = "Optional App Lock",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Add a 4–6 digit PIN (stored as a salted cryptographic hash) or skip to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = {
                                if (it.length <= 6 && it.all(Char::isDigit)) {
                                    pinInput = it
                                    errorMessage = null
                                }
                            },
                            label = { Text("PIN (4–6 digits, leave empty to skip)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = enableBiometric, onCheckedChange = { enableBiometric = it })
                            Text("Enable Biometric Unlock (if available)", color = colors.textPrimary)
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(errorMessage!!, color = colors.expenseCoral, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                if (step < 3) {
                    WizhyPrimaryButton(
                        text = "Continue",
                        onClick = { step++ },
                    )
                } else {
                    WizhyPrimaryButton(
                        text = "Finish Setup",
                        onClick = {
                            scope.launch {
                                if (pinInput.isNotEmpty() && pinInput.length < 4) {
                                    errorMessage = "PIN must be at least 4 digits, or leave empty to skip."
                                    return@launch
                                }
                                container.preferencesRepository.setDefaultCurrency(selectedCurrency)
                                if (accountName.isNotBlank()) {
                                    val openingMinor = MoneyCalculator.parseToMinorUnits(
                                        openingBalance.ifBlank { "0" },
                                        selectedCurrency,
                                        allowZero = true,
                                        allowNegative = accountType == AccountType.CREDIT_CARD,
                                    ) ?: 0L
                                    container.accountRepository.createAccount(
                                        name = accountName,
                                        type = accountType,
                                        currencyCode = selectedCurrency,
                                        openingBalanceMinor = openingMinor,
                                    )
                                }
                                if (pinInput.length >= 4) {
                                    container.preferencesRepository.setPinLock(pinInput, enableBiometric)
                                }
                                container.preferencesRepository.setOnboardingCompleted(true)
                                onCompleted()
                            }
                        },
                    )
                }
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WizhySpacing.minTouchTarget),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Back")
                    }
                }
            }
        }
    }
}
