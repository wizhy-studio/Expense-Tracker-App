package com.wizhy.expensetracker.ui.screens.export_backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import com.wizhy.expensetracker.AppContainer
import com.wizhy.expensetracker.domain.usecase.ExportEngine
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ExportBackupScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var statusText by remember { mutableStateOf<String?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val txs = container.transactionRepository.observeAll().first()
                val accs = container.accountRepository.observeAccountsWithBalances(true).first()
                    .associate { it.account.id to it.account }
                val cats = container.categoryRepository.observeAll().first().associateBy { it.id }
                val csv = ExportEngine.generateCsv(txs, accs, cats)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                }
            }.onSuccess {
                statusText = "CSV exported successfully."
            }.onFailure {
                statusText = "CSV export failed: ${it.message}"
            }
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val txs = container.transactionRepository.observeAll().first()
                val accs = container.accountRepository.observeAccountsWithBalances(true).first()
                    .associate { it.account.id to it.account }
                val cats = container.categoryRepository.observeAll().first().associateBy { it.id }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        ExportEngine.writePdf(out, txs, accs, cats)
                    }
                }
            }.onSuccess {
                statusText = "PDF report exported successfully."
            }.onFailure {
                statusText = "PDF export failed: ${it.message}"
            }
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { container.backupRepository.createBackupJson() }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }
            }.onSuccess {
                statusText = "Local JSON backup saved to your selected folder."
            }.onFailure {
                statusText = "Backup failed: ${it.message}"
            }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("Unable to read selected file.")
                }
            }.onSuccess { content ->
                pendingRestoreJson = content
            }.onFailure {
                statusText = "Could not open backup file: ${it.message}"
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(WizhySpacing.lg),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
            }
            Text("Export & Backup", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        }

        WizhyCard {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = colors.warningAmber)
                Text(
                    text = "Security Notice: Exported CSV, PDF, and JSON backup files are unencrypted and contain sensitive financial records. Store them in a secure location and never upload them to untrusted services.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }

        if (statusText != null) {
            WizhyCard {
                Text(statusText!!, style = MaterialTheme.typography.bodyMedium, color = colors.accentPrimary)
            }
        }

        WizhyCard {
            Text("Export Transactions", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            WizhyPrimaryButton(
                text = "Export CSV",
                onClick = { csvLauncher.launch("wizhy_transactions.csv") },
            )
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            OutlinedButton(
                onClick = { pdfLauncher.launch("wizhy_transactions.pdf") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Export PDF Report")
            }
        }

        WizhyCard {
            Text("Local Backup & Restore", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                "Saves a complete versioned JSON snapshot (schema v1) to the folder you choose on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            WizhyPrimaryButton(
                text = "Create Local Backup",
                onClick = { backupLauncher.launch("wizhy_expense_backup.json") },
            )
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            OutlinedButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json")) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Restore from Backup")
            }
        }
    }

    if (pendingRestoreJson != null) {
        AlertDialog(
            onDismissRequest = { pendingRestoreJson = null },
            title = { Text("Replace Existing Data?") },
            text = {
                Text("Restoring this backup will validate the file and replace your current accounts, transactions, budgets, and schedules. If validation fails, your existing data remains untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val json = pendingRestoreJson!!
                        pendingRestoreJson = null
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                container.backupRepository.restoreFromJson(json)
                            }
                            statusText = result.fold(
                                onSuccess = { p -> "Restored ${p.transactions.size} transactions and ${p.accounts.size} accounts." },
                                onFailure = { err -> "Restore aborted safely: ${err.message}" },
                            )
                        }
                    },
                ) {
                    Text("Restore", color = colors.expenseCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreJson = null }) { Text("Cancel") }
            },
        )
    }
}
