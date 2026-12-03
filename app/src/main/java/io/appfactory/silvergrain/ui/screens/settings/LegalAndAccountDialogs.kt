package io.appfactory.silvergrain.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.platform.AuthProvider

@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(docType.titleRes)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(docType.bodyRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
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
        title = { Text(stringResource(R.string.settings_logout_title)) },
        text = {
            Text(
                text = stringResource(R.string.settings_logout_body),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("btn_confirm_logout"),
            ) {
                Text(stringResource(R.string.settings_btn_log_out))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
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
                    stringResource(
                        if (step == 1) {
                            R.string.settings_delete_account_title_step1
                        } else {
                            R.string.settings_delete_account_title_step2
                        },
                    ),
            )
        },
        text = {
            Text(
                text =
                    stringResource(
                        if (step == 1) {
                            R.string.settings_delete_account_body_step1
                        } else {
                            R.string.settings_delete_account_body_step2
                        },
                    ),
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
                    Text(stringResource(R.string.action_continue))
                }
            } else {
                Button(
                    onClick = onConfirmDelete,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_delete_confirm_final"),
                ) {
                    Text(
                        stringResource(
                            if (isBusy) R.string.settings_deleting else R.string.settings_delete_permanently,
                        ),
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text(stringResource(R.string.action_cancel))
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
    BackHandler(enabled = !isBusy, onBack = onDismiss)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (!isBusy) onDismiss() },
                ).imePadding()
                .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_reauth_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text =
                        stringResource(
                            if (provider == AuthProvider.GOOGLE_FIREBASE) {
                                R.string.settings_reauth_google_body_format
                            } else {
                                R.string.settings_reauth_password_body_format
                            },
                            email,
                        ),
                    style = MaterialTheme.typography.bodySmall,
                )
                if (provider != AuthProvider.GOOGLE_FIREBASE) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(R.string.settings_reauth_current_password)) },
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
                ReauthDialogActions(
                    provider = provider,
                    isBusy = isBusy,
                    password = password,
                    onReauthGoogle = onReauthGoogle,
                    onReauthPassword = onReauthPassword,
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@Composable
private fun ReauthDialogActions(
    provider: AuthProvider,
    isBusy: Boolean,
    password: String,
    onReauthGoogle: () -> Unit,
    onReauthPassword: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        OutlinedButton(onClick = onDismiss, enabled = !isBusy) {
            Text(stringResource(R.string.action_cancel))
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (provider == AuthProvider.GOOGLE_FIREBASE) {
            Button(
                onClick = onReauthGoogle,
                enabled = !isBusy,
                modifier = Modifier.testTag("btn_reauth_google"),
            ) {
                Text(
                    stringResource(
                        if (isBusy) R.string.settings_reauth_verifying else R.string.settings_reauth_verify_google,
                    ),
                )
            }
        } else {
            Button(
                onClick = { onReauthPassword(password) },
                enabled = !isBusy && password.isNotBlank(),
                modifier = Modifier.testTag("btn_reauth_password"),
            ) {
                Text(
                    stringResource(
                        if (isBusy) R.string.settings_reauth_verifying else R.string.settings_reauth_verify_delete,
                    ),
                )
            }
        }
    }
}

@Composable
fun ClearCacheConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_clear_cache_title)) },
        text = {
            Text(
                text = stringResource(R.string.settings_clear_cache_body),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("btn_confirm_clear_cache")) {
                Text(stringResource(R.string.settings_btn_clear_cache))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
