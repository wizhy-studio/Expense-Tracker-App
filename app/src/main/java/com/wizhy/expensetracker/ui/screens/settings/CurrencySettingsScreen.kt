package com.wizhy.expensetracker.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wizhy.expensetracker.domain.model.SupportedCurrencies
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun CurrencySettingsScreen(
    currentCurrencyCode: String,
    onSelectCurrency: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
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
            Text("Default Currency", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        }

        WizhyCard {
            Text(
                "Existing transactions preserve their original ISO 4217 currency. Changing the default currency applies to new accounts, budgets, and primary dashboard summaries.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        WizhyCard {
            SupportedCurrencies.all.forEach { info ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = WizhySpacing.minTouchTarget)
                        .clickable { onSelectCurrency(info.code) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = info.code == currentCurrencyCode,
                        onClick = { onSelectCurrency(info.code) },
                    )
                    Column(modifier = Modifier.padding(start = WizhySpacing.sm)) {
                        Text("${info.code} (${info.symbol})", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text("${info.displayName} • ${info.minorUnitDigits} decimals", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
