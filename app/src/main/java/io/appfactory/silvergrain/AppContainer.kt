package io.appfactory.silvergrain

import android.content.Context
import androidx.annotation.VisibleForTesting
import io.appfactory.silvergrain.data.AmbientLightMonitor
import io.appfactory.silvergrain.data.ContactSheetExporter
import io.appfactory.silvergrain.data.MeterPreferencesRepository
import io.appfactory.silvergrain.data.SilverGrainDatabase
import io.appfactory.silvergrain.data.SilverGrainRepository
import io.appfactory.silvergrain.platform.AccountAuthRepository
import io.appfactory.silvergrain.platform.AiAdvisorRepository
import io.appfactory.silvergrain.platform.CloudSyncRepository
import io.appfactory.silvergrain.platform.EntitlementRepository
import io.appfactory.silvergrain.platform.InAppReviewHelper
import io.appfactory.silvergrain.platform.LocalPreviewEntitlementRepository
import io.appfactory.silvergrain.platform.PlatformFactory

class AppContainer(
    context: Context,
    entitlementRepositoryOverride: EntitlementRepository? = null,
    accountAuthRepositoryOverride: AccountAuthRepository? = null,
    cloudSyncRepositoryOverride: CloudSyncRepository? = null,
) {
    private val appContext = context.applicationContext

    val database: SilverGrainDatabase by lazy { SilverGrainDatabase.getInstance(appContext) }
    val repository: SilverGrainRepository by lazy { SilverGrainRepository(database) }
    val preferencesRepository: MeterPreferencesRepository by lazy { MeterPreferencesRepository(appContext) }
    val ambientLightMonitor: AmbientLightMonitor by lazy { AmbientLightMonitor(appContext) }
    val exporter: ContactSheetExporter by lazy { ContactSheetExporter(appContext) }
    val entitlementRepository: EntitlementRepository by lazy {
        entitlementRepositoryOverride ?: LocalPreviewEntitlementRepository(appContext)
    }
    val accountAuthRepository: AccountAuthRepository by lazy {
        accountAuthRepositoryOverride ?: PlatformFactory.createAuthRepository(appContext)
    }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        cloudSyncRepositoryOverride
            ?: PlatformFactory.createCloudSyncRepository(appContext, repository, preferencesRepository)
    }
    val aiAdvisorRepository: AiAdvisorRepository by lazy { PlatformFactory.createAiAdvisorRepository(appContext) }
    val inAppReviewHelper: InAppReviewHelper by lazy { PlatformFactory.createInAppReviewHelper() }

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun getInstance(context: Context): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context).also { instance = it }
            }

        @VisibleForTesting
        internal fun resetForTests() {
            synchronized(this) {
                instance = null
            }
            SilverGrainDatabase.resetForTests()
        }
    }
}
