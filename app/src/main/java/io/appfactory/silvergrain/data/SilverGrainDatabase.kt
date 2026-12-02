package io.appfactory.silvergrain.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import io.appfactory.silvergrain.domain.FilmFormat

@Database(
    entities = [
        FilmRollEntity::class,
        FrameLogEntity::class,
        GearBodyEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class SilverGrainDatabase : RoomDatabase() {
    abstract fun filmRollDao(): FilmRollDao

    abstract fun frameLogDao(): FrameLogDao

    abstract fun gearBodyDao(): GearBodyDao

    companion object {
        @Volatile
        private var instance: SilverGrainDatabase? = null

        fun getInstance(context: Context): SilverGrainDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        SilverGrainDatabase::class.java,
                        "silvergrain.db",
                    ).build()
                    .also { instance = it }
            }
    }
}

class SilverGrainRepository(
    private val database: SilverGrainDatabase,
) {
    val filmRollDao: FilmRollDao get() = database.filmRollDao()
    val frameLogDao: FrameLogDao get() = database.frameLogDao()
    val gearBodyDao: GearBodyDao get() = database.gearBodyDao()

    suspend fun snapshotItemCount(): Int {
        val rolls = filmRollDao.countRolls()
        val gear = gearBodyDao.count()
        val frames = frameLogDao.getAllFramesOnce().size
        return rolls + frames + gear
    }

    suspend fun exportBoundedBackupSnapshot(
        maxBytes: Int = SilverGrainBackupCodec.DEFAULT_MAX_BACKUP_BYTES,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Pair<String, Int> {
        val rolls = filmRollDao.getAllRollsOnce()
        val frames = frameLogDao.getAllFramesOnce()
        val gear = gearBodyDao.getAllGearOnce()
        return SilverGrainBackupCodec.encodeBounded(
            rolls = rolls,
            frames = frames,
            gearBodies = gear,
            nowEpochMs = nowEpochMs,
            maxBytes = maxBytes,
        )
    }

    suspend fun mergeBackupJson(payloadJson: String): Result<Int> =
        SilverGrainBackupCodec.decode(payloadJson).mapCatching { snapshot ->
            var mergedCount = 0
            val existingGear = gearBodyDao.getAllGearOnce()
            val existingGearKeys = existingGear.map { "${it.name}|${it.mount}|${it.createdAtMillis}" }.toHashSet()
            snapshot.gearBodies.forEach { gear ->
                val key = "${gear.name}|${gear.mount}|${gear.createdAtMillis}"
                if (key !in existingGearKeys) {
                    gearBodyDao.insert(
                        GearBodyEntity(
                            name = gear.name,
                            formatName = gear.formatName,
                            defaultLensName = gear.defaultLensName,
                            defaultFocalLengthMm = gear.defaultFocalLengthMm,
                            mount = gear.mount,
                            notes = gear.notes,
                            createdAtMillis = gear.createdAtMillis,
                        ),
                    )
                    existingGearKeys.add(key)
                    mergedCount++
                }
            }

            val existingRolls = filmRollDao.getAllRollsOnce()
            val rollMap =
                existingRolls.associateBy { "${it.title}|${it.stockId}|${it.startedAtMillis}" }.toMutableMap()
            val hasActiveRoll = existingRolls.any { it.isActive && !it.isArchived }

            snapshot.rolls.forEach { roll ->
                val rollKey = "${roll.title}|${roll.stockId}|${roll.startedAtMillis}"
                val existing = rollMap[rollKey]
                val targetRollId =
                    if (existing != null) {
                        existing.id
                    } else {
                        val shouldActivate = !hasActiveRoll && roll.isActive && !roll.isArchived
                        val insertedId =
                            filmRollDao.insert(
                                FilmRollEntity(
                                    title = roll.title,
                                    stockId = roll.stockId,
                                    formatName = roll.formatName,
                                    ratedIso = roll.ratedIso,
                                    pushPullStops = roll.pushPullStops,
                                    totalFrames = roll.totalFrames,
                                    cameraName = roll.cameraName,
                                    lensName = roll.lensName,
                                    focalLengthMm = roll.focalLengthMm,
                                    isActive = shouldActivate,
                                    isArchived = roll.isArchived,
                                    devProcess = roll.devProcess,
                                    labNotes = roll.labNotes,
                                    startedAtMillis = roll.startedAtMillis,
                                    finishedAtMillis = roll.finishedAtMillis,
                                ),
                            )
                        mergedCount++
                        insertedId
                    }
                val existingFrames = frameLogDao.getFramesForRollOnce(targetRollId).map { it.frameNumber }.toHashSet()
                roll.frames.forEach { frame ->
                    if (frame.frameNumber !in existingFrames) {
                        frameLogDao.insert(
                            FrameLogEntity(
                                rollId = targetRollId,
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
                            ),
                        )
                        existingFrames.add(frame.frameNumber)
                    }
                }
            }
            mergedCount
        }

    suspend fun ensureSeeded() {
        if (gearBodyDao.count() == 0) {
            gearBodyDao.insert(
                GearBodyEntity(
                    name = "Leica M6 TTL",
                    formatName = FilmFormat.FORMAT_35MM.name,
                    defaultLensName = "Summicron 50mm f/2",
                    defaultFocalLengthMm = 50,
                    mount = "Leica M",
                    notes = "0.72x viewfinder, mechanical cloth shutter",
                ),
            )
            gearBodyDao.insert(
                GearBodyEntity(
                    name = "Hasselblad 500C/M",
                    formatName = FilmFormat.FORMAT_120_6X6.name,
                    defaultLensName = "Planar 80mm f/2.8",
                    defaultFocalLengthMm = 80,
                    mount = "V-System",
                    notes = "Waist-level finder, A12 6x6 magazine",
                ),
            )
        }
        if (filmRollDao.countRolls() == 0) {
            val rollId =
                filmRollDao.insert(
                    FilmRollEntity(
                        title = "Roll #01 — Street Study",
                        stockId = "ilford-hp5-plus",
                        formatName = FilmFormat.FORMAT_35MM.name,
                        ratedIso = 400,
                        pushPullStops = 0,
                        totalFrames = 36,
                        cameraName = "Leica M6 TTL",
                        lensName = "Summicron 50mm f/2",
                        focalLengthMm = 50,
                        isActive = true,
                        isArchived = false,
                        devProcess = "B&W",
                        labNotes = "HC-110 Dilution B, 20C, 5m00s",
                    ),
                )
            frameLogDao.insert(
                FrameLogEntity(
                    rollId = rollId,
                    frameNumber = 1,
                    aperture = 5.6,
                    shutterSeconds = 1.0 / 250.0,
                    ev100 = 12.0,
                    iso = 400,
                    filterId = "y8",
                    compensationEv = 0.0,
                    focalLengthMm = 50,
                    lensName = "Summicron 50mm f/2",
                    notes = "Morning light on brick facade",
                ),
            )
        }
    }
}
