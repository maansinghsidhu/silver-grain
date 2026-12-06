package io.appfactory.silvergrain.ui.screens.darkroom

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.AdvisorRequest
import io.appfactory.silvergrain.domain.DepthOfFieldResult
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStock
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import io.appfactory.silvergrain.domain.ReciprocityResult
import io.appfactory.silvergrain.platform.AiAdvisorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class DarkroomTab(
    val label: String,
) {
    RECIPROCITY("Reciprocity"),
    OPTICS("DoF & Sunny 16"),
    ADVISOR("AI Advisor"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                RECIPROCITY -> R.string.darkroom_tab_reciprocity
                OPTICS -> R.string.darkroom_tab_optics
                ADVISOR -> R.string.darkroom_tab_advisor
            }
}

data class DarkroomUiState(
    val selectedTab: DarkroomTab = DarkroomTab.RECIPROCITY,
    val selectedStock: FilmStock = FilmStockCatalog.stocks.first(),
    val meteredSeconds: Double = 8.0,
    val timerRunning: Boolean = false,
    val remainingSeconds: Int = 15,
    val totalTimerSeconds: Int = 15,
    val timerCompleted: Boolean = false,
    val dofFormat: FilmFormat = FilmFormat.FORMAT_35MM,
    val dofFocalLengthMm: Double = 50.0,
    val dofAperture: Double = 8.0,
    val dofFocusMeters: Double = 3.0,
    val advisorSceneNotes: String = "",
    val advisorLoading: Boolean = false,
    val advisorResult: AdvisorRecommendation? = null,
    val advisorEngineLabel: String = "",
) {
    val reciprocity: ReciprocityResult
        get() = OpticalExposureEngine.calculateReciprocity(meteredSeconds, selectedStock)

    val correctedTimerSeconds: Int
        get() {
            val raw = reciprocity.correctedSeconds
            return if (raw.isFinite()) raw.roundToInt().coerceAtLeast(1) else 1
        }

    val dofResult: DepthOfFieldResult
        get() =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = dofFocalLengthMm,
                aperture = dofAperture,
                focusDistanceMeters = dofFocusMeters,
                format = dofFormat,
            )
}

class DarkroomViewModel(
    private val aiAdvisorRepository: AiAdvisorRepository,
) : ViewModel() {
    private var timerJob: Job? = null
    private val _uiState = MutableStateFlow(createInitialState(aiAdvisorRepository.engineLabel))
    val uiState: StateFlow<DarkroomUiState> = _uiState.asStateFlow()

    private fun createInitialState(engineLabel: String): DarkroomUiState {
        val base = DarkroomUiState(advisorEngineLabel = engineLabel)
        val secs = base.correctedTimerSeconds
        return base.copy(remainingSeconds = secs, totalTimerSeconds = secs)
    }

    fun refreshEngineLabel() {
        _uiState.update { it.copy(advisorEngineLabel = aiAdvisorRepository.engineLabel) }
    }

    fun selectTab(tab: DarkroomTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectStock(stock: FilmStock) {
        stopTimer()
        _uiState.update { state ->
            val updated = state.copy(selectedStock = stock, timerCompleted = false)
            val secs = updated.correctedTimerSeconds
            updated.copy(remainingSeconds = secs, totalTimerSeconds = secs)
        }
    }

    fun setMeteredSeconds(seconds: Double) {
        stopTimer()
        val safeSeconds = if (seconds.isFinite()) seconds else 1.0
        val clamped = safeSeconds.coerceIn(1.0, 240.0)
        _uiState.update { state ->
            val updated = state.copy(meteredSeconds = clamped, timerCompleted = false)
            val secs = updated.correctedTimerSeconds
            updated.copy(remainingSeconds = secs, totalTimerSeconds = secs)
        }
    }

    fun toggleTimer() {
        val current = _uiState.value
        if (current.timerRunning) {
            stopTimer()
            return
        }
        val startSeconds =
            if (current.remainingSeconds <= 0) {
                current.correctedTimerSeconds
            } else {
                current.remainingSeconds
            }
        val total = current.correctedTimerSeconds
        _uiState.update {
            it.copy(
                timerRunning = true,
                timerCompleted = false,
                remainingSeconds = startSeconds,
                totalTimerSeconds = total,
            )
        }
        timerJob?.cancel()
        timerJob =
            viewModelScope.launch {
                while (_uiState.value.remainingSeconds > 0 && _uiState.value.timerRunning) {
                    delay(1000L)
                    _uiState.update { state ->
                        val next = (state.remainingSeconds - 1).coerceAtLeast(0)
                        state.copy(
                            remainingSeconds = next,
                            timerRunning = next > 0,
                            timerCompleted = next == 0,
                        )
                    }
                }
            }
    }

    fun resetTimer() {
        stopTimer()
        _uiState.update { state ->
            val secs = state.correctedTimerSeconds
            state.copy(remainingSeconds = secs, totalTimerSeconds = secs, timerCompleted = false)
        }
    }

    fun updateDof(
        format: FilmFormat? = null,
        focalLengthMm: Double? = null,
        aperture: Double? = null,
        focusMeters: Double? = null,
    ) {
        _uiState.update { state ->
            state.copy(
                dofFormat = format ?: state.dofFormat,
                dofFocalLengthMm = focalLengthMm?.coerceIn(14.0, 300.0) ?: state.dofFocalLengthMm,
                dofAperture = aperture ?: state.dofAperture,
                dofFocusMeters = focusMeters?.coerceIn(0.5, 50.0) ?: state.dofFocusMeters,
            )
        }
    }

    fun setAdvisorNotes(notes: String) {
        _uiState.update { it.copy(advisorSceneNotes = notes.take(MAX_ADVISOR_NOTES_LEN)) }
    }

    fun requestAdvice(
        sceneEv100: Double,
        pushPullStops: Int,
        filter: FilterPreset,
    ) {
        val current = _uiState.value
        val ratedIso = OpticalExposureEngine.effectiveIso(current.selectedStock.boxIso, pushPullStops)
        val request =
            AdvisorRequest(
                stock = current.selectedStock,
                sceneEv100 = sceneEv100,
                ratedIso = ratedIso,
                pushPullStops = pushPullStops,
                filter = filter,
                sceneNotes = current.advisorSceneNotes,
            )
        _uiState.update { it.copy(advisorLoading = true) }
        viewModelScope.launch {
            val result = aiAdvisorRepository.advise(request)
            _uiState.update { state ->
                state.copy(
                    advisorLoading = false,
                    advisorResult = result.getOrNull(),
                )
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(timerRunning = false) }
    }

    private companion object {
        const val MAX_ADVISOR_NOTES_LEN = 500
    }
}
