package io.appfactory.silvergrain.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.platform.AuthProvider

internal const val STUDIO_PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#silver-grain"
internal const val STUDIO_DELETE_ACCOUNT_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#silver-grain"
private const val MAX_REAUTH_PASSWORD_LEN = 128

internal fun openStudioHubUrl(
    context: Context,
    url: String,
    fallbackMessage: String,
    onShowMessage: (String) -> Unit,
) {
    val opened =
        runCatching {
            val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    if (!opened) {
        onShowMessage(fallbackMessage)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LegalDocumentDialog(
    docType: LegalDocType,
    onShowMessage: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(docType.titleRes)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(docType.bodyRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (docType == LegalDocType.PRIVACY) {
                    TextButton(
                        onClick = {
                            openStudioHubUrl(
                                context = context,
                                url = STUDIO_PRIVACY_POLICY_URL,
                                fallbackMessage = context.getString(R.string.legal_privacy_web_fallback),
                                onShowMessage = onShowMessage,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_privacy_web_link"),
                    ) {
                        Text(stringResource(R.string.legal_privacy_web_link))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_legal_close")) {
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
    onShowMessage: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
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
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                if (step == 1) {
                    TextButton(
                        onClick = {
                            openStudioHubUrl(
                                context = context,
                                url = STUDIO_DELETE_ACCOUNT_URL,
                                fallbackMessage = context.getString(R.string.settings_delete_account_web_fallback),
                                onShowMessage = onShowMessage,
                            )
                        },
                        enabled = !isBusy,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_delete_account_web_link"),
                    ) {
                        Text(stringResource(R.string.settings_delete_account_web_link))
                    }
                }
            }
        },
        confirmButton = {
            DeleteAccountConfirmButton(
                step = step,
                isBusy = isBusy,
                onNextStep = onNextStep,
                onConfirmDelete = onConfirmDelete,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBusy) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun DeleteAccountConfirmButton(
    step: Int,
    isBusy: Boolean,
    onNextStep: () -> Unit,
    onConfirmDelete: () -> Unit,
) {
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
    Dialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        properties =
            DialogProperties(
                dismissOnBackPress = !isBusy,
                dismissOnClickOutside = !isBusy,
                usePlatformDefaultWidth = false,
            ),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .imePadding(),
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
                        onValueChange = { password = it.take(MAX_REAUTH_PASSWORD_LEN) },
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClearCacheConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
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
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_clear_cache_cancel")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
