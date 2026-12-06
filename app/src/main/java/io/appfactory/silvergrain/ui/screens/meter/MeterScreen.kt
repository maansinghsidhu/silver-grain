package io.appfactory.silvergrain.ui.screens.meter

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CameraRoll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.MeterLockMode
import io.appfactory.silvergrain.ui.components.FilmStockPickerDialog
import io.appfactory.silvergrain.ui.components.MechanicalExposureDial
import io.appfactory.silvergrain.ui.components.localizedReciprocityFormula
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MeterScreen(
    uiState: MeterUiState,
    onStepDial: (Int) -> Unit,
    onToggleLockMode: () -> Unit,
    onSelectStock: (io.appfactory.silvergrain.domain.FilmStock) -> Unit,
    onPushPullChange: (Int) -> Unit,
    onCompensationChange: (Double) -> Unit,
    onFilterSelect: (FilterPreset) -> Unit,
    onManualEvChange: (Double) -> Unit,
    onUseManualEvChange: (Boolean) -> Unit,
    onLogFrame: () -> Unit,
    onOpenReciprocity: () -> Unit,
    onDismissOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStockPicker by rememberSaveable { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val solution = uiState.solution

    if (showStockPicker) {
        FilmStockPickerDialog(
            selectedStockId = uiState.selectedStock.id,
            onSelect = onSelectStock,
            onDismiss = { showStockPicker = false },
        )
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MeterTopBar(
            stockName = uiState.selectedStock.fullName,
            effectiveIso = solution.effectiveIso,
            pushPullStops = uiState.pushPullStops,
            onOpenStockPicker = { showStockPicker = true },
            onStepPushPull = onPushPullChange,
        )
        if (!uiState.preferences.onboardingDismissed) {
            CalibrationTipBanner(onDismiss = onDismissOnboarding)
        }
        MechanicalExposureDial(
            solution = solution,
            lockMode = uiState.lockMode,
            apertureIndex = uiState.apertureIndex,
            shutterIndex = uiState.shutterIndex,
            hapticsEnabled = uiState.preferences.hapticsEnabled,
            onStepDial = onStepDial,
        )
        MeterActionAndAlertSection(
            uiState = uiState,
            nextFrameNum = (uiState.activeRoll?.loggedFrames ?: 0) + 1,
            onToggleLockMode = onToggleLockMode,
            onLogFrame = {
                if (uiState.preferences.hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                onLogFrame()
            },
            onOpenReciprocity = onOpenReciprocity,
        )
        EvSourceCard(
            useManualEv = uiState.preferences.useManualEv,
            hasHardwareSensor = uiState.hasHardwareSensor,
            liveLux = uiState.liveLux,
            activeEv100 = uiState.activeEv100,
            manualEv100 = uiState.preferences.manualEv100,
            onUseManualEvChange = onUseManualEvChange,
            onManualEvChange = onManualEvChange,
        )
        CompensationAndFilterCard(
            compensationEv = uiState.compensationEv,
            selectedFilter = uiState.filterPreset,
            onCompensationChange = onCompensationChange,
            onFilterSelect = onFilterSelect,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MeterActionAndAlertSection(
    uiState: MeterUiState,
    nextFrameNum: Int,
    onToggleLockMode: () -> Unit,
    onLogFrame: () -> Unit,
    onOpenReciprocity: () -> Unit,
) {
    val solution = uiState.solution
    MeterModeAndLogRow(
        lockMode = uiState.lockMode,
        activeRollTitle = uiState.activeRoll?.title,
        nextFrameNum = nextFrameNum,
        onToggleLock = onToggleLockMode,
        onLogFrame = onLogFrame,
    )
    if (uiState.activeRoll == null) {
        Text(
            text = stringResource(R.string.meter_load_roll_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (solution.reciprocity.requiresCorrection) {
        ReciprocityAlertCard(
            metered = ExposureFormatters.formatShutterSpeed(solution.reciprocity.meteredSeconds),
            corrected = ExposureFormatters.formatShutterSpeed(solution.reciprocity.correctedSeconds),
            summary = localizedReciprocityFormula(solution.reciprocity),
            onOpenTimer = onOpenReciprocity,
        )
    }
}

@Composable
private fun MeterTopBar(
    stockName: String,
    effectiveIso: Int,
    pushPullStops: Int,
    onOpenStockPicker: () -> Unit,
    onStepPushPull: (Int) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            FilledTonalButton(
                onClick = onOpenStockPicker,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.weight(1f).testTag("btn_stock_picker"),
            ) {
                Icon(imageVector = Icons.Default.CameraRoll, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.meter_stock_ei_format, stockName, effectiveIso),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val pushLabel = if (pushPullStops >= 0) "+$pushPullStops" else "$pushPullStops"
            FilterChip(
                selected = pushPullStops != 0,
                onClick = {
                    val next = if (pushPullStops >= 2) -1 else pushPullStops + 1
                    onStepPushPull(next)
                },
                label = { Text(stringResource(R.string.meter_push_format, pushLabel), maxLines = 1) },
                modifier = Modifier.testTag("chip_push_pull"),
            )
        }
    }
}

@Composable
private fun CalibrationTipBanner(onDismiss: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.meter_tip_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_dismiss_tip"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.meter_tip_dismiss),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MeterModeAndLogRow(
    lockMode: MeterLockMode,
    activeRollTitle: String?,
    nextFrameNum: Int,
    onToggleLock: () -> Unit,
    onLogFrame: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FilledTonalButton(
            onClick = onToggleLock,
            modifier = Modifier.weight(1f).testTag("lock_mode_toggle"),
        ) {
            Icon(imageVector = Icons.Default.Lock, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text =
                    stringResource(
                        if (lockMode == MeterLockMode.APERTURE_PRIORITY) {
                            R.string.meter_lock_av
                        } else {
                            R.string.meter_lock_tv
                        },
                    ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Button(
            onClick = onLogFrame,
            enabled = activeRollTitle != null,
            modifier = Modifier.weight(1.4f).testTag("btn_log_frame"),
        ) {
            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.meter_log_frame_format, nextFrameNum),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ReciprocityAlertCard(
    metered: String,
    corrected: String,
    summary: String,
    onOpenTimer: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = stringResource(R.string.meter_reciprocity_active_format, metered, corrected),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledTonalButton(
                onClick = onOpenTimer,
                modifier = Modifier.testTag("btn_open_reciprocity"),
            ) {
                Icon(imageVector = Icons.Default.Timer, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.meter_reciprocity_timer_btn), maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EvSourceCard(
    useManualEv: Boolean,
    hasHardwareSensor: Boolean,
    liveLux: Float?,
    activeEv100: Double,
    manualEv100: Double,
    onUseManualEvChange: (Boolean) -> Unit,
    onManualEvChange: (Double) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.meter_scene_light_format, ExposureFormatters.formatEv(activeEv100)),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.CenterVertically).padding(end = 8.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.CenterVertically),
                ) {
                    FilterChip(
                        selected = useManualEv,
                        onClick = { onUseManualEvChange(true) },
                        label = { Text(stringResource(R.string.meter_ev_source_manual), maxLines = 1) },
                        modifier = Modifier.testTag("ev_mode_manual"),
                    )
                    FilterChip(
                        selected = !useManualEv,
                        enabled = hasHardwareSensor,
                        onClick = { onUseManualEvChange(false) },
                        label = { Text(stringResource(R.string.meter_ev_source_sensor), maxLines = 1) },
                        modifier = Modifier.testTag("ev_mode_sensor"),
                    )
                }
            }
            if (!useManualEv) {
                if (liveLux != null) {
                    Text(
                        text = stringResource(R.string.meter_ambient_lux_format, liveLux),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.meter_waiting_sensor),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                ManualEvSliderSection(
                    manualEv100 = manualEv100,
                    onManualEvChange = onManualEvChange,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManualEvSliderSection(
    manualEv100: Double,
    onManualEvChange: (Double) -> Unit,
) {
    Slider(
        value = manualEv100.toFloat().coerceIn(0f, 17f),
        onValueChange = { onManualEvChange((it * 2f).roundToInt() / 2.0) },
        valueRange = 0f..17f,
        modifier = Modifier.fillMaxWidth().testTag("slider_manual_ev"),
    )
    val quickPresets =
        listOf(
            R.string.meter_preset_night to 5.0,
            R.string.meter_preset_indoor to 8.0,
            R.string.meter_preset_shade to 12.0,
            R.string.meter_preset_sun to 15.0,
        )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        quickPresets.forEach { (labelRes, ev) ->
            FilterChip(
                selected = kotlin.math.abs(manualEv100 - ev) < 0.25,
                onClick = { onManualEvChange(ev) },
                label = { Text(stringResource(labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("ev_preset_${ev.roundToInt()}"),
            )
        }
    }
}

@Composable
private fun CompensationAndFilterCard(
    compensationEv: Double,
    selectedFilter: FilterPreset,
    onCompensationChange: (Double) -> Unit,
    onFilterSelect: (FilterPreset) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.meter_exposure_comp),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Text(
                    text = stringResource(R.string.meter_ev_comp_value_format, compensationEv),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Slider(
                value = compensationEv.toFloat(),
                onValueChange = { onCompensationChange((it * 2f).roundToInt() / 2.0) },
                valueRange = -3f..3f,
                steps = 11,
                modifier = Modifier.fillMaxWidth().testTag("slider_ev_comp"),
            )
            Text(
                text = stringResource(R.string.meter_filter_factor_format, stringResource(selectedFilter.labelRes)),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = preset == selectedFilter,
                        onClick = { onFilterSelect(preset) },
                        label = { Text("${preset.id.uppercase(Locale.US)} ${preset.shortCode}", maxLines = 1) },
                        modifier = Modifier.testTag("filter_chip_${preset.id}"),
                    )
                }
            }
        }
    }
}
