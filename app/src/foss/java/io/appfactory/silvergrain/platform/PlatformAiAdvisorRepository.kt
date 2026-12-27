package io.appfactory.silvergrain.platform

import android.content.Context
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.AdvisorRequest
import io.appfactory.silvergrain.domain.OfflineDarkroomHeuristicEngine

class PlatformAiAdvisorRepository(
    private val context: Context,
) : AiAdvisorRepository {
    override val engineLabel: String
        get() = context.getString(R.string.advisor_engine_foss)
    override val isCloudGeminiAvailable: Boolean = false

    override suspend fun advise(request: AdvisorRequest): Result<AdvisorRecommendation> =
        Result.success(
            OfflineDarkroomHeuristicEngine.adviseLocalized(
                context = context,
                request = request,
                engineBadge = context.getString(R.string.advisor_badge_foss),
            ),
        )
}

object PlatformFactory {
    fun createAuthRepository(context: Context): AccountAuthRepository {
        @Suppress("UNUSED_EXPRESSION")
        context
        return PlatformAccountAuthRepository()
    }

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository = PlatformAiAdvisorRepository(context)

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

    fun createEntitlementRepository(context: Context): EntitlementRepository =
        LocalPreviewEntitlementRepository(context)

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
