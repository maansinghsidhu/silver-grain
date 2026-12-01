package io.appfactory.silvergrain.ui.screens.settings

import android.app.Activity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import io.appfactory.silvergrain.platform.DistributionInfo
import io.appfactory.silvergrain.platform.EntitlementSource
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: MeterPreferences,
    tier: AppTier,
    entitlementSource: EntitlementSource,
    accountState: AccountState,
    onToggleProPreview: (Boolean) -> Unit,
    onCalibrationCChange: (Double) -> Unit,
    onEvOffsetChange: (Double) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSignIn: (Activity?) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity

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

        TierPreviewCard(
            tier = tier,
            source = entitlementSource,
            onToggleProPreview = onToggleProPreview,
        )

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

        AccountAndDistributionCard(
            accountState = accountState,
            onSignIn = { onSignIn(activity) },
            onSignOut = onSignOut,
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TierPreviewCard(
    tier: AppTier,
    source: EntitlementSource,
    onToggleProPreview: (Boolean) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Free <-> Pro Preview",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                    Text(
                        text = "Active: ${tier.name} (${source.name}) • Billing live: ${BuildConfig.BILLING_ENABLED}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("tier_status_badge"),
                    )
                }
                Switch(
                    checked = tier == AppTier.PRO,
                    onCheckedChange = onToggleProPreview,
                    modifier = Modifier.testTag("switch_pro_preview"),
                )
            }
            Text(
                text =
                    "Test every Free and Pro darkroom feature locally with zero billing wall. " +
                        "Core light meter and film roll logbook are always 100% free and offline.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Material You Dynamic Color",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Switch(
                    checked = dynamicColor,
                    onCheckedChange = onDynamicColorChange,
                    modifier = Modifier.testTag("switch_dynamic_color"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Mechanical Detent Haptics",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Switch(
                    checked = hapticsEnabled,
                    onCheckedChange = onHapticsChange,
                    modifier = Modifier.testTag("switch_haptics"),
                )
            }
        }
    }
}

@Composable
private fun AccountAndDistributionCard(
    accountState: AccountState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Distribution & Optional Profile", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Channel: ${DistributionInfo.CHANNEL}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            when (accountState) {
                AccountState.SignedOut -> {
                    Text(
                        text = "100% offline-first. Optional profile sign-in is never required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onSignIn,
                        modifier = Modifier.testTag("btn_account_signin"),
                    ) {
                        Text(if (DistributionInfo.IS_FOSS) "Use Local Profile" else "Sign In (Optional)")
                    }
                }

                is AccountState.SignedIn -> {
                    Text(
                        text = "${accountState.displayName} (${accountState.provider})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = onSignOut) {
                        Text("Sign Out")
                    }
                }
            }
            Text(
                text =
                    "Android Superpowers: Add the SilverGrain Quick Settings Tile ('Instant EV Light Meter'), " +
                        "Home Screen Glance Widget ('Loaded Film Roll'), or long-press the app icon for Shortcuts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
