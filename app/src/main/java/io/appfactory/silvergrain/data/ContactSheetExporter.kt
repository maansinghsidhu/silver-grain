package io.appfactory.silvergrain.data

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import io.appfactory.silvergrain.domain.ExportFormatter
import io.appfactory.silvergrain.domain.ExportFrameRow
import io.appfactory.silvergrain.domain.ExportRollSummary
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

class ContactSheetExporter(
    private val context: Context,
) {
    fun exportLocalBackupJson(backupJson: String): Result<File> =
        try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "silvergrain_backup_${System.currentTimeMillis()}.json")
            file.writeText(backupJson)
            Result.success(file)
        } catch (err: IOException) {
            Result.failure(err)
        } catch (err: SecurityException) {
            Result.failure(err)
        }

    fun clearExportCache(): Int {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) return 0
        val files = dir.listFiles().orEmpty()
        var deleted = 0
        files.forEach { file ->
            if (file.delete()) deleted++
        }
        return deleted
    }

    fun exportExifCsv(
        roll: ExportRollSummary,
        frames: List<ExportFrameRow>,
    ): Result<File> =
        try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "${buildSafeExportStem(roll)}_exif.csv")
            val csv = ExportFormatter.buildExifCsv(roll, frames)
            file.writeText(csv)
            Result.success(file)
        } catch (err: IOException) {
            Result.failure(err)
        } catch (err: SecurityException) {
            Result.failure(err)
        }

    fun exportContactSheetPdf(
        roll: ExportRollSummary,
        frames: List<ExportFrameRow>,
    ): Result<File> =
        try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "${buildSafeExportStem(roll)}_contact_sheet.pdf")
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = document.startPage(pageInfo)
                renderContactSheetPage(page.canvas, roll, frames)
                document.finishPage(page)
                FileOutputStream(file).use { out -> document.writeTo(out) }
            } finally {
                document.close()
            }
            Result.success(file)
        } catch (err: IOException) {
            Result.failure(err)
        } catch (err: SecurityException) {
            Result.failure(err)
        }

    private fun buildSafeExportStem(roll: ExportRollSummary): String {
        val asciiSlug =
            roll.title
                .replace(Regex("[^A-Za-z0-9_-]+"), "_")
                .trim('_')
                .take(32)
                .ifBlank { "roll" }
        val idPart = if (roll.rollId > 0L) "r${roll.rollId}_" else ""
        val hash = Integer.toHexString("${roll.rollId}:${roll.title}:${roll.startedAtMillis}".hashCode())
        return "${asciiSlug}_$idPart$hash"
    }

    private fun renderContactSheetPage(
        canvas: android.graphics.Canvas,
        roll: ExportRollSummary,
        frames: List<ExportFrameRow>,
    ) {
        val bgPaint = Paint().apply { color = Color.parseColor("#F6F4EF") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val titlePaint =
            Paint().apply {
                color = Color.parseColor("#141413")
                textSize = 18f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
        val accentPaint =
            Paint().apply {
                color = Color.parseColor("#B91C1C")
                textSize = 11f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                isAntiAlias = true
            }
        val bodyPaint =
            Paint().apply {
                color = Color.parseColor("#2B2926")
                textSize = 10f
                typeface = Typeface.MONOSPACE
                isAntiAlias = true
            }
        val rulePaint =
            Paint().apply {
                color = Color.parseColor("#CFC9BC")
                strokeWidth = 1f
            }

        canvas.drawText("SILVERGRAIN ARCHIVAL CONTACT SHEET", 36f, 44f, accentPaint)
        canvas.drawText(roll.title.take(44), 36f, 68f, titlePaint)
        canvas.drawText(
            "${roll.stockName} | EI ${roll.ratedIso} (Box ${roll.boxIso}) | ${roll.formatLabel} | ${roll.process}",
            36f,
            88f,
            bodyPaint,
        )
        canvas.drawText("Camera: ${roll.cameraName}  |  Lens: ${roll.lensName}", 36f, 104f, bodyPaint)
        if (roll.labNotes.isNotBlank()) {
            canvas.drawText("Lab Notes: ${roll.labNotes.take(72)}", 36f, 120f, bodyPaint)
        }
        canvas.drawLine(36f, 132f, 559f, 132f, rulePaint)

        var y = 152f
        canvas.drawText("#   APERTURE  SHUTTER    EV    FILTER      NOTES", 36f, y, accentPaint)
        y += 16f

        frames.sortedBy { it.frameNumber }.take(38).forEach { frame ->
            val line =
                String.format(
                    Locale.US,
                    "%02d  %-8s  %-9s  %4.1f  %-10s  %s",
                    frame.frameNumber,
                    frame.apertureLabel,
                    frame.shutterLabel,
                    frame.ev100,
                    frame.filterLabel.take(10),
                    frame.notes.take(28),
                )
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 16f
        }
    }
}
