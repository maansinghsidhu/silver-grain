package io.appfactory.silvergrain

import android.os.Looper
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.MeterLockMode
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomTab
import io.appfactory.silvergrain.ui.screens.darkroom.DarkroomViewModel
import io.appfactory.silvergrain.ui.screens.logbook.LogbookViewModel
import io.appfactory.silvergrain.ui.screens.logbook.NewRollRequest
import io.appfactory.silvergrain.ui.screens.meter.MeterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ViewModelsIntegrationTest {
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        AppContainer.resetForTests()
        container = AppContainer(RuntimeEnvironment.getApplication())
        runBlocking { container.repository.ensureSeeded() }
    }

    @After
    fun tearDown() {
        container.exporter.clearExportCache()
        AppContainer.resetForTests()
    }

    @Test
    fun meterViewModel_stepsDialLogsFrameAndPersistsOnboarding(): Unit =
        runBlocking {
            val prefsRepo = container.preferencesRepository
            val frameDao = container.repository.frameLogDao
            val vm =
                MeterViewModel(
                    appContext = RuntimeEnvironment.getApplication(),
                    repository = container.repository,
                    preferencesRepository = prefsRepo,
                    ambientLightMonitor = container.ambientLightMonitor,
                )
            val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect {} }
            try {
                val readyState = waitUntilState(vm.uiState) { it.activeRoll != null }

                val initialAperture = readyState.solution.aperture
                vm.stepDial(1)
                assertTrue(vm.uiState.value.solution.aperture > initialAperture)

                vm.toggleLockMode()
                assertEquals(MeterLockMode.SHUTTER_PRIORITY, vm.uiState.value.lockMode)

                val portra = FilmStockCatalog.findById("kodak-portra-400")
                vm.selectStock(portra)
                vm.setPushPullStops(1)
                assertEquals(800, vm.uiState.value.solution.effectiveIso)

                vm.setFilter(FilterPreset.YELLOW_8)
                vm.setCompensationEv(0.5)
                vm.dismissOnboarding()
                waitUntil { prefsRepo.preferences.first().onboardingDismissed }

                val activeRoll = requireNotNull(readyState.activeRoll)
                val framesBefore = frameDao.getFramesForRollOnce(activeRoll.id).size
                vm.logCurrentFrame("Street portrait")
                waitUntil { frameDao.getFramesForRollOnce(activeRoll.id).size == framesBefore + 1 }
                val latestFrame = frameDao.getFramesForRollOnce(activeRoll.id).last()
                assertEquals("Street portrait", latestFrame.notes)
                assertEquals("y8", latestFrame.filterId)
            } finally {
                collector.cancel()
            }
        }

    @Test
    fun logbookViewModel_createsRollLogsDeletesFramesArchivesAndExportsFiles(): Unit =
        runBlocking {
            val vm =
                LogbookViewModel(
                    appContext = RuntimeEnvironment.getApplication(),
                    repository = container.repository,
                    exporter = container.exporter,
                )
            val collector = launch(Dispatchers.Unconfined) { vm.uiState.collect {} }
            try {
                waitUntilState(vm.uiState) { it.rolls.isNotEmpty() }

                vm.createRoll(
                    NewRollRequest(
                        title = "Harbor Walk",
                        stockId = "kodak-portra-400",
                        format = FilmFormat.FORMAT_120_6X6,
                        pushPullStops = 1,
                        cameraName = "Hasselblad 500C/M",
                        lensName = "Planar 80mm f/2.8",
                        focalLengthMm = 80,
                    ),
                )
                val createdState = waitUntilState(vm.uiState) { it.selectedRoll?.title == "Harbor Walk" }
                val createdRollId = requireNotNull(createdState.selectedRoll).id

                vm.logQuickFrame(8.0, 1.0 / 250.0, 13.0, "Dockside")
                val loggedState = waitUntilState(vm.uiState) { it.frames.size == 1 }
                val frameId = loggedState.frames.single().id

                vm.exportRoll(asPdf = false)
                val csvState = waitUntilState(vm.uiState) { it.lastExportedFile?.name?.endsWith(".csv") == true }
                val csvFile = requireNotNull(csvState.lastExportedFile)
                assertTrue(csvFile.exists() && csvFile.readText().contains("Dockside"))
                vm.clearExportMessage()

                vm.exportRoll(asPdf = true)
                val pdfState = waitUntilState(vm.uiState) { it.lastExportedFile?.name?.endsWith(".pdf") == true }
                val pdfFile = requireNotNull(pdfState.lastExportedFile)
                assertTrue(pdfFile.exists() && pdfFile.length() > 0L)
                vm.clearExportMessage()

                vm.deleteFrame(frameId)
                waitUntilState(vm.uiState) { it.frames.isEmpty() }

                vm.archiveRoll(createdRollId, "C-41", "Pull 0.5 stop")
                waitUntilState(vm.uiState) { state -> state.rolls.any { it.id == createdRollId && it.isArchived } }

                vm.addGearBody("Nikon FM2n", FilmFormat.FORMAT_35MM, "50mm f/1.4", 50, "Nikon F")
                val gearAddedState =
                    waitUntilState(vm.uiState) { state -> state.gearBodies.any { it.name == "Nikon FM2n" } }
                val gearList = gearAddedState.gearBodies
                val addedGearId = gearList.first { it.name == "Nikon FM2n" }.id
                vm.deleteGearBody(addedGearId)
                waitUntilState(vm.uiState) { state -> state.gearBodies.none { it.id == addedGearId } }
            } finally {
                collector.cancel()
            }
            Unit
        }

    @Test
    fun darkroomViewModel_updatesReciprocityDofAndRunsAdvisor(): Unit =
        runBlocking {
            val vm = DarkroomViewModel(container.aiAdvisorRepository)
            vm.selectTab(DarkroomTab.RECIPROCITY)
            vm.setMeteredSeconds(16.0)
            assertTrue(vm.uiState.value.reciprocity.requiresCorrection)

            vm.toggleTimer()
            assertTrue(vm.uiState.value.timerRunning)
            vm.resetTimer()
            assertFalse(vm.uiState.value.timerRunning)

            vm.selectTab(DarkroomTab.OPTICS)
            vm.updateDof(
                format = FilmFormat.FORMAT_120_6X6,
                focalLengthMm = 80.0,
                aperture = 11.0,
                focusMeters = 5.0,
            )
            assertEquals(FilmFormat.FORMAT_120_6X6, vm.uiState.value.dofFormat)
            assertTrue(vm.uiState.value.dofResult.hyperfocalMeters > 0.0)

            vm.selectTab(DarkroomTab.ADVISOR)
            vm.setAdvisorNotes("Neon rain reflections")
            vm.requestAdvice(sceneEv100 = 6.0, pushPullStops = 1, filter = FilterPreset.NONE)
            val advisedState = waitUntilState(vm.uiState) { it.advisorResult != null }
            val advice = advisedState.advisorResult
            assertNotNull(advice)
            assertTrue(requireNotNull(advice).darkroomRecipe.contains("Neon rain reflections"))
        }

    private fun <T> waitUntilState(
        flow: StateFlow<T>,
        timeoutMs: Long = 5_000L,
        predicate: (T) -> Boolean,
    ): T {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            val current = flow.value
            if (predicate(current)) return current
            Thread.sleep(25L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val finalState = flow.value
        assertTrue("Condition timed out after ${timeoutMs}ms", predicate(finalState))
        return finalState
    }

    private suspend fun waitUntil(
        timeoutMs: Long = 5_000L,
        predicate: suspend () -> Boolean,
    ) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (predicate()) return
            Thread.sleep(25L)
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue("Condition timed out after ${timeoutMs}ms", predicate())
    }
}
