package io.appfactory.silvergrain.ui.screens.subscription

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.platform.AppTier

private enum class SilverGrainPlanOption(
    val id: String,
    val title: String,
    val price: String,
    val cadence: String,
    val badge: String?,
) {
    MONTHLY("monthly", "Monthly", "$2.99", "per month", null),
    YEARLY("yearly", "Yearly", "$19.99", "per year", "Save 44%"),
    LIFETIME("lifetime", "Lifetime", "$39.99", "one-time", "Best Value"),
}

private data class FeatureRow(
    val name: String,
    val freeText: String,
    val proText: String,
)

private val comparisonRows =
    listOf(
        FeatureRow("Coupled EV Light Meter & Dial", "Included", "Included"),
        FeatureRow("20+ Classic Film Stock Profiles", "Included", "Included"),
        FeatureRow("Unlimited 35mm & 120 Roll Logbook", "Included", "Included"),
        FeatureRow("Glance Widget & Quick Tile", "Included", "Included"),
        FeatureRow("Schwarzschild Reciprocity Timer", "—", "Full Curves + Bulb"),
        FeatureRow("Hyperfocal DoF & Sunny-16 Lab", "—", "35mm to 4x5"),
        FeatureRow("Multi-Body Gear Locker & Lab Notes", "—", "Unlimited"),
        FeatureRow("Contact Sheet PDF & EXIF CSV", "—", "Unlimited"),
        FeatureRow("AI Darkroom & Exposure Advisor", "—", "Included"),
    )

@Composable
fun SubscriptionScreen(
    tier: AppTier,
    isBillingLive: Boolean,
    onActivatePro: () -> Unit,
    onSwitchToFree: () -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTermsOfService: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedPlanId by rememberSaveable { mutableStateOf(SilverGrainPlanOption.YEARLY.id) }
    val selectedPlan =
        SilverGrainPlanOption.entries.firstOrNull { it.id == selectedPlanId } ?: SilverGrainPlanOption.YEARLY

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
        PlanOptionsSection(selectedPlan = selectedPlan, onSelectPlan = { selectedPlanId = it.id })
        PlanActionButtons(
            tier = tier,
            isBillingLive = isBillingLive,
            selectedPlan = selectedPlan,
            onActivatePro = {
                onActivatePro()
                onShowMessage(
                    if (isBillingLive) {
                        "SilverGrain Pro (${selectedPlan.title}) unlocked."
                    } else {
                        "SilverGrain Pro access enabled — enjoy every darkroom & optics tool."
                    },
                )
            },
            onSwitchToFree = {
                onSwitchToFree()
                onShowMessage("Switched to SilverGrain Free plan.")
            },
            onRestorePurchases = {
                onRestorePurchases()
                onShowMessage(
                    if (isBillingLive) {
                        "Checked Google Play for previous SilverGrain Pro purchases."
                    } else {
                        "Refreshed your current SilverGrain plan status."
                    },
                )
            },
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
    context: android.content.Context,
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
        onShowMessage("Manage subscriptions in the Google Play Store app under Payments & subscriptions.")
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
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Settings")
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "SilverGrain Plans",
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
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
                    text = if (isPro) "SilverGrain Pro Active" else "SilverGrain Free",
                    style = MaterialTheme.typography.titleLarge,
                    color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        if (isPro) {
                            "Reciprocity bulb timer, hyperfocal DoF, PDF contact sheets, and AI Advisor unlocked."
                        } else {
                            "Core EV light meter and unlimited roll logbook are free forever with zero ads."
                        },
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
                    text = "Free vs Pro",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1.6f),
                    maxLines = 1,
                )
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.7f),
                    maxLines = 1,
                )
                Text(
                    text = "Pro",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            comparisonRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1.6f).padding(end = 6.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = row.freeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = row.proText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanOptionsSection(
    selectedPlan: SilverGrainPlanOption,
    onSelectPlan: (SilverGrainPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Choose Your Darkroom Plan", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SilverGrainPlanOption.entries.forEach { plan ->
                val isSelected = plan == selectedPlan
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color =
                        if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    border =
                        BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color =
                                if (isSelected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                        ),
                    modifier =
                        Modifier
                            .weight(1f)
                            .clickable { onSelectPlan(plan) }
                            .testTag("plan_card_${plan.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = plan.badge ?: "Flexible",
                            style = MaterialTheme.typography.labelSmall,
                            color =
                                if (plan.badge != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = plan.price,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = plan.cadence,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanActionButtons(
    tier: AppTier,
    isBillingLive: Boolean,
    selectedPlan: SilverGrainPlanOption,
    onActivatePro: () -> Unit,
    onSwitchToFree: () -> Unit,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (tier != AppTier.PRO) {
            Button(
                onClick = onActivatePro,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_subscribe_pro"),
            ) {
                Icon(imageVector = Icons.Default.Star, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text =
                        if (isBillingLive) {
                            "Upgrade to Pro • ${selectedPlan.price}"
                        } else {
                            "Explore Pro Features Free"
                        },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            OutlinedButton(
                onClick = onSwitchToFree,
                modifier = Modifier.fillMaxWidth().testTag("btn_switch_free"),
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pro Unlocked • Switch to Free Plan", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier.weight(1f).testTag("btn_restore_purchases"),
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Restore", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onManageSubscription,
                modifier = Modifier.weight(1f).testTag("btn_manage_subscription"),
            ) {
                Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Manage", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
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
        TextButton(onClick = onOpenPrivacyPolicy) {
            Text("Privacy Policy", maxLines = 1)
        }
        TextButton(onClick = onOpenTermsOfService) {
            Text("Terms of Service", maxLines = 1)
        }
    }
}
