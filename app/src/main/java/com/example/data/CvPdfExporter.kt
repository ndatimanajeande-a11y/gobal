package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CvPdfExporter {
    suspend fun exportAndSharePdf(
        context: Context,
        fullName: String,
        email: String,
        cv: CvProfile
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 points
            var page = pdf.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            val margin = 44f
            val maxWidth = 595f - margin * 2
            var y = 56f

            val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B1F3A")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 22f
            }
            val goldLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C9A227")
                strokeWidth = 2.5f
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 11f
            }
            val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B1F3A")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 12f
            }
            val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = 10.5f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 10f
            }

            fun newPageIfNeeded(needed: Float) {
                if (y + needed > 790f) {
                    pdf.finishPage(page)
                    val nextInfo = PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create()
                    page = pdf.startPage(nextInfo)
                    canvas = page.canvas
                    y = 52f
                }
            }

            fun drawWrapped(text: String, paint: Paint, lineHeight: Float) {
                if (text.isBlank()) return
                val words = text.split(Regex("\\s+"))
                var line = StringBuilder()
                for (word in words) {
                    val candidate = if (line.isEmpty()) word else "$line $word"
                    if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                        newPageIfNeeded(lineHeight)
                        canvas.drawText(line.toString(), margin, y, paint)
                        y += lineHeight
                        line = StringBuilder(word)
                    } else {
                        line = StringBuilder(candidate)
                    }
                }
                if (line.isNotEmpty()) {
                    newPageIfNeeded(lineHeight)
                    canvas.drawText(line.toString(), margin, y, paint)
                    y += lineHeight
                }
            }

            fun drawSectionHeader(title: String) {
                newPageIfNeeded(32f)
                y += 10f
                canvas.drawText(title.uppercase(), margin, y, headingPaint)
                y += 5f
                canvas.drawLine(margin, y, 595f - margin, y, goldLinePaint)
                y += 14f
            }

            // Header
            canvas.drawText(fullName.ifBlank { "GlobalPath Scholar" }, margin, y, navyPaint)
            y += 18f
            if (cv.headline.isNotBlank()) {
                drawWrapped(cv.headline, subPaint, 14f)
            }
            val contactParts = listOfNotNull(
                email.takeIf { it.isNotBlank() },
                cv.phone.takeIf { it.isNotBlank() },
                cv.location.takeIf { it.isNotBlank() },
                cv.linkedinUrl.takeIf { it.isNotBlank() }
            )
            if (contactParts.isNotEmpty()) {
                drawWrapped(contactParts.joinToString("  •  "), bodyPaint, 13f)
            }
            y += 6f
            canvas.drawLine(margin, y, 595f - margin, y, goldLinePaint)
            y += 10f

            if (cv.summary.isNotBlank()) {
                drawSectionHeader("Academic & Professional Summary")
                drawWrapped(cv.summary, bodyPaint, 14f)
            }

            if (cv.educationItems.isNotEmpty()) {
                drawSectionHeader("Education")
                cv.educationItems.forEach { edu ->
                    val title = listOfNotNull(
                        edu["degree"]?.takeIf { it.isNotBlank() },
                        edu["institution"]?.takeIf { it.isNotBlank() }
                    ).joinToString(" — ")
                    newPageIfNeeded(28f)
                    drawWrapped("$title  (${edu["period"].orEmpty()})", bodyBoldPaint, 14f)
                    edu["details"]?.takeIf { it.isNotBlank() }?.let {
                        drawWrapped(it, bodyPaint, 13f)
                    }
                    y += 4f
                }
            }

            if (cv.experienceItems.isNotEmpty()) {
                drawSectionHeader("Experience & Leadership")
                cv.experienceItems.forEach { exp ->
                    val title = listOfNotNull(
                        exp["role"]?.takeIf { it.isNotBlank() },
                        exp["organization"]?.takeIf { it.isNotBlank() }
                    ).joinToString(" — ")
                    newPageIfNeeded(28f)
                    drawWrapped("$title  (${exp["period"].orEmpty()})", bodyBoldPaint, 14f)
                    exp["details"]?.takeIf { it.isNotBlank() }?.let {
                        drawWrapped(it, bodyPaint, 13f)
                    }
                    y += 4f
                }
            }

            if (cv.skills.isNotEmpty()) {
                drawSectionHeader("Technical & Core Skills")
                drawWrapped(cv.skills.joinToString("  •  "), bodyPaint, 14f)
            }

            if (cv.awards.isNotEmpty()) {
                drawSectionHeader("Honours & Awards")
                cv.awards.forEach { drawWrapped("• $it", bodyPaint, 13f) }
            }

            if (cv.languages.isNotEmpty()) {
                drawSectionHeader("Languages")
                drawWrapped(cv.languages.joinToString("  •  "), bodyPaint, 14f)
            }

            pdf.finishPage(page)

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = fullName.replace(Regex("[^a-zA-Z0-9_]"), "_").ifBlank { "GlobalPath_CV" }
            val outFile = File(exportDir, "${safeName}_CV.pdf")
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$fullName — Academic CV")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            withContext(Dispatchers.Main) {
                context.startActivity(Intent.createChooser(intent, "Share or Save PDF CV"))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
