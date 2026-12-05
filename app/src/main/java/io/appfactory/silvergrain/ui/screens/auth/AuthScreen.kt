package io.appfactory.silvergrain.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.platform.AccountAuthRepository
import io.appfactory.silvergrain.platform.AuthCapabilities
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MAX_AUTH_NAME_LEN = 60
private const val MAX_AUTH_EMAIL_LEN = 254
private const val MAX_AUTH_PASSWORD_LEN = 128

@Composable
fun AuthScreen(
    capabilities: AuthCapabilities,
    authRepository: AccountAuthRepository,
    onAuthenticated: (String) -> Unit,
    onContinueOffline: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AuthScreenLayout(
            capabilities = capabilities,
            isSignUpMode = isSignUpMode,
            displayName = displayName,
            email = email,
            password = password,
            passwordVisible = passwordVisible,
            isBusy = isBusy,
            errorMessage = errorMessage,
            onModeChange = { signUp ->
                isSignUpMode = signUp
                errorMessage = null
            },
            onDisplayNameChange = { displayName = it.take(MAX_AUTH_NAME_LEN) },
            onEmailChange = { email = it.take(MAX_AUTH_EMAIL_LEN) },
            onPasswordChange = { password = it.take(MAX_AUTH_PASSWORD_LEN) },
            onTogglePasswordVisible = { passwordVisible = !passwordVisible },
            onOpenForgotPassword = { showResetDialog = true },
            onGoogleSignIn = {
                isBusy = true
                errorMessage = null
                scope.launch {
                    val res = authRepository.signInWithGoogle(context)
                    isBusy = false
                    handleEmailAuthResult(context, res, false, onAuthenticated) { errorMessage = it }
                }
            },
            onEmailSubmit = {
                isBusy = true
                errorMessage = null
                scope.launch {
                    val res =
                        if (isSignUpMode) {
                            authRepository.createAccountWithEmail(displayName, email, password)
                        } else {
                            authRepository.signInWithEmail(email, password)
                        }
                    isBusy = false
                    handleEmailAuthResult(context, res, isSignUpMode, onAuthenticated) { errorMessage = it }
                }
            },
            onContinueOffline = onContinueOffline,
            modifier = modifier,
        )

        if (showResetDialog) {
            PasswordResetDialog(
                initialEmail = email,
                onSendReset = { target ->
                    showResetDialog = false
                    isBusy = true
                    scope.launch {
                        val res = authRepository.sendPasswordReset(target)
                        isBusy = false
                        res
                            .onSuccess { onShowMessage(context.getString(R.string.auth_reset_sent_format, target)) }
                            .onFailure { errorMessage = it.message ?: context.getString(R.string.auth_reset_error) }
                    }
                },
                onDismiss = { showResetDialog = false },
            )
        }
    }
}

private fun handleEmailAuthResult(
    context: android.content.Context,
    result: Result<io.appfactory.silvergrain.platform.AccountState.SignedIn>,
    isSignUpMode: Boolean,
    onAuthenticated: (String) -> Unit,
    onError: (String) -> Unit,
) {
    result
        .onSuccess { signedIn ->
            val msgRes = if (isSignUpMode) R.string.auth_signed_up_format else R.string.auth_signed_in_format
            onAuthenticated(context.getString(msgRes, signedIn.displayName))
        }.onFailure { err ->
            onError(err.message ?: context.getString(R.string.auth_generic_error))
        }
}

@Composable
private fun AuthScreenLayout(
    capabilities: AuthCapabilities,
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isBusy: Boolean,
    errorMessage: String?,
    onModeChange: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onEmailSubmit: () -> Unit,
    onContinueOffline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AuthTopBar(onContinueOffline = onContinueOffline)
        AuthHeroBanner(isSignUpMode = isSignUpMode, capabilities = capabilities)
        if (!capabilities.isSignInSupported) {
            FossOfflinePrivacyCard(onContinueOffline = onContinueOffline)
        } else {
            AuthInteractiveContent(
                isSignUpMode = isSignUpMode,
                displayName = displayName,
                email = email,
                password = password,
                passwordVisible = passwordVisible,
                isBusy = isBusy,
                errorMessage = errorMessage,
                onModeChange = onModeChange,
                onDisplayNameChange = onDisplayNameChange,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
                onOpenForgotPassword = onOpenForgotPassword,
                onGoogleSignIn = onGoogleSignIn,
                onEmailSubmit = onEmailSubmit,
                onContinueOffline = onContinueOffline,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun AuthTopBar(onContinueOffline: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onContinueOffline,
            modifier = Modifier.testTag("btn_auth_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back_to_settings),
            )
        }
        TextButton(
            onClick = onContinueOffline,
            modifier = Modifier.testTag("btn_auth_continue_offline"),
        ) {
            Text(stringResource(R.string.auth_continue_offline), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AuthHeroBanner(
    isSignUpMode: Boolean,
    capabilities: AuthCapabilities,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RangefinderEmblemCanvas(modifier = Modifier.size(96.dp))
            Text(
                text =
                    stringResource(
                        when {
                            !capabilities.isSignInSupported -> R.string.auth_hero_foss_title
                            isSignUpMode -> R.string.auth_hero_signup_title
                            else -> R.string.auth_hero_signin_title
                        },
                    ),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    stringResource(
                        if (capabilities.isSignInSupported) {
                            R.string.auth_hero_play_desc
                        } else {
                            R.string.auth_hero_foss_desc
                        },
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RangefinderEmblemCanvas(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension / 2f - 4.dp.toPx()

        drawCircle(color = colors.surfaceContainerHigh, radius = outerR, center = center)
        drawCircle(
            color = colors.secondary,
            radius = outerR - 4.dp.toPx(),
            center = center,
            style = Stroke(width = 2.5.dp.toPx()),
        )
        drawCircle(
            color = colors.background,
            radius = outerR * 0.62f,
            center = center,
        )
        drawCircle(
            color = colors.outline,
            radius = outerR * 0.62f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // 6-blade optical aperture geometry
        val bladeR = outerR * 0.44f
        for (i in 0 until 6) {
            val a1 = (i * 60.0) * (PI / 180.0)
            val a2 = ((i + 1) * 60.0 + 18.0) * (PI / 180.0)
            val startOffset =
                Offset(
                    center.x + (bladeR * cos(a1)).toFloat(),
                    center.y + (bladeR * sin(a1)).toFloat(),
                )
            val endOffset =
                Offset(
                    center.x + (bladeR * 0.48f * cos(a2)).toFloat(),
                    center.y + (bladeR * 0.48f * sin(a2)).toFloat(),
                )
            drawLine(
                color = colors.secondary.copy(alpha = 0.75f),
                start = startOffset,
                end = endOffset,
                strokeWidth = 1.6.dp.toPx(),
            )
        }

        // Darkroom safelight crimson beacon dot
        drawCircle(
            color = colors.primary,
            radius = 5.dp.toPx(),
            center = Offset(center.x + outerR * 0.56f, center.y - outerR * 0.56f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = 2.dp.toPx(),
            center = Offset(center.x - outerR * 0.14f, center.y - outerR * 0.14f),
        )
    }
}

@Composable
private fun FossOfflinePrivacyCard(onContinueOffline: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Text(stringResource(R.string.auth_foss_card_title), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = stringResource(R.string.auth_foss_card_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onContinueOffline,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.auth_foss_return_btn))
            }
        }
    }
}

@Composable
private fun AuthInteractiveContent(
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isBusy: Boolean,
    errorMessage: String?,
    onModeChange: (Boolean) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onEmailSubmit: () -> Unit,
    onContinueOffline: () -> Unit,
) {
    AuthModeAndGoogleSection(
        isSignUpMode = isSignUpMode,
        isBusy = isBusy,
        errorMessage = errorMessage,
        onModeChange = onModeChange,
        onGoogleSignIn = onGoogleSignIn,
    )
    AuthEmailFormCard(
        isSignUpMode = isSignUpMode,
        displayName = displayName,
        email = email,
        password = password,
        passwordVisible = passwordVisible,
        isBusy = isBusy,
        onDisplayNameChange = onDisplayNameChange,
        onEmailChange = onEmailChange,
        onPasswordChange = onPasswordChange,
        onTogglePasswordVisible = onTogglePasswordVisible,
        onOpenForgotPassword = onOpenForgotPassword,
        onEmailSubmit = onEmailSubmit,
    )
    OutlinedButton(
        onClick = onContinueOffline,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().testTag("btn_auth_skip"),
    ) {
        Text(stringResource(R.string.auth_skip_offline_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AuthModeAndGoogleSection(
    isSignUpMode: Boolean,
    isBusy: Boolean,
    errorMessage: String?,
    onModeChange: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = !isSignUpMode,
            onClick = { onModeChange(false) },
            label = { Text(stringResource(R.string.auth_mode_signin), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.weight(1f).testTag("auth_mode_signin"),
        )
        FilterChip(
            selected = isSignUpMode,
            onClick = { onModeChange(true) },
            label = { Text(stringResource(R.string.auth_mode_signup), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.weight(1f).testTag("auth_mode_signup"),
        )
    }
    Button(
        onClick = onGoogleSignIn,
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_google_signin"),
    ) {
        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Icon(imageVector = Icons.Default.AccountCircle, contentDescription = null)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.auth_google_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.auth_or_email),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
    if (errorMessage != null) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
        ) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

@Composable
private fun AuthEmailFormCard(
    isSignUpMode: Boolean,
    displayName: String,
    email: String,
    password: String,
    passwordVisible: Boolean,
    isBusy: Boolean,
    onDisplayNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onEmailSubmit: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (isSignUpMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
                    label = { Text(stringResource(R.string.auth_name_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth().testTag("input_auth_name"),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.auth_email_label)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth().testTag("input_auth_email"),
            )
            PasswordField(
                password = password,
                passwordVisible = passwordVisible,
                isBusy = isBusy,
                onPasswordChange = onPasswordChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
                onEmailSubmit = onEmailSubmit,
            )
            if (!isSignUpMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = onOpenForgotPassword,
                        modifier = Modifier.testTag("btn_forgot_password"),
                    ) {
                        Text(stringResource(R.string.auth_forgot_password_btn), maxLines = 1)
                    }
                }
            }
            Button(
                onClick = onEmailSubmit,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_email_auth_submit"),
            ) {
                Text(
                    text =
                        stringResource(
                            if (isSignUpMode) R.string.auth_submit_signup else R.string.auth_submit_signin,
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PasswordField(
    password: String,
    passwordVisible: Boolean,
    isBusy: Boolean,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onEmailSubmit: () -> Unit,
) {
    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text(stringResource(R.string.auth_password_label)) },
        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = onTogglePasswordVisible) {
                Icon(
                    imageVector =
                        if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription =
                        stringResource(
                            if (passwordVisible) {
                                R.string.auth_hide_password_cd
                            } else {
                                R.string.auth_show_password_cd
                            },
                        ),
                )
            }
        },
        visualTransformation =
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (!isBusy) onEmailSubmit() }),
        modifier = Modifier.fillMaxWidth().testTag("input_auth_password"),
    )
}

@Composable
private fun PasswordResetDialog(
    initialEmail: String,
    onSendReset: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var resetEmail by rememberSaveable(initialEmail) { mutableStateOf(initialEmail) }
    BackHandler(onBack = onDismiss)
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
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
                    text = stringResource(R.string.auth_reset_title),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                )
                Text(
                    text = stringResource(R.string.auth_reset_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it.take(MAX_AUTH_EMAIL_LEN) },
                    label = { Text(stringResource(R.string.auth_email_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("input_reset_email"),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSendReset(resetEmail) },
                        enabled = resetEmail.isNotBlank(),
                        modifier = Modifier.testTag("btn_send_reset"),
                    ) {
                        Text(stringResource(R.string.auth_reset_send_btn))
                    }
                }
            }
        }
    }
}
