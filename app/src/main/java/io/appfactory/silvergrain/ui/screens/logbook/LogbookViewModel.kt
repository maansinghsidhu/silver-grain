package io.appfactory.silvergrain.ui.screens.logbook

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.ContactSheetExporter
import io.appfactory.silvergrain.data.FilmRollEntity
import io.appfactory.silvergrain.data.FrameLogEntity
import io.appfactory.silvergrain.data.GearBodyEntity
import io.appfactory.silvergrain.data.RollWithFrameCount
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.domain.ExportFrameRow
import io.appfactory.silvergrain.domain.ExportRollSummary
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import io.appfactory.silvergrain.platform.LoadedRollGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class NewRollRequest(
    val title: String,
    val stockId: String,
    val format: FilmFormat,
    val pushPullStops: Int,
    val cameraName: String,
    val lensName: String,
    val focalLengthMm: Int,
)

data class LogbookUiState(
    val rolls: List<RollWithFrameCount> = emptyList(),
    val selectedRollId: Long? = null,
    val frames: List<FrameLogEntity> = emptyList(),
    val gearBodies: List<GearBodyEntity> = emptyList(),
    val exportMessage: String? = null,
    val lastExportedFile: File? = null,
) {
    val selectedRoll: RollWithFrameCount?
        get() =
            rolls.firstOrNull { it.id == selectedRollId }
                ?: rolls.firstOrNull { it.isActive }
                ?: rolls.firstOrNull()
}

@OptIn(ExperimentalCoroutinesApi::class)
class LogbookViewModel(
    private val appContext: Context,
    private val repository: SilverGrainRepository,
    private val exporter: ContactSheetExporter,
) : ViewModel() {
    private val selectedRollIdFlow = MutableStateFlow<Long?>(null)
    private val _uiState = MutableStateFlow(LogbookUiState())
    val uiState: StateFlow<LogbookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.filmRollDao.observeAllRollsWithCount().collect { rolls ->
                _uiState.update { state ->
                    val currentId =
                        state.selectedRollId?.takeIf { id -> rolls.any { it.id == id } }
                            ?: rolls.firstOrNull { it.isActive }?.id
                            ?: rolls.firstOrNull()?.id
                    selectedRollIdFlow.value = currentId
                    state.copy(rolls = rolls, selectedRollId = currentId)
                }
            }
        }
        viewModelScope.launch {
            selectedRollIdFlow
                .flatMapLatest { rollId ->
                    if (rollId == null) flowOf(emptyList()) else repository.frameLogDao.observeFramesForRoll(rollId)
                }.collect { frames ->
                    _uiState.update { it.copy(frames = frames) }
                }
        }
        viewModelScope.launch {
            repository.gearBodyDao.observeAll().collect { bodies ->
                _uiState.update { it.copy(gearBodies = bodies) }
            }
        }
    }

    fun selectRoll(rollId: Long) {
        selectedRollIdFlow.value = rollId
        _uiState.update { it.copy(selectedRollId = rollId) }
    }

    fun createRoll(request: NewRollRequest) {
        val stock = FilmStockCatalog.findById(request.stockId)
        val ratedIso = OpticalExposureEngine.effectiveIso(stock.boxIso, request.pushPullStops)
        viewModelScope.launch(Dispatchers.IO) {
            val rollId =
                repository.filmRollDao.insertAsActive(
                    FilmRollEntity(
                        title =
                            request.title.ifBlank {
                                appContext.getString(R.string.logbook_default_roll_title_format, stock.name)
                            },
                        stockId = stock.id,
                        formatName = request.format.name,
                        ratedIso = ratedIso,
                        pushPullStops = request.pushPullStops,
                        totalFrames = request.format.defaultFrameCount,
                        cameraName =
                            request.cameraName.ifBlank {
                                appContext.getString(R.string.logbook_default_camera_name)
                            },
                        lensName =
                            request.lensName.ifBlank {
                                appContext.getString(R.string.logbook_default_lens_format, request.focalLengthMm)
                            },
                        focalLengthMm = request.focalLengthMm.coerceIn(12, 600),
                        isActive = true,
                        isArchived = false,
                        devProcess = stock.process,
                    ),
                )
            selectedRollIdFlow.value = rollId
            _uiState.update {
                it.copy(
                    selectedRollId = rollId,
                    exportMessage = appContext.getString(R.string.logbook_loaded_stock_format, stock.fullName),
                )
            }
            runCatching { LoadedRollGlanceWidget().updateAll(appContext) }
        }
    }

    fun logQuickFrame(
        aperture: Double,
        shutterSeconds: Double,
        ev100: Double,
        notes: String,
    ) {
        val roll = _uiState.value.selectedRoll ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val nextNumber = repository.frameLogDao.maxFrameNumber(roll.id) + 1
            repository.frameLogDao.insert(
                FrameLogEntity(
                    rollId = roll.id,
                    frameNumber = nextNumber,
                    aperture = aperture,
                    shutterSeconds = shutterSeconds,
                    ev100 = ev100,
                    iso = roll.ratedIso,
                    focalLengthMm = roll.focalLengthMm,
                    lensName = roll.lensName,
                    notes = notes.trim(),
                ),
            )
            runCatching { LoadedRollGlanceWidget().updateAll(appContext) }
            _uiState.update {
                it.copy(exportMessage = appContext.getString(R.string.logbook_saved_frame_format, nextNumber))
            }
        }
    }

    fun deleteFrame(frameId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.frameLogDao.deleteById(frameId)
            runCatching { LoadedRollGlanceWidget().updateAll(appContext) }
        }
    }

    fun archiveRoll(
        rollId: Long,
        devProcess: String,
        labNotes: String,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.filmRollDao.updateLabNotes(rollId, devProcess, labNotes.trim())
            repository.filmRollDao.setArchived(rollId, archived = true, finishedAt = System.currentTimeMillis())
            runCatching { LoadedRollGlanceWidget().updateAll(appContext) }
            _uiState.update {
                it.copy(exportMessage = appContext.getString(R.string.logbook_archived_roll_format, devProcess))
            }
        }
    }

    fun addGearBody(
        name: String,
        format: FilmFormat,
        defaultLens: String,
        focalLengthMm: Int,
        mount: String,
    ) {
        if (name.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.gearBodyDao.insert(
                GearBodyEntity(
                    name = name.trim(),
                    formatName = format.name,
                    defaultLensName = defaultLens.ifBlank { "${focalLengthMm}mm" },
                    defaultFocalLengthMm = focalLengthMm.coerceIn(12, 600),
                    mount = mount.ifBlank { appContext.getString(R.string.logbook_default_mount) },
                ),
            )
            _uiState.update {
                it.copy(exportMessage = appContext.getString(R.string.logbook_added_gear_format, name))
            }
        }
    }

    fun deleteGearBody(bodyId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.gearBodyDao.deleteById(bodyId)
        }
    }

    fun exportRoll(asPdf: Boolean) {
        val roll = _uiState.value.selectedRoll ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val frames = repository.frameLogDao.getFramesForRollOnce(roll.id)
            val stock = FilmStockCatalog.findById(roll.stockId)
            val format = runCatching { FilmFormat.valueOf(roll.formatName) }.getOrDefault(FilmFormat.FORMAT_35MM)
            val summary =
                ExportRollSummary(
                    title = roll.title,
                    stockName = stock.fullName,
                    boxIso = stock.boxIso,
                    ratedIso = roll.ratedIso,
                    formatLabel = format.label,
                    process = roll.devProcess,
                    cameraName = roll.cameraName,
                    lensName = roll.lensName,
                    labNotes = roll.labNotes,
                    startedAtMillis = roll.startedAtMillis,
                )
            val rows =
                frames.map { frame ->
                    val filter = FilterPreset.entries.firstOrNull { it.id == frame.filterId } ?: FilterPreset.NONE
                    ExportFrameRow(
                        frameNumber = frame.frameNumber,
                        capturedAtMillis = frame.capturedAtMillis,
                        apertureLabel = ExposureFormatters.formatAperture(frame.aperture),
                        shutterLabel = ExposureFormatters.formatShutterSpeed(frame.shutterSeconds),
                        ev100 = frame.ev100,
                        filterLabel = filter.label,
                        compensationEv = frame.compensationEv,
                        focalLengthMm = frame.focalLengthMm,
                        notes = frame.notes,
                    )
                }
            val file =
                if (asPdf) {
                    exporter.exportContactSheetPdf(summary, rows)
                } else {
                    exporter.exportExifCsv(summary, rows)
                }
            _uiState.update {
                it.copy(
                    lastExportedFile = file,
                    exportMessage = appContext.getString(R.string.logbook_exported_file_format, file.name),
                )
            }
        }
    }

    fun clearExportMessage() {
        _uiState.update { it.copy(exportMessage = null, lastExportedFile = null) }
    }
}
