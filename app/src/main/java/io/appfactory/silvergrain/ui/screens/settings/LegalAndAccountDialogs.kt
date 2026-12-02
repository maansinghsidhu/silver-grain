package io.appfactory.silvergrain.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.platform.AuthProvider

enum class LegalDocType(
    val title: String,
    val body: String,
) {
    PRIVACY(
        title = "SilverGrain Privacy Policy",
        body =
            "SilverGrain is built offline-first. Your light meter readings, film rolls, frame notes, " +
                "and camera gear stay stored locally on your device.\n\n" +
                "• FOSS Builds (F-Droid / GitHub): Zero telemetry, zero analytics, zero Google Play " +
                "Services, and zero network account dependencies.\n\n" +
                "• Google Play Builds: Account sign-in and Cloud Backup are 100% optional. When signed in, " +
                "your encrypted backup snapshot and meter preferences are stored solely in SilverGrain's " +
                "isolated database under your private user ID.\n\n" +
                "• Account Deletion: You may permanently delete your cloud account and synced cloud data " +
                "at any time from Settings -> Account -> Delete Account.",
    ),
    TERMS(
        title = "SilverGrain Terms of Service",
        body =
            "SilverGrain is provided under the Apache License 2.0.\n\n" +
                "• Optical & Darkroom Guidance: EV readings, Schwarzschild reciprocity estimates, " +
                "hyperfocal calculations, and darkroom recommendations are tools to assist your analog " +
                "photography workflow. Always bracket critical exposures.\n\n" +
                "• Subscriptions: Pro features unlock locally or via Google Play Billing when active. " +
                "Subscriptions may be managed or canceled anytime in Google Play Subscriptions.",
    ),
    LICENSES(
        title = "Open-Source Licenses",
        body =
            "SilverGrain is open-source software (Apache 2.0).\n\n" +
                "Bundled open-source components include:\n" +
                "• Kotlin & Jetpack Compose / Material 3 (Apache 2.0)\n" +
                "• AndroidX Room, DataStore & Glance (Apache 2.0)\n" +
                "• Syne, Instrument Sans & JetBrains Mono fonts (SIL Open Font License 1.1)",
    ),
}

@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(docType.title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = docType.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Out of Cloud Sync?") },
        text = {
            Text(
                text =
                    "Your local film rolls, logged frames, gear locker, and meter calibration " +
                        "stay safe on this device. Cloud sync will pause until you sign in again.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("btn_confirm_logout"),
            ) {
                Text("Log Out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun DeleteAccountStepDialog(
    step: Int,
    isBusy: Boolean,
    onNextStep: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Text(
                text =
                    if (step == 1) {
                        "Delete Cloud Account?"
                    } else {
                        "Confirm Permanent Deletion"
                    },
            )
        },
        text = {
            Text(
                text =
                    if (step == 1) {
                        "This will permanently delete your SilverGrain cloud account and synced cloud " +
                            "backups. Your local on-device film rolls will remain safe on this phone."
                    } else {
                        "This action cannot be undone. Your cloud credentials and synced cloud data " +
                            "will be permanently erased."
                    },
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = onNextStep,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_step_one"),
                ) {
                    Text("Continue")
                }
            } else {
                Button(
                    onClick = onConfirmDelete,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_confirm_final"),
                ) {
                    Text(if (isBusy) "Deleting..." else "Permanently Delete")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun ReauthBeforeDeleteDialog(
    provider: AuthProvider,
    email: String,
    isBusy: Boolean,
    errorMessage: String?,
    onReauthGoogle: () -> Unit,
    onReauthPassword: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = { Text("Verify Sign-In to Delete") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text =
                        if (provider == AuthProvider.GOOGLE_FIREBASE) {
                            "For your security, verify your Google account ($email) before deleting your cloud data."
                        } else {
                            "For your security, enter your password for $email before deleting your cloud data."
                        },
                    style = MaterialTheme.typography.bodySmall,
                )
                if (provider != AuthProvider.GOOGLE_FIREBASE) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("input_reauth_password"),
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            if (provider == AuthProvider.GOOGLE_FIREBASE) {
                Button(
                    onClick = onReauthGoogle,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("btn_reauth_google"),
                ) {
                    Text(if (isBusy) "Verifying..." else "Verify with Google")
                }
            } else {
                Button(
                    onClick = { onReauthPassword(password) },
                    enabled = !isBusy && password.isNotBlank(),
                    modifier = Modifier.testTag("btn_reauth_password"),
                ) {
                    Text(if (isBusy) "Verifying..." else "Verify & Delete")
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, enabled = !isBusy) {
                Text("Cancel")
            }
        },
    )
}

@Composable
fun ClearCacheConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Export Cache?") },
        text = {
            Text(
                text =
                    "Removes temporary exported CSV, PDF, and JSON files from app cache. " +
                        "Your logged film rolls and gear stay intact.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_clear_cache")) {
                Text("Clear Cache")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
