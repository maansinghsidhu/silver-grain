package io.appfactory.silvergrain.domain

import androidx.annotation.StringRes
import io.appfactory.silvergrain.R
import kotlinx.serialization.Serializable

@Serializable
enum class FilmType(
    val displayLabel: String,
    val defaultProcess: String,
) {
    BW_NEGATIVE("B&W Negative", "B&W"),
    COLOR_NEGATIVE("Color Negative", "C-41"),
    COLOR_SLIDE("Color Slide", "E-6"),
    CINE_NEGATIVE("Cine Negative", "ECN-2 / C-41"),
    ;

    @get:StringRes
    val displayLabelRes: Int
        get() =
            when (this) {
                BW_NEGATIVE -> R.string.film_type_bw_negative
                COLOR_NEGATIVE -> R.string.film_type_color_negative
                COLOR_SLIDE -> R.string.film_type_color_slide
                CINE_NEGATIVE -> R.string.film_type_cine_negative
            }
}

@Serializable
enum class FilmFormat(
    val label: String,
    val defaultFrameCount: Int,
    val circleOfConfusionMm: Double,
    val frameWidthMm: Double,
    val frameHeightMm: Double,
) {
    FORMAT_35MM("35mm", 36, 0.030, 36.0, 24.0),
    FORMAT_120_6X45("120 (6x4.5)", 15, 0.040, 56.0, 41.5),
    FORMAT_120_6X6("120 (6x6)", 12, 0.045, 56.0, 56.0),
    FORMAT_120_6X7("120 (6x7)", 10, 0.050, 56.0, 70.0),
    FORMAT_4X5("4x5 Sheet", 1, 0.100, 102.0, 127.0),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                FORMAT_35MM -> R.string.film_format_35mm
                FORMAT_120_6X45 -> R.string.film_format_120_6x45
                FORMAT_120_6X6 -> R.string.film_format_120_6x6
                FORMAT_120_6X7 -> R.string.film_format_120_6x7
                FORMAT_4X5 -> R.string.film_format_4x5
            }
}

@Serializable
sealed interface ReciprocityModel {
    @Serializable
    data class PowerLaw(
        val pFactor: Double,
        val thresholdSeconds: Double = 1.0,
    ) : ReciprocityModel

    @Serializable
    data class AcrosStep(
        val flatUpToSeconds: Double = 120.0,
        val halfStopUpToSeconds: Double = 1000.0,
        val pFactorBeyond: Double = 1.15,
    ) : ReciprocityModel
}

@Serializable
data class FilmStock(
    val id: String,
    val brand: String,
    val name: String,
    val boxIso: Int,
    val type: FilmType,
    val process: String,
    val defaultFormat: FilmFormat = FilmFormat.FORMAT_35MM,
    val reciprocityModel: ReciprocityModel,
    val maxPushStops: Int = 2,
    val maxPullStops: Int = 1,
    val characterNotes: String,
    val developerTip: String,
) {
    val fullName: String get() = "$brand $name"

    @get:StringRes
    val characterNotesRes: Int get() = FilmStockCatalog.characterNotesRes(id)

    @get:StringRes
    val developerTipRes: Int get() = FilmStockCatalog.developerTipRes(id)
}

object FilmStockCatalog {
    val stocks: List<FilmStock> =
        listOf(
            FilmStock(
                id = "ilford-hp5-plus",
                brand = "Ilford",
                name = "HP5 Plus 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.31, thresholdSeconds = 1.0),
                maxPushStops = 3,
                maxPullStops = 1,
                characterNotes = "Wide exposure latitude, classic cubic grain, forgiving shadows.",
                developerTip = "Excels at EI 800–1600 in Microphen, XTOL, or HC-110 Dilution B.",
            ),
            FilmStock(
                id = "ilford-fp4-plus",
                brand = "Ilford",
                name = "FP4 Plus 125",
                boxIso = 125,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.26, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Fine grain, high acutance, luminous highlight separation.",
                developerTip = "Ideal at box speed or EI 100 in Rodinal 1+50 or ID-11 1+1.",
            ),
            FilmStock(
                id = "ilford-delta-100",
                brand = "Ilford",
                name = "Delta 100",
                boxIso = 100,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.26, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Core-shell tabular grain with razor-sharp detail and smooth midtones.",
                developerTip = "Meter accurately; shines in DD-X or Perceptol for gallery prints.",
            ),
            FilmStock(
                id = "ilford-delta-400",
                brand = "Ilford",
                name = "Delta 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.41, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Modern fine-grain 400-speed emulsion with crisp contrast.",
                developerTip = "Pair with DD-X 1+4 for full shadow speed and smooth tonal roll-off.",
            ),
            FilmStock(
                id = "ilford-delta-3200",
                brand = "Ilford",
                name = "Delta 3200",
                boxIso = 3200,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.33, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 2,
                characterNotes = "True ISO ~1000 emulsion designed for EI 1600–6400 low-light work.",
                developerTip = "Rate at EI 1600 and develop for 3200 in DD-X for richer shadows.",
            ),
            FilmStock(
                id = "ilford-pan-f-50",
                brand = "Ilford",
                name = "Pan F Plus 50",
                boxIso = 50,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.33, thresholdSeconds = 1.0),
                maxPushStops = 0,
                maxPullStops = 1,
                characterNotes = "Ultra-fine grain, punchy contrast; process promptly after shooting.",
                developerTip = "Avoid contrasty scenes without pulling -1 stop in D-76 1+1.",
            ),
            FilmStock(
                id = "ilford-xp2-super",
                brand = "Ilford",
                name = "XP2 Super 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.31, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 2,
                characterNotes = "Chromogenic C-41 black & white film with huge overexposure latitude.",
                developerTip = "Can be metered from EI 100 to EI 800 on the same roll with standard C-41.",
            ),
            FilmStock(
                id = "kodak-trix-400",
                brand = "Kodak",
                name = "Tri-X 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.33, thresholdSeconds = 1.0),
                maxPushStops = 3,
                maxPullStops = 1,
                characterNotes = "Iconic photojournalism stock with gritty grain and deep blacks.",
                developerTip = "Legendary at EI 1600 in Diafine, XTOL, or D-76 1+1.",
            ),
            FilmStock(
                id = "kodak-tmax-100",
                brand = "Kodak",
                name = "T-Max 100",
                boxIso = 100,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.15, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Extremely fine T-grain and minimal reciprocity failure for long exposures.",
                developerTip = "Excellent for architecture and twilight long exposures; use T-Max developer.",
            ),
            FilmStock(
                id = "kodak-tmax-400",
                brand = "Kodak",
                name = "T-Max 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.24, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Sharpest 400-speed B&W emulsion with smooth tonal gradation.",
                developerTip = "Pushes cleanly to EI 1600 in XTOL with remarkably restrained grain.",
            ),
            FilmStock(
                id = "kodak-portra-160",
                brand = "Kodak",
                name = "Portra 160",
                boxIso = 160,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.35, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Refined skin tones, pastel saturation, ultra-fine grain.",
                developerTip = "Meter for shadows (+1 EV overexposure) for airy pastel highlights.",
            ),
            FilmStock(
                id = "kodak-portra-400",
                brand = "Kodak",
                name = "Portra 400",
                boxIso = 400,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.35, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Versatile pro color negative with massive highlight latitude.",
                developerTip = "Rate at EI 200 for warm pastel glow or push +1 stop to EI 800 for punch.",
            ),
            FilmStock(
                id = "kodak-portra-800",
                brand = "Kodak",
                name = "Portra 800",
                boxIso = 800,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.36, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Rich color saturation and strong low-light performance.",
                developerTip = "Pushes gracefully to EI 1600 in C-41 for dusk and concert scenes.",
            ),
            FilmStock(
                id = "kodak-gold-200",
                brand = "Kodak",
                name = "Gold 200",
                boxIso = 200,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.36, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Warm nostalgic golden highlights and accessible consumer latitude.",
                developerTip = "Best in bright daylight; avoid underexposing shadows.",
            ),
            FilmStock(
                id = "kodak-ultramax-400",
                brand = "Kodak",
                name = "UltraMax 400",
                boxIso = 400,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.36, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Vibrant everyday 400-speed color stock with lively blue-green contrast.",
                developerTip = "Overexpose +0.5 EV in harsh sun to keep shadow grain tight.",
            ),
            FilmStock(
                id = "kodak-ektar-100",
                brand = "Kodak",
                name = "Ektar 100",
                boxIso = 100,
                type = FilmType.COLOR_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.30, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 0,
                characterNotes = "Ultra-vivid reds and finest grain of any color negative film.",
                developerTip = "Meter carefully like slide film; avoid underexposure to prevent cyan shadows.",
            ),
            FilmStock(
                id = "kodak-ektachrome-e100",
                brand = "Kodak",
                name = "Ektachrome E100",
                boxIso = 100,
                type = FilmType.COLOR_SLIDE,
                process = "E-6",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.20, thresholdSeconds = 10.0),
                maxPushStops = 1,
                maxPullStops = 0,
                characterNotes = "Crisp neutral slide film with clean whites and cool shadow neutrality.",
                developerTip = "Meter for highlights; slide latitude is roughly +/- 1.5 stops.",
            ),
            FilmStock(
                id = "fuji-acros-100-ii",
                brand = "Fujifilm",
                name = "Neopan Acros 100 II",
                boxIso = 100,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel =
                    ReciprocityModel.AcrosStep(
                        flatUpToSeconds = 120.0,
                        halfStopUpToSeconds = 1000.0,
                        pFactorBeyond = 1.15,
                    ),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "King of night photography: zero reciprocity failure up to 120 seconds.",
                developerTip = "No reciprocity adjustment needed <= 2 min; add +0.5 EV from 2 to 16 min.",
            ),
            FilmStock(
                id = "fuji-provia-100f",
                brand = "Fujifilm",
                name = "Provia 100F",
                boxIso = 100,
                type = FilmType.COLOR_SLIDE,
                process = "E-6",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.18, thresholdSeconds = 128.0),
                maxPushStops = 1,
                maxPullStops = 0,
                characterNotes = "Fine-grain daylight slide film with true-to-life color accuracy.",
                developerTip = "Exceptional long-exposure stability up to 2 minutes before correction.",
            ),
            FilmStock(
                id = "fuji-velvia-50",
                brand = "Fujifilm",
                name = "Velvia 50",
                boxIso = 50,
                type = FilmType.COLOR_SLIDE,
                process = "E-6",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.28, thresholdSeconds = 4.0),
                maxPushStops = 1,
                maxPullStops = 0,
                characterNotes = "Saturated emerald greens and magenta twilight tones for landscapes.",
                developerTip = "Use graduated ND filters in high-contrast skies; bracket +/- 0.5 EV.",
            ),
            FilmStock(
                id = "cinestill-800t",
                brand = "CineStill",
                name = "800T Tungsten",
                boxIso = 800,
                type = FilmType.CINE_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.34, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Remjet-removed 500T motion stock with signature red halation around highlights.",
                developerTip = "Tungsten balanced (3200K); use an 85B warming filter (+2/3 EV) in daylight.",
            ),
            FilmStock(
                id = "cinestill-400d",
                brand = "CineStill",
                name = "400Dynamic",
                boxIso = 400,
                type = FilmType.CINE_NEGATIVE,
                process = "C-41",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.34, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Daylight-balanced cine emulsion with subtle highlight halation.",
                developerTip = "Rate between EI 200 and EI 800 with standard C-41 development.",
            ),
            FilmStock(
                id = "fomapan-100",
                brand = "Foma",
                name = "Fomapan 100 Classic",
                boxIso = 100,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.55, thresholdSeconds = 1.0),
                maxPushStops = 1,
                maxPullStops = 1,
                characterNotes = "Classic Czech silver-rich emulsion with steep reciprocity curve.",
                developerTip = "Rate at EI 80 for shadow detail; watch reciprocity closely past 1 second.",
            ),
            FilmStock(
                id = "kentmere-pan-400",
                brand = "Kentmere",
                name = "Pan 400",
                boxIso = 400,
                type = FilmType.BW_NEGATIVE,
                process = "B&W",
                reciprocityModel = ReciprocityModel.PowerLaw(pFactor = 1.30, thresholdSeconds = 1.0),
                maxPushStops = 2,
                maxPullStops = 1,
                characterNotes = "Budget-friendly Harman emulsion with clean midtones and good pushability.",
                developerTip = "Pushes smoothly to EI 1600 in Microphen or HC-110 with added contrast.",
            ),
        )

    private val characterNotesResById: Map<String, Int> =
        mapOf(
            "ilford-hp5-plus" to R.string.stock_note_ilford_hp5_plus,
            "ilford-fp4-plus" to R.string.stock_note_ilford_fp4_plus,
            "ilford-delta-100" to R.string.stock_note_ilford_delta_100,
            "ilford-delta-400" to R.string.stock_note_ilford_delta_400,
            "ilford-delta-3200" to R.string.stock_note_ilford_delta_3200,
            "ilford-pan-f-50" to R.string.stock_note_ilford_pan_f_50,
            "ilford-xp2-super" to R.string.stock_note_ilford_xp2_super,
            "kodak-trix-400" to R.string.stock_note_kodak_trix_400,
            "kodak-tmax-100" to R.string.stock_note_kodak_tmax_100,
            "kodak-tmax-400" to R.string.stock_note_kodak_tmax_400,
            "kodak-portra-160" to R.string.stock_note_kodak_portra_160,
            "kodak-portra-400" to R.string.stock_note_kodak_portra_400,
            "kodak-portra-800" to R.string.stock_note_kodak_portra_800,
            "kodak-gold-200" to R.string.stock_note_kodak_gold_200,
            "kodak-ultramax-400" to R.string.stock_note_kodak_ultramax_400,
            "kodak-ektar-100" to R.string.stock_note_kodak_ektar_100,
            "kodak-ektachrome-e100" to R.string.stock_note_kodak_ektachrome_e100,
            "fuji-acros-100-ii" to R.string.stock_note_fuji_acros_100_ii,
            "fuji-provia-100f" to R.string.stock_note_fuji_provia_100f,
            "fuji-velvia-50" to R.string.stock_note_fuji_velvia_50,
            "cinestill-800t" to R.string.stock_note_cinestill_800t,
            "cinestill-400d" to R.string.stock_note_cinestill_400d,
            "fomapan-100" to R.string.stock_note_fomapan_100,
            "kentmere-pan-400" to R.string.stock_note_kentmere_pan_400,
        )

    private val developerTipResById: Map<String, Int> =
        mapOf(
            "ilford-hp5-plus" to R.string.stock_dev_tip_ilford_hp5_plus,
            "ilford-fp4-plus" to R.string.stock_dev_tip_ilford_fp4_plus,
            "ilford-delta-100" to R.string.stock_dev_tip_ilford_delta_100,
            "ilford-delta-400" to R.string.stock_dev_tip_ilford_delta_400,
            "ilford-delta-3200" to R.string.stock_dev_tip_ilford_delta_3200,
            "ilford-pan-f-50" to R.string.stock_dev_tip_ilford_pan_f_50,
            "ilford-xp2-super" to R.string.stock_dev_tip_ilford_xp2_super,
            "kodak-trix-400" to R.string.stock_dev_tip_kodak_trix_400,
            "kodak-tmax-100" to R.string.stock_dev_tip_kodak_tmax_100,
            "kodak-tmax-400" to R.string.stock_dev_tip_kodak_tmax_400,
            "kodak-portra-160" to R.string.stock_dev_tip_kodak_portra_160,
            "kodak-portra-400" to R.string.stock_dev_tip_kodak_portra_400,
            "kodak-portra-800" to R.string.stock_dev_tip_kodak_portra_800,
            "kodak-gold-200" to R.string.stock_dev_tip_kodak_gold_200,
            "kodak-ultramax-400" to R.string.stock_dev_tip_kodak_ultramax_400,
            "kodak-ektar-100" to R.string.stock_dev_tip_kodak_ektar_100,
            "kodak-ektachrome-e100" to R.string.stock_dev_tip_kodak_ektachrome_e100,
            "fuji-acros-100-ii" to R.string.stock_dev_tip_fuji_acros_100_ii,
            "fuji-provia-100f" to R.string.stock_dev_tip_fuji_provia_100f,
            "fuji-velvia-50" to R.string.stock_dev_tip_fuji_velvia_50,
            "cinestill-800t" to R.string.stock_dev_tip_cinestill_800t,
            "cinestill-400d" to R.string.stock_dev_tip_cinestill_400d,
            "fomapan-100" to R.string.stock_dev_tip_fomapan_100,
            "kentmere-pan-400" to R.string.stock_dev_tip_kentmere_pan_400,
        )

    @StringRes
    fun characterNotesRes(id: String): Int = characterNotesResById[id] ?: R.string.stock_note_ilford_hp5_plus

    @StringRes
    fun developerTipRes(id: String): Int = developerTipResById[id] ?: R.string.stock_dev_tip_ilford_hp5_plus

    fun findById(id: String): FilmStock = stocks.firstOrNull { it.id == id } ?: stocks.first()
}
