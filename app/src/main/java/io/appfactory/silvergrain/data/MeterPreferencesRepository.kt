package io.appfactory.silvergrain.data

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.meterPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "silvergrain_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

enum class ThemeMode(
    val label: String,
) {
    DARK("Darkroom"),
    LIGHT("Baryta Paper"),
    SYSTEM("System"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                DARK -> R.string.theme_mode_dark
                LIGHT -> R.string.theme_mode_light
                SYSTEM -> R.string.theme_mode_system
            }
}

data class MeterPreferences(
    val calibrationC: Double = OpticalExposureEngine.DEFAULT_CALIBRATION_C,
    val evOffset: Double = 0.0,
    val useManualEv: Boolean = true,
    val manualEv100: Double = 12.0,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val onboardingDismissed: Boolean = false,
)

class MeterPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.meterPrefsDataStore)

    private val calibrationKey = doublePreferencesKey("calibration_c")
    private val evOffsetKey = doublePreferencesKey("ev_offset")
    private val useManualEvKey = booleanPreferencesKey("use_manual_ev")
    private val manualEvKey = doublePreferencesKey("manual_ev100")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val dynamicColorKey = booleanPreferencesKey("dynamic_color")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val onboardingKey = booleanPreferencesKey("onboarding_dismissed")

    val preferences: Flow<MeterPreferences> =
        dataStore.data
            .catch { err ->
                if (err is IOException) emit(emptyPreferences()) else throw err
            }.map { prefs ->
                val rawTheme = prefs[themeModeKey] ?: ThemeMode.DARK.name
                val theme = runCatching { ThemeMode.valueOf(rawTheme) }.getOrDefault(ThemeMode.DARK)
                val storedC = prefs[calibrationKey]?.takeIf { it.isFinite() }
                val storedOffset = prefs[evOffsetKey]?.takeIf { it.isFinite() }
                val storedManualEv = prefs[manualEvKey]?.takeIf { it.isFinite() }
                MeterPreferences(
                    calibrationC = storedC ?: OpticalExposureEngine.DEFAULT_CALIBRATION_C,
                    evOffset = storedOffset ?: 0.0,
                    useManualEv = prefs[useManualEvKey] ?: true,
                    manualEv100 = storedManualEv ?: 12.0,
                    themeMode = theme,
                    dynamicColor = prefs[dynamicColorKey] ?: false,
                    hapticsEnabled = prefs[hapticsKey] ?: true,
                    onboardingDismissed = prefs[onboardingKey] ?: false,
                )
            }

    suspend fun current(): MeterPreferences = preferences.first()

    suspend fun setCalibrationC(value: Double) {
        dataStore.edit { it[calibrationKey] = value.coerceIn(150.0, 400.0) }
    }

    suspend fun setEvOffset(offset: Double) {
        dataStore.edit { it[evOffsetKey] = offset.coerceIn(-3.0, 3.0) }
    }

    suspend fun setUseManualEv(manual: Boolean) {
        dataStore.edit { it[useManualEvKey] = manual }
    }

    suspend fun setManualEv100(ev100: Double) {
        dataStore.edit {
            it[manualEvKey] = ev100.coerceIn(OpticalExposureEngine.MIN_EV100, OpticalExposureEngine.MAX_EV100)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[themeModeKey] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[dynamicColorKey] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[hapticsKey] = enabled }
    }

    suspend fun dismissOnboarding() {
        setOnboardingDismissed(true)
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        dataStore.edit { it[onboardingKey] = dismissed }
    }
}
