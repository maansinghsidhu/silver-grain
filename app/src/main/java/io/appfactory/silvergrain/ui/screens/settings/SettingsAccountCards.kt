package io.appfactory.silvergrain.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.silvergrain.R
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthCapabilities
import io.appfactory.silvergrain.platform.CloudSyncState
import io.appfactory.silvergrain.platform.CloudSyncStatus
import io.appfactory.silvergrain.platform.DistributionInfo
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountAndSyncCard(
    accountState: AccountState,
    capabilities: AuthCapabilities,
    syncState: CloudSyncState,
    onOpenAuth: () -> Unit,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
    onExportLocalBackup: () -> Unit,
    onOpenDeleteAccountWeb: () -> Unit = {},
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        stringResource(
                            if (capabilities.isSignInSupported) {
                                R.string.settings_account_cloud_title
                            } else {
                                R.string.settings_account_foss_title
                            },
                        ),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = DistributionInfo.CHANNEL,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            when {
                !capabilities.isSignInSupported -> {
                    FossAccountCardBody(onExportLocalBackup = onExportLocalBackup)
                }

                accountState is AccountState.SignedOut -> {
                    SignedOutCardBody(onOpenAuth = onOpenAuth)
                }

                accountState is AccountState.SignedIn -> {
                    SignedInCardBody(
                        account = accountState,
                        syncState = syncState,
                        onSyncNow = onSyncNow,
                        onRequestLogout = onRequestLogout,
                        onRequestDeleteAccount = onRequestDeleteAccount,
                    )
                }
            }
            if (capabilities.isSignInSupported) {
                TextButton(
                    onClick = onOpenDeleteAccountWeb,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_account_delete_web"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_delete_account_web_link),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun FossAccountCardBody(onExportLocalBackup: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = stringResource(R.string.settings_foss_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    OutlinedButton(
        onClick = onExportLocalBackup,
        modifier = Modifier.fillMaxWidth().testTag("btn_foss_local_backup"),
    ) {
        Icon(imageVector = Icons.Default.Backup, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.settings_foss_export_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SignedOutCardBody(onOpenAuth: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Default.CloudQueue,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = stringResource(R.string.settings_cloud_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Button(
        onClick = onOpenAuth,
        modifier = Modifier.fillMaxWidth().testTag("btn_account_signin"),
    ) {
        Text(stringResource(R.string.settings_btn_signin_create), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SignedInCardBody(
    account: AccountState.SignedIn,
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
    onRequestLogout: () -> Unit,
    onRequestDeleteAccount: () -> Unit,
) {
    SignedInProfileHeader(account = account)
    SyncStatusRow(syncState = syncState, onSyncNow = onSyncNow)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onRequestLogout,
            modifier = Modifier.weight(1f).testTag("btn_logout"),
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.settings_btn_log_out), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onRequestDeleteAccount,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.weight(1f).testTag("btn_delete_account"),
        ) {
            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.settings_btn_delete_short), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SignedInProfileHeader(account: AccountState.SignedIn) {
    val initials =
        account.displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "SG" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (account.email.isNotBlank()) {
                Text(
                    text = account.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text =
                    stringResource(
                        R.string.settings_signed_in_via_format,
                        stringResource(account.provider.displayLabelRes),
                    ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SyncStatusRow(
    syncState: CloudSyncState,
    onSyncNow: () -> Unit,
) {
    val isSyncing = syncState.status == CloudSyncStatus.SYNCING
    val statusText =
        when (syncState.status) {
            CloudSyncStatus.SYNCING -> stringResource(R.string.settings_sync_syncing)
            CloudSyncStatus.SYNCED -> {
                val ts =
                    syncState.lastSyncedAtMs?.let {
                        DateFormat
                            .getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault())
                            .format(Date(it))
                    } ?: stringResource(R.string.settings_sync_just_now)
                stringResource(R.string.settings_sync_synced_format, syncState.syncedItemCount, ts)
            }

            CloudSyncStatus.ERROR -> syncState.message ?: stringResource(R.string.settings_sync_error_fallback)
            CloudSyncStatus.IDLE -> stringResource(R.string.settings_sync_idle)
        }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Default.CloudDone,
                contentDescription = null,
                tint =
                    if (syncState.status == CloudSyncStatus.ERROR) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("sync_status_text"),
            )
        }
        FilledTonalButton(
            onClick = onSyncNow,
            enabled = !isSyncing,
            modifier = Modifier.testTag("btn_sync_now"),
        ) {
            if (isSyncing) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
                Icon(imageVector = Icons.Default.Sync, contentDescription = null)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.settings_btn_sync_now), maxLines = 1)
        }
    }
}

@Composable
fun SubscriptionSummaryCard(
    tier: AppTier,
    onOpenSubscription: () -> Unit,
) {
    val isPro = tier == AppTier.PRO
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_sub_title),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(if (isPro) R.string.settings_tier_pro else R.string.settings_tier_free),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("tier_status_badge"),
                    )
                }
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint =
                        if (isPro) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
            Text(
                text =
                    stringResource(
                        if (isPro) R.string.settings_sub_pro_desc else R.string.settings_sub_free_desc,
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilledTonalButton(
                onClick = onOpenSubscription,
                modifier = Modifier.fillMaxWidth().testTag("btn_open_subscription"),
            ) {
                Text(stringResource(R.string.settings_btn_manage_plans), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
