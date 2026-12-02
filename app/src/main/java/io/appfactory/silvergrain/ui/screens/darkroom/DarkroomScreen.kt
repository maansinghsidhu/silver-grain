package io.appfactory.silvergrain.ui.screens.darkroom

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraRoll
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStock
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.ui.components.FilmStockPickerDialog
import io.appfactory.silvergrain.ui.theme.MonoTabularStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DarkroomScreen(
    uiState: DarkroomUiState,
    tier: AppTier,
    currentEv100: Double,
    onSelectTab: (DarkroomTab) -> Unit,
    onSelectStock: (FilmStock) -> Unit,
    onMeteredSecondsChange: (Double) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDofFormatChange: (FilmFormat) -> Unit,
    onDofFocalChange: (Double) -> Unit,
    onDofApertureChange: (Double) -> Unit,
    onDofFocusChange: (Double) -> Unit,
    onApplySunny16Ev: (Double) -> Unit,
    onAdvisorNotesChange: (String) -> Unit,
    onRequestAdvice: () -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showStockPicker by rememberSaveable { mutableStateOf(false) }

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
        Text(
            text = "Darkroom & Pro Optics",
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DarkroomTab.entries.forEach { tab ->
                FilterChip(
                    selected = uiState.selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    label = { Text(tab.label, maxLines = 1) },
                    modifier = Modifier.testTag("darkroom_tab_${tab.name}"),
                )
            }
        }

        if (tier != AppTier.PRO) {
            ProLockedBanner(onEnableProPreview = onEnableProPreview)
        } else {
            when (uiState.selectedTab) {
                DarkroomTab.RECIPROCITY ->
                    ReciprocitySection(
                        uiState = uiState,
                        onPickStock = { showStockPicker = true },
                        onMeteredSecondsChange = onMeteredSecondsChange,
                        onToggleTimer = onToggleTimer,
                        onResetTimer = onResetTimer,
                    )

                DarkroomTab.OPTICS ->
                    OpticsAndSunny16Section(
                        uiState = uiState,
                        onFormatChange = onDofFormatChange,
                        onFocalChange = onDofFocalChange,
                        onApertureChange = onDofApertureChange,
                        onFocusChange = onDofFocusChange,
                        onApplySunny16Ev = onApplySunny16Ev,
                    )

                DarkroomTab.ADVISOR ->
                    AiAdvisorSection(
                        uiState = uiState,
                        currentEv100 = currentEv100,
                        onPickStock = { showStockPicker = true },
                        onNotesChange = onAdvisorNotesChange,
                        onRequestAdvice = onRequestAdvice,
                    )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ProLockedBanner(onEnableProPreview: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "SilverGrain Pro Suite",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text =
                    "Unlock Schwarzschild reciprocity countdown timer, hyperfocal Depth-of-Field calculator, " +
                        "Sunny-16 reference, and AI Darkroom & Exposure Advisor.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Button(
                onClick = onEnableProPreview,
                modifier = Modifier.fillMaxWidth().testTag("btn_unlock_pro_preview"),
            ) {
                Text("Explore SilverGrain Pro Plans", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ReciprocitySection(
    uiState: DarkroomUiState,
    onPickStock: () -> Unit,
    onMeteredSecondsChange: (Double) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
) {
    val rec = uiState.reciprocity
    val progress =
        if (uiState.totalTimerSeconds > 0) {
            uiState.remainingSeconds.toFloat() / uiState.totalTimerSeconds.toFloat()
        } else {
            0f
        }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(onClick = onPickStock, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = Icons.Default.CameraRoll, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(uiState.selectedStock.fullName, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            ReciprocityTimerRing(
                progress = progress,
                remainingSeconds = uiState.remainingSeconds,
                timerCompleted = uiState.timerCompleted,
            )

            Text(
                text =
                    "Metered ${ExposureFormatters.formatDuration(rec.meteredSeconds)} -> " +
                        "Corrected ${ExposureFormatters.formatDuration(rec.correctedSeconds)} " +
                        String.format(Locale.US, "(+%.1f EV)", rec.addedStops),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = rec.formulaSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = uiState.meteredSeconds.toFloat().coerceIn(1f, 240f),
                onValueChange = { onMeteredSecondsChange(it.roundToInt().toDouble()) },
                valueRange = 1f..240f,
                modifier = Modifier.fillMaxWidth().testTag("slider_reciprocity_seconds"),
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggleTimer,
                    modifier = Modifier.weight(1.3f).testTag("btn_timer_start"),
                ) {
                    Icon(
                        imageVector = if (uiState.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.timerRunning) "Pause" else "Start Bulb",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onResetTimer,
                    modifier = Modifier.weight(1f).testTag("btn_timer_reset"),
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ReciprocityTimerRing(
    progress: Float,
    remainingSeconds: Int,
    timerCompleted: Boolean,
) {
    val ringTrack = MaterialTheme.colorScheme.outlineVariant
    val ringActive = MaterialTheme.colorScheme.primary
    Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(168.dp)) {
            drawArc(
                color = ringTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = ringActive,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = ExposureFormatters.formatDuration(remainingSeconds.toDouble()),
                style = MonoTabularStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("timer_readout"),
            )
            Text(
                text = if (timerCompleted) "SHUTTER CLOSE" else "BULB TIMER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun OpticsAndSunny16Section(
    uiState: DarkroomUiState,
    onFormatChange: (FilmFormat) -> Unit,
    onFocalChange: (Double) -> Unit,
    onApertureChange: (Double) -> Unit,
    onFocusChange: (Double) -> Unit,
    onApplySunny16Ev: (Double) -> Unit,
) {
    DofCalculatorCard(
        uiState = uiState,
        onFormatChange = onFormatChange,
        onFocalChange = onFocalChange,
        onApertureChange = onApertureChange,
        onFocusChange = onFocusChange,
    )
    Sunny16ReferenceCard(onApplySunny16Ev = onApplySunny16Ev)
}

@Composable
private fun DofCalculatorCard(
    uiState: DarkroomUiState,
    onFormatChange: (FilmFormat) -> Unit,
    onFocalChange: (Double) -> Unit,
    onApertureChange: (Double) -> Unit,
    onFocusChange: (Double) -> Unit,
) {
    val dof = uiState.dofResult
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Hyperfocal & Depth of Field", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilmFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = uiState.dofFormat == fmt,
                        onClick = { onFormatChange(fmt) },
                        label = { Text(fmt.label, maxLines = 1) },
                    )
                }
            }
            Text(
                text =
                    String.format(
                        Locale.US,
                        "Hyperfocal: %.2fm • Near: %.2fm • Far: %s",
                        dof.hyperfocalMeters,
                        dof.nearLimitMeters,
                        if (dof.isInfinityFar) "Infinity" else String.format(Locale.US, "%.2fm", dof.farLimitMeters),
                    ),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.testTag("dof_readout"),
            )
            Text(
                text = "Focal Length: ${uiState.dofFocalLengthMm.roundToInt()}mm",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = uiState.dofFocalLengthMm.toFloat(),
                onValueChange = { onFocalChange(it.roundToInt().toDouble()) },
                valueRange = 24f..200f,
            )
            Text(
                text = "Focus Distance: ${String.format(Locale.US, "%.1fm", uiState.dofFocusMeters)}",
                style = MaterialTheme.typography.labelLarge,
            )
            Slider(
                value = uiState.dofFocusMeters.toFloat(),
                onValueChange = { onFocusChange((it * 2f).roundToInt() / 2.0) },
                valueRange = 0.5f..25f,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(1.4, 2.0, 2.8, 4.0, 5.6, 8.0, 11.0, 16.0, 22.0).forEach { fStop ->
                    FilterChip(
                        selected = uiState.dofAperture == fStop,
                        onClick = { onApertureChange(fStop) },
                        label = { Text(ExposureFormatters.formatAperture(fStop), maxLines = 1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun Sunny16ReferenceCard(onApplySunny16Ev: (Double) -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sunny-16 Visual Reference", style = MaterialTheme.typography.titleLarge)
            OpticalExposureEngine.sunny16Conditions.forEach { cond ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "${cond.title} (${cond.apertureHint})",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = cond.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    FilledTonalButton(onClick = { onApplySunny16Ev(cond.ev100) }) {
                        Text("EV ${cond.ev100.roundToInt()}", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAdvisorSection(
    uiState: DarkroomUiState,
    currentEv100: Double,
    onPickStock: () -> Unit,
    onNotesChange: (String) -> Unit,
    onRequestAdvice: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI Darkroom & Exposure Advisor", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Engine: ${uiState.advisorEngineLabel} • Scene ${ExposureFormatters.formatEv(currentEv100)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            FilledTonalButton(onClick = onPickStock, modifier = Modifier.fillMaxWidth()) {
                Text("Film Stock: ${uiState.selectedStock.fullName}", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedTextField(
                value = uiState.advisorSceneNotes,
                onValueChange = onNotesChange,
                label = { Text("Scene lighting or mood (optional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("ai_scene_notes"),
            )
            Button(
                onClick = onRequestAdvice,
                enabled = !uiState.advisorLoading,
                modifier = Modifier.fillMaxWidth().testTag("btn_ai_advise"),
            ) {
                if (uiState.advisorLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyze Exposure & Darkroom Plan", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    uiState.advisorResult?.let { advice ->
        AdvisorResultCard(advice = advice)
    }
}

@Composable
private fun AdvisorResultCard(advice: AdvisorRecommendation) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth().testTag("ai_advisor_result"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(advice.headline, style = MaterialTheme.typography.titleMedium)
            Text(
                text = advice.engineBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            AdvisorLine("Push / Pull", advice.pushPullAdvice)
            AdvisorLine("Metering Strategy", advice.meteringStrategy)
            AdvisorLine("Filter Compensation", advice.filterGuidance)
            AdvisorLine("Darkroom Recipe", advice.darkroomRecipe)
        }
    }
}

@Composable
private fun AdvisorLine(
    label: String,
    body: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}
