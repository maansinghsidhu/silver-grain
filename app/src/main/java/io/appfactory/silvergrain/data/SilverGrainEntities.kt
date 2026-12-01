package io.appfactory.silvergrain.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "film_rolls")
data class FilmRollEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val stockId: String,
    val formatName: String,
    val ratedIso: Int,
    val pushPullStops: Int = 0,
    val totalFrames: Int = 36,
    val cameraBodyId: Long? = null,
    val cameraName: String = "Leica M6",
    val lensName: String = "Summicron 50mm f/2",
    val focalLengthMm: Int = 50,
    val isActive: Boolean = false,
    val isArchived: Boolean = false,
    val devProcess: String = "B&W",
    val labNotes: String = "",
    val startedAtMillis: Long = System.currentTimeMillis(),
    val finishedAtMillis: Long? = null,
)

@Entity(
    tableName = "frame_logs",
    foreignKeys = [
        ForeignKey(
            entity = FilmRollEntity::class,
            parentColumns = ["id"],
            childColumns = ["rollId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["rollId"])],
)
data class FrameLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val rollId: Long,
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
    val capturedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "gear_bodies")
data class GearBodyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val formatName: String,
    val defaultLensName: String,
    val defaultFocalLengthMm: Int,
    val mount: String,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class RollWithFrameCount(
    val id: Long,
    val title: String,
    val stockId: String,
    val formatName: String,
    val ratedIso: Int,
    val pushPullStops: Int,
    val totalFrames: Int,
    val cameraBodyId: Long?,
    val cameraName: String,
    val lensName: String,
    val focalLengthMm: Int,
    val isActive: Boolean,
    val isArchived: Boolean,
    val devProcess: String,
    val labNotes: String,
    val startedAtMillis: Long,
    val finishedAtMillis: Long?,
    val loggedFrames: Int,
)
