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
        var trimmedGear = gearPayloads
        var encoded = encodeSnapshot(nowEpochMs, trimmedRolls, trimmedGear)
        while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedRolls.size > 1) {
            trimmedRolls = trimmedRolls.drop(1)
            encoded = encodeSnapshot(nowEpochMs, trimmedRolls, trimmedGear)
        }
        if (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedRolls.size == 1) {
            var lastRoll = trimmedRolls.first()
            while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && lastRoll.frames.isNotEmpty()) {
                lastRoll = lastRoll.copy(frames = lastRoll.frames.drop(1))
                trimmedRolls = listOf(lastRoll)
                encoded = encodeSnapshot(nowEpochMs, trimmedRolls, trimmedGear)
            }
        }
        while (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedGear.isNotEmpty()) {
            trimmedGear = trimmedGear.drop(1)
            encoded = encodeSnapshot(nowEpochMs, trimmedRolls, trimmedGear)
        }
        if (encoded.toByteArray(Charsets.UTF_8).size > maxBytes && trimmedRolls.isNotEmpty()) {
            trimmedRolls = emptyList()
            encoded = encodeSnapshot(nowEpochMs, trimmedRolls, trimmedGear)
        }
        val itemCount = trimmedRolls.size + trimmedRolls.sumOf { it.frames.size } + trimmedGear.size
        return encoded to itemCount
    }

    private fun encodeSnapshot(
        nowEpochMs: Long,
        rolls: List<BackupRollPayload>,
        gearBodies: List<BackupGearPayload>,
    ): String = json.encodeToString(SilverGrainBackupSnapshot(1, nowEpochMs, rolls, gearBodies))

    fun decode(payloadJson: String): Result<SilverGrainBackupSnapshot> =
        runCatching {
            require(payloadJson.toByteArray(Charsets.UTF_8).size <= MAX_DECODE_BYTES) {
                "Backup payload exceeds maximum size"
            }
            val snapshot = json.decodeFromString<SilverGrainBackupSnapshot>(payloadJson)
            validateSnapshot(snapshot)
            snapshot
        }

    private fun validateSnapshot(snapshot: SilverGrainBackupSnapshot) {
        require(snapshot.version == SUPPORTED_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${snapshot.version}"
        }
        snapshot.rolls.forEach { roll -> validateRoll(roll) }
        snapshot.gearBodies.forEach { gear -> validateGear(gear) }
    }

    private fun validateRoll(roll: BackupRollPayload) {
        require(roll.ratedIso > 0) { "Invalid ratedIso: ${roll.ratedIso}" }
        require(roll.totalFrames > 0) { "Invalid totalFrames: ${roll.totalFrames}" }
        require(roll.focalLengthMm > 0) { "Invalid focalLengthMm: ${roll.focalLengthMm}" }
        require(roll.title.length <= MAX_SHORT_TEXT_LEN) { "Roll title too long" }
        require(roll.stockId.length <= MAX_ID_LEN) { "Roll stockId too long" }
        require(roll.formatName.length <= MAX_ID_LEN) { "Roll formatName too long" }
        require(roll.cameraName.length <= MAX_SHORT_TEXT_LEN) { "Roll cameraName too long" }
        require(roll.lensName.length <= MAX_SHORT_TEXT_LEN) { "Roll lensName too long" }
        require(roll.devProcess.length <= MAX_ID_LEN) { "Roll devProcess too long" }
        require(roll.labNotes.length <= MAX_NOTES_LEN) { "Roll labNotes too long" }
        roll.frames.forEach { frame -> validateFrame(frame) }
    }

    private fun validateFrame(frame: BackupFramePayload) {
        require(frame.frameNumber > 0) { "Invalid frameNumber: ${frame.frameNumber}" }
        require(frame.aperture.isFinite() && frame.aperture > 0.0) { "Invalid aperture: ${frame.aperture}" }
        require(frame.shutterSeconds.isFinite() && frame.shutterSeconds > 0.0) {
            "Invalid shutterSeconds: ${frame.shutterSeconds}"
        }
        require(frame.ev100.isFinite()) { "Invalid ev100: ${frame.ev100}" }
        require(frame.compensationEv.isFinite()) { "Invalid compensationEv: ${frame.compensationEv}" }
        require(frame.iso > 0) { "Invalid iso: ${frame.iso}" }
        require(frame.filterId.length <= MAX_ID_LEN) { "Frame filterId too long" }
        require(frame.lensName.length <= MAX_SHORT_TEXT_LEN) { "Frame lensName too long" }
        require(frame.notes.length <= MAX_NOTES_LEN) { "Frame notes too long" }
    }

    private fun validateGear(gear: BackupGearPayload) {
        require(gear.defaultFocalLengthMm > 0) { "Invalid defaultFocalLengthMm: ${gear.defaultFocalLengthMm}" }
        require(gear.name.length <= MAX_SHORT_TEXT_LEN) { "Gear name too long" }
        require(gear.formatName.length <= MAX_ID_LEN) { "Gear formatName too long" }
        require(gear.defaultLensName.length <= MAX_SHORT_TEXT_LEN) { "Gear defaultLensName too long" }
        require(gear.mount.length <= MAX_ID_LEN) { "Gear mount too long" }
        require(gear.notes.length <= MAX_NOTES_LEN) { "Gear notes too long" }
    }

    private const val SUPPORTED_SCHEMA_VERSION = 1
    private const val MAX_ID_LEN = 120
    private const val MAX_SHORT_TEXT_LEN = 240
    private const val MAX_NOTES_LEN = 4_000
    private const val MAX_DECODE_BYTES = 2_000_000
    const val DEFAULT_MAX_BACKUP_BYTES = 480_000
}
