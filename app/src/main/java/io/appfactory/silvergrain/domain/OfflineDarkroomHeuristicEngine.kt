package io.appfactory.silvergrain.domain

import android.content.Context
import io.appfactory.silvergrain.R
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
        val headline =
            when {
                ev <= 7.0 -> "Low-Light Strategy for ${stock.fullName}"
                ev >= 14.5 -> "High-Contrast Daylight Plan for ${stock.fullName}"
                else -> "Balanced Exposure Plan for ${stock.fullName}"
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
            pushPullAdvice = buildPushPullAdvice(request),
            meteringStrategy = buildMeteringStrategy(stock, ev),
            filterGuidance = buildFilterGuidance(request),
            darkroomRecipe = darkroomRecipe,
            engineBadge = engineBadge,
            isLiveGemini = false,
        )
    }

    fun adviseLocalized(
        context: Context,
        request: AdvisorRequest,
        engineBadge: String = context.getString(R.string.advisor_badge_foss),
    ): AdvisorRecommendation {
        val stock = request.stock
        val ev = request.sceneEv100
        val headline =
            when {
                ev <= 7.0 -> context.getString(R.string.advisor_headline_low_light, stock.fullName)
                ev >= 14.5 -> context.getString(R.string.advisor_headline_daylight, stock.fullName)
                else -> context.getString(R.string.advisor_headline_balanced, stock.fullName)
            }
        val darkroomRecipe =
            buildString {
                append(context.getString(stock.developerTipRes))
                if (request.sceneNotes.isNotBlank()) {
                    append(
                        context.getString(
                            R.string.advisor_recipe_note_suffix,
                            request.sceneNotes.trim().take(80),
                        ),
                    )
                }
            }
        return AdvisorRecommendation(
            headline = headline,
            pushPullAdvice = buildLocalizedPushPullAdvice(context, request),
            meteringStrategy = buildLocalizedMeteringStrategy(context, stock, ev),
            filterGuidance = buildLocalizedFilterGuidance(context, request),
            darkroomRecipe = darkroomRecipe,
            engineBadge = engineBadge,
            isLiveGemini = false,
        )
    }

    private fun buildLocalizedPushPullAdvice(
        context: Context,
        request: AdvisorRequest,
    ): String {
        val stock = request.stock
        val lowLight = request.sceneEv100 <= 7.0
        val harshSun = request.sceneEv100 >= 14.5
        return when {
            lowLight && stock.maxPushStops >= 2 ->
                context.getString(
                    R.string.advisor_push_low_2,
                    OpticalExposureEngine.effectiveIso(stock.boxIso, 2),
                )

            lowLight && stock.maxPushStops >= 1 ->
                context.getString(
                    R.string.advisor_push_low_1,
                    OpticalExposureEngine.effectiveIso(stock.boxIso, 1),
                )

            harshSun && stock.type == FilmType.BW_NEGATIVE && stock.maxPullStops >= 1 ->
                context.getString(
                    R.string.advisor_pull_harsh,
                    OpticalExposureEngine.effectiveIso(stock.boxIso, -1),
                )

            request.pushPullStops != 0 -> {
                val sign = if (request.pushPullStops > 0) "+" else ""
                context.getString(
                    R.string.advisor_push_rated,
                    sign,
                    request.pushPullStops,
                    request.ratedIso,
                    stock.process,
                )
            }

            else ->
                context.getString(
                    R.string.advisor_push_box,
                    stock.boxIso,
                    context.getString(stock.characterNotesRes),
                )
        }
    }

    private fun buildLocalizedMeteringStrategy(
        context: Context,
        stock: FilmStock,
        ev: Double,
    ): String =
        when (stock.type) {
            FilmType.COLOR_SLIDE ->
                context.getString(R.string.advisor_meter_slide, stock.process)

            FilmType.COLOR_NEGATIVE, FilmType.CINE_NEGATIVE ->
                context.getString(R.string.advisor_meter_color_neg)

            FilmType.BW_NEGATIVE ->
                context.getString(R.string.advisor_meter_bw, ExposureFormatters.formatEv(ev))
        }

    private fun buildLocalizedFilterGuidance(
        context: Context,
        request: AdvisorRequest,
    ): String {
        val stock = request.stock
        val ev = request.sceneEv100
        return when {
            request.filter != FilterPreset.NONE && request.filter != FilterPreset.UV ->
                context.getString(
                    R.string.advisor_filter_active,
                    context.getString(request.filter.labelRes),
                    request.filter.shortCode,
                )

            stock.type == FilmType.BW_NEGATIVE && ev >= 14.5 ->
                context.getString(R.string.advisor_filter_bw_day)

            stock.id == "cinestill-800t" && ev >= 11.0 ->
                context.getString(R.string.advisor_filter_800t)

            else ->
                context.getString(
                    R.string.advisor_filter_none,
                    String.format(Locale.US, "EV %.1f", ev),
                )
        }
    }

    private fun buildPushPullAdvice(request: AdvisorRequest): String {
        val stock = request.stock
        val lowLight = request.sceneEv100 <= 7.0
        val harshSun = request.sceneEv100 >= 14.5
        return when {
            lowLight && stock.maxPushStops >= 2 ->
                "Push +2 stops to EI ${OpticalExposureEngine.effectiveIso(stock.boxIso, 2)} " +
                    "to keep handheld shutter speeds above 1/60s. Expect punchier contrast and grain."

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

            else -> "Shoot at box speed (EI ${stock.boxIso}). ${stock.characterNotes}"
        }
    }

    private fun buildMeteringStrategy(
        stock: FilmStock,
        ev: Double,
    ): String =
        when (stock.type) {
            FilmType.COLOR_SLIDE ->
                "Slide film (${stock.process}) has narrow +/-1.5 EV latitude. Meter the brightest " +
                    "textured highlight, place it at +1.5 EV, and bracket +/-0.5 EV if uncertain."

            FilmType.COLOR_NEGATIVE, FilmType.CINE_NEGATIVE ->
                "Color negative loves light. Meter deep shadows with texture and place them around " +
                    "-2 EV (or add +0.5 to +1.0 EV over box speed) to avoid muddy shadow grain."

            FilmType.BW_NEGATIVE ->
                "Zone System baseline: meter shadow detail at Zone III (-2 EV from mid-grey). " +
                    "At ${ExposureFormatters.formatEv(ev)}, verify handheld stability or tripod."
        }

    private fun buildFilterGuidance(request: AdvisorRequest): String {
        val stock = request.stock
        val ev = request.sceneEv100
        return when {
            request.filter != FilterPreset.NONE && request.filter != FilterPreset.UV ->
                "${request.filter.label} active (${request.filter.shortCode}). " +
                    "Compensation is already baked into the Exposure Dial."

            stock.type == FilmType.BW_NEGATIVE && ev >= 14.5 ->
                "Try a Yellow #8 (+1 EV) or Orange #21 (+2 EV) filter to darken blue skies and separate clouds."

            stock.id == "cinestill-800t" && ev >= 11.0 ->
                "800T is tungsten-balanced (3200K). Mount an 85B warming filter (+0.7 EV) in daylight."

            else ->
                "No corrective filter needed for ${String.format(Locale.US, "EV %.1f", ev)}. " +
                    "Add a CPL (+1.5 EV) only to cut glass or foliage glare."
        }
    }
}
