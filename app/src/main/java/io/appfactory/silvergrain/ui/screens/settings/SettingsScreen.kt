package io.appfactory.silvergrain.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.BuildConfig
import io.appfactory.silvergrain.data.MeterPreferences
import io.appfactory.silvergrain.data.ThemeMode
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthCapabilities
import io.appfactory.silvergrain.platform.CloudSyncState
import io.appfactory.silvergrain.platform.DistributionInfo
import java.util.Locale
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

    if (showClearCacheConfirm) {
        ClearCacheConfirmDialog(
            onConfirm = {
                showClearCacheConfirm = false
                onClearExportCache()
            },
            onDismiss = { showClearCacheConfirm = false },
        )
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
        onExportLocalBackup = onExportLocalBackup,
        onRequestClearCache = { showClearCacheConfirm = true },
        onOpenLegalDoc = onOpenLegalDoc,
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
    onExportLocalBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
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
            text = "Calibration & Settings",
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
        DataAndPrivacyCard(
            onExportLocalBackup = onExportLocalBackup,
            onRequestClearCache = onRequestClearCache,
            onOpenLegalDoc = onOpenLegalDoc,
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
    context: android.content.Context,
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
    if (!opened) onShowMessage("Thank you for shooting with SilverGrain!")
}

private fun shareSilverGrainApp(
    context: android.content.Context,
    onShowMessage: (String) -> Unit,
) {
    val shareText =
        "SilverGrain — Offline analog film light meter, reciprocity timer & roll logbook. " +
            "https://github.com/maansinghsidhu/silver-grain"
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
    runCatching {
        val chooser = Intent.createChooser(intent, "Share SilverGrain")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }.onFailure {
        onShowMessage("Unable to open share sheet right now.")
    }
}

private fun sendSilverGrainFeedback(
    context: android.content.Context,
    onShowMessage: (String) -> Unit,
) {
    val intent =
        Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(
                Intent.EXTRA_SUBJECT,
                "SilverGrain v${BuildConfig.VERSION_NAME} (${DistributionInfo.CHANNEL}) Feedback",
            )
        }
    runCatching {
        val chooser = Intent.createChooser(intent, "Send Feedback")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }.onFailure {
        onShowMessage("Share feedback or open an issue on github.com/maansinghsidhu/silver-grain")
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
            Text("Optical Meter Calibration", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Incident Constant C = ${calibrationC.roundToInt()} (ISO 2720 standard: 250)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Slider(
                value = calibrationC.toFloat(),
                onValueChange = { onCalibrationCChange((it / 10f).roundToInt() * 10.0) },
                valueRange = 200f..350f,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = String.format(Locale.US, "Fine EV Offset: %+.1f stops", evOffset),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Slider(
                value = evOffset.toFloat(),
                onValueChange = { onEvOffsetChange((it * 2f).roundToInt() / 2.0) },
                valueRange = -3f..3f,
                steps = 11,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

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
            Text("Appearance & Tactile Detents", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = { Text(mode.label, maxLines = 1) },
                        modifier = Modifier.testTag("theme_mode_${mode.name}"),
                    )
                }
            }
            SettingsToggleRow(
                label = "Material You Dynamic Color",
                checked = dynamicColor,
                onCheckedChange = onDynamicColorChange,
                testTag = "switch_dynamic_color",
            )
            SettingsToggleRow(
                label = "Mechanical Detent Haptics",
                checked = hapticsEnabled,
                onCheckedChange = onHapticsChange,
                testTag = "switch_haptics",
            )
        }
    }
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

@Composable
private fun DataAndPrivacyCard(
    onExportLocalBackup: () -> Unit,
    onRequestClearCache: () -> Unit,
    onOpenLegalDoc: (LegalDocType) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportLocalBackup,
                    modifier = Modifier.weight(1f).testTag("btn_export_backup"),
                ) {
                    Icon(imageVector = Icons.Default.Backup, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Backup JSON", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onRequestClearCache,
                    modifier = Modifier.weight(1f).testTag("btn_clear_cache"),
                ) {
                    Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear Cache", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(
                    onClick = { onOpenLegalDoc(LegalDocType.PRIVACY) },
                    modifier = Modifier.testTag("btn_privacy_policy"),
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Privacy Policy", maxLines = 1)
                }
                TextButton(
                    onClick = { onOpenLegalDoc(LegalDocType.TERMS) },
                    modifier = Modifier.testTag("btn_terms_of_service"),
                ) {
                    Icon(imageVector = Icons.Default.Gavel, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Terms", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AboutAndGrowthCard(
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onSendFeedback: () -> Unit,
    onOpenLicenses: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("About SilverGrain", style = MaterialTheme.typography.titleMedium)
            Text(
                text =
                    "Quick Tools: Add the Quick Settings Tile ('Instant EV Light Meter'), " +
                        "Glance Widget ('Loaded Film Roll'), or long-press the app icon for Shortcuts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRateApp, modifier = Modifier.weight(1f).testTag("btn_rate_app")) {
                    Icon(imageVector = Icons.Default.StarRate, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rate", maxLines = 1)
                }
                OutlinedButton(onClick = onShareApp, modifier = Modifier.weight(1f).testTag("btn_share_app")) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }
                OutlinedButton(onClick = onSendFeedback, modifier = Modifier.weight(1f).testTag("btn_send_feedback")) {
                    Icon(imageVector = Icons.Default.Feedback, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Feedback", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                TextButton(onClick = onOpenLicenses, modifier = Modifier.testTag("btn_open_licenses")) {
                    Text("Open-Source Licenses", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp)
                        .testTag("dev_preview_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Developer & Tier Preview",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse preview" else "Expand preview",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SettingsToggleRow(
                        label = "Preview Mode (Free <-> Pro)",
                        checked = tier == AppTier.PRO,
                        onCheckedChange = onToggleProPreview,
                        testTag = "switch_pro_preview",
                    )
                    Text(
                        text =
                            "Locally switch between Free and Pro tiers to inspect every darkroom " +
                                "calculator and export tool before billing is enabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
