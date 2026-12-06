package io.appfactory.silvergrain.ui.screens.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.BuildConfig
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.MeterPreferences
import io.appfactory.silvergrain.data.ThemeMode
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppLocaleManager
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthCapabilities
import io.appfactory.silvergrain.platform.CloudSyncState
import io.appfactory.silvergrain.platform.DistributionInfo
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: MeterPreferences,
    tier: AppTier,
    accountState: AccountState,
    authCapabilities: AuthCapabilities,
    syncState: CloudSyncState,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onCalibrationCChange: (Double) -> Unit,
    onEvOffsetChange: (Double) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onExportLocalBackup: () -> Unit,
    onClearExportCache: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showClearCacheConfirm by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }

    if (showClearCacheConfirm) {
        ClearCacheConfirmDialog(
            onConfirm = {
                showClearCacheConfirm = false
                onClearExportCache()
            },
            onDismiss = { showClearCacheConfirm = false },
        )
    }
    if (showLanguageDialog) {
        LanguagePickerDialog(onDismiss = { showLanguageDialog = false })
    }

    SettingsListContent(
        preferences = preferences,
        tier = tier,
        accountState = accountState,
        authCapabilities = authCapabilities,
        syncState = syncState,
        onOpenAuth = onOpenAuth,
        onOpenSubscription = onOpenSubscription,
        onSyncNow = onSyncNow,
        onRequestLogout = onRequestLogout,
        onRequestDeleteAccount = onRequestDeleteAccount,
        onToggleProPreview = onToggleProPreview,
        onCalibrationCChange = onCalibrationCChange,
        onEvOffsetChange = onEvOffsetChange,
        onThemeModeChange = onThemeModeChange,
        onDynamicColorChange = onDynamicColorChange,
        onHapticsChange = onHapticsChange,
        onOpenLanguagePicker = { showLanguageDialog = true },
        onExportLocalBackup = onExportLocalBackup,
        onRequestClearCache = { showClearCacheConfirm = true },
        onOpenLegalDoc = onOpenLegalDoc,
        onOpenPrivacyWeb = {
            openStudioHubUrl(
                context = context,
                url = STUDIO_PRIVACY_POLICY_URL,
                fallbackMessage = context.getString(R.string.legal_privacy_web_fallback),
                onShowMessage = onShowMessage,
            )
        },
        onOpenDeleteAccountWeb = {
            openStudioHubUrl(
                context = context,
                url = STUDIO_DELETE_ACCOUNT_URL,
                fallbackMessage = context.getString(R.string.settings_delete_account_web_fallback),
                onShowMessage = onShowMessage,
            )
        },
        onRateApp = { openRateApp(context, onShowMessage) },
        onShareApp = { shareSilverGrainApp(context, onShowMessage) },
        onSendFeedback = { sendSilverGrainFeedback(context, onShowMessage) },
        modifier = modifier,
    )
}

@Composable
private fun SettingsListContent(
    preferences: MeterPreferences,
    tier: AppTier,
    accountState: AccountState,
    authCapabilities: AuthCapabilities,
    syncState: CloudSyncState,
    onOpenAuth: () -> Unit,
    onOpenSubscription: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onCalibrationCChange: (Double) -> Unit,
    onEvOffsetChange: (Double) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onExportLocalBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onOpenPrivacyWeb: () -> Unit,
    onOpenDeleteAccountWeb: () -> Unit,
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AccountAndSyncCard(
            accountState = accountState,
            capabilities = authCapabilities,
            syncState = syncState,
            onOpenAuth = onOpenAuth,
            onSyncNow = onSyncNow,
            onRequestLogout = onRequestLogout,
            onRequestDeleteAccount = onRequestDeleteAccount,
            onExportLocalBackup = onExportLocalBackup,
            onOpenDeleteAccountWeb = onOpenDeleteAccountWeb,
        )
        SubscriptionSummaryCard(tier = tier, onOpenSubscription = onOpenSubscription)
        CalibrationCard(
            calibrationC = preferences.calibrationC,
            evOffset = preferences.evOffset,
            onCalibrationCChange = onCalibrationCChange,
            onEvOffsetChange = onEvOffsetChange,
        )
        AppearanceCard(
            themeMode = preferences.themeMode,
            dynamicColor = preferences.dynamicColor,
            hapticsEnabled = preferences.hapticsEnabled,
            onThemeModeChange = onThemeModeChange,
            onDynamicColorChange = onDynamicColorChange,
            onHapticsChange = onHapticsChange,
        )
        LanguageSectionCard(onOpenLanguagePicker = onOpenLanguagePicker)
        DataAndPrivacyCard(
            onExportLocalBackup = onExportLocalBackup,
            onRequestClearCache = onRequestClearCache,
            onOpenLegalDoc = onOpenLegalDoc,
            onOpenPrivacyWeb = onOpenPrivacyWeb,
        )
        AboutAndGrowthCard(
            onRateApp = onRateApp,
            onShareApp = onShareApp,
            onSendFeedback = onSendFeedback,
            onOpenLicenses = { onOpenLegalDoc(LegalDocType.LICENSES) },
        )
        DeveloperPreviewCard(tier = tier, onToggleProPreview = onToggleProPreview)
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun openRateApp(
    context: Context,
    onShowMessage: (String) -> Unit,
) {
    val url =
        if (DistributionInfo.IS_FOSS) {
            "https://github.com/maansinghsidhu/silver-grain"
        } else {
            "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        }
    val opened =
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    if (!opened) onShowMessage(context.getString(R.string.settings_rate_fallback))
}

private fun shareSilverGrainApp(
    context: Context,
    onShowMessage: (String) -> Unit,
) {
    val shareText = context.getString(R.string.settings_share_text)
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    runCatching {
        val chooser = Intent.createChooser(intent, context.getString(R.string.settings_share_chooser))
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }.onFailure {
        onShowMessage(context.getString(R.string.settings_share_error))
    }
}

private fun sendSilverGrainFeedback(
    context: Context,
    onShowMessage: (String) -> Unit,
) {
    val intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(
                Intent.EXTRA_SUBJECT,
                context.getString(
                    R.string.settings_feedback_subject,
                    BuildConfig.VERSION_NAME,
                    DistributionInfo.CHANNEL,
                ),
            )
        }
    runCatching {
        val chooser = Intent.createChooser(intent, context.getString(R.string.settings_feedback_chooser))
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }.onFailure {
        onShowMessage(context.getString(R.string.settings_feedback_error))
    }
}

@Composable
private fun CalibrationCard(
    calibrationC: Double,
    evOffset: Double,
    onCalibrationCChange: (Double) -> Unit,
    onEvOffsetChange: (Double) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.settings_calibration_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.settings_calibration_c_format, calibrationC.roundToInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Slider(
                value = calibrationC.toFloat(),
                onValueChange = { onCalibrationCChange((it / 10f).roundToInt() * 10.0) },
                valueRange = 200f..350f,
                modifier = Modifier.fillMaxWidth().testTag("slider_calibration_c"),
            )
            Text(
                text = stringResource(R.string.settings_ev_offset_format, evOffset),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Slider(
                value = evOffset.toFloat(),
                onValueChange = { onEvOffsetChange((it * 2f).roundToInt() / 2.0) },
                valueRange = -3f..3f,
                steps = 11,
                modifier = Modifier.fillMaxWidth().testTag("slider_ev_offset"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceCard(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hapticsEnabled: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.settings_appearance_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(stringResource(mode.labelRes), maxLines = 1) },
                        modifier = Modifier.testTag("theme_mode_${mode.name}"),
                    )
                }
            }
            SettingsToggleRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = dynamicColor,
                onCheckedChange = onDynamicColorChange,
                testTag = "switch_dynamic_color",
            )
            SettingsToggleRow(
                label = stringResource(R.string.settings_haptics),
                checked = hapticsEnabled,
                onCheckedChange = onHapticsChange,
                testTag = "switch_haptics",
            )
        }
    }
}

@Composable
private fun LanguageSectionCard(onOpenLanguagePicker: () -> Unit) {
    val context = LocalContext.current
    val currentLanguage =
        AppLocaleManager.displayNameForTag(
            AppLocaleManager.getSelectedLocaleTag(context),
            stringResource(R.string.language_system_default),
        )
    Surface(
        onClick = onOpenLanguagePicker,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("btn_language_picker"),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.settings_language_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = currentLanguage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = stringResource(R.string.settings_language_change),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LanguagePickerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val currentTag = AppLocaleManager.getSelectedLocaleTag(context)
    val options =
        listOf(AppLocaleManager.SYSTEM_DEFAULT_TAG to stringResource(R.string.language_system_default)) +
            AppLocaleManager.supportedLocales.map { it.languageTag to it.nativeName }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.settings_language_dialog_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                for ((tag, label) in options) {
                    val selected = currentTag.equals(tag, ignoreCase = true)
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("language_option_${tag.ifEmpty { "system" }}")
                                .selectable(
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        onDismiss()
                                        context.findActivity()?.let { activity ->
                                            AppLocaleManager.setApplicationLocale(activity, tag)
                                        }
                                    },
                                ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_language_cancel"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DataAndPrivacyCard(
    onExportLocalBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onOpenPrivacyWeb: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.settings_data_privacy_title), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportLocalBackup,
                    modifier = Modifier.weight(1f).testTag("btn_export_backup"),
                ) {
                    Icon(imageVector = Icons.Default.Backup, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.settings_btn_backup_json),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onRequestClearCache,
                    modifier = Modifier.weight(1f).testTag("btn_clear_cache"),
                ) {
                    Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        stringResource(R.string.settings_btn_clear_cache),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(
                    onClick = { onOpenLegalDoc(LegalDocType.PRIVACY) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_privacy_policy"),
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.legal_privacy_short), maxLines = 1)
                }
                TextButton(
                    onClick = { onOpenLegalDoc(LegalDocType.TERMS) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_terms_of_service"),
                ) {
                    Icon(imageVector = Icons.Default.Gavel, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.legal_terms_short), maxLines = 1)
                }
                TextButton(
                    onClick = onOpenPrivacyWeb,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_settings_privacy_web"),
                ) {
                    Text(
                        stringResource(R.string.legal_privacy_web_link),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutAndGrowthCard(
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    val compactPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.settings_about_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.settings_about_quick_tools),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRateApp,
                    contentPadding = compactPadding,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_rate_app"),
                ) {
                    Icon(imageVector = Icons.Default.StarRate, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_rate), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onShareApp,
                    contentPadding = compactPadding,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_share_app"),
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_share), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSendFeedback,
                    contentPadding = compactPadding,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("btn_send_feedback"),
                ) {
                    Icon(imageVector = Icons.Default.Feedback, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_feedback), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        stringResource(
                            R.string.settings_version_format,
                            BuildConfig.VERSION_NAME,
                            BuildConfig.VERSION_CODE,
                        ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                TextButton(onClick = onOpenLicenses, modifier = Modifier.testTag("btn_open_licenses")) {
                    Text(
                        stringResource(R.string.settings_open_source_licenses),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeveloperPreviewCard(
    tier: AppTier,
    onToggleProPreview: (Boolean) -> Unit,
) {
    if (!BuildConfig.DEBUG && BuildConfig.FLAVOR != "foss") return
    var expanded by rememberSaveable { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp)
                        .testTag("dev_preview_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dev_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription =
                        stringResource(
                            if (expanded) R.string.settings_dev_collapse_cd else R.string.settings_dev_expand_cd,
                        ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SettingsToggleRow(
                        label = stringResource(R.string.settings_dev_preview_label),
                        checked = tier == AppTier.PRO,
                        onCheckedChange = onToggleProPreview,
                        testTag = "switch_pro_preview",
                    )
                    Text(
                        text = stringResource(R.string.settings_dev_preview_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
