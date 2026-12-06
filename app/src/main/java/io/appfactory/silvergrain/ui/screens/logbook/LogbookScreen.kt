package io.appfactory.silvergrain.ui.screens.logbook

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.FrameLogEntity
import io.appfactory.silvergrain.data.GearBodyEntity
import io.appfactory.silvergrain.data.RollWithFrameCount
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.platform.AppTier

@Composable
fun LogbookScreen(
    uiState: LogbookUiState,
    tier: AppTier,
    currentMeterAperture: Double,
    currentMeterShutter: Double,
    currentMeterEv100: Double,
    onSelectRoll: (Long) -> Unit,
    onCreateRoll: (NewRollRequest) -> Unit,
    onLogQuickFrame: (Double, Double, Double, String) -> Unit,
    onDeleteFrame: (Long) -> Unit,
    onArchiveRoll: (Long, String, String) -> Unit,
    onAddGearBody: (String, FilmFormat, String, Int, String) -> Unit,
    onDeleteGearBody: (Long) -> Unit,
    onExportRoll: (Boolean) -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNewRollDialog by rememberSaveable { mutableStateOf(false) }
    var showAddGearDialog by rememberSaveable { mutableStateOf(false) }
    var showArchiveDialog by rememberSaveable { mutableStateOf(false) }

    val selectedRoll = uiState.selectedRoll
    val primaryGear = uiState.gearBodies.firstOrNull()

    if (showNewRollDialog) {
        NewFilmRollDialog(
            defaultCameraName = primaryGear?.name ?: "Leica M6 TTL",
            defaultLensName = primaryGear?.defaultLensName ?: "Summicron 50mm f/2",
            defaultFocalMm = primaryGear?.defaultFocalLengthMm ?: 50,
            onCreate = onCreateRoll,
            onDismiss = { showNewRollDialog = false },
        )
    }
    if (showAddGearDialog) {
        AddGearBodyDialog(onAdd = onAddGearBody, onDismiss = { showAddGearDialog = false })
    }
    if (showArchiveDialog && selectedRoll != null) {
        ArchiveRollDialog(
            initialProcess = selectedRoll.devProcess,
            initialNotes = selectedRoll.labNotes,
            onConfirm = { process, notes -> onArchiveRoll(selectedRoll.id, process, notes) },
            onDismiss = { showArchiveDialog = false },
        )
    }

    LogbookListContent(
        uiState = uiState,
        selectedRoll = selectedRoll,
        tier = tier,
        currentMeterAperture = currentMeterAperture,
        currentMeterShutter = currentMeterShutter,
        currentMeterEv100 = currentMeterEv100,
        onSelectRoll = onSelectRoll,
        onNewRoll = { showNewRollDialog = true },
        onLogQuickFrame = onLogQuickFrame,
        onDeleteFrame = onDeleteFrame,
        onOpenArchive = { showArchiveDialog = true },
        onOpenAddGear = { showAddGearDialog = true },
        onDeleteGearBody = onDeleteGearBody,
        onExportRoll = onExportRoll,
        onEnableProPreview = onEnableProPreview,
        modifier = modifier,
    )
}

@Composable
private fun LogbookListContent(
    uiState: LogbookUiState,
    selectedRoll: RollWithFrameCount?,
    tier: AppTier,
    currentMeterAperture: Double,
    currentMeterShutter: Double,
    currentMeterEv100: Double,
    onSelectRoll: (Long) -> Unit,
    onNewRoll: () -> Unit,
    onLogQuickFrame: (Double, Double, Double, String) -> Unit,
    onDeleteFrame: (Long) -> Unit,
    onOpenArchive: () -> Unit,
    onOpenAddGear: () -> Unit,
    onDeleteGearBody: (Long) -> Unit,
    onExportRoll: (Boolean) -> Unit,
    onEnableProPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { LogbookHeaderRow(rollCount = uiState.rolls.size, onNewRoll = onNewRoll) }

        if (uiState.rolls.isNotEmpty()) {
            item {
                RollChipsStrip(
                    rolls = uiState.rolls,
                    selectedRollId = selectedRoll?.id,
                    onSelectRoll = onSelectRoll,
                )
            }
        }

        if (selectedRoll != null) {
            item {
                ActiveRollHeroCard(
                    roll = selectedRoll,
                    tier = tier,
                    onQuickLog = {
                        onLogQuickFrame(
                            currentMeterAperture,
                            currentMeterShutter,
                            currentMeterEv100,
                            context.getString(R.string.logbook_quick_log_note),
                        )
                    },
                    onExportCsv = { onExportRoll(false) },
                    onExportPdf = { onExportRoll(true) },
                    onArchive = onOpenArchive,
                    onEnableProPreview = onEnableProPreview,
                )
            }
        } else {
            item { EmptyLogbookCard(onNewRoll = onNewRoll) }
        }

        item {
            Text(
                text = stringResource(R.string.logbook_frames_header_format, uiState.frames.size),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
        }

        if (uiState.frames.isEmpty()) {
            item { EmptyFramesCard() }
        } else {
            items(uiState.frames, key = { it.id }) { frame ->
                FrameLogRow(frame = frame, onDelete = { onDeleteFrame(frame.id) })
            }
        }

        item {
            GearLockerSection(
                tier = tier,
                gearBodies = uiState.gearBodies,
                onAddBody = onOpenAddGear,
                onDeleteBody = onDeleteGearBody,
                onEnableProPreview = onEnableProPreview,
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun RollChipsStrip(
    rolls: List<RollWithFrameCount>,
    selectedRollId: Long?,
    onSelectRoll: (Long) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        rolls.forEach { roll ->
            FilterChip(
                selected = roll.id == selectedRollId,
                onClick = { onSelectRoll(roll.id) },
                label = {
                    Text(
                        text =
                            stringResource(
                                R.string.logbook_roll_chip_format,
                                roll.title,
                                roll.loggedFrames,
                                roll.totalFrames,
                            ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.testTag("roll_chip_${roll.id}"),
            )
        }
    }
}

@Composable
private fun EmptyFramesCard() {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.logbook_empty_frames),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun LogbookHeaderRow(
    rollCount: Int,
    onNewRoll: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = stringResource(R.string.logbook_title),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.logbook_rolls_tracked_format, rollCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Button(
            onClick = onNewRoll,
            modifier = Modifier.testTag("btn_new_roll"),
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.logbook_btn_new_roll), maxLines = 1)
        }
    }
}

@Composable
private fun ActiveRollHeroCard(
    roll: RollWithFrameCount,
    tier: AppTier,
    onQuickLog: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onArchive: () -> Unit,
    onEnableProPreview: () -> Unit,
) {
    val stock = FilmStockCatalog.findById(roll.stockId)
    val progress = (roll.loggedFrames.toFloat() / roll.totalFrames.coerceAtLeast(1)).coerceIn(0f, 1f)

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
                Text(
                    text = roll.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.logbook_frame_counter_format, roll.loggedFrames, roll.totalFrames),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.testTag("roll_frame_counter"),
                )
            }
            Text(
                text =
                    stringResource(
                        R.string.logbook_roll_meta_format,
                        stock.fullName,
                        roll.ratedIso,
                        roll.cameraName,
                        roll.lensName,
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onQuickLog,
                    modifier = Modifier.weight(1f).testTag("btn_quick_log_frame"),
                ) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.logbook_btn_log_frame), maxLines = 1)
                }
                if (tier == AppTier.PRO) {
                    FilledTonalButton(
                        onClick = onArchive,
                        modifier = Modifier.testTag("btn_archive_roll"),
                    ) {
                        Icon(imageVector = Icons.Default.Archive, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.logbook_btn_lab), maxLines = 1)
                    }
                }
            }
            RollProActionRow(
                tier = tier,
                onExportCsv = onExportCsv,
                onExportPdf = onExportPdf,
                onEnableProPreview = onEnableProPreview,
            )
        }
    }
}

@Composable
private fun RollProActionRow(
    tier: AppTier,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onEnableProPreview: () -> Unit,
) {
    if (tier == AppTier.PRO) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier.weight(1f).testTag("btn_export_csv"),
            ) {
                Icon(imageVector = Icons.Default.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    stringResource(R.string.logbook_btn_exif_csv),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier.weight(1f).testTag("btn_export_pdf"),
            ) {
                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    stringResource(R.string.logbook_btn_sheet_pdf),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        OutlinedButton(
            onClick = onEnableProPreview,
            modifier = Modifier.fillMaxWidth().testTag("btn_pro_preview_banner"),
        ) {
            Text(
                text = stringResource(R.string.logbook_upgrade_pro_banner),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EmptyLogbookCard(onNewRoll: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.logbook_empty_roll_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.logbook_empty_roll_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onNewRoll,
                modifier = Modifier.testTag("btn_empty_new_roll"),
            ) {
                Text(stringResource(R.string.logbook_empty_roll_btn))
            }
        }
    }
}

@Composable
private fun FrameLogRow(
    frame: FrameLogEntity,
    onDelete: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth().testTag("frame_row_${frame.frameNumber}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.logbook_frame_number_format, frame.frameNumber),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.widthIn(min = 36.dp).padding(end = 8.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text =
                        "${ExposureFormatters.formatAperture(frame.aperture)} • " +
                            "${ExposureFormatters.formatShutterSpeed(frame.shutterSeconds)} • " +
                            ExposureFormatters.formatEv(frame.ev100),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        frame.notes.ifBlank {
                            stringResource(R.string.logbook_frame_subtitle_fallback, frame.lensName, frame.iso)
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_delete_frame_${frame.frameNumber}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.logbook_delete_frame_cd, frame.frameNumber),
                )
            }
        }
    }
}

@Composable
private fun GearLockerSection(
    tier: AppTier,
    gearBodies: List<GearBodyEntity>,
    onAddBody: () -> Unit,
    onDeleteBody: (Long) -> Unit,
    onEnableProPreview: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.logbook_gear_title),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (tier == AppTier.PRO) {
                    FilledTonalButton(
                        onClick = onAddBody,
                        modifier = Modifier.testTag("btn_add_gear"),
                    ) {
                        Text(stringResource(R.string.logbook_gear_add_body_btn), maxLines = 1)
                    }
                }
            }
            if (tier != AppTier.PRO) {
                Text(
                    text = stringResource(R.string.logbook_gear_pro_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onEnableProPreview,
                    modifier = Modifier.testTag("btn_gear_explore_pro"),
                ) {
                    Text(
                        stringResource(R.string.logbook_gear_explore_pro),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else if (gearBodies.isEmpty()) {
                Text(
                    text = stringResource(R.string.logbook_gear_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                gearBodies.forEach { body ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(body.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            Text(
                                text = "${body.defaultLensName} • ${body.mount}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteBody(body.id) },
                            modifier = Modifier.testTag("btn_delete_gear_${body.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.logbook_gear_remove_cd, body.name),
                            )
                        }
                    }
                }
            }
        }
    }
}
