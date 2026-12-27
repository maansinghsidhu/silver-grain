package io.appfactory.silvergrain.ui.screens.subscription

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.BuildConfig
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.BillingCatalogState
import io.appfactory.silvergrain.platform.BillingPlanOption
import io.appfactory.silvergrain.platform.BillingProductOffer
import io.appfactory.silvergrain.platform.DistributionInfo
import io.appfactory.silvergrain.ui.theme.MonoTabularStyle

private data class FeatureRow(
    @StringRes val nameRes: Int,
    @StringRes val freeRes: Int?,
    @StringRes val proRes: Int,
)

private val comparisonRows =
    listOf(
        FeatureRow(R.string.sub_row_meter, R.string.sub_included, R.string.sub_included),
        FeatureRow(R.string.sub_row_stocks, R.string.sub_included, R.string.sub_included),
        FeatureRow(R.string.sub_row_logbook, R.string.sub_included, R.string.sub_included),
        FeatureRow(R.string.sub_row_widget, R.string.sub_included, R.string.sub_included),
        FeatureRow(R.string.sub_row_reciprocity, null, R.string.sub_row_reciprocity_pro),
        FeatureRow(R.string.sub_row_dof, null, R.string.sub_row_dof_pro),
        FeatureRow(R.string.sub_row_gear, null, R.string.sub_row_unlimited),
        FeatureRow(R.string.sub_row_export, null, R.string.sub_row_unlimited),
        FeatureRow(R.string.sub_row_advisor, null, R.string.sub_included),
    )

@Composable
fun SubscriptionScreen(
    tier: AppTier,
    isBillingLive: Boolean,
    selectedPlan: BillingPlanOption = BillingPlanOption.YEARLY,
    billingCatalog: BillingCatalogState = BillingCatalogState(),
    isFossBuild: Boolean = DistributionInfo.IS_FOSS,
    onSelectPlan: (BillingPlanOption) -> Unit = {},
    onActivatePro: (BillingPlanOption, Activity?) -> Unit,
    onSwitchToFree: () -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val selectedOffer = billingCatalog.offers[selectedPlan]

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SubscriptionTopBar(onBack = onBack)
        PlanStatusHeroCard(tier = tier)
        FeatureComparisonCard()
        if (!isFossBuild) {
            PlanOptionsSection(
                selectedPlan = selectedPlan,
                billingCatalog = billingCatalog,
                onSelectPlan = onSelectPlan,
            )
        }
        PlanActionButtons(
            tier = tier,
            isBillingLive = isBillingLive,
            isFossBuild = isFossBuild,
            hasPendingPurchase = billingCatalog.hasPendingPurchase,
            selectedPlan = selectedPlan,
            selectedOffer = selectedOffer,
            onActivatePro = { onActivatePro(selectedPlan, context.findActivity()) },
            onSwitchToFree = onSwitchToFree,
            onRestorePurchases = onRestorePurchases,
            onManageSubscription = { openPlaySubscriptions(context, onShowMessage) },
        )
        LegalLinksRow(
            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            onOpenTermsOfService = onOpenTermsOfService,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun openPlaySubscriptions(
    context: Context,
    onShowMessage: (String) -> Unit,
) {
    val opened =
        runCatching {
            val intent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/account/subscriptions"),
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    if (!opened) {
        onShowMessage(context.getString(R.string.sub_msg_manage_fallback))
    }
}

@Composable
private fun SubscriptionTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("btn_subscription_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back_to_settings),
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.sub_title),
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlanStatusHeroCard(tier: AppTier) {
    val isPro = tier == AppTier.PRO
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isPro) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
            ),
        modifier = Modifier.fillMaxWidth().testTag("subscription_status_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ProDialBadgeCanvas(isPro = isPro, modifier = Modifier.size(60.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text =
                        stringResource(
                            if (isPro) R.string.sub_hero_pro_title else R.string.sub_hero_free_title,
                        ),
                    style = MaterialTheme.typography.titleLarge,
                    color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        stringResource(
                            if (isPro) R.string.sub_hero_pro_desc else R.string.sub_hero_free_desc,
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }
    }
}

@Composable
private fun ProDialBadgeCanvas(
    isPro: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 2.dp.toPx()
        drawCircle(
            color = if (isPro) colors.secondary else colors.surfaceContainerHigh,
            radius = radius,
            center = center,
        )
        drawCircle(
            color = colors.background,
            radius = radius * 0.68f,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )
        drawArc(
            color = colors.primary,
            startAngle = -90f,
            sweepAngle = if (isPro) 360f else 180f,
            useCenter = false,
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
        )
        drawCircle(
            color = colors.primary,
            radius = 5.dp.toPx(),
            center = center,
        )
    }
}

@Composable
private fun FeatureComparisonCard() {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.sub_compare_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1.45f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.sub_compare_free),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.sub_compare_pro),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            comparisonRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(row.nameRes),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1.45f).padding(end = 6.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = row.freeRes?.let { stringResource(it) } ?: "—",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(row.proRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanOptionsSection(
    selectedPlan: BillingPlanOption,
    billingCatalog: BillingCatalogState,
    onSelectPlan: (BillingPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.sub_choose_plan), style = MaterialTheme.typography.titleMedium)
        BillingPlanOption.entries.forEach { plan ->
            BillingPlanCard(
                plan = plan,
                offer = billingCatalog.offers[plan],
                selected = plan == selectedPlan,
                onSelect = { onSelectPlan(plan) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BillingPlanCard(
    plan: BillingPlanOption,
    offer: BillingProductOffer?,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val priceText = offer?.formattedPrice ?: stringResource(plan.priceRes)
    val subtitleText =
        if (offer?.hasIntroOffer == true) {
            stringResource(
                R.string.plan_intro_then_cycle,
                offer.introFormattedPrice.orEmpty(),
                formatOfferCyclePrice(plan, offer.formattedPrice),
            )
        } else {
            stringResource(plan.cadenceRes)
        }
    val border =
        BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color =
                if (selected) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
        )
    Surface(
        shape = MaterialTheme.shapes.large,
        color =
            if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        border = border,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
                .testTag(plan.tag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint =
                    if (selected) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(plan.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (plan.badgeRes != null) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Text(
                                text = stringResource(plan.badgeRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = priceText,
                style = MonoTabularStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PlanActionButtons(
    tier: AppTier,
    isBillingLive: Boolean,
    isFossBuild: Boolean,
    hasPendingPurchase: Boolean,
    selectedPlan: BillingPlanOption,
    selectedOffer: BillingProductOffer?,
    onActivatePro: () -> Unit,
    onSwitchToFree: () -> Unit,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
) {
    val priceLabel = selectedOffer?.formattedPrice ?: stringResource(selectedPlan.priceRes)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (tier != AppTier.PRO) {
            if (isBillingLive || isFossBuild || BuildConfig.DEBUG) {
                val ctaLabel =
                    when {
                        isBillingLive && selectedOffer?.hasIntroOffer == true ->
                            stringResource(R.string.cta_start_intro_7d, selectedOffer.introFormattedPrice.orEmpty())
                        isBillingLive -> stringResource(R.string.sub_btn_upgrade_format, priceLabel)
                        else -> stringResource(R.string.sub_btn_explore_free)
                    }
                Button(
                    onClick = onActivatePro,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("btn_subscribe_pro"),
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = ctaLabel,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else if (BuildConfig.DEBUG || isFossBuild) {
            OutlinedButton(
                onClick = onSwitchToFree,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_switch_free"),
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sub_btn_switch_free), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        PlanDisclosureNotice(
            isPro = tier == AppTier.PRO,
            isBillingLive = isBillingLive,
            hasPendingPurchase = hasPendingPurchase,
            selectedPlan = selectedPlan,
            selectedOffer = selectedOffer,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_restore_purchases"),
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.sub_btn_restore), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!isFossBuild) {
                OutlinedButton(
                    onClick = onManageSubscription,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_manage_subscription"),
                ) {
                    Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.sub_btn_manage), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PlanDisclosureNotice(
    isPro: Boolean,
    isBillingLive: Boolean,
    hasPendingPurchase: Boolean,
    selectedPlan: BillingPlanOption,
    selectedOffer: BillingProductOffer?,
) {
    if (hasPendingPurchase) {
        Text(
            text = stringResource(R.string.sub_pending_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_pending_notice"),
        )
    } else if (isBillingLive && !isPro && selectedOffer?.hasIntroOffer == true) {
        Text(
            text =
                stringResource(
                    R.string.sub_disclosure_renewal,
                    selectedOffer.introFormattedPrice.orEmpty(),
                    formatOfferCyclePrice(selectedPlan, selectedOffer.formattedPrice),
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_renewal_disclosure"),
        )
    } else if (isBillingLive && !isPro && selectedPlan.isSubscription) {
        val displayPrice =
            selectedOffer?.formattedPrice?.let { formatOfferCyclePrice(selectedPlan, it) }
                ?: stringResource(selectedPlan.priceRes)
        Text(
            text = stringResource(R.string.sub_disclosure_renewal_standard, displayPrice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("sub_renewal_disclosure"),
        )
    }
}

@Composable
private fun formatOfferCyclePrice(
    plan: BillingPlanOption,
    formattedPrice: String,
): String =
    when (plan) {
        BillingPlanOption.MONTHLY -> formattedPrice + stringResource(R.string.cycle_short_monthly)
        BillingPlanOption.YEARLY -> formattedPrice + stringResource(R.string.cycle_short_yearly)
        BillingPlanOption.LIFETIME -> formattedPrice
    }

@Composable
private fun LegalLinksRow(
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        TextButton(
            onClick = onOpenPrivacyPolicy,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_sub_privacy"),
        ) {
            Text(stringResource(R.string.legal_privacy_short), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        TextButton(
            onClick = onOpenTermsOfService,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_sub_terms"),
        ) {
            Text(stringResource(R.string.legal_terms_full), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
