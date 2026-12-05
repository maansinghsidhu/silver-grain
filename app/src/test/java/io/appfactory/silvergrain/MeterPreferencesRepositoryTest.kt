package io.appfactory.silvergrain

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.appfactory.silvergrain.data.MeterPreferences
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.ThemeMode
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class MeterPreferencesRepositoryTest {
    @Test
    fun defaultPreferences_matchExpectedBaseline() =
        withIsolatedRepository { repo ->
            val prefs = repo.preferences.first()
            assertEquals(MeterPreferences(), prefs)
        }

    @Test
    fun setCalibrationC_clampsOutOfRangeValues() =
        withIsolatedRepository { repo ->
            repo.setCalibrationC(100.0)
            assertEquals(150.0, repo.preferences.first().calibrationC, 1e-6)

            repo.setCalibrationC(600.0)
            assertEquals(400.0, repo.preferences.first().calibrationC, 1e-6)

            repo.setCalibrationC(280.0)
            assertEquals(280.0, repo.preferences.first().calibrationC, 1e-6)
        }

    @Test
    fun setEvOffset_clampsOutOfRangeValues() =
        withIsolatedRepository { repo ->
            repo.setEvOffset(-5.0)
            assertEquals(-3.0, repo.preferences.first().evOffset, 1e-6)

            repo.setEvOffset(5.0)
            assertEquals(3.0, repo.preferences.first().evOffset, 1e-6)

            repo.setEvOffset(1.5)
            assertEquals(1.5, repo.preferences.first().evOffset, 1e-6)
        }

    @Test
    fun manualEvAndSourceMode_persistAndClampBounds() =
        withIsolatedRepository { repo ->
            repo.setManualEv100(15.5)
            assertEquals(15.5, repo.preferences.first().manualEv100, 1e-6)

            repo.setManualEv100(-10.0)
            assertEquals(OpticalExposureEngine.MIN_EV100, repo.preferences.first().manualEv100, 1e-6)

            repo.setManualEv100(30.0)
            assertEquals(OpticalExposureEngine.MAX_EV100, repo.preferences.first().manualEv100, 1e-6)

            repo.setUseManualEv(false)
            assertFalse(repo.preferences.first().useManualEv)
        }

    @Test
    fun themeModeDynamicColorAndHaptics_persistAcrossUpdates() =
        withIsolatedRepository { repo ->
            repo.setThemeMode(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, repo.preferences.first().themeMode)

            repo.setThemeMode(ThemeMode.SYSTEM)
            assertEquals(ThemeMode.SYSTEM, repo.preferences.first().themeMode)

            repo.setDynamicColor(true)
            assertTrue(repo.preferences.first().dynamicColor)

            repo.setHapticsEnabled(false)
            assertFalse(repo.preferences.first().hapticsEnabled)
        }

    @Test
    fun dismissOnboarding_persistsTrueState() =
        withIsolatedRepository { repo ->
            assertFalse(repo.preferences.first().onboardingDismissed)
            repo.dismissOnboarding()
            assertTrue(repo.preferences.first().onboardingDismissed)
        }

    private fun withIsolatedRepository(block: suspend (MeterPreferencesRepository) -> Unit) {
        val tempDir = Files.createTempDirectory("sg_prefs").toFile()
        val testScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore =
                PreferenceDataStoreFactory.create(scope = testScope) {
                    File(tempDir, "prefs.preferences_pb")
                }
            val repository = MeterPreferencesRepository(dataStore)
            runBlocking {
                block(repository)
            }
        } finally {
            testScope.cancel()
            tempDir.deleteRecursively()
        }
    }
}
