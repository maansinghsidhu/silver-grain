package io.appfactory.silvergrain.ui.screens.logbook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.ui.components.FilmStockPickerDialog

@Composable
fun NewFilmRollDialog(
    defaultCameraName: String,
    defaultLensName: String,
    defaultFocalMm: Int,
    onCreate: (NewRollRequest) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf(FilmStockCatalog.stocks.first()) }
    var format by remember { mutableStateOf(FilmFormat.FORMAT_35MM) }
    var pushStops by remember { mutableIntStateOf(0) }
    var camera by remember { mutableStateOf(defaultCameraName) }
    var lens by remember { mutableStateOf(defaultLensName) }
    var showStockPicker by remember { mutableStateOf(false) }

    if (showStockPicker) {
        FilmStockPickerDialog(
            selectedStockId = stock.id,
            onSelect = { stock = it },
            onDismiss = { showStockPicker = false },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Load New Film Roll", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Roll Title (e.g. Kyoto Dusk)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_roll_title"),
                )
                OutlinedButton(
                    onClick = { showStockPicker = true },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_pick_stock"),
                ) {
                    Text("${stock.fullName} (ISO ${stock.boxIso})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FormatAndPushSelectors(
                    format = format,
                    pushStops = pushStops,
                    onFormatSelect = { format = it },
                    onPushSelect = { pushStops = it },
                )
                OutlinedTextField(
                    value = camera,
                    onValueChange = { camera = it },
                    label = { Text("Camera Body") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = lens,
                    onValueChange = { lens = it },
                    label = { Text("Lens") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        NewRollRequest(
                            title = title,
                            stockId = stock.id,
                            format = format,
                            pushPullStops = pushStops,
                            cameraName = camera,
                            lensName = lens,
                            focalLengthMm = defaultFocalMm,
                        ),
                    )
                    onDismiss()
                },
                modifier = Modifier.testTag("dialog_save_roll"),
            ) {
                Text("Load Roll")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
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
                label = { Text(item.label, maxLines = 1) },
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(-1, 0, 1, 2).forEach { stop ->
            val label = if (stop == 0) "Box" else if (stop > 0) "+$stop" else "$stop"
            FilterChip(
                selected = pushStops == stop,
                onClick = { onPushSelect(stop) },
                label = { Text(label, maxLines = 1) },
            )
        }
    }
}

@Composable
fun AddGearBodyDialog(
    onAdd: (String, FilmFormat, String, Int, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var lens by remember { mutableStateOf("50mm f/1.4") }
    var mount by remember { mutableStateOf("Nikon F") }
    var format by remember { mutableStateOf(FilmFormat.FORMAT_35MM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Camera Body", maxLines = 1) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Body Name (e.g. Nikon FM2n)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_gear_name"),
                )
                OutlinedTextField(
                    value = lens,
                    onValueChange = { lens = it },
                    label = { Text("Default Lens") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mount,
                    onValueChange = { mount = it },
                    label = { Text("Lens Mount") },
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
                            onClick = { format = item },
                            label = { Text(item.label, maxLines = 1) },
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
                modifier = Modifier.testTag("dialog_save_gear"),
            ) {
                Text("Save Body")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun ArchiveRollDialog(
    initialProcess: String,
    initialNotes: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var process by remember { mutableStateOf(initialProcess) }
    var notes by remember { mutableStateOf(initialNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Archive & Lab Notes", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("B&W", "C-41", "E-6").forEach { proc ->
                        FilterChip(
                            selected = process == proc,
                            onClick = { process = proc },
                            label = { Text(proc, maxLines = 1) },
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Developer, time, lab notes") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(process, notes)
                    onDismiss()
                },
            ) {
                Text("Archive")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
