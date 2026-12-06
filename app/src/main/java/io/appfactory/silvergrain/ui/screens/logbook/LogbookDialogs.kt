package io.appfactory.silvergrain.ui.screens.logbook

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.ui.components.FilmStockPickerDialog

private const val MAX_ROLL_TEXT_LEN = 80
private const val MAX_MOUNT_LEN = 60
private const val MAX_LAB_NOTES_LEN = 500

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NewFilmRollDialog(
    defaultCameraName: String,
    defaultLensName: String,
    defaultFocalMm: Int,
    onCreate: (NewRollRequest) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var stockId by rememberSaveable { mutableStateOf(FilmStockCatalog.stocks.first().id) }
    var formatName by rememberSaveable { mutableStateOf(FilmFormat.FORMAT_35MM.name) }
    var pushStops by rememberSaveable { mutableIntStateOf(0) }
    var camera by rememberSaveable { mutableStateOf(defaultCameraName) }
    var lens by rememberSaveable { mutableStateOf(defaultLensName) }
    var showStockPicker by rememberSaveable { mutableStateOf(false) }
    val stock = FilmStockCatalog.findById(stockId)
    val format = runCatching { FilmFormat.valueOf(formatName) }.getOrDefault(FilmFormat.FORMAT_35MM)

    if (showStockPicker) {
        FilmStockPickerDialog(
            selectedStockId = stock.id,
            onSelect = { stockId = it.id },
            onDismiss = { showStockPicker = false },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                stringResource(R.string.logbook_dialog_new_roll_title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        text = {
            NewFilmRollDialogBody(
                title = title,
                stockFullName = stock.fullName,
                boxIso = stock.boxIso,
                format = format,
                pushStops = pushStops,
                camera = camera,
                lens = lens,
                onTitleChange = { title = it.take(MAX_ROLL_TEXT_LEN) },
                onPickStock = { showStockPicker = true },
                onFormatSelect = { formatName = it.name },
                onPushSelect = { pushStops = it },
                onCameraChange = { camera = it.take(MAX_ROLL_TEXT_LEN) },
                onLensChange = { lens = it.take(MAX_ROLL_TEXT_LEN) },
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val req = NewRollRequest(title, stock.id, format, pushStops, camera, lens, defaultFocalMm)
                    onCreate(req)
                    onDismiss()
                },
                modifier = Modifier.testTag("dialog_save_roll"),
            ) {
                Text(stringResource(R.string.logbook_dialog_load_roll_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_roll_cancel")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun NewFilmRollDialogBody(
    title: String,
    stockFullName: String,
    boxIso: Int,
    format: FilmFormat,
    pushStops: Int,
    camera: String,
    lens: String,
    onTitleChange: (String) -> Unit,
    onPickStock: () -> Unit,
    onFormatSelect: (FilmFormat) -> Unit,
    onPushSelect: (Int) -> Unit,
    onCameraChange: (String) -> Unit,
    onLensChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.logbook_dialog_roll_title_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("dialog_roll_title"),
        )
        OutlinedButton(
            onClick = onPickStock,
            modifier = Modifier.fillMaxWidth().testTag("dialog_pick_stock"),
        ) {
            Text(
                stringResource(R.string.logbook_dialog_pick_stock_format, stockFullName, boxIso),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FormatAndPushSelectors(
            format = format,
            pushStops = pushStops,
            onFormatSelect = onFormatSelect,
            onPushSelect = onPushSelect,
        )
        RollGearInputs(
            camera = camera,
            lens = lens,
            onCameraChange = onCameraChange,
            onLensChange = onLensChange,
        )
    }
}

@Composable
private fun RollGearInputs(
    camera: String,
    lens: String,
    onCameraChange: (String) -> Unit,
    onLensChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = camera,
        onValueChange = onCameraChange,
        label = { Text(stringResource(R.string.logbook_dialog_camera_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = lens,
        onValueChange = onLensChange,
        label = { Text(stringResource(R.string.logbook_dialog_lens_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun FormatAndPushSelectors(
    format: FilmFormat,
    pushStops: Int,
    onFormatSelect: (FilmFormat) -> Unit,
    onPushSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilmFormat.entries.forEach { item ->
            FilterChip(
                selected = format == item,
                onClick = { onFormatSelect(item) },
                label = { Text(stringResource(item.labelRes), maxLines = 1) },
                modifier = Modifier.testTag("roll_format_${item.name}"),
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(-1, 0, 1, 2).forEach { stop ->
            val label =
                when {
                    stop == 0 -> stringResource(R.string.logbook_dialog_push_box)
                    stop > 0 -> "+$stop"
                    else -> "$stop"
                }
            FilterChip(
                selected = pushStops == stop,
                onClick = { onPushSelect(stop) },
                label = { Text(label, maxLines = 1) },
                modifier = Modifier.testTag("roll_push_$stop"),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AddGearBodyDialog(
    onAdd: (String, FilmFormat, String, Int, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var lens by rememberSaveable { mutableStateOf("50mm f/1.4") }
    var mount by rememberSaveable { mutableStateOf("Nikon F") }
    var formatName by rememberSaveable { mutableStateOf(FilmFormat.FORMAT_35MM.name) }
    val format = runCatching { FilmFormat.valueOf(formatName) }.getOrDefault(FilmFormat.FORMAT_35MM)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.logbook_dialog_add_gear_title), maxLines = 1) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(MAX_ROLL_TEXT_LEN) },
                    label = { Text(stringResource(R.string.logbook_dialog_gear_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_gear_name"),
                )
                OutlinedTextField(
                    value = lens,
                    onValueChange = { lens = it.take(MAX_ROLL_TEXT_LEN) },
                    label = { Text(stringResource(R.string.logbook_dialog_default_lens_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mount,
                    onValueChange = { mount = it.take(MAX_MOUNT_LEN) },
                    label = { Text(stringResource(R.string.logbook_dialog_lens_mount_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilmFormat.entries.forEach { item ->
                        FilterChip(
                            selected = format == item,
                            onClick = { formatName = item.name },
                            label = { Text(stringResource(item.labelRes), maxLines = 1) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, format, lens, 50, mount)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("dialog_save_gear"),
            ) {
                Text(
                    stringResource(R.string.logbook_dialog_save_body_btn),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_gear_cancel")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ArchiveRollDialog(
    initialProcess: String,
    initialNotes: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var process by rememberSaveable { mutableStateOf(initialProcess) }
    var notes by rememberSaveable { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(stringResource(R.string.logbook_dialog_archive_title), style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("B&W", "C-41", "E-6").forEach { proc ->
                        FilterChip(
                            selected = process == proc,
                            onClick = { process = proc },
                            label = { Text(proc, maxLines = 1) },
                            modifier = Modifier.testTag("archive_process_$proc"),
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(MAX_LAB_NOTES_LEN) },
                    label = { Text(stringResource(R.string.logbook_dialog_archive_notes_label)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_archive_notes"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(process, notes)
                    onDismiss()
                },
                modifier = Modifier.testTag("dialog_archive_confirm"),
            ) {
                Text(stringResource(R.string.logbook_dialog_archive_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_archive_cancel")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
