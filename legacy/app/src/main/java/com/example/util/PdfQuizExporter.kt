package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.content.PakarContent
import com.example.data.repository.QuizAttemptRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GeneratedPdfResult(
    val uri: Uri,
    val fileName: String,
    val savedToDownloads: Boolean
)

object PdfQuizExporter {
    private const val PAGE_WIDTH = 595 // A4 width in points
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)

    suspend fun exportQuizPdf(
        context: Context,
        attempt: QuizAttemptRecord
    ): Result<GeneratedPdfResult> = withContext(Dispatchers.IO) {
        try {
            val document = PdfDocument()
            val safeUsername = attempt.username.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                .format(Date(attempt.completedAtMillis))
            val fileName = "PAKAR_Hasil_Kuis_${safeUsername}_$fileStamp.pdf"
            val formattedDate = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                .format(Date(attempt.completedAtMillis))

            val pakarLogo = loadBitmapFromDrawable(context, R.drawable.pakar_app_icon, 96)
            val umpkuLogo = loadBitmapAspectFit(context, R.drawable.logo_umpku_official, 396, 120)

            // Split 14 questions cleanly across 2 A4 pages (7 questions on page 1, 7 on page 2)
            // so table rows never clip or crowd.
            val totalPages = 2
            renderPage1(
                document = document,
                attempt = attempt,
                formattedDate = formattedDate,
                pakarLogo = pakarLogo,
                umpkuLogo = umpkuLogo,
                pageNumber = 1,
                totalPages = totalPages
            )
            renderPage2(
                document = document,
                attempt = attempt,
                pakarLogo = pakarLogo,
                umpkuLogo = umpkuLogo,
                pageNumber = 2,
                totalPages = totalPages
            )

            val pdfDir = File(context.filesDir, "pdf").apply { mkdirs() }
            val internalFile = File(pdfDir, fileName)
            FileOutputStream(internalFile).use { out ->
                document.writeTo(out)
            }
            document.close()

            val savedToDownloads = copyToPublicDownloads(context, internalFile, fileName)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                internalFile
            )
            Result.success(
                GeneratedPdfResult(
                    uri = uri,
                    fileName = fileName,
                    savedToDownloads = savedToDownloads
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openPdfIntent(context: Context, uri: Uri): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun sharePdfIntent(uri: Uri, fileName: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Hasil Kuis PAKAR - $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun renderPage1(
        document: PdfDocument,
        attempt: QuizAttemptRecord,
        formattedDate: String,
        pakarLogo: Bitmap?,
        umpkuLogo: Bitmap?,
        pageNumber: Int,
        totalPages: Int
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawBackground(canvas)
        var y = drawHeader(canvas, pakarLogo, umpkuLogo)
        y = drawTitleAndParticipantInfo(canvas, attempt, formattedDate, y)
        y = drawSummaryScoreRow(canvas, attempt, y)
        drawQuestionsTable(
            canvas = canvas,
            attempt = attempt,
            startQuestionIndex = 0,
            endQuestionExclusive = 7,
            startY = y + 10f
        )
        drawFooter(canvas, pageNumber, totalPages, includeResearchNote = false)
        document.finishPage(page)
    }

    private fun renderPage2(
        document: PdfDocument,
        attempt: QuizAttemptRecord,
        pakarLogo: Bitmap?,
        umpkuLogo: Bitmap?,
        pageNumber: Int,
        totalPages: Int
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        drawBackground(canvas)
        var y = drawCompactHeader(canvas, pakarLogo, umpkuLogo)
        y = drawQuestionsTable(
            canvas = canvas,
            attempt = attempt,
            startQuestionIndex = 7,
            endQuestionExclusive = 14,
            startY = y + 8f
        )
        drawResearchNoteBox(canvas, y + 16f)
        drawFooter(canvas, pageNumber, totalPages, includeResearchNote = true)
        document.finishPage(page)
    }

    private fun drawBackground(canvas: Canvas) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
    }

    private fun drawHeader(canvas: Canvas, pakarLogo: Bitmap?, umpkuLogo: Bitmap?): Float {
        val headerRect = RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 68f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FCE4EC")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F48FB1")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRoundRect(headerRect, 12f, 12f, headerPaint)
        canvas.drawRoundRect(headerRect, 12f, 12f, borderPaint)

        // Left: PAKAR logo + name
        if (pakarLogo != null) {
            val logoRect = RectF(MARGIN + 12f, MARGIN + 12f, MARGIN + 56f, MARGIN + 56f)
            canvas.drawBitmap(pakarLogo, null, logoRect, null)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8C0032")
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D4C5D")
            textSize = 9.5f
        }
        canvas.drawText("PAKAR", MARGIN + 66f, MARGIN + 30f, titlePaint)
        canvas.drawText("Platform Aplikasi Kanker", MARGIN + 66f, MARGIN + 43f, subPaint)
        canvas.drawText("Edukasi hari ini, untuk kesehatan esok.", MARGIN + 66f, MARGIN + 55f, subPaint)

        // Right: Official UMPKU logo on crisp white badge preserving exact aspect ratio
        if (umpkuLogo != null) {
            val logoHeight = 38f
            val logoWidth = logoHeight * (umpkuLogo.width.toFloat() / umpkuLogo.height.toFloat())
            val badgePaddingH = 8f
            val badgePaddingV = 5f
            val badgeRect = RectF(
                PAGE_WIDTH - MARGIN - 12f - logoWidth - (badgePaddingH * 2),
                MARGIN + 10f,
                PAGE_WIDTH - MARGIN - 12f,
                MARGIN + 10f + logoHeight + (badgePaddingV * 2)
            )
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(badgeRect, 8f, 8f, badgeBg)
            val umpkuRect = RectF(
                badgeRect.left + badgePaddingH,
                badgeRect.top + badgePaddingV,
                badgeRect.right - badgePaddingH,
                badgeRect.bottom - badgePaddingV
            )
            canvas.drawBitmap(umpkuLogo, null, umpkuRect, null)
        }

        return MARGIN + 80f
    }

    private fun drawCompactHeader(canvas: Canvas, pakarLogo: Bitmap?, umpkuLogo: Bitmap?): Float {
        val barRect = RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 40f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FCE4EC") }
        canvas.drawRoundRect(barRect, 8f, 8f, bgPaint)

        if (pakarLogo != null) {
            canvas.drawBitmap(pakarLogo, null, RectF(MARGIN + 10f, MARGIN + 8f, MARGIN + 34f, MARGIN + 32f), null)
        }
        if (umpkuLogo != null) {
            val logoHeight = 22f
            val logoWidth = logoHeight * (umpkuLogo.width.toFloat() / umpkuLogo.height.toFloat())
            val badgeRect = RectF(
                PAGE_WIDTH - MARGIN - 10f - logoWidth - 10f,
                MARGIN + 5f,
                PAGE_WIDTH - MARGIN - 10f,
                MARGIN + 35f
            )
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(badgeRect, 6f, 6f, badgeBg)
            val umpkuRect = RectF(
                badgeRect.left + 5f,
                MARGIN + 9f,
                badgeRect.right - 5f,
                MARGIN + 31f
            )
            canvas.drawBitmap(umpkuLogo, null, umpkuRect, null)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8C0032")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("HASIL KUIS EDUKASI KANKER PAYUDARA (LANJUTAN)", MARGIN + 42f, MARGIN + 24f, textPaint)
        return MARGIN + 48f
    }

    private fun drawTitleAndParticipantInfo(
        canvas: Canvas,
        attempt: QuizAttemptRecord,
        formattedDate: String,
        startY: Float
    ): Float {
        var y = startY + 6f
        val mainTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C2185B")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HASIL KUIS EDUKASI KANKER PAYUDARA", PAGE_WIDTH / 2f, y + 12f, mainTitlePaint)
        y += 24f

        val infoRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 58f)
        val infoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFF5F8") }
        val infoStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1C5D5")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(infoRect, 8f, 8f, infoBg)
        canvas.drawRoundRect(infoRect, 8f, 8f, infoStroke)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D4C5D")
            textSize = 10f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D1622")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Nama Lengkap", MARGIN + 12f, y + 18f, labelPaint)
        canvas.drawText(": ${attempt.fullName}", MARGIN + 96f, y + 18f, valPaint)
        canvas.drawText("Username", MARGIN + 12f, y + 34f, labelPaint)
        canvas.drawText(": @${attempt.username}", MARGIN + 96f, y + 34f, valPaint)
        canvas.drawText("Waktu Pengerjaan", MARGIN + 12f, y + 50f, labelPaint)
        canvas.drawText(": $formattedDate", MARGIN + 96f, y + 50f, valPaint)

        return y + 66f
    }

    private fun drawSummaryScoreRow(
        canvas: Canvas,
        attempt: QuizAttemptRecord,
        startY: Float
    ): Float {
        val boxWidth = (CONTENT_WIDTH - 24f) / 4f
        val labels = listOf("Jawaban Benar", "Jawaban Salah", "Skor Akhir", "Kategori")
        val values = listOf(
            "${attempt.correctCount} / 14",
            "${attempt.wrongCount} / 14",
            "${attempt.scorePercent}%",
            attempt.category
        )
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C2185B") }
        val softFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FCE4EC") }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D4C5D")
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8C0032")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val whiteLabel = Paint(labelPaint).apply { color = Color.parseColor("#FCE4EC") }
        val whiteVal = Paint(valPaint).apply { color = Color.WHITE }

        for (i in 0 until 4) {
            val left = MARGIN + i * (boxWidth + 8f)
            val rect = RectF(left, startY, left + boxWidth, startY + 44f)
            val isHighlight = i == 2
            canvas.drawRoundRect(rect, 8f, 8f, if (isHighlight) fillPaint else softFill)
            val cx = rect.centerX()
            canvas.drawText(labels[i], cx, startY + 16f, if (isHighlight) whiteLabel else labelPaint)
            canvas.drawText(values[i], cx, startY + 34f, if (isHighlight) whiteVal else valPaint)
        }
        return startY + 52f
    }

    private fun drawQuestionsTable(
        canvas: Canvas,
        attempt: QuizAttemptRecord,
        startQuestionIndex: Int,
        endQuestionExclusive: Int,
        startY: Float
    ): Float {
        val colNo = 28f
        val colAnswer = 68f
        val colKey = 68f
        val colScore = 40f
        val colStatement = CONTENT_WIDTH - colNo - colAnswer - colKey - colScore

        var y = startY
        // Header row
        val headerHeight = 26f
        val headerPaint = Paint().apply { color = Color.parseColor("#C2185B") }
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + headerHeight, headerPaint)
        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("No", MARGIN + 7f, y + 17f, thPaint)
        canvas.drawText("Pernyataan Kuis", MARGIN + colNo + 6f, y + 17f, thPaint)
        canvas.drawText("Jawaban", MARGIN + colNo + colStatement + 8f, y + 17f, thPaint)
        canvas.drawText("Kunci", MARGIN + colNo + colStatement + colAnswer + 14f, y + 17f, thPaint)
        canvas.drawText("Nilai", MARGIN + colNo + colStatement + colAnswer + colKey + 8f, y + 17f, thPaint)
        y += headerHeight

        val statementTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D1622")
            textSize = 9.2f
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D1622")
            textSize = 9.2f
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#F1C5D5")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        for (idx in startQuestionIndex until endQuestionExclusive) {
            val q = PakarContent.quizQuestions[idx]
            val userAns = attempt.answers.getOrNull(idx) ?: false
            val isCorrect = userAns == q.correctAnswer
            val userAnsText = if (userAns) "Benar" else "Salah"
            val keyText = if (q.correctAnswer) "Benar" else "Salah"
            val scoreText = if (isCorrect) "1" else "0"

            val layout = StaticLayout.Builder.obtain(
                q.statement,
                0,
                q.statement.length,
                statementTextPaint,
                (colStatement - 12f).toInt()
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1f)
                .build()

            val rowHeight = maxOf(34f, layout.height + 16f)
            val rowBg = Paint().apply {
                color = if (idx % 2 == 0) Color.WHITE else Color.parseColor("#FFF8FA")
            }
            canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, rowBg)
            canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, borderPaint)

            // Column vertical dividers
            val x1 = MARGIN + colNo
            val x2 = x1 + colStatement
            val x3 = x2 + colAnswer
            val x4 = x3 + colKey
            canvas.drawLine(x1, y, x1, y + rowHeight, borderPaint)
            canvas.drawLine(x2, y, x2, y + rowHeight, borderPaint)
            canvas.drawLine(x3, y, x3, y + rowHeight, borderPaint)
            canvas.drawLine(x4, y, x4, y + rowHeight, borderPaint)

            val centerY = y + (rowHeight / 2f) + 3f
            canvas.drawText("${q.number}", MARGIN + 9f, centerY, cellTextPaint)

            canvas.save()
            canvas.translate(x1 + 6f, y + 8f)
            layout.draw(canvas)
            canvas.restore()

            val ansPaint = Paint(cellTextPaint).apply {
                color = if (isCorrect) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(userAnsText, x2 + 12f, centerY, ansPaint)
            canvas.drawText(keyText, x3 + 14f, centerY, cellTextPaint)
            canvas.drawText(scoreText, x4 + 16f, centerY, ansPaint)

            y += rowHeight
        }
        return y
    }

    private fun drawResearchNoteBox(canvas: Canvas, startY: Float) {
        val boxRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + 76f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FCE4EC") }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EC407A")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(boxRect, 10f, 10f, bgPaint)
        canvas.drawRoundRect(boxRect, 10f, 10f, strokePaint)

        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8C0032")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D1622")
            textSize = 9.5f
        }
        canvas.drawText("Catatan Penelitian & Sumber Soal", MARGIN + 12f, startY + 18f, headingPaint)
        val noteText = "${PakarContent.QUIZ_RESEARCH_NOTE} ${PakarContent.QUIZ_SOURCE}"
        val layout = StaticLayout.Builder.obtain(
            noteText,
            0,
            noteText.length,
            bodyPaint,
            (CONTENT_WIDTH - 24f).toInt()
        ).build()
        canvas.save()
        canvas.translate(MARGIN + 12f, startY + 26f)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawFooter(
        canvas: Canvas,
        pageNumber: Int,
        totalPages: Int,
        includeResearchNote: Boolean
    ) {
        val footerY = PAGE_HEIGHT - 24f
        val linePaint = Paint().apply {
            color = Color.parseColor("#F1C5D5")
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, footerY - 12f, PAGE_WIDTH - MARGIN, footerY - 12f, linePaint)

        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6D4C5D")
            textSize = 8.5f
        }
        val rightPaint = Paint(leftPaint).apply { textAlign = Paint.Align.RIGHT }
        val leftText = if (includeResearchNote) {
            "PAKAR • Universitas Muhammadiyah PKU Surakarta (UMPKU)"
        } else {
            "PAKAR • Alat ukur pengetahuan penelitian, bukan alat diagnosis."
        }
        canvas.drawText(leftText, MARGIN, footerY, leftPaint)
        canvas.drawText("Halaman $pageNumber dari $totalPages", PAGE_WIDTH - MARGIN, footerY, rightPaint)
    }

    private fun loadBitmapAspectFit(
        context: Context,
        resId: Int,
        maxWidthPx: Int,
        maxHeightPx: Int
    ): Bitmap? {
        return try {
            val decoded = BitmapFactory.decodeResource(context.resources, resId) ?: return null
            val ratio = minOf(
                maxWidthPx.toFloat() / decoded.width.toFloat(),
                maxHeightPx.toFloat() / decoded.height.toFloat()
            )
            val targetW = (decoded.width * ratio).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        } catch (_: Exception) {
            null
        }
    }

    private fun loadBitmapFromDrawable(context: Context, resId: Int, targetPx: Int): Bitmap? {
        return try {
            val decoded = BitmapFactory.decodeResource(context.resources, resId)
            if (decoded != null) {
                Bitmap.createScaledBitmap(decoded, targetPx, targetPx, true)
            } else {
                val drawable: Drawable = ContextCompat.getDrawable(context, resId) ?: return null
                val bitmap = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun copyToPublicDownloads(
        context: Context,
        sourceFile: File,
        fileName: String
    ): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/PAKAR")
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { input -> input.copyTo(out) }
                }
                true
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }
    }
}
