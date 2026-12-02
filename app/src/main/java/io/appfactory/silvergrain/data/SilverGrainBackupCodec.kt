package io.appfactory.silvergrain.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupFramePayload(
    val frameNumber: Int,
    val aperture: Double,
    val shutterSeconds: Double,
    val ev100: Double,
    val iso: Int,
    val filterId: String = "none",
    val compensationEv: Double = 0.0,
    val focalLengthMm: Int = 50,
    val lensName: String = "50mm",
    val notes: String = "",
    val capturedAtMillis: Long,
)

@Serializable
data class BackupRollPayload(
    val title: String,
    val stockId: String,
    val formatName: String,
    val ratedIso: Int,
    val pushPullStops: Int = 0,
    val totalFrames: Int = 36,
    val cameraName: String,
    val lensName: String,
    val focalLengthMm: Int = 50,
    val isActive: Boolean = false,
    val isArchived: Boolean = false,
    val devProcess: String = "B&W",
    val labNotes: String = "",
    val startedAtMillis: Long,
    val finishedAtMillis: Long? = null,
    val frames: List<BackupFramePayload> = emptyList(),
)

@Serializable
data class BackupGearPayload(
    val name: String,
    val formatName: String,
    val defaultLensName: String,
    val defaultFocalLengthMm: Int,
    val mount: String,
    val notes: String = "",
    val createdAtMillis: Long,
)

@Serializable
data class SilverGrainBackupSnapshot(
    val version: Int = 1,
    val exportedAtMillis: Long,
    val rolls: List<BackupRollPayload> = emptyList(),
    val gearBodies: List<BackupGearPayload> = emptyList(),
)

object SilverGrainBackupCodec {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encodeBounded(
        rolls: List<FilmRollEntity>,
        frames: List<FrameLogEntity>,
        gearBodies: List<GearBodyEntity>,
        nowEpochMs: Long = System.currentTimeMillis(),
        maxBytes: Int = DEFAULT_MAX_BACKUP_BYTES,
    ): Pair<String, Int> {
        val framesByRoll = frames.groupBy { it.rollId }
        val rollPayloads =
            rolls.map { roll ->
                BackupRollPayload(
                    title = roll.title,
                    stockId = roll.stockId,
                    formatName = roll.formatName,
                    ratedIso = roll.ratedIso,
                    pushPullStops = roll.pushPullStops,
                    totalFrames = roll.totalFrames,
                    cameraName = roll.cameraName,
                    lensName = roll.lensName,
                    focalLengthMm = roll.focalLengthMm,
                    isActive = roll.isActive,
                    isArchived = roll.isArchived,
                    devProcess = roll.devProcess,
                    labNotes = roll.labNotes,
                    startedAtMillis = roll.startedAtMillis,
                    finishedAtMillis = roll.finishedAtMillis,
                    frames =
                        framesByRoll[roll.id].orEmpty().map { frame ->
                            BackupFramePayload(
                                frameNumber = frame.frameNumber,
                                aperture = frame.aperture,
                                shutterSeconds = frame.shutterSeconds,
                                ev100 = frame.ev100,
                                iso = frame.iso,
                                filterId = frame.filterId,
                                compensationEv = frame.compensationEv,
                                focalLengthMm = frame.focalLengthMm,
                                lensName = frame.lensName,
                                notes = frame.notes,
                                capturedAtMillis = frame.capturedAtMillis,
                            )
                        },
                )
            }
        val gearPayloads =
            gearBodies.map { gear ->
                BackupGearPayload(
                    name = gear.name,
                    formatName = gear.formatName,
                    defaultLensName = gear.defaultLensName,
                    defaultFocalLengthMm = gear.defaultFocalLengthMm,
                    mount = gear.mount,
                    notes = gear.notes,
                    createdAtMillis = gear.createdAtMillis,
                )
            }

        var trimmedRolls = rollPayloads
        var encoded = json.encodeToString(SilverGrainBackupSnapshot(1, nowEpochMs, trimmedRolls, gearPayloads))
        while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedRolls.size > 1) {
            trimmedRolls = trimmedRolls.drop(1)
            encoded = json.encodeToString(SilverGrainBackupSnapshot(1, nowEpochMs, trimmedRolls, gearPayloads))
        }
        if (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedRolls.size == 1) {
            var lastRoll = trimmedRolls.first()
            while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && lastRoll.frames.isNotEmpty()) {
                lastRoll = lastRoll.copy(frames = lastRoll.frames.drop(1))
                trimmedRolls = listOf(lastRoll)
                encoded = json.encodeToString(SilverGrainBackupSnapshot(1, nowEpochMs, trimmedRolls, gearPayloads))
            }
        }
        val itemCount = trimmedRolls.size + trimmedRolls.sumOf { it.frames.size } + gearPayloads.size
        return encoded to itemCount
    }

    fun decode(payloadJson: String): Result<SilverGrainBackupSnapshot> =
        runCatching {
            json.decodeFromString<SilverGrainBackupSnapshot>(payloadJson)
        }

    const val DEFAULT_MAX_BACKUP_BYTES = 480_000
}
