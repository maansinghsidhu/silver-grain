package io.appfactory.silvergrain.platform

import android.app.Activity
import androidx.annotation.StringRes
import io.appfactory.silvergrain.R
import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class EntitlementSource {
    DEFAULT_FREE,
    LOCAL_PREVIEW_UNLOCK,
    PLAY_BILLING,
}

enum class BillingPlanOption(
    val id: String,
    val tag: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val priceRes: Int,
    @param:StringRes val cadenceRes: Int,
    @param:StringRes val badgeRes: Int?,
) {
    MONTHLY(
        id = "silvergrain_pro_monthly",
        tag = "plan_card_monthly",
        titleRes = R.string.sub_plan_monthly,
        priceRes = R.string.sub_plan_monthly_price,
        cadenceRes = R.string.sub_plan_per_month,
        badgeRes = null,
    ),
    YEARLY(
        id = "silvergrain_pro_yearly",
        tag = "plan_card_yearly",
        titleRes = R.string.sub_plan_yearly,
        priceRes = R.string.sub_plan_yearly_price,
        cadenceRes = R.string.sub_plan_per_year,
        badgeRes = R.string.sub_plan_save_44,
    ),
    LIFETIME(
        id = "silvergrain_pro_lifetime",
        tag = "plan_card_lifetime",
        titleRes = R.string.sub_plan_lifetime,
        priceRes = R.string.sub_plan_lifetime_price,
        cadenceRes = R.string.sub_plan_one_time,
        badgeRes = R.string.sub_plan_best_value,
    ),
    ;

    val isSubscription: Boolean
        get() = this != LIFETIME

    companion object {
        val allProductIds: Set<String> = entries.mapTo(mutableSetOf()) { it.id }

        fun fromProductId(productId: String): BillingPlanOption? = entries.firstOrNull { it.id == productId }
    }
}

data class BillingProductOffer(
    val plan: BillingPlanOption,
    val formattedPrice: String,
    val introFormattedPrice: String? = null,
    val introPeriodIso: String? = null,
) {
    val hasIntroOffer: Boolean
        get() = !introFormattedPrice.isNullOrBlank()
}

data class BillingCatalogState(
    val isConnected: Boolean = false,
    val offers: Map<BillingPlanOption, BillingProductOffer> = emptyMap(),
    val hasPendingPurchase: Boolean = false,
)

/**
 * Single source of truth for Free vs Pro entitlements across the app.
 * UI & ViewModels read [tier] and [billingCatalog] only, keeping FOSS 100% open-source
 * while Play builds use Google Play Billing Library v8 in `src/play/`.
 */
interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val source: StateFlow<EntitlementSource>
    val selectedPlan: StateFlow<BillingPlanOption>
    val billingCatalog: StateFlow<BillingCatalogState>
    val isBillingLive: Boolean

    suspend fun setPreviewTier(tier: AppTier)

    suspend fun selectPlan(plan: BillingPlanOption)

    suspend fun purchaseOrPreviewUpgrade(
        plan: BillingPlanOption,
        activity: Activity? = null,
    ): Result<AppTier>

    suspend fun restorePurchases(): Result<AppTier>

    suspend fun refreshEntitlements()
}
