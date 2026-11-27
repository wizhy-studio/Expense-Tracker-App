package com.wizhy.expensetracker.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhySectionHeader
import com.wizhy.expensetracker.ui.theme.ThemeMode
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenCurrency: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenExportBackup: () -> Unit,
    onOpenAppLock: () -> Unit,
    onOpenAboutPrivacy: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        WizhySectionHeader(
            title = "Settings",
            subtitle = "Accounts, categories, security, and backups",
        )

        WizhyCard {
            Text("Appearance", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Column(modifier = Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(WizhySpacing.minTouchTarget)
                            .selectable(
                                selected = mode == preferences.themeMode,
                                onClick = { onThemeModeSelected(mode) },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == preferences.themeMode, onClick = null)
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
            SettingsNavRow("Accounts & Payment Methods", "Cash, Bank, UPI, Cards", onOpenAccounts)
            SettingsNavRow("Categories", "Manage custom categories", onOpenCategories)
            SettingsNavRow("Default Currency", preferences.defaultCurrencyCode, onOpenCurrency)
            SettingsNavRow("Recurring Transactions", "Automated schedules", onOpenRecurring)
            SettingsNavRow("Export & Local Backup", "CSV, PDF, JSON backup/restore", onOpenExportBackup)
            SettingsNavRow(
                "App Lock",
                if (preferences.appLockEnabled) "Enabled" else "Off",
                onOpenAppLock,
            )
            SettingsNavRow("About & Privacy", "Offline-first policy & version", onOpenAboutPrivacy)
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(WizhySpacing.minTouchTarget),
        ) {
            Text("Delete All Local Data", color = colors.expenseCoral)
        }

        Spacer(modifier = Modifier.height(WizhySpacing.xl))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Local Data?") },
            text = {
                Text("This permanently removes all accounts, transactions, budgets, recurring schedules, and preferences from this device. This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAllData()
                    },
                ) {
                    Text("Delete Everything", color = colors.expenseCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = WizhySpacing.minTouchTarget)
            .clickable(onClick = onClick)
            .padding(vertical = WizhySpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textSecondary,
        )
    }
}
