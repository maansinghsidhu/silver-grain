package io.appfactory.silvergrain

import android.app.Activity
import android.content.Context
import io.appfactory.silvergrain.platform.AccountAuthRepository
import io.appfactory.silvergrain.platform.AccountState
import io.appfactory.silvergrain.platform.AppTier
import io.appfactory.silvergrain.platform.AuthCapabilities
import io.appfactory.silvergrain.platform.AuthProvider
import io.appfactory.silvergrain.platform.BillingCatalogState
import io.appfactory.silvergrain.platform.BillingPlanOption
import io.appfactory.silvergrain.platform.CloudSyncRepository
import io.appfactory.silvergrain.platform.CloudSyncState
import io.appfactory.silvergrain.platform.CloudSyncStatus
import io.appfactory.silvergrain.platform.DeleteAccountResult
import io.appfactory.silvergrain.platform.EntitlementRepository
import io.appfactory.silvergrain.platform.EntitlementSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAccountAuthRepository(
    initialAccount: AccountState = AccountState.SignedOut,
    override val capabilities: AuthCapabilities =
        AuthCapabilities(
            isSignInSupported = true,
            isEmailAuthSupported = true,
            isCloudSyncSupported = true,
            isLiveFirebaseConfigured = true,
            providerLabel = "Google & Email Cloud Account",
        ),
    private var requireRecentLoginBeforeDelete: Boolean = false,
) : AccountAuthRepository {
    private val _accountState = MutableStateFlow(initialAccount)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()

    var signInWithGoogleCalls = 0
    val signInEmailCalls = mutableListOf<Pair<String, String>>()
    val createAccountCalls = mutableListOf<Triple<String, String, String>>()
    val resetPasswordEmails = mutableListOf<String>()
    var reauthGoogleCalls = 0
    val reauthEmailPasswords = mutableListOf<String>()
    var signOutCalls = 0
    var deleteAccountAttempts = 0
    var beforeAuthDeleteInvocations = 0

    override suspend fun signInWithGoogle(activityContext: Context): Result<AccountState.SignedIn> {
        signInWithGoogleCalls++
        val signedIn =
            AccountState.SignedIn(
                uid = "google-uid-1",
                displayName = "Google Photographer",
                email = "google@silvergrain.app",
                provider = AuthProvider.GOOGLE_FIREBASE,
            )
        _accountState.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> {
        signInEmailCalls.add(email to password)
        val signedIn =
            AccountState.SignedIn(
                uid = "email-uid-1",
                displayName = email.substringBefore("@").ifBlank { "Photographer" },
                email = email,
                provider = AuthProvider.EMAIL_FIREBASE,
            )
        _accountState.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> {
        createAccountCalls.add(Triple(displayName, email, password))
        val signedIn =
            AccountState.SignedIn(
                uid = "email-uid-new",
                displayName = displayName.ifBlank { email.substringBefore("@") },
                email = email,
                provider = AuthProvider.EMAIL_FIREBASE,
            )
        _accountState.value = signedIn
        return Result.success(signedIn)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        resetPasswordEmails.add(email)
        return Result.success(Unit)
    }

    override suspend fun reauthenticateWithGoogle(activityContext: Context): Result<Unit> {
        reauthGoogleCalls++
        requireRecentLoginBeforeDelete = false
        return Result.success(Unit)
    }

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> {
        reauthEmailPasswords.add(password)
        requireRecentLoginBeforeDelete = false
        return Result.success(Unit)
    }

    override suspend fun signOut() {
        signOutCalls++
        _accountState.value = AccountState.SignedOut
    }

    override suspend fun deleteAccount(beforeAuthDelete: suspend (uid: String) -> Result<Unit>): DeleteAccountResult {
        deleteAccountAttempts++
        val current = _accountState.value as? AccountState.SignedIn
        return when {
            current == null -> DeleteAccountResult.Failure("No signed-in cloud account.")
            requireRecentLoginBeforeDelete ->
                DeleteAccountResult.RequiresRecentLogin(
                    provider = current.provider,
                    email = current.email,
                    message = "Please verify your sign-in before deleting your account.",
                )

            else -> {
                beforeAuthDeleteInvocations++
                val cleanup = beforeAuthDelete(current.uid)
                if (cleanup.isFailure) {
                    DeleteAccountResult.Failure(cleanup.exceptionOrNull()?.message ?: "Cloud cleanup failed.")
                } else {
                    signOut()
                    DeleteAccountResult.Success
                }
            }
        }
    }
}

class FakeCloudSyncRepository : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    val syncedUids = mutableListOf<String>()
    val deletedCloudUids = mutableListOf<String>()
    var resetLocalSyncMetadataCalls = 0

    override suspend fun syncNow(uid: String): Result<CloudSyncState> {
        syncedUids.add(uid)
        val next =
            CloudSyncState(
                status = CloudSyncStatus.SYNCED,
                lastSyncedAtMs = 1_700_000_000_000L,
                syncedItemCount = 3,
                message = "Synced 3 film & gear records",
            )
        _syncState.value = next
        return Result.success(next)
    }

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> {
        deletedCloudUids.add(uid)
        return Result.success(Unit)
    }

    override suspend fun resetLocalSyncMetadata() {
        resetLocalSyncMetadataCalls++
        _syncState.value = CloudSyncState(status = CloudSyncStatus.IDLE)
    }
}

class FakeEntitlementRepository(
    initialTier: AppTier = AppTier.FREE,
    override val isBillingLive: Boolean = false,
) : EntitlementRepository {
    private val _tier = MutableStateFlow(initialTier)
    override val tier: StateFlow<AppTier> = _tier.asStateFlow()

    private val _source = MutableStateFlow(sourceFor(initialTier))
    override val source: StateFlow<EntitlementSource> = _source.asStateFlow()

    private val _selectedPlan = MutableStateFlow(BillingPlanOption.YEARLY)
    override val selectedPlan: StateFlow<BillingPlanOption> = _selectedPlan.asStateFlow()

    private val _billingCatalog = MutableStateFlow(BillingCatalogState())
    override val billingCatalog: StateFlow<BillingCatalogState> = _billingCatalog.asStateFlow()

    var refreshCalls = 0
    var restoreCalls = 0

    override suspend fun setPreviewTier(tier: AppTier) {
        _tier.value = tier
        _source.value = sourceFor(tier)
    }

    override suspend fun selectPlan(plan: BillingPlanOption) {
        _selectedPlan.value = plan
    }

    override suspend fun purchaseOrPreviewUpgrade(
        plan: BillingPlanOption,
        activity: Activity?,
    ): Result<AppTier> {
        _selectedPlan.value = plan
        setPreviewTier(AppTier.PRO)
        return Result.success(AppTier.PRO)
    }

    override suspend fun restorePurchases(): Result<AppTier> {
        restoreCalls++
        refreshEntitlements()
        return Result.success(_tier.value)
    }

    override suspend fun refreshEntitlements() {
        refreshCalls++
    }

    private fun sourceFor(tier: AppTier): EntitlementSource =
        if (tier == AppTier.PRO) {
            EntitlementSource.LOCAL_PREVIEW_UNLOCK
        } else {
            EntitlementSource.DEFAULT_FREE
        }
}
