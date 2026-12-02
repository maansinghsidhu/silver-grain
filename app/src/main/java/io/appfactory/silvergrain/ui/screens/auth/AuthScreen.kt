package io.appfactory.silvergrain.ui.screens.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.platform.AccountAuthRepository
import io.appfactory.silvergrain.platform.AuthCapabilities
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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

    if (showResetDialog) {
        PasswordResetDialog(
            initialEmail = email,
            onSendReset = { targetEmail ->
                showResetDialog = false
                isBusy = true
                scope.launch {
                    val res = authRepository.sendPasswordReset(targetEmail)
                    isBusy = false
                    res
                        .onSuccess {
                            onShowMessage("If an account matches $targetEmail, a reset link is on the way.")
                        }.onFailure { err ->
                            errorMessage = err.message ?: "Unable to send reset email right now."
                        }
                }
            },
            onDismiss = { showResetDialog = false },
        )
    }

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
        onDisplayNameChange = { displayName = it },
        onEmailChange = { email = it },
        onPasswordChange = { password = it },
        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
        onOpenForgotPassword = { showResetDialog = true },
        onGoogleSignIn = {
            isBusy = true
            errorMessage = null
            scope.launch {
                val res = authRepository.signInWithGoogle(context)
                isBusy = false
                res
                    .onSuccess { signedIn -> onAuthenticated("Signed in as ${signedIn.displayName}") }
                    .onFailure { err -> errorMessage = err.message ?: "Google Sign-In couldn't finish." }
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
                handleEmailAuthResult(res, isSignUpMode, onAuthenticated) { errorMessage = it }
            }
        },
        onContinueOffline = onContinueOffline,
        modifier = modifier,
    )
}

private fun handleEmailAuthResult(
    result: Result<io.appfactory.silvergrain.platform.AccountState.SignedIn>,
    isSignUpMode: Boolean,
    onAuthenticated: (String) -> Unit,
    onError: (String) -> Unit,
) {
    result
        .onSuccess { signedIn ->
            val prefix = if (isSignUpMode) "Welcome to SilverGrain Cloud, " else "Signed in as "
            onAuthenticated("$prefix${signedIn.displayName}")
        }.onFailure { err ->
            onError(err.message ?: "Authentication couldn't finish.")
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
                contentDescription = "Back to Settings",
            )
        }
        TextButton(
            onClick = onContinueOffline,
            modifier = Modifier.testTag("btn_auth_continue_offline"),
        ) {
            Text("Continue Offline", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    when {
                        !capabilities.isSignInSupported -> "Offline-First Darkroom"
                        isSignUpMode -> "Create SilverGrain Account"
                        else -> "Sign In to SilverGrain"
                    },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    if (capabilities.isSignInSupported) {
                        "Optional encrypted cloud sync for your 35mm & 120 film rolls, " +
                            "frames, gear locker, and meter calibration."
                    } else {
                        "Your light meter, reciprocity timer, and film logbook live 100% locally " +
                            "with zero cloud accounts or trackers."
                    },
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
                Text("FOSS Pure Offline Mode", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text =
                    "This open-source build excludes Google Play Services and Firebase SDKs. " +
                        "Use Export Local Backup in Settings to save a JSON archive of your film rolls anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onContinueOffline,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Return to App")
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
        Text("Continue Without Account (Offline Mode)", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            label = { Text("Sign In", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.weight(1f).testTag("auth_mode_signin"),
        )
        FilterChip(
            selected = isSignUpMode,
            onClick = { onModeChange(true) },
            label = { Text("Create Account", maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
        Text("Continue with Google", maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = "or with email",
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
                    label = { Text("Photographer Name (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth().testTag("input_auth_name"),
                )
            }
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email Address") },
                leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth().testTag("input_auth_email"),
            )
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisible) {
                        Icon(
                            imageVector =
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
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
            if (!isSignUpMode) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = onOpenForgotPassword,
                        modifier = Modifier.testTag("btn_forgot_password"),
                    ) {
                        Text("Forgot Password?", maxLines = 1)
                    }
                }
            }
            Button(
                onClick = onEmailSubmit,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_email_auth_submit"),
            ) {
                Text(
                    text = if (isSignUpMode) "Create Cloud Account" else "Sign In with Email",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PasswordResetDialog(
    initialEmail: String,
    onSendReset: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var resetEmail by rememberSaveable(initialEmail) { mutableStateOf(initialEmail) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Password", maxLines = 1) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter your account email to receive a password reset link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("input_reset_email"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendReset(resetEmail) },
                enabled = resetEmail.isNotBlank(),
                modifier = Modifier.testTag("btn_send_reset"),
            ) {
                Text("Send Reset Link")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
