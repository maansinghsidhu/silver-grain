package io.appfactory.silvergrain.platform

import io.appfactory.silvergrain.domain.AdvisorRecommendation
import io.appfactory.silvergrain.domain.AdvisorRequest

interface AiAdvisorRepository {
    val engineLabel: String
    val isCloudGeminiAvailable: Boolean

    suspend fun advise(request: AdvisorRequest): Result<AdvisorRecommendation>
}
