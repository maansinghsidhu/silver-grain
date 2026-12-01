package io.appfactory.silvergrain.domain

import java.util.Locale

data class AdvisorRequest(
    val stock: FilmStock,
    val sceneEv100: Double,
    val ratedIso: Int,
    val pushPullStops: Int,
    val filter: FilterPreset,
    val sceneNotes: String = "",
)

data class AdvisorRecommendation(
    val headline: String,
    val pushPullAdvice: String,
    val meteringStrategy: String,
    val filterGuidance: String,
    val darkroomRecipe: String,
    val engineBadge: String,
    val isLiveGemini: Boolean,
)

object OfflineDarkroomHeuristicEngine {
    fun advise(
        request: AdvisorRequest,
        engineBadge: String = "Offline Darkroom Engine (FOSS)",
    ): AdvisorRecommendation {
        val stock = request.stock
        val ev = request.sceneEv100
        val lowLight = ev <= 7.0
        val harshSun = ev >= 14.5

        val headline =
            when {
                lowLight -> "Low-Light Strategy for ${stock.fullName}"
                harshSun -> "High-Contrast Daylight Plan for ${stock.fullName}"
                else -> "Balanced Exposure Plan for ${stock.fullName}"
            }

        val pushPullAdvice =
            when {
                lowLight && stock.maxPushStops >= 2 ->
                    "Push +2 stops to EI ${OpticalExposureEngine.effectiveIso(stock.boxIso, 2)} " +
                        "to keep handheld shutter speeds above 1/60s. Expect tighter shadow density and punchier grain."

                lowLight && stock.maxPushStops >= 1 ->
                    "Push +1 stop to EI ${OpticalExposureEngine.effectiveIso(stock.boxIso, 1)} " +
                        "or mount on a tripod and engage Schwarzschild reciprocity compensation."

                harshSun && stock.type == FilmType.BW_NEGATIVE && stock.maxPullStops >= 1 ->
                    "Consider pulling -1 stop (EI ${OpticalExposureEngine.effectiveIso(stock.boxIso, -1)}) " +
                        "and reducing development ~15% to tame harsh highlights."

                request.pushPullStops != 0 -> {
                    val sign = if (request.pushPullStops > 0) "+" else ""
                    "Currently rated at $sign${request.pushPullStops} EV (EI ${request.ratedIso}). " +
                        "Mark the cassette clearly so the lab adjusts ${stock.process} processing time."
                }

                else ->
                    "Shoot at box speed (EI ${stock.boxIso}). ${stock.characterNotes}"
            }

        val meteringStrategy =
            when (stock.type) {
                FilmType.COLOR_SLIDE ->
                    "Slide film (${stock.process}) has narrow +/-1.5 EV latitude. Meter the brightest " +
                        "textured highlight, place it at +1.5 EV, and bracket +/-0.5 EV if uncertain."

                FilmType.COLOR_NEGATIVE, FilmType.CINE_NEGATIVE ->
                    "Color negative loves light. Meter deep shadows with texture and place them around " +
                        "-2 EV (or add +0.5 to +1.0 EV over box speed) to avoid muddy shadow grain."

                FilmType.BW_NEGATIVE ->
                    "Zone System baseline: meter shadow detail at Zone III (-2 EV from mid-grey). " +
                        "At ${OpticalExposureEngine.formatEv(ev)}, verify handheld stability or tripod."
            }

        val filterGuidance =
            when {
                request.filter != FilterPreset.NONE && request.filter != FilterPreset.UV ->
                    "${request.filter.label} active (${request.filter.shortCode}). " +
                        "Compensation is already baked into the Exposure Dial."

                stock.type == FilmType.BW_NEGATIVE && harshSun ->
                    "Try a Yellow #8 (+1 EV) or Orange #21 (+2 EV) filter to darken blue skies and separate clouds."

                stock.id == "cinestill-800t" && ev >= 11.0 ->
                    "800T is tungsten-balanced (3200K). Mount an 85B warming filter (+0.7 EV) in daylight."

                else ->
                    "No corrective filter needed for ${String.format(Locale.US, "EV %.1f", ev)}. " +
                        "Add a CPL (+1.5 EV) only to cut glass or foliage glare."
            }

        val darkroomRecipe =
            buildString {
                append(stock.developerTip)
                if (request.sceneNotes.isNotBlank()) {
                    append(" Scene note factored: \"${request.sceneNotes.trim().take(80)}\".")
                }
            }

        return AdvisorRecommendation(
            headline = headline,
            pushPullAdvice = pushPullAdvice,
            meteringStrategy = meteringStrategy,
            filterGuidance = filterGuidance,
            darkroomRecipe = darkroomRecipe,
            engineBadge = engineBadge,
            isLiveGemini = false,
        )
    }
}
