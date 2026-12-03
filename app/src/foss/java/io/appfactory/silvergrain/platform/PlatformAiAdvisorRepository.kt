package io.appfactory.silvergrain.platform

import android.content.Context
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.AdvisorRequest
import io.appfactory.silvergrain.domain.OfflineDarkroomHeuristicEngine

class PlatformAiAdvisorRepository : AiAdvisorRepository {
    override val engineLabel: String = "Offline Darkroom Heuristic Engine (FOSS)"
    override val isCloudGeminiAvailable: Boolean = false

    override suspend fun advise(request: AdvisorRequest): Result<AdvisorRecommendation> =
        Result.success(
            OfflineDarkroomHeuristicEngine.advise(
                request = request,
                engineBadge = "Offline Darkroom Engine (FOSS)",
            ),
        )
}

object PlatformFactory {
    fun createAuthRepository(context: Context): AccountAuthRepository {
        @Suppress("UNUSED_EXPRESSION")
        context
        return PlatformAccountAuthRepository()
    }

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository {
        @Suppress("UNUSED_EXPRESSION")
        context
        return PlatformAiAdvisorRepository()
    }

    fun createCloudSyncRepository(
        context: Context,
        repository: SilverGrainRepository,
        preferencesRepository: MeterPreferencesRepository,
    ): CloudSyncRepository {
        @Suppress("UNUSED_EXPRESSION")
        context
        @Suppress("UNUSED_EXPRESSION")
        repository
        @Suppress("UNUSED_EXPRESSION")
        preferencesRepository
        return PlatformCloudSyncRepository()
    }

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
