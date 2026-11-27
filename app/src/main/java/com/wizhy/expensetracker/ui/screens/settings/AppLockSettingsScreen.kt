package com.wizhy.expensetracker.ui.screens.settings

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.data.preferences.UserPreferences
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun AppLockSettingsScreen(
    preferences: UserPreferences,
    onSetPinLock: (String, Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onDisableAppLock: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var pinInput by remember { mutableStateOf("") }
    var biometricChecked by remember(preferences.biometricEnabled) { mutableStateOf(preferences.biometricEnabled) }
    var status by remember { mutableStateOf<String?>(null) }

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
            Text("App Lock", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        }

        WizhyCard {
            Text(
                text = if (preferences.appLockEnabled) "App Lock is Enabled" else "App Lock is Off",
                style = MaterialTheme.typography.titleMedium,
                color = if (preferences.appLockEnabled) colors.incomeMint else colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                "Your PIN is stored locally using salted PBKDF2WithHmacSHA256 hashing. App Lock protects access to the app UI and does not replace Android device encryption.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }

        if (status != null) {
            WizhyCard {
                Text(status!!, style = MaterialTheme.typography.bodyMedium, color = colors.accentPrimary)
            }
        }

        WizhyCard {
            OutlinedTextField(
                value = pinInput,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinInput = it },
                label = { Text(if (preferences.appLockEnabled) "New PIN (4–6 digits)" else "Set PIN (4–6 digits)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Allow Biometric Unlock", color = colors.textPrimary)
                Switch(
                    checked = biometricChecked,
                    onCheckedChange = {
                        biometricChecked = it
                        if (preferences.appLockEnabled) onToggleBiometric(it)
                    },
                )
            }
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            WizhyPrimaryButton(
                text = if (preferences.appLockEnabled) "Update PIN" else "Enable App Lock",
                onClick = {
                    if (pinInput.length >= 4) {
                        onSetPinLock(pinInput, biometricChecked)
                        pinInput = ""
                        status = "App Lock PIN saved."
                    } else {
                        status = "PIN must be 4 to 6 digits."
                    }
                },
            )
            if (preferences.appLockEnabled) {
                Spacer(modifier = Modifier.height(WizhySpacing.sm))
                OutlinedButton(
                    onClick = {
                        onDisableAppLock()
                        status = "App Lock disabled."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Disable App Lock", color = colors.expenseCoral)
                }
            }
        }
    }
}
