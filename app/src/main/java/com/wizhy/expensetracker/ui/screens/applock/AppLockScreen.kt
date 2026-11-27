package com.wizhy.expensetracker.ui.screens.applock

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.wizhy.expensetracker.security.PinHasher
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun AppLockScreen(
    pinHash: String?,
    pinSalt: String?,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val canUseBiometric = remember(biometricEnabled) {
        if (!biometricEnabled) false
        else {
            val manager = BiometricManager.from(context)
            manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
                BiometricManager.BIOMETRIC_SUCCESS
        }
    }

    fun launchBiometric() {
        val activity = context as? FragmentActivity ?: return
        val executor = ContextCompat.getMainExecutor(context)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    errorText = errString.toString()
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Wizhy Expense")
            .setSubtitle("Verify your identity to access your financial records")
            .setNegativeButtonText("Use PIN")
            .build()
        prompt.authenticate(info)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.backgroundPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WizhySpacing.xl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = colors.accentPrimary,
                modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            Text(
                text = "Wizhy Expense Locked",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                text = "Enter your PIN to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.xl))

            OutlinedTextField(
                value = pinInput,
                onValueChange = {
                    if (it.length <= 6 && it.all(Char::isDigit)) {
                        pinInput = it
                        errorText = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("PIN (4–6 digits)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            if (errorText != null) {
                Spacer(modifier = Modifier.height(WizhySpacing.sm))
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.expenseCoral,
                )
            }

            Spacer(modifier = Modifier.height(WizhySpacing.lg))
            WizhyPrimaryButton(
                text = "Unlock",
                onClick = {
                    if (pinHash != null && pinSalt != null && PinHasher.verifyPin(pinInput, pinSalt, pinHash)) {
                        onUnlocked()
                    } else {
                        errorText = "Incorrect PIN. Please try again."
                    }
                },
                enabled = pinInput.length >= 4,
            )

            if (canUseBiometric) {
                Spacer(modifier = Modifier.height(WizhySpacing.md))
                OutlinedButton(
                    onClick = ::launchBiometric,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WizhySpacing.minTouchTarget),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Outlined.Fingerprint, contentDescription = null)
                    Text("  Unlock with Biometrics")
                }
            }

            Spacer(modifier = Modifier.height(WizhySpacing.xl))
            Text(
                text = "Recovery note: App Lock is stored offline on your device and does not replace Android device encryption. If you forget your PIN, you can reset the app via Android App Settings → Clear Storage.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
