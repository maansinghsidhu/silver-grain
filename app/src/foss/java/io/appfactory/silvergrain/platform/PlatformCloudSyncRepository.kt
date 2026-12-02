package io.appfactory.silvergrain.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pure offline FOSS cloud-sync stub: zero network, zero GMS, zero Firebase.
 */
class PlatformCloudSyncRepository : CloudSyncRepository {
    private val _syncState = MutableStateFlow(CloudSyncState())
    override val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    override suspend fun syncNow(uid: String): Result<CloudSyncState> =
        Result.failure(
            UnsupportedOperationException("Cloud sync is excluded from FOSS builds. Use Local JSON Backup."),
        )

    override suspend fun deleteUserCloudData(uid: String): Result<Unit> = Result.success(Unit)

    override suspend fun resetLocalSyncMetadata() {
        _syncState.value = CloudSyncState()
    }
}
