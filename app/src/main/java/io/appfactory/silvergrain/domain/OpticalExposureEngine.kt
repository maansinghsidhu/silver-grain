package io.appfactory.silvergrain.domain

import androidx.annotation.StringRes
import io.appfactory.silvergrain.R
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class MeterLockMode {
    APERTURE_PRIORITY,
    SHUTTER_PRIORITY,
}

enum class FilterPreset(
    val id: String,
    val label: String,
    val shortCode: String,
    val filterFactorStops: Double,
) {
    NONE("none", "No Filter", "0 EV", 0.0),
    UV("uv", "UV / Clear", "0 EV", 0.0),
    YELLOW_8("y8", "Yellow #8 (B&W)", "+1.0 EV", 1.0),
    ORANGE_21("o21", "Orange #21 (B&W)", "+2.0 EV", 2.0),
    RED_25("r25", "Red #25 (B&W)", "+3.0 EV", 3.0),
    GREEN_11("g11", "Green #11 (B&W)", "+2.0 EV", 2.0),
    CPL("cpl", "Circular Polarizer", "+1.5 EV", 1.5),
    WARMING_85B("85b", "85B Warming", "+0.7 EV", 0.67),
    ND8("nd8", "ND8 (0.9)", "+3.0 EV", 3.0),
    ND64("nd64", "ND64 (1.8)", "+6.0 EV", 6.0),
    ND1000("nd1000", "ND1000 (3.0)", "+10.0 EV", 10.0),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                NONE -> R.string.filter_none
                UV -> R.string.filter_uv
                YELLOW_8 -> R.string.filter_y8
                ORANGE_21 -> R.string.filter_o21
                RED_25 -> R.string.filter_r25
                GREEN_11 -> R.string.filter_g11
                CPL -> R.string.filter_cpl
                WARMING_85B -> R.string.filter_85b
                ND8 -> R.string.filter_nd8
                ND64 -> R.string.filter_nd64
                ND1000 -> R.string.filter_nd1000
            }
}

data class Sunny16Condition(
    val title: String,
    val ev100: Double,
    val apertureHint: String,
    val description: String,
) {
    @get:StringRes
    val titleRes: Int get() = sunny16ResByEv[ev100]?.first ?: R.string.sunny16_ev15_title

    @get:StringRes
    val apertureHintRes: Int get() = sunny16ResByEv[ev100]?.second ?: R.string.sunny16_ev15_hint

    @get:StringRes
    val descriptionRes: Int get() = sunny16ResByEv[ev100]?.third ?: R.string.sunny16_ev15_desc

    private companion object {
        val sunny16ResByEv: Map<Double, Triple<Int, Int, Int>> =
            mapOf(
                16.0 to Triple(R.string.sunny16_ev16_title, R.string.sunny16_ev16_hint, R.string.sunny16_ev16_desc),
                15.0 to Triple(R.string.sunny16_ev15_title, R.string.sunny16_ev15_hint, R.string.sunny16_ev15_desc),
                14.0 to Triple(R.string.sunny16_ev14_title, R.string.sunny16_ev14_hint, R.string.sunny16_ev14_desc),
                13.0 to Triple(R.string.sunny16_ev13_title, R.string.sunny16_ev13_hint, R.string.sunny16_ev13_desc),
                12.0 to Triple(R.string.sunny16_ev12_title, R.string.sunny16_ev12_hint, R.string.sunny16_ev12_desc),
                11.0 to Triple(R.string.sunny16_ev11_title, R.string.sunny16_ev11_hint, R.string.sunny16_ev11_desc),
                9.0 to Triple(R.string.sunny16_ev9_title, R.string.sunny16_ev9_hint, R.string.sunny16_ev9_desc),
                6.0 to Triple(R.string.sunny16_ev6_title, R.string.sunny16_ev6_hint, R.string.sunny16_ev6_desc),
                4.0 to Triple(R.string.sunny16_ev4_title, R.string.sunny16_ev4_hint, R.string.sunny16_ev4_desc),
            )
    }
}

enum class ReciprocityFormulaKind {
    LINEAR,
    POWER_LAW,
    ACROS_FLAT,
    ACROS_HALF_STOP,
    ACROS_EXTENDED,
}

data class ReciprocityResult(
    val meteredSeconds: Double,
    val correctedSeconds: Double,
    val addedStops: Double,
    val requiresCorrection: Boolean,
    val formulaSummary: String,
    val formulaKind: ReciprocityFormulaKind = ReciprocityFormulaKind.POWER_LAW,
    val formulaArg: String = "",
)

data class DepthOfFieldResult(
    val hyperfocalMeters: Double,
    val nearLimitMeters: Double,
    val farLimitMeters: Double,
    val totalDofMeters: Double,
    val isInfinityFar: Boolean,
)

data class ExposureAdjustment(
    val compensationEv: Double = 0.0,
    val filterStops: Double = 0.0,
    val bellowsStops: Double = 0.0,
) {
    val totalEvShift: Double get() = compensationEv + filterStops + bellowsStops
}

data class ExposureSolveRequest(
    val ev100: Double,
    val stock: FilmStock,
    val pushPullStops: Int = 0,
    val lockMode: MeterLockMode = MeterLockMode.APERTURE_PRIORITY,
    val selectedAperture: Double = 5.6,
    val selectedShutterSeconds: Double = 1.0 / 250.0,
    val adjustment: ExposureAdjustment = ExposureAdjustment(),
)

data class ExposureSolution(
    val ev100: Double,
    val effectiveEv: Double,
    val effectiveIso: Int,
    val aperture: Double,
    val exactShutterSeconds: Double,
    val nearestShutterSeconds: Double,
    val reciprocity: ReciprocityResult,
)

object OpticalExposureEngine {
    const val DEFAULT_CALIBRATION_C = 250.0
    const val MIN_EV100 = -4.0
    const val MAX_EV100 = 20.0

    val standardApertures: List<Double> =
        listOf(
            1.0,
            1.2,
            1.4,
            1.8,
            2.0,
            2.4,
            2.8,
            3.5,
            4.0,
            4.8,
            5.6,
            6.7,
            8.0,
            9.5,
            11.0,
            13.0,
            16.0,
            19.0,
            22.0,
            32.0,
        )

    val standardShutters: List<Double> =
        listOf(
            1.0 / 4000.0,
            1.0 / 2000.0,
            1.0 / 1000.0,
            1.0 / 500.0,
            1.0 / 250.0,
            1.0 / 125.0,
            1.0 / 60.0,
            1.0 / 30.0,
            1.0 / 15.0,
            1.0 / 8.0,
            1.0 / 4.0,
            1.0 / 2.0,
            1.0,
            2.0,
            4.0,
            8.0,
            15.0,
            30.0,
            60.0,
        )

    val sunny16Conditions: List<Sunny16Condition> =
        listOf(
            Sunny16Condition("Snow / Bright Sand", 16.0, "f/22", "Harsh reflective sun, beach or snowfield"),
            Sunny16Condition("Direct Sunlight", 15.0, "f/16", "Clear sky with distinct, crisp shadows"),
            Sunny16Condition("Hazy Sun", 14.0, "f/11", "Slight overcast with soft-edged shadows"),
            Sunny16Condition("Bright Overcast", 13.0, "f/8", "Diffused cloud cover, barely visible shadows"),
            Sunny16Condition("Heavy Overcast / Shade", 12.0, "f/5.6", "Open shade, sunset, or deep cloud layer"),
            Sunny16Condition("Golden Hour / Storm", 11.0, "f/4", "Low sun angle or dramatic storm clouds"),
            Sunny16Condition("Blue Hour / Bright Indoor", 9.0, "f/2", "Dusk sky or sunlit window interior"),
            Sunny16Condition(
                title = "Night Street / Cafe",
                ev100 = 6.0,
                apertureHint = "f/1.4 @ 1/15s",
                description = "Lit storefronts, neon, or warm tungsten room",
            ),
            Sunny16Condition(
                title = "Candlelight / Dim Night",
                ev100 = 4.0,
                apertureHint = "Tripod / Bulb",
                description = "Low ambient light requiring tripod & reciprocity",
            ),
        )

    fun log2(value: Double): Double = ln(value) / ln(2.0)

    fun luxToEv100(
        lux: Double,
        calibrationC: Double = DEFAULT_CALIBRATION_C,
        evOffset: Double = 0.0,
    ): Double {
        val safeLux = if (lux.isFinite()) lux.coerceAtLeast(0.01) else 0.01
        val safeC = if (calibrationC.isFinite()) calibrationC.coerceIn(100.0, 500.0) else DEFAULT_CALIBRATION_C
        val safeOffset = if (evOffset.isFinite()) evOffset else 0.0
        val rawEv = log2((safeLux * 100.0) / safeC)
        return (rawEv + safeOffset).coerceIn(MIN_EV100, MAX_EV100)
    }

    fun ev100ToLux(
        ev100: Double,
        calibrationC: Double = DEFAULT_CALIBRATION_C,
    ): Double {
        val safeEv = if (ev100.isFinite()) ev100.coerceIn(MIN_EV100, MAX_EV100) else 12.0
        val safeC = if (calibrationC.isFinite()) calibrationC.coerceIn(100.0, 500.0) else DEFAULT_CALIBRATION_C
        return (2.0.pow(safeEv) * safeC) / 100.0
    }

    fun effectiveIso(
        boxIso: Int,
        pushPullStops: Int,
    ): Int {
        val clampedIso = boxIso.coerceIn(6, 25600)
        val clampedPush = pushPullStops.coerceIn(-3, 4)
        return (clampedIso * 2.0.pow(clampedPush.toDouble())).roundToInt().coerceIn(6, 51200)
    }

    fun evFromExposure(
        aperture: Double,
        shutterSeconds: Double,
        iso: Int,
    ): Double {
        val safeN = (if (aperture.isFinite()) aperture else 5.6).coerceAtLeast(0.5)
        val safeT = (if (shutterSeconds.isFinite()) shutterSeconds else 1.0 / 125.0).coerceAtLeast(1.0 / 32000.0)
        val safeIso = iso.coerceAtLeast(6)
        return log2((safeN * safeN) / safeT) - log2(safeIso / 100.0)
    }

    fun solveShutterSeconds(
        ev100: Double,
        effectiveIso: Int,
        aperture: Double,
        adjustment: ExposureAdjustment = ExposureAdjustment(),
    ): Double {
        val safeEv = if (ev100.isFinite()) ev100.coerceIn(MIN_EV100, MAX_EV100) else 12.0
        val safeShift = if (adjustment.totalEvShift.isFinite()) adjustment.totalEvShift else 0.0
        val safeN = (if (aperture.isFinite()) aperture else 5.6).coerceAtLeast(0.7)
        val safeIso = effectiveIso.coerceAtLeast(6)
        val effectiveEv = safeEv + log2(safeIso / 100.0) - safeShift
        val solved = (safeN * safeN) / 2.0.pow(effectiveEv)
        return if (solved.isFinite() && solved > 0.0) solved else 1.0 / 125.0
    }

    fun solveAperture(
        ev100: Double,
        effectiveIso: Int,
        shutterSeconds: Double,
        adjustment: ExposureAdjustment = ExposureAdjustment(),
    ): Double {
        val safeEv = if (ev100.isFinite()) ev100.coerceIn(MIN_EV100, MAX_EV100) else 12.0
        val safeShift = if (adjustment.totalEvShift.isFinite()) adjustment.totalEvShift else 0.0
        val safeT = (if (shutterSeconds.isFinite()) shutterSeconds else 1.0 / 125.0).coerceAtLeast(1.0 / 32000.0)
        val safeIso = effectiveIso.coerceAtLeast(6)
        val effectiveEv = safeEv + log2(safeIso / 100.0) - safeShift
        val raw = sqrt(safeT * 2.0.pow(effectiveEv))
        return if (raw.isFinite()) raw.coerceIn(0.95, 64.0) else 5.6
    }

    fun solveExposure(request: ExposureSolveRequest): ExposureSolution {
        val ei = effectiveIso(request.stock.boxIso, request.pushPullStops)
        val effectiveEv = request.ev100 + log2(ei / 100.0) - request.adjustment.totalEvShift
        val aperture: Double
        val exactShutter: Double
        if (request.lockMode == MeterLockMode.APERTURE_PRIORITY) {
            aperture = request.selectedAperture
            exactShutter =
                solveShutterSeconds(
                    ev100 = request.ev100,
                    effectiveIso = ei,
                    aperture = request.selectedAperture,
                    adjustment = request.adjustment,
                )
        } else {
            exactShutter = request.selectedShutterSeconds
            aperture =
                ExposureFormatters.nearestStandardAperture(
                    solveAperture(
                        ev100 = request.ev100,
                        effectiveIso = ei,
                        shutterSeconds = request.selectedShutterSeconds,
                        adjustment = request.adjustment,
                    ),
                )
        }
        val nearestShutter = ExposureFormatters.nearestStandardShutter(exactShutter)
        val reciprocity = calculateReciprocity(exactShutter, request.stock)
        return ExposureSolution(
            ev100 = request.ev100,
            effectiveEv = effectiveEv,
            effectiveIso = ei,
            aperture = aperture,
            exactShutterSeconds = exactShutter,
            nearestShutterSeconds = nearestShutter,
            reciprocity = reciprocity,
        )
    }

    fun calculateReciprocity(
        meteredSeconds: Double,
        stock: FilmStock,
    ): ReciprocityResult {
        val safeMetered =
            if (meteredSeconds.isFinite()) {
                meteredSeconds.coerceIn(0.0001, 86_400.0)
            } else {
                1.0
            }
        return when (val model = stock.reciprocityModel) {
            is ReciprocityModel.PowerLaw -> {
                if (safeMetered < model.thresholdSeconds) {
                    val thresholdLabel = ExposureFormatters.formatDuration(model.thresholdSeconds)
                    ReciprocityResult(
                        meteredSeconds = safeMetered,
                        correctedSeconds = safeMetered,
                        addedStops = 0.0,
                        requiresCorrection = false,
                        formulaSummary = "Linear response (< $thresholdLabel)",
                        formulaKind = ReciprocityFormulaKind.LINEAR,
                        formulaArg = thresholdLabel,
                    )
                } else {
                    val rawCorrected = safeMetered.pow(model.pFactor)
                    val corrected =
                        if (rawCorrected.isFinite()) {
                            rawCorrected.coerceAtLeast(
                                safeMetered,
                            )
                        } else {
                            safeMetered
                        }
                    val rawAdded = log2(corrected / safeMetered)
                    val addedStops = if (rawAdded.isFinite()) rawAdded.coerceAtLeast(0.0) else 0.0
                    val pLabel = String.format(Locale.US, "%.2f", model.pFactor)
                    ReciprocityResult(
                        meteredSeconds = safeMetered,
                        correctedSeconds = corrected,
                        addedStops = addedStops,
                        requiresCorrection = true,
                        formulaSummary = "Schwarzschild t' = t^$pLabel",
                        formulaKind = ReciprocityFormulaKind.POWER_LAW,
                        formulaArg = pLabel,
                    )
                }
            }

            is ReciprocityModel.AcrosStep -> {
                when {
                    safeMetered <= model.flatUpToSeconds ->
                        ReciprocityResult(
                            meteredSeconds = safeMetered,
                            correctedSeconds = safeMetered,
                            addedStops = 0.0,
                            requiresCorrection = false,
                            formulaSummary = "Acros II: 0 EV correction up to 120s",
                            formulaKind = ReciprocityFormulaKind.ACROS_FLAT,
                        )

                    safeMetered <= model.halfStopUpToSeconds -> {
                        val corrected = safeMetered * sqrt(2.0)
                        ReciprocityResult(
                            meteredSeconds = safeMetered,
                            correctedSeconds = corrected,
                            addedStops = 0.5,
                            requiresCorrection = true,
                            formulaSummary = "Acros II: +0.5 EV (120s–1000s)",
                            formulaKind = ReciprocityFormulaKind.ACROS_HALF_STOP,
                        )
                    }

                    else -> {
                        val rawCorrected = safeMetered.pow(model.pFactorBeyond)
                        val corrected =
                            if (rawCorrected.isFinite()) rawCorrected.coerceAtLeast(safeMetered) else safeMetered
                        val rawAdded = log2(corrected / safeMetered)
                        val addedStops = if (rawAdded.isFinite()) rawAdded.coerceAtLeast(0.0) else 0.0
                        ReciprocityResult(
                            meteredSeconds = safeMetered,
                            correctedSeconds = corrected,
                            addedStops = addedStops,
                            requiresCorrection = true,
                            formulaSummary = "Acros II extended (> 1000s)",
                            formulaKind = ReciprocityFormulaKind.ACROS_EXTENDED,
                        )
                    }
                }
            }
        }
    }

    fun calculateDepthOfField(
        focalLengthMm: Double,
        aperture: Double,
        focusDistanceMeters: Double,
        format: FilmFormat,
    ): DepthOfFieldResult {
        val f = (if (focalLengthMm.isFinite()) focalLengthMm else 50.0).coerceIn(12.0, 600.0)
        val n = (if (aperture.isFinite()) aperture else 8.0).coerceIn(1.0, 64.0)
        val safeFocus = if (focusDistanceMeters.isFinite()) focusDistanceMeters else 3.0
        val sMm = (safeFocus.coerceIn(0.25, 200.0)) * 1000.0
        val c = format.circleOfConfusionMm
        val hyperfocalMm = (f * f) / (n * c) + f
        val nearMm = (hyperfocalMm * sMm) / (hyperfocalMm + (sMm - f))
        val isInfinity = sMm >= hyperfocalMm
        val farMm =
            if (isInfinity) {
                Double.POSITIVE_INFINITY
            } else {
                (hyperfocalMm * sMm) / (hyperfocalMm - (sMm - f))
            }
        val nearM = (nearMm / 1000.0).coerceAtLeast(0.0)
        val farM = if (isInfinity) Double.POSITIVE_INFINITY else (farMm / 1000.0).coerceAtLeast(nearM)
        val totalM = if (isInfinity) Double.POSITIVE_INFINITY else (farM - nearM).coerceAtLeast(0.0)
        return DepthOfFieldResult(
            hyperfocalMeters = hyperfocalMm / 1000.0,
            nearLimitMeters = nearM,
            farLimitMeters = farM,
            totalDofMeters = totalM,
            isInfinityFar = isInfinity,
        )
    }
}

object ExposureFormatters {
    fun nearestStandardAperture(target: Double): Double =
        OpticalExposureEngine.standardApertures.minBy {
            abs(OpticalExposureEngine.log2(it) - OpticalExposureEngine.log2(target.coerceAtLeast(0.5)))
        }

    fun nearestStandardShutter(target: Double): Double =
        OpticalExposureEngine.standardShutters.minBy {
            abs(OpticalExposureEngine.log2(it) - OpticalExposureEngine.log2(target.coerceAtLeast(1.0 / 32000.0)))
        }

    fun formatAperture(aperture: Double): String =
        if (aperture >= 10.0 && abs(aperture - aperture.roundToInt()) < 0.05) {
            "f/${aperture.roundToInt()}"
        } else {
            String.format(Locale.US, "f/%.1f", aperture).replace(".0", "")
        }

    fun formatShutterSpeed(seconds: Double): String {
        val safe = if (seconds.isFinite() && seconds > 0.0) seconds else 1.0 / 125.0
        return when {
            safe < 0.35 -> {
                val denom = (1.0 / safe).roundToInt().coerceAtLeast(2)
                "1/${denom}s"
            }

            safe < 10.0 -> {
                val formatted = String.format(Locale.US, "%.1f", safe)
                "${formatted.removeSuffix(".0")}s"
            }

            safe < 60.0 -> "${safe.roundToInt()}s"

            else -> formatDuration(safe)
        }
    }

    fun formatDuration(seconds: Double): String {
        val safe = if (seconds.isFinite() && seconds >= 0.0) seconds else 0.0
        val total = safe.roundToInt().coerceAtLeast(0)
        val mins = total / 60
        val secs = total % 60
        return when {
            mins >= 60 -> {
                val hrs = mins / 60
                val remMins = mins % 60
                String.format(Locale.US, "%dh %02dm %02ds", hrs, remMins, secs)
            }

            mins > 0 -> String.format(Locale.US, "%dm %02ds", mins, secs)
            else -> "${secs}s"
        }
    }

    fun formatEv(ev: Double): String = String.format(Locale.US, "EV %.1f", ev)
}
