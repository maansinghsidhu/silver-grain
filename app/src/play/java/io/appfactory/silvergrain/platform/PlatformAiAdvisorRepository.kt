package io.appfactory.silvergrain.platform

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.AdvisorRequest
import io.appfactory.silvergrain.domain.ExposureFormatters
import io.appfactory.silvergrain.domain.OfflineDarkroomHeuristicEngine

class PlatformAiAdvisorRepository(
    private val context: Context,
) : AiAdvisorRepository {
    override val isCloudGeminiAvailable: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    override val engineLabel: String
        get() =
            if (isCloudGeminiAvailable) {
                context.getString(R.string.advisor_engine_gemini)
            } else {
                context.getString(R.string.advisor_engine_local_preview)
            }

    override suspend fun advise(request: AdvisorRequest): Result<AdvisorRecommendation> {
        val fallback =
            OfflineDarkroomHeuristicEngine.adviseLocalized(
                context = context,
                request = request,
                engineBadge = context.getString(R.string.advisor_engine_local_preview),
            )
        if (!isCloudGeminiAvailable) {
            return Result.success(fallback)
        }

        return runCatching {
            val model =
                Firebase
                    .ai(backend = GenerativeBackend.googleAI())
                    .generativeModel("gemini-2.5-flash")
            val prompt =
                """
                You are an expert analog darkroom printer and optical metering technician.
                Film stock: ${request.stock.fullName} (Box ISO ${request.stock.boxIso}, ${request.stock.process})
                Scene light: ${ExposureFormatters.formatEv(request.sceneEv100)}, Rated EI: ${request.ratedIso}
                Push/Pull: ${request.pushPullStops} EV, Filter: ${request.filter.label}
                Scene notes: ${request.sceneNotes.ifBlank { "General handheld shooting" }}

                Reply in exactly 4 concise lines prefixed with:
                PUSH_PULL: ...
                METERING: ...
                FILTER: ...
                DARKROOM: ...
                """.trimIndent()
            val text = model.generateContent(prompt).text.orEmpty()
            if (text.isBlank()) {
                fallback
            } else {
                val lines = text.lines().map { it.trim() }
                AdvisorRecommendation(
                    headline = context.getString(R.string.advisor_headline_gemini, request.stock.fullName),
                    pushPullAdvice = extractPrefixed(lines, "PUSH_PULL:", fallback.pushPullAdvice),
                    meteringStrategy = extractPrefixed(lines, "METERING:", fallback.meteringStrategy),
                    filterGuidance = extractPrefixed(lines, "FILTER:", fallback.filterGuidance),
                    darkroomRecipe = extractPrefixed(lines, "DARKROOM:", fallback.darkroomRecipe),
                    engineBadge = context.getString(R.string.advisor_badge_gemini),
                    isLiveGemini = true,
                )
            }
        }.recover { fallback }
    }

    private fun extractPrefixed(
        lines: List<String>,
        prefix: String,
        defaultValue: String,
    ): String =
        lines
            .firstOrNull { it.startsWith(prefix, ignoreCase = true) }
            ?.substringAfter(":")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: defaultValue
}

object PlatformFactory {
    fun createAuthRepository(context: Context): AccountAuthRepository = PlatformAccountAuthRepository(context)

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository = PlatformAiAdvisorRepository(context)

    fun createCloudSyncRepository(
        context: Context,
        repository: SilverGrainRepository,
        preferencesRepository: MeterPreferencesRepository,
    ): CloudSyncRepository = PlatformCloudSyncRepository(context, repository, preferencesRepository)

    fun createEntitlementRepository(context: Context): EntitlementRepository =
        PlatformEntitlementRepository(context)

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
