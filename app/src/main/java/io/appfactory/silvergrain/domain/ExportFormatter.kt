package io.appfactory.silvergrain.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportRollSummary(
    val title: String,
    val stockName: String,
    val boxIso: Int,
    val ratedIso: Int,
    val formatLabel: String,
    val process: String,
    val cameraName: String,
    val lensName: String,
    val labNotes: String,
    val startedAtMillis: Long,
    val rollId: Long = 0L,
)

data class ExportFrameRow(
    val frameNumber: Int,
    val capturedAtMillis: Long,
    val apertureLabel: String,
    val shutterLabel: String,
    val ev100: Double,
    val filterLabel: String,
    val compensationEv: Double,
    val focalLengthMm: Int,
    val notes: String,
)

object ExportFormatter {
    fun buildExifCsv(
        roll: ExportRollSummary,
        frames: List<ExportFrameRow>,
    ): String {
        val formatter = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
        val header =
            "Frame,DateTimeOriginal,MakeModel,LensModel,FilmStock,ISO,FNumber,ExposureTime," +
                "EV100,Filter,ExposureBiasValue,FocalLength,UserComment"
        val rows =
            frames.sortedBy { it.frameNumber }.map { frame ->
                val dateStr = formatter.format(Date(frame.capturedAtMillis))
                listOf(
                    frame.frameNumber.toString(),
                    csvEscape(dateStr),
                    csvEscape(roll.cameraName),
                    csvEscape(roll.lensName),
                    csvEscape("${roll.stockName} (${roll.formatLabel})"),
                    roll.ratedIso.toString(),
                    csvEscape(frame.apertureLabel),
                    csvEscape(frame.shutterLabel),
                    String.format(Locale.US, "%.1f", frame.ev100),
                    csvEscape(frame.filterLabel),
                    String.format(Locale.US, "%+.1f", frame.compensationEv),
                    "${frame.focalLengthMm}mm",
                    csvEscape(frame.notes),
                ).joinToString(",")
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun csvEscape(value: String): String {
        val flattened = value.replace("\r", " ").replace("\n", " ")
        val firstChar = flattened.trimStart().firstOrNull()
        val formulaSafe =
            if (firstChar != null && firstChar in charArrayOf('=', '+', '-', '@', '\t')) {
                "'$flattened"
            } else {
                flattened
            }
        return if (formulaSafe.contains(',') || formulaSafe.contains('"') || formulaSafe != flattened) {
            "\"${formulaSafe.replace("\"", "\"\"")}\""
        } else {
            formulaSafe
        }
    }
}
