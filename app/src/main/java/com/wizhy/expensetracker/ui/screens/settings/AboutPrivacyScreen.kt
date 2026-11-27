package com.wizhy.expensetracker.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wizhy.expensetracker.BuildConfig
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun AboutPrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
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
            Text("About & Privacy", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        }

        WizhyCard {
            Text("Wizhy Expense", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
            Text("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodyMedium, color = colors.accentPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            Text("Published by Wizhy Studio", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }

        WizhyCard {
            Text("Privacy & Data Storage", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                "• All accounts, transactions, budgets, and preferences are stored locally on your device.\n" +
                    "• No internet permission is requested. No cloud sync, analytics, ads, or SMS reading.\n" +
                    "• Manual exports (CSV, PDF, JSON backup) are saved only where you choose via Android Storage Access Framework.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        WizhyCard {
            Text("Disclaimer", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                "Wizhy Expense is a personal finance tracking utility. It is not a bank, financial institution, tax adviser, or investment adviser.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}
