package io.appfactory.silvergrain

import io.appfactory.silvergrain.domain.AdvisorRequest
import io.appfactory.silvergrain.domain.ExportFormatter
import io.appfactory.silvergrain.domain.ExportFrameRow
import io.appfactory.silvergrain.domain.ExportRollSummary
import io.appfactory.silvergrain.domain.ExposureAdjustment
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.ExposureSolveRequest
import io.appfactory.silvergrain.domain.FilmFormat
import io.appfactory.silvergrain.domain.FilmStockCatalog
import io.appfactory.silvergrain.domain.FilterPreset
import io.appfactory.silvergrain.domain.MeterLockMode
import io.appfactory.silvergrain.domain.OfflineDarkroomHeuristicEngine
import io.appfactory.silvergrain.domain.OpticalExposureEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow
import kotlin.math.sqrt

class OpticalExposureEngineTest {
    @Test
    fun luxToEv100_ev100ToLux_roundTripsAtDefaultAndCustomCalibration() {
        assertEquals(81920.0, OpticalExposureEngine.ev100ToLux(ev100 = 15.0), 1e-6)

        val testEvs = listOf(-2.0, 0.0, 5.5, 10.0, 15.0, 18.0)
        for (ev in testEvs) {
            val luxDefault = OpticalExposureEngine.ev100ToLux(ev100 = ev, calibrationC = 250.0)
            val roundTripDefault = OpticalExposureEngine.luxToEv100(lux = luxDefault, calibrationC = 250.0)
            assertEquals(ev, roundTripDefault, 1e-6)

            val luxCustom = OpticalExposureEngine.ev100ToLux(ev100 = ev, calibrationC = 320.0)
            val roundTripCustom = OpticalExposureEngine.luxToEv100(lux = luxCustom, calibrationC = 320.0)
            assertEquals(ev, roundTripCustom, 1e-6)
        }
    }

    @Test
    fun luxToEv100_appliesEvOffsetAndClampsBounds() {
        val luxAtEv10 = OpticalExposureEngine.ev100ToLux(ev100 = 10.0, calibrationC = 250.0)
        assertEquals(11.5, OpticalExposureEngine.luxToEv100(lux = luxAtEv10, evOffset = 1.5), 1e-6)
        assertEquals(8.0, OpticalExposureEngine.luxToEv100(lux = luxAtEv10, evOffset = -2.0), 1e-6)

        assertEquals(OpticalExposureEngine.MIN_EV100, OpticalExposureEngine.luxToEv100(lux = 0.0001), 1e-6)
        assertEquals(OpticalExposureEngine.MAX_EV100, OpticalExposureEngine.luxToEv100(lux = 1_000_000_000.0), 1e-6)

        assertEquals(
            OpticalExposureEngine.ev100ToLux(ev100 = 10.0, calibrationC = 100.0),
            OpticalExposureEngine.ev100ToLux(ev100 = 10.0, calibrationC = 20.0),
            1e-6,
        )
        assertEquals(
            OpticalExposureEngine.ev100ToLux(ev100 = 10.0, calibrationC = 500.0),
            OpticalExposureEngine.ev100ToLux(ev100 = 10.0, calibrationC = 900.0),
            1e-6,
        )
    }

    @Test
    fun solveShutterSeconds_and_solveAperture_followSunny16Rule() {
        val shutterIso100 =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 15.0,
                effectiveIso = 100,
                aperture = 16.0,
            )
        assertEquals(1.0 / 128.0, shutterIso100, 1e-6)
        assertEquals(1.0 / 125.0, ExposureFormatters.nearestStandardShutter(shutterIso100), 1e-6)

        val shutterIso400 =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 15.0,
                effectiveIso = 400,
                aperture = 16.0,
            )
        assertEquals(1.0 / 512.0, shutterIso400, 1e-6)
        assertEquals(1.0 / 500.0, ExposureFormatters.nearestStandardShutter(shutterIso400), 1e-6)

        val apertureIso100 =
            OpticalExposureEngine.solveAperture(
                ev100 = 15.0,
                effectiveIso = 100,
                shutterSeconds = 1.0 / 125.0,
            )
        assertEquals(16.0, ExposureFormatters.nearestStandardAperture(apertureIso100), 1e-6)

        val apertureIso400 =
            OpticalExposureEngine.solveAperture(
                ev100 = 15.0,
                effectiveIso = 400,
                shutterSeconds = 1.0 / 500.0,
            )
        assertEquals(16.0, ExposureFormatters.nearestStandardAperture(apertureIso400), 1e-6)
    }

    @Test
    fun solveShutterSeconds_appliesFilterFactorAndBellowsCompensation() {
        val baseShutter =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 12.0,
                effectiveIso = 100,
                aperture = 8.0,
            )
        val red25Shutter =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 12.0,
                effectiveIso = 100,
                aperture = 8.0,
                adjustment = ExposureAdjustment(filterStops = FilterPreset.RED_25.filterFactorStops),
            )
        assertEquals(8.0, red25Shutter / baseShutter, 1e-6)

        val bellowsShutter =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 12.0,
                effectiveIso = 100,
                aperture = 8.0,
                adjustment = ExposureAdjustment(bellowsStops = 2.0),
            )
        assertEquals(4.0, bellowsShutter / baseShutter, 1e-6)

        val combinedShutter =
            OpticalExposureEngine.solveShutterSeconds(
                ev100 = 12.0,
                effectiveIso = 100,
                aperture = 8.0,
                adjustment =
                    ExposureAdjustment(
                        filterStops = FilterPreset.RED_25.filterFactorStops,
                        bellowsStops = 1.0,
                    ),
            )
        assertEquals(16.0, combinedShutter / baseShutter, 1e-6)
    }

    @Test
    fun solveExposure_supportsApertureAndShutterPriorityModes() {
        val hp5 = FilmStockCatalog.findById("ilford-hp5-plus")
        val avSolution =
            OpticalExposureEngine.solveExposure(
                ExposureSolveRequest(
                    ev100 = 13.0,
                    stock = hp5,
                    pushPullStops = 1,
                    lockMode = MeterLockMode.APERTURE_PRIORITY,
                    selectedAperture = 8.0,
                    selectedShutterSeconds = 1.0 / 125.0,
                ),
            )
        assertEquals(800, avSolution.effectiveIso)
        assertEquals(8.0, avSolution.aperture, 1e-6)
        assertEquals(1.0 / 1000.0, avSolution.nearestShutterSeconds, 1e-6)

        val tvSolution =
            OpticalExposureEngine.solveExposure(
                ExposureSolveRequest(
                    ev100 = 13.0,
                    stock = hp5,
                    pushPullStops = 0,
                    lockMode = MeterLockMode.SHUTTER_PRIORITY,
                    selectedAperture = 2.0,
                    selectedShutterSeconds = 1.0 / 500.0,
                ),
            )
        assertEquals(400, tvSolution.effectiveIso)
        assertEquals(1.0 / 500.0, tvSolution.exactShutterSeconds, 1e-6)
        assertEquals(8.0, tvSolution.aperture, 1e-6)
    }

    @Test
    fun calculateReciprocity_ilfordHp5Plus_appliesPowerLawPastThreshold() {
        val hp5 = FilmStockCatalog.findById("ilford-hp5-plus")

        val shortResult = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 0.5, stock = hp5)
        assertFalse(shortResult.requiresCorrection)
        assertEquals(0.5, shortResult.correctedSeconds, 1e-6)
        assertEquals(0.0, shortResult.addedStops, 1e-6)

        val longResult = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 10.0, stock = hp5)
        val expectedCorrected = 10.0.pow(1.31)
        assertTrue(longResult.requiresCorrection)
        assertEquals(expectedCorrected, longResult.correctedSeconds, 1e-6)
        assertEquals(OpticalExposureEngine.log2(expectedCorrected / 10.0), longResult.addedStops, 1e-6)
    }

    @Test
    fun calculateReciprocity_fomapan100_usesSteepSchwarzschildCurve() {
        val fomapan = FilmStockCatalog.findById("fomapan-100")
        val result = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 10.0, stock = fomapan)
        val expectedCorrected = 10.0.pow(1.55)

        assertTrue(result.requiresCorrection)
        assertEquals(expectedCorrected, result.correctedSeconds, 1e-6)
        assertEquals(OpticalExposureEngine.log2(expectedCorrected / 10.0), result.addedStops, 1e-6)
        assertTrue(result.addedStops > 1.8)
    }

    @Test
    fun calculateReciprocity_acros100Ii_isFlatAt60sAndHalfStopAt200s() {
        val acros = FilmStockCatalog.findById("fuji-acros-100-ii")

        val at60s = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 60.0, stock = acros)
        assertFalse(at60s.requiresCorrection)
        assertEquals(60.0, at60s.correctedSeconds, 1e-6)
        assertEquals(0.0, at60s.addedStops, 1e-6)

        val at200s = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 200.0, stock = acros)
        assertTrue(at200s.requiresCorrection)
        assertEquals(0.5, at200s.addedStops, 1e-6)
        assertEquals(200.0 * sqrt(2.0), at200s.correctedSeconds, 1e-6)

        val at1500s = OpticalExposureEngine.calculateReciprocity(meteredSeconds = 1500.0, stock = acros)
        assertTrue(at1500s.requiresCorrection)
        assertEquals(1500.0.pow(1.15), at1500s.correctedSeconds, 1e-6)
    }

    @Test
    fun calculateDepthOfField_computesHyperfocalAcross35mmAnd6x6() {
        val dof35mm =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = 50.0,
                aperture = 8.0,
                focusDistanceMeters = 3.0,
                format = FilmFormat.FORMAT_35MM,
            )
        val expectedH35 = ((50.0 * 50.0) / (8.0 * 0.030) + 50.0) / 1000.0
        assertEquals(expectedH35, dof35mm.hyperfocalMeters, 1e-6)
        assertFalse(dof35mm.isInfinityFar)
        assertTrue(dof35mm.nearLimitMeters < 3.0)
        assertTrue(dof35mm.farLimitMeters > 3.0)
        assertEquals(dof35mm.farLimitMeters - dof35mm.nearLimitMeters, dof35mm.totalDofMeters, 1e-6)

        val dof6x6SameLens =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = 50.0,
                aperture = 8.0,
                focusDistanceMeters = 3.0,
                format = FilmFormat.FORMAT_120_6X6,
            )
        val expectedH6x6SameLens = ((50.0 * 50.0) / (8.0 * 0.045) + 50.0) / 1000.0
        assertEquals(expectedH6x6SameLens, dof6x6SameLens.hyperfocalMeters, 1e-6)
        assertTrue(dof6x6SameLens.hyperfocalMeters < dof35mm.hyperfocalMeters)

        val dof6x6Planar =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = 80.0,
                aperture = 8.0,
                focusDistanceMeters = 3.0,
                format = FilmFormat.FORMAT_120_6X6,
            )
        val expectedH6x6Planar = ((80.0 * 80.0) / (8.0 * 0.045) + 80.0) / 1000.0
        assertEquals(expectedH6x6Planar, dof6x6Planar.hyperfocalMeters, 1e-6)
    }

    @Test
    fun calculateDepthOfField_returnsInfinityFarWhenFocusedAtOrBeyondHyperfocal() {
        val result =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = 50.0,
                aperture = 8.0,
                focusDistanceMeters = 12.0,
                format = FilmFormat.FORMAT_35MM,
            )
        assertTrue(result.isInfinityFar)
        assertTrue(result.farLimitMeters.isInfinite())
        assertTrue(result.totalDofMeters.isInfinite())
        assertTrue(result.nearLimitMeters in 5.0..6.0)
    }

    @Test
    fun exportFormatter_buildExifCsv_outputsHeaderSortedRowsAndEscaping() {
        val roll =
            ExportRollSummary(
                title = "Roll #02",
                stockName = "Ilford HP5 Plus 400",
                boxIso = 400,
                ratedIso = 800,
                formatLabel = "35mm",
                process = "B&W",
                cameraName = "Leica M6, Chrome",
                lensName = "Summicron 50mm f/2",
                labNotes = "HC-110",
                startedAtMillis = 1_700_000_000_000L,
            )
        val frames =
            listOf(
                ExportFrameRow(
                    frameNumber = 2,
                    capturedAtMillis = 1_700_000_060_000L,
                    apertureLabel = "f/8",
                    shutterLabel = "1/500s",
                    ev100 = 14.0,
                    filterLabel = "Yellow #8 (B&W)",
                    compensationEv = 0.5,
                    focalLengthMm = 50,
                    notes = "Harsh \"rim\"\nlight, alley",
                ),
                ExportFrameRow(
                    frameNumber = 1,
                    capturedAtMillis = 1_700_000_000_000L,
                    apertureLabel = "f/5.6",
                    shutterLabel = "1/250s",
                    ev100 = 12.0,
                    filterLabel = "No Filter",
                    compensationEv = 0.0,
                    focalLengthMm = 50,
                    notes = "Clean frame",
                ),
            )

        val csv = ExportFormatter.buildExifCsv(roll = roll, frames = frames)
        val lines = csv.lines()
        assertEquals(3, lines.size)
        assertEquals(
            "Frame,DateTimeOriginal,MakeModel,LensModel,FilmStock,ISO,FNumber,ExposureTime," +
                "EV100,Filter,ExposureBiasValue,FocalLength,UserComment",
            lines[0],
        )
        assertTrue(lines[1].startsWith("1,"))
        assertTrue(lines[1].contains("\"Leica M6, Chrome\""))
        assertTrue(lines[1].endsWith(",Clean frame"))
        assertTrue(lines[2].startsWith("2,"))
        assertTrue(lines[2].contains("\"Harsh \"\"rim\"\" light, alley\""))
    }

    @Test
    fun exportFormatter_buildExifCsv_escapesFormulaInjection() {
        val roll =
            ExportRollSummary(
                title = "Roll Formula",
                stockName = "Ilford HP5 Plus 400",
                boxIso = 400,
                ratedIso = 400,
                formatLabel = "35mm",
                process = "B&W",
                cameraName = "=CMD|'/C calc'!A0",
                lensName = "50mm",
                labNotes = "",
                startedAtMillis = 1_700_000_000_000L,
            )
        val frames =
            listOf(
                ExportFrameRow(
                    frameNumber = 1,
                    capturedAtMillis = 1_700_000_000_000L,
                    apertureLabel = "f/8",
                    shutterLabel = "1/125s",
                    ev100 = 13.0,
                    filterLabel = "No Filter",
                    compensationEv = 0.0,
                    focalLengthMm = 50,
                    notes = "@SUM(1+1)",
                ),
            )
        val csv = ExportFormatter.buildExifCsv(roll = roll, frames = frames)
        assertTrue(csv.contains("\"'=CMD|'/C calc'!A0\""))
        assertTrue(csv.contains("\"'@SUM(1+1)\""))
    }

    @Test
    fun offlineDarkroomAdvisor_lowLightAndHarshSunGuidance() {
        val hp5 = FilmStockCatalog.findById("ilford-hp5-plus")
        val lowLightAdvice =
            OfflineDarkroomHeuristicEngine.advise(
                AdvisorRequest(
                    stock = hp5,
                    sceneEv100 = 5.0,
                    ratedIso = 400,
                    pushPullStops = 0,
                    filter = FilterPreset.NONE,
                ),
            )
        assertFalse(lowLightAdvice.isLiveGemini)
        assertTrue(lowLightAdvice.headline.startsWith("Low-Light Strategy"))
        assertTrue(lowLightAdvice.pushPullAdvice.contains("Push +2 stops"))
        assertTrue(lowLightAdvice.pushPullAdvice.contains("EI 1600"))

        val fp4 = FilmStockCatalog.findById("ilford-fp4-plus")
        val harshSunAdvice =
            OfflineDarkroomHeuristicEngine.advise(
                AdvisorRequest(
                    stock = fp4,
                    sceneEv100 = 15.5,
                    ratedIso = 125,
                    pushPullStops = 0,
                    filter = FilterPreset.NONE,
                ),
            )
        assertTrue(harshSunAdvice.headline.startsWith("High-Contrast Daylight Plan"))
        assertTrue(harshSunAdvice.pushPullAdvice.contains("pulling -1 stop"))
        assertTrue(harshSunAdvice.filterGuidance.contains("Yellow #8"))
    }

    @Test
    fun offlineDarkroomAdvisor_slideFilmAndCineStill800TDaylightGuidance() {
        val provia = FilmStockCatalog.findById("fuji-provia-100f")
        val slideAdvice =
            OfflineDarkroomHeuristicEngine.advise(
                AdvisorRequest(
                    stock = provia,
                    sceneEv100 = 12.0,
                    ratedIso = 100,
                    pushPullStops = 0,
                    filter = FilterPreset.NONE,
                    sceneNotes = "Glacier reflection",
                ),
            )
        assertTrue(slideAdvice.meteringStrategy.contains("Slide film"))
        assertTrue(slideAdvice.meteringStrategy.contains("+/-1.5 EV"))
        assertTrue(slideAdvice.darkroomRecipe.contains("Glacier reflection"))

        val cineStill800T = FilmStockCatalog.findById("cinestill-800t")
        val daylight800T =
            OfflineDarkroomHeuristicEngine.advise(
                AdvisorRequest(
                    stock = cineStill800T,
                    sceneEv100 = 13.0,
                    ratedIso = 800,
                    pushPullStops = 0,
                    filter = FilterPreset.NONE,
                ),
            )
        assertTrue(daylight800T.filterGuidance.contains("85B warming filter"))
        assertTrue(daylight800T.filterGuidance.contains("3200K"))
    }

    @Test
    fun opticalEngine_handlesNaNAndInfiniteInputsSafely() {
        val hp5 = FilmStockCatalog.findById("ilford-hp5-plus")
        val luxNan = OpticalExposureEngine.ev100ToLux(Double.NaN, Double.POSITIVE_INFINITY)
        assertTrue(luxNan.isFinite() && luxNan > 0.0)

        val recNan = OpticalExposureEngine.calculateReciprocity(Double.NaN, hp5)
        assertTrue(recNan.correctedSeconds.isFinite() && recNan.correctedSeconds > 0.0)
        assertTrue(recNan.addedStops.isFinite() && recNan.addedStops >= 0.0)

        val recInf = OpticalExposureEngine.calculateReciprocity(Double.POSITIVE_INFINITY, hp5)
        assertTrue(recInf.correctedSeconds.isFinite() && recInf.correctedSeconds > 0.0)
        assertTrue(recInf.addedStops.isFinite() && recInf.addedStops >= 0.0)

        val dofNan =
            OpticalExposureEngine.calculateDepthOfField(
                focalLengthMm = Double.NaN,
                aperture = Double.NEGATIVE_INFINITY,
                focusDistanceMeters = Double.NaN,
                format = FilmFormat.FORMAT_35MM,
            )
        assertTrue(dofNan.hyperfocalMeters.isFinite())
        assertTrue(dofNan.nearLimitMeters.isFinite())
    }
}
