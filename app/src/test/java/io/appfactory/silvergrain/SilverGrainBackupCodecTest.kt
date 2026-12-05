package io.appfactory.silvergrain

import androidx.room.Room
import io.appfactory.silvergrain.data.FilmRollEntity
import io.appfactory.silvergrain.data.FrameLogEntity
import io.appfactory.silvergrain.data.GearBodyEntity
import io.appfactory.silvergrain.data.SilverGrainBackupCodec
import io.appfactory.silvergrain.data.SilverGrainDatabase
import io.appfactory.silvergrain.data.SilverGrainRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SilverGrainBackupCodecTest {
    private lateinit var database: SilverGrainDatabase
    private lateinit var repository: SilverGrainRepository

    @Before
    fun setUp() {
        database =
            Room
                .inMemoryDatabaseBuilder(
                    RuntimeEnvironment.getApplication(),
                    SilverGrainDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
        repository = SilverGrainRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun encodeBounded_and_decode_roundTripRollsFramesAndGearBodies() {
        val rolls = sampleRolls()
        val frames = sampleFrames()
        val gearBodies = sampleGearBodies()
        val exportedAt = 1_700_000_123_000L

        val (encoded, itemCount) =
            SilverGrainBackupCodec.encodeBounded(
                rolls = rolls,
                frames = frames,
                gearBodies = gearBodies,
                nowEpochMs = exportedAt,
            )

        assertEquals(7, itemCount)

        val decoded = SilverGrainBackupCodec.decode(encoded).getOrThrow()
        assertEquals(1, decoded.version)
        assertEquals(exportedAt, decoded.exportedAtMillis)
        assertEquals(2, decoded.rolls.size)
        assertEquals(2, decoded.gearBodies.size)
        assertEquals("Kyoto Morning", decoded.rolls[0].title)
        assertEquals(2, decoded.rolls[0].frames.size)
        assertEquals("Yellow #8 note", decoded.rolls[0].frames[0].notes)
        assertEquals("y8", decoded.rolls[0].frames[0].filterId)
        assertEquals(1, decoded.rolls[1].frames.size)
        assertEquals("Hasselblad 500C/M", decoded.gearBodies[1].name)
        assertEquals("V-System", decoded.gearBodies[1].mount)
    }

    @Test
    fun encodeBounded_trimsOldestRollsToRespectMaxBytes() {
        val rolls =
            (1..5).map { idx ->
                FilmRollEntity(
                    id = idx.toLong(),
                    title = "Roll #$idx",
                    stockId = "ilford-hp5-plus",
                    formatName = "FORMAT_35MM",
                    ratedIso = 400,
                    cameraName = "Leica M6",
                    lensName = "Summicron 50mm f/2",
                    labNotes = "Extended darkroom development note ".repeat(4) + idx,
                    startedAtMillis = 1_700_000_000_000L + idx * 1_000L,
                )
            }
        val frames =
            rolls.map { roll ->
                FrameLogEntity(
                    id = roll.id,
                    rollId = roll.id,
                    frameNumber = 1,
                    aperture = 8.0,
                    shutterSeconds = 1.0 / 250.0,
                    ev100 = 13.0,
                    iso = 400,
                    notes = "Frame note for ${roll.title}",
                    capturedAtMillis = roll.startedAtMillis + 500L,
                )
            }
        val gearBodies = listOf(sampleGearBodies().first())
        val (singleRollJson, _) =
            SilverGrainBackupCodec.encodeBounded(
                rolls = listOf(rolls.last()),
                frames = listOf(frames.last()),
                gearBodies = gearBodies,
                nowEpochMs = 1_700_000_999_000L,
            )
        val maxBytes = singleRollJson.toByteArray(Charsets.UTF_8).size + 300

        val (encoded, itemCount) =
            SilverGrainBackupCodec.encodeBounded(
                rolls = rolls,
                frames = frames,
                gearBodies = gearBodies,
                nowEpochMs = 1_700_000_999_000L,
                maxBytes = maxBytes,
            )

        assertTrue(encoded.toByteArray(Charsets.UTF_8).size <= maxBytes)
        val decoded = SilverGrainBackupCodec.decode(encoded).getOrThrow()
        assertTrue(decoded.rolls.size < rolls.size)
        assertEquals("Roll #5", decoded.rolls.last().title)
        val expectedItems = decoded.rolls.size + decoded.rolls.sumOf { it.frames.size } + decoded.gearBodies.size
        assertEquals(expectedItems, itemCount)
    }

    @Test
    fun mergeBackupJson_withInMemoryRoom_isNonDestructiveAndIdempotent() =
        runBlocking {
            val localRollId =
                repository.filmRollDao.insert(
                    FilmRollEntity(
                        title = "Local Roll",
                        stockId = "ilford-hp5-plus",
                        formatName = "FORMAT_35MM",
                        ratedIso = 400,
                        isActive = true,
                        startedAtMillis = 10_000L,
                    ),
                )
            repository.frameLogDao.insert(
                FrameLogEntity(
                    rollId = localRollId,
                    frameNumber = 1,
                    aperture = 5.6,
                    shutterSeconds = 1.0 / 250.0,
                    ev100 = 12.0,
                    iso = 400,
                    notes = "Original local frame",
                    capturedAtMillis = 10_100L,
                ),
            )
            repository.gearBodyDao.insert(
                GearBodyEntity(
                    name = "Leica M6",
                    formatName = "FORMAT_35MM",
                    defaultLensName = "Summicron 50mm f/2",
                    defaultFocalLengthMm = 50,
                    mount = "Leica M",
                    createdAtMillis = 5_000L,
                ),
            )

            val backupJson = buildMergeTestBackupJson()
            val firstMerge = repository.mergeBackupJson(backupJson)
            assertTrue(firstMerge.isSuccess)
            assertEquals(2, firstMerge.getOrThrow())

            val allRolls = repository.filmRollDao.getAllRollsOnce()
            assertEquals(2, allRolls.size)
            val mergedLocalRoll = allRolls.first { it.title == "Local Roll" }
            val mergedSecondRoll = allRolls.first { it.title == "Cloud Roll" }
            assertTrue(mergedLocalRoll.isActive)
            assertFalse(mergedSecondRoll.isActive)

            val localFrames = repository.frameLogDao.getFramesForRollOnce(mergedLocalRoll.id)
            assertEquals(2, localFrames.size)
            assertEquals("Original local frame", localFrames.first { it.frameNumber == 1 }.notes)
            assertEquals("Added from backup", localFrames.first { it.frameNumber == 2 }.notes)
            assertEquals(1, repository.frameLogDao.getFramesForRollOnce(mergedSecondRoll.id).size)
            assertEquals(2, repository.gearBodyDao.getAllGearOnce().size)

            val secondMerge = repository.mergeBackupJson(backupJson)
            assertTrue(secondMerge.isSuccess)
            assertEquals(0, secondMerge.getOrThrow())
            assertEquals(2, repository.filmRollDao.countRolls())
            assertEquals(3, repository.frameLogDao.getAllFramesOnce().size)
            assertEquals(2, repository.gearBodyDao.count())
        }

    @Test
    fun mergeBackupJson_invalidPayload_returnsFailureWithoutMutatingDb() =
        runBlocking {
            repository.ensureSeeded()
            val rollsBefore = repository.filmRollDao.countRolls()

            val result = repository.mergeBackupJson("{not-valid-json")

            assertTrue(result.isFailure)
            assertEquals(rollsBefore, repository.filmRollDao.countRolls())
        }

    @Test
    fun filmRollDao_insertOnExistingId_preservesChildFrames() =
        runBlocking {
            val rollId =
                repository.filmRollDao.insert(
                    FilmRollEntity(
                        title = "Original Title",
                        stockId = "ilford-hp5-plus",
                        formatName = "FORMAT_35MM",
                        ratedIso = 400,
                        isActive = true,
                        startedAtMillis = 1_000L,
                    ),
                )
            repository.frameLogDao.insert(
                FrameLogEntity(
                    rollId = rollId,
                    frameNumber = 1,
                    aperture = 5.6,
                    shutterSeconds = 1.0 / 250.0,
                    ev100 = 12.0,
                    iso = 400,
                    notes = "Keep me safe",
                ),
            )

            repository.filmRollDao.insert(
                FilmRollEntity(
                    id = rollId,
                    title = "Updated Title",
                    stockId = "ilford-hp5-plus",
                    formatName = "FORMAT_35MM",
                    ratedIso = 800,
                    isActive = true,
                    startedAtMillis = 1_000L,
                ),
            )

            val frames = repository.frameLogDao.getFramesForRollOnce(rollId)
            assertEquals(1, frames.size)
            assertEquals("Keep me safe", frames.single().notes)
            val roll = repository.filmRollDao.getAllRollsOnce().single { it.id == rollId }
            assertEquals("Updated Title", roll.title)
            assertEquals(800, roll.ratedIso)
        }

    @Test
    fun encodeBounded_largeGearAndSingleRoll_respectsMaxBytes() {
        val largeRoll =
            FilmRollEntity(
                id = 1L,
                title = "Big Roll",
                stockId = "ilford-hp5-plus",
                formatName = "FORMAT_35MM",
                ratedIso = 400,
                labNotes = "N".repeat(800),
                startedAtMillis = 1_700_000_000_000L,
            )
        val manyGear =
            (1..20).map { idx ->
                GearBodyEntity(
                    id = idx.toLong(),
                    name = "Camera Body #$idx",
                    formatName = "FORMAT_35MM",
                    defaultLensName = "Summicron 50mm",
                    defaultFocalLengthMm = 50,
                    mount = "Leica M",
                    notes = "Long gear calibration note ".repeat(4),
                    createdAtMillis = 1_699_000_000_000L + idx,
                )
            }
        val maxBytes = 600
        val (encoded, itemCount) =
            SilverGrainBackupCodec.encodeBounded(
                rolls = listOf(largeRoll),
                frames = emptyList(),
                gearBodies = manyGear,
                nowEpochMs = 1_700_000_000_000L,
                maxBytes = maxBytes,
            )
        assertTrue(encoded.toByteArray(Charsets.UTF_8).size <= maxBytes)
        val decoded = SilverGrainBackupCodec.decode(encoded).getOrThrow()
        assertEquals(decoded.rolls.size + decoded.gearBodies.size, itemCount)
    }

    @Test
    fun decode_rejectsInvalidSchemaAndBounds() {
        val badVersion = """{"version":99,"exportedAtMillis":1,"rolls":[],"gearBodies":[]}"""
        assertTrue(SilverGrainBackupCodec.decode(badVersion).isFailure)

        val badIso =
            """
            {"version":1,"exportedAtMillis":1,"rolls":[{"title":"A","stockId":"s","formatName":"FORMAT_35MM",
            "ratedIso":0,"totalFrames":36,"cameraName":"C","lensName":"L","startedAtMillis":1}],"gearBodies":[]}
            """.trimIndent()
        assertTrue(SilverGrainBackupCodec.decode(badIso).isFailure)

        val badAperture =
            """
            {"version":1,"exportedAtMillis":1,"rolls":[{"title":"A","stockId":"s","formatName":"FORMAT_35MM",
            "ratedIso":400,"totalFrames":36,"cameraName":"C","lensName":"L","startedAtMillis":1,
            "frames":[{"frameNumber":1,"aperture":0.0,"shutterSeconds":0.01,"ev100":12.0,"iso":400,
            "capturedAtMillis":1}]}],"gearBodies":[]}
            """.trimIndent()
        assertTrue(SilverGrainBackupCodec.decode(badAperture).isFailure)

        val longTitle = "X".repeat(300)
        val badTitle =
            """
            {"version":1,"exportedAtMillis":1,"rolls":[{"title":"$longTitle","stockId":"s","formatName":"FORMAT_35MM",
            "ratedIso":400,"totalFrames":36,"cameraName":"C","lensName":"L","startedAtMillis":1}],"gearBodies":[]}
            """.trimIndent()
        assertTrue(SilverGrainBackupCodec.decode(badTitle).isFailure)
    }

    @Test
    fun mergeBackupJson_multipleActiveRollsInBackup_activatesOnlyFirst() =
        runBlocking {
            val backup =
                SilverGrainBackupCodec
                    .encodeBounded(
                        rolls =
                            listOf(
                                FilmRollEntity(
                                    id = 1L,
                                    title = "First Active",
                                    stockId = "ilford-hp5-plus",
                                    formatName = "FORMAT_35MM",
                                    ratedIso = 400,
                                    isActive = true,
                                    startedAtMillis = 1_000L,
                                ),
                                FilmRollEntity(
                                    id = 2L,
                                    title = "Second Active",
                                    stockId = "kodak-portra-400",
                                    formatName = "FORMAT_35MM",
                                    ratedIso = 400,
                                    isActive = true,
                                    startedAtMillis = 2_000L,
                                ),
                            ),
                        frames = emptyList(),
                        gearBodies = emptyList(),
                        nowEpochMs = 3_000L,
                    ).first

            val result = repository.mergeBackupJson(backup)
            assertTrue(result.isSuccess)
            val activeRolls = repository.filmRollDao.getAllRollsOnce().filter { it.isActive }
            assertEquals(1, activeRolls.size)
            assertEquals("First Active", activeRolls.single().title)
        }

    private fun buildMergeTestBackupJson(): String {
        val backupRolls =
            listOf(
                FilmRollEntity(
                    id = 10L,
                    title = "Local Roll",
                    stockId = "ilford-hp5-plus",
                    formatName = "FORMAT_35MM",
                    ratedIso = 400,
                    isActive = true,
                    startedAtMillis = 10_000L,
                ),
                FilmRollEntity(
                    id = 20L,
                    title = "Cloud Roll",
                    stockId = "kodak-portra-400",
                    formatName = "FORMAT_120_6X6",
                    ratedIso = 400,
                    isActive = true,
                    startedAtMillis = 20_000L,
                ),
            )
        val backupFrames = mergeBackupFrames()
        val backupGear = mergeBackupGear()
        return SilverGrainBackupCodec.encodeBounded(backupRolls, backupFrames, backupGear, 30_000L).first
    }

    private fun mergeBackupFrames(): List<FrameLogEntity> =
        listOf(
            FrameLogEntity(
                id = 100L,
                rollId = 10L,
                frameNumber = 1,
                aperture = 8.0,
                shutterSeconds = 1.0 / 500.0,
                ev100 = 14.0,
                iso = 400,
                notes = "Attempted overwrite",
                capturedAtMillis = 10_100L,
            ),
            FrameLogEntity(
                id = 101L,
                rollId = 10L,
                frameNumber = 2,
                aperture = 4.0,
                shutterSeconds = 1.0 / 125.0,
                ev100 = 10.0,
                iso = 400,
                notes = "Added from backup",
                capturedAtMillis = 10_200L,
            ),
            FrameLogEntity(
                id = 201L,
                rollId = 20L,
                frameNumber = 1,
                aperture = 8.0,
                shutterSeconds = 1.0 / 60.0,
                ev100 = 11.0,
                iso = 400,
                notes = "Portra frame 1",
                capturedAtMillis = 20_100L,
            ),
        )

    private fun mergeBackupGear(): List<GearBodyEntity> =
        listOf(
            GearBodyEntity(
                id = 1L,
                name = "Leica M6",
                formatName = "FORMAT_35MM",
                defaultLensName = "Summicron 50mm f/2",
                defaultFocalLengthMm = 50,
                mount = "Leica M",
                createdAtMillis = 5_000L,
            ),
            GearBodyEntity(
                id = 2L,
                name = "Nikon FM2",
                formatName = "FORMAT_35MM",
                defaultLensName = "Nikkor 35mm f/2",
                defaultFocalLengthMm = 35,
                mount = "Nikon F",
                createdAtMillis = 6_000L,
            ),
        )

    private fun sampleRolls(): List<FilmRollEntity> =
        listOf(
            FilmRollEntity(
                id = 1L,
                title = "Kyoto Morning",
                stockId = "ilford-hp5-plus",
                formatName = "FORMAT_35MM",
                ratedIso = 400,
                cameraName = "Leica M6",
                lensName = "Summicron 50mm f/2",
                isActive = true,
                startedAtMillis = 1_700_000_000_000L,
            ),
            FilmRollEntity(
                id = 2L,
                title = "Arashiyama Dusk",
                stockId = "kodak-portra-400",
                formatName = "FORMAT_120_6X6",
                ratedIso = 400,
                cameraName = "Hasselblad 500C/M",
                lensName = "Planar 80mm f/2.8",
                focalLengthMm = 80,
                isActive = false,
                startedAtMillis = 1_700_000_050_000L,
            ),
        )

    private fun sampleFrames(): List<FrameLogEntity> =
        listOf(
            FrameLogEntity(
                id = 11L,
                rollId = 1L,
                frameNumber = 1,
                aperture = 5.6,
                shutterSeconds = 1.0 / 250.0,
                ev100 = 12.0,
                iso = 400,
                filterId = "y8",
                compensationEv = 0.5,
                notes = "Yellow #8 note",
                capturedAtMillis = 1_700_000_001_000L,
            ),
            FrameLogEntity(
                id = 12L,
                rollId = 1L,
                frameNumber = 2,
                aperture = 8.0,
                shutterSeconds = 1.0 / 125.0,
                ev100 = 13.0,
                iso = 400,
                notes = "Alley shadow",
                capturedAtMillis = 1_700_000_002_000L,
            ),
            FrameLogEntity(
                id = 21L,
                rollId = 2L,
                frameNumber = 1,
                aperture = 4.0,
                shutterSeconds = 1.0 / 60.0,
                ev100 = 10.0,
                iso = 400,
                lensName = "Planar 80mm f/2.8",
                focalLengthMm = 80,
                notes = "Riverbank",
                capturedAtMillis = 1_700_000_060_000L,
            ),
        )

    private fun sampleGearBodies(): List<GearBodyEntity> =
        listOf(
            GearBodyEntity(
                id = 1L,
                name = "Leica M6",
                formatName = "FORMAT_35MM",
                defaultLensName = "Summicron 50mm f/2",
                defaultFocalLengthMm = 50,
                mount = "Leica M",
                createdAtMillis = 1_699_999_000_000L,
            ),
            GearBodyEntity(
                id = 2L,
                name = "Hasselblad 500C/M",
                formatName = "FORMAT_120_6X6",
                defaultLensName = "Planar 80mm f/2.8",
                defaultFocalLengthMm = 80,
                mount = "V-System",
                createdAtMillis = 1_699_999_100_000L,
            ),
        )
}
