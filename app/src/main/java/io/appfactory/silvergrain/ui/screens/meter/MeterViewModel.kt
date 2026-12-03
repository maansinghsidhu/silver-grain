package io.appfactory.silvergrain.ui.screens.meter

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.AmbientLightMonitor
import io.appfactory.silvergrain.data.FrameLogEntity
import io.appfactory.silvergrain.data.MeterPreferences
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.RollWithFrameCount
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.domain.ExposureAdjustment
import io.appfactory.silvergrain.domain.ExposureSolution
import io.appfactory.silvergrain.domain.ExposureSolveRequest
import io.appfactory.silvergrain.domain.FilmStock
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.MeterLockMode
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import io.appfactory.silvergrain.platform.LoadedRollGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MeterUiState(
    val selectedStock: FilmStock = FilmStockCatalog.stocks.first(),
    val pushPullStops: Int = 0,
    val lockMode: MeterLockMode = MeterLockMode.APERTURE_PRIORITY,
    val apertureIndex: Int = 10, // f/5.6
    val shutterIndex: Int = 4, // 1/250s
    val compensationEv: Double = 0.0,
    val filterPreset: FilterPreset = FilterPreset.NONE,
    val bellowsStops: Double = 0.0,
    val hasHardwareSensor: Boolean = false,
    val liveLux: Float? = null,
    val preferences: MeterPreferences = MeterPreferences(),
    val activeRoll: RollWithFrameCount? = null,
    val statusMessage: String? = null,
) {
    val activeEv100: Double
        get() =
            if (!preferences.useManualEv && liveLux != null) {
                OpticalExposureEngine.luxToEv100(
                    lux = liveLux.toDouble(),
                    calibrationC = preferences.calibrationC,
                    evOffset = preferences.evOffset,
                )
            } else {
                (preferences.manualEv100 + preferences.evOffset)
                    .coerceIn(OpticalExposureEngine.MIN_EV100, OpticalExposureEngine.MAX_EV100)
            }

    val solution: ExposureSolution
        get() =
            OpticalExposureEngine.solveExposure(
                ExposureSolveRequest(
                    ev100 = activeEv100,
                    stock = selectedStock,
                    pushPullStops = pushPullStops,
                    lockMode = lockMode,
                    selectedAperture = OpticalExposureEngine.standardApertures[apertureIndex],
                    selectedShutterSeconds = OpticalExposureEngine.standardShutters[shutterIndex],
                    adjustment =
                        ExposureAdjustment(
                            compensationEv = compensationEv,
                            filterStops = filterPreset.filterFactorStops,
                            bellowsStops = bellowsStops,
                        ),
                ),
            )
}

class MeterViewModel(
    private val appContext: Context,
    private val repository: SilverGrainRepository,
    private val preferencesRepository: MeterPreferencesRepository,
    private val ambientLightMonitor: AmbientLightMonitor,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            MeterUiState(hasHardwareSensor = ambientLightMonitor.hasHardwareSensor),
        )
    val uiState: StateFlow<MeterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { it.copy(preferences = prefs) }
            }
        }
        viewModelScope.launch {
            repository.filmRollDao.observeActiveRoll().collect { roll ->
                _uiState.update { state ->
                    val switchedRoll = roll != null && roll.id != state.activeRoll?.id
                    val syncedStock =
                        if (switchedRoll) FilmStockCatalog.findById(roll.stockId) else state.selectedStock
                    val syncedPush = if (switchedRoll) roll.pushPullStops else state.pushPullStops
                    state.copy(
                        activeRoll = roll,
                        selectedStock = syncedStock,
                        pushPullStops = syncedPush,
                    )
                }
            }
        }
        if (ambientLightMonitor.hasHardwareSensor) {
            viewModelScope.launch {
                ambientLightMonitor.observeLux().collect { lux ->
                    _uiState.update { it.copy(liveLux = lux) }
                }
            }
        }
    }

    fun stepDial(delta: Int) {
        _uiState.update { state ->
            if (state.lockMode == MeterLockMode.APERTURE_PRIORITY) {
                val maxIdx = OpticalExposureEngine.standardApertures.lastIndex
                state.copy(apertureIndex = (state.apertureIndex + delta).coerceIn(0, maxIdx))
            } else {
                val maxIdx = OpticalExposureEngine.standardShutters.lastIndex
                state.copy(shutterIndex = (state.shutterIndex + delta).coerceIn(0, maxIdx))
            }
        }
    }

    fun toggleLockMode() {
        _uiState.update { state ->
            val next =
                if (state.lockMode == MeterLockMode.APERTURE_PRIORITY) {
                    MeterLockMode.SHUTTER_PRIORITY
                } else {
                    MeterLockMode.APERTURE_PRIORITY
                }
            state.copy(lockMode = next)
        }
    }

    fun selectStock(stock: FilmStock) {
        _uiState.update { it.copy(selectedStock = stock) }
    }

    fun setPushPullStops(stops: Int) {
        _uiState.update { it.copy(pushPullStops = stops.coerceIn(-2, 3)) }
    }

    fun setCompensationEv(ev: Double) {
        _uiState.update { it.copy(compensationEv = ev.coerceIn(-3.0, 3.0)) }
    }

    fun setFilter(preset: FilterPreset) {
        _uiState.update { it.copy(filterPreset = preset) }
    }

    fun updateManualEv(
        ev100: Double? = null,
        manual: Boolean? = null,
    ) {
        viewModelScope.launch {
            ev100?.let { preferencesRepository.setManualEv100(it) }
            manual?.let { preferencesRepository.setUseManualEv(it) }
        }
    }

    fun dismissOnboarding() {
        viewModelScope.launch {
            preferencesRepository.dismissOnboarding()
        }
    }

    fun logCurrentFrame(notes: String = "") {
        val current = _uiState.value
        val roll = current.activeRoll ?: return
        val sol = current.solution
        viewModelScope.launch(Dispatchers.IO) {
            val nextFrame = repository.frameLogDao.maxFrameNumber(roll.id) + 1
            repository.frameLogDao.insert(
                FrameLogEntity(
                    rollId = roll.id,
                    frameNumber = nextFrame,
                    aperture = sol.aperture,
                    shutterSeconds =
                        if (sol.reciprocity.requiresCorrection) {
                            sol.reciprocity.correctedSeconds
                        } else {
                            sol.nearestShutterSeconds
                        },
                    ev100 = sol.ev100,
                    iso = sol.effectiveIso,
                    filterId = current.filterPreset.id,
                    compensationEv = current.compensationEv,
                    focalLengthMm = roll.focalLengthMm,
                    lensName = roll.lensName,
                    notes = notes.trim(),
                ),
            )
            runCatching { LoadedRollGlanceWidget().updateAll(appContext) }
            _uiState.update {
                it.copy(
                    statusMessage = appContext.getString(R.string.meter_logged_frame_status, nextFrame, roll.title),
                )
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}
