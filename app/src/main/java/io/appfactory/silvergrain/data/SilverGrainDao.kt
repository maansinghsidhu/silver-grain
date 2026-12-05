@file:Suppress("TooManyFunctions")

package io.appfactory.silvergrain.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FilmRollDao {
    @Query(
        """
        SELECT r.*, COUNT(f.id) AS loggedFrames
        FROM film_rolls r
        LEFT JOIN frame_logs f ON f.rollId = r.id
        GROUP BY r.id
        ORDER BY r.isActive DESC, r.isArchived ASC, r.startedAtMillis DESC
        """,
    )
    fun observeAllRollsWithCount(): Flow<List<RollWithFrameCount>>

    @Query(
        """
        SELECT r.*, COUNT(f.id) AS loggedFrames
        FROM film_rolls r
        LEFT JOIN frame_logs f ON f.rollId = r.id
        WHERE r.isActive = 1 AND r.isArchived = 0
        GROUP BY r.id
        LIMIT 1
        """,
    )
    fun observeActiveRoll(): Flow<RollWithFrameCount?>

    @Query(
        """
        SELECT r.*, COUNT(f.id) AS loggedFrames
        FROM film_rolls r
        LEFT JOIN frame_logs f ON f.rollId = r.id
        WHERE r.isActive = 1 AND r.isArchived = 0
        GROUP BY r.id
        LIMIT 1
        """,
    )
    suspend fun getActiveRollOnce(): RollWithFrameCount?

    @Query("SELECT COUNT(*) FROM film_rolls")
    suspend fun countRolls(): Int

    @Query("SELECT * FROM film_rolls ORDER BY startedAtMillis ASC")
    suspend fun getAllRollsOnce(): List<FilmRollEntity>

    @Upsert
    suspend fun insert(roll: FilmRollEntity): Long

    @Query("UPDATE film_rolls SET isActive = 0")
    suspend fun clearActiveFlags()

    @Transaction
    suspend fun insertAsActive(roll: FilmRollEntity): Long {
        clearActiveFlags()
        val resultId = insert(roll.copy(isActive = true, isArchived = false))
        return if (resultId != -1L) resultId else roll.id
    }

    @Query(
        "UPDATE film_rolls SET isArchived = :archived, isActive = 0, finishedAtMillis = :finishedAt WHERE id = :rollId",
    )
    suspend fun setArchived(
        rollId: Long,
        archived: Boolean,
        finishedAt: Long?,
    )

    @Query("UPDATE film_rolls SET labNotes = :labNotes, devProcess = :devProcess WHERE id = :rollId")
    suspend fun updateLabNotes(
        rollId: Long,
        devProcess: String,
        labNotes: String,
    )
}

@Dao
interface FrameLogDao {
    @Query("SELECT * FROM frame_logs WHERE rollId = :rollId ORDER BY frameNumber DESC, capturedAtMillis DESC")
    fun observeFramesForRoll(rollId: Long): Flow<List<FrameLogEntity>>

    @Query("SELECT * FROM frame_logs WHERE rollId = :rollId ORDER BY frameNumber ASC")
    suspend fun getFramesForRollOnce(rollId: Long): List<FrameLogEntity>

    @Query("SELECT * FROM frame_logs ORDER BY rollId ASC, frameNumber ASC")
    suspend fun getAllFramesOnce(): List<FrameLogEntity>

    @Query("SELECT COALESCE(MAX(frameNumber), 0) FROM frame_logs WHERE rollId = :rollId")
    suspend fun maxFrameNumber(rollId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(frame: FrameLogEntity): Long

    @Query("DELETE FROM frame_logs WHERE id = :frameId")
    suspend fun deleteById(frameId: Long)
}

@Dao
interface GearBodyDao {
    @Query("SELECT * FROM gear_bodies ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<GearBodyEntity>>

    @Query("SELECT COUNT(*) FROM gear_bodies")
    suspend fun count(): Int

    @Query("SELECT * FROM gear_bodies ORDER BY createdAtMillis ASC")
    suspend fun getAllGearOnce(): List<GearBodyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(body: GearBodyEntity): Long

    @Update
    suspend fun update(body: GearBodyEntity)

    @Query("DELETE FROM gear_bodies WHERE id = :bodyId")
    suspend fun deleteById(bodyId: Long)
}
