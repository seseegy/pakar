package id.ac.umpku.pakar.feature.quiz

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * PDF hasil kuis A4 (Fase 6 plan.md). Tata letak dihitung sebagai baris teks
 * terbungkus (wrap) terhadap lebar halaman, lalu digambar sama persis ke
 * PdfDocument maupun Bitmap untuk tes visual. Nama peserta panjang dibungkus,
 * tidak dipotong diam-diam dan tidak merusak halaman.
 *
 * Nama berkas deterministik per pengerjaan (tanggal + potongan id), tanpa nama
 * peserta: unduh ulang menimpa berkas yang sama di Downloads, bukan menumpuk
 * salinan "(1)", "(2)", dan seterusnya.
 */
object QuizPdf {
    const val PAGE_WIDTH = 595 // A4 pada 72 dpi
    const val PAGE_HEIGHT = 842
    private const val MARGIN = 44f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN
    private const val TOP = 52f
    private const val BOTTOM = PAGE_HEIGHT - 52f

    // Warna PDF diambil langsung dari token designsystem (Fase U7),
    // bukan salinan hex terpisah, supaya PDF selalu selaras aplikasi.
    private val primary = PakarTokens.Primary.toArgb()
    private val primaryDark = PakarTokens.PrimaryDark.toArgb()
    private val primarySoft = PakarTokens.PrimarySoft.toArgb()
    private val background = PakarTokens.Background.toArgb()
    private val textPrimary = PakarTokens.TextPrimary.toArgb()
    private val textSecondary = PakarTokens.TextSecondary.toArgb()
    private val success = PakarTokens.Success.toArgb()
    private val warning = PakarTokens.Warning.toArgb()
    private val error = PakarTokens.Error.toArgb()
    private val outline = PakarTokens.Outline.toArgb()

    enum class Style(val size: Float, val bold: Boolean, val color: Int, val leading: Float) {
        BRAND(12f, true, 0, 16f),
        TITLE(20f, true, 0, 25f),
        SCORE(26f, true, 0, 32f),
        HEADING(12f, true, 0, 16f),
        BODY(10f, false, 0, 13.5f),
        BODY_BOLD(10f, true, 0, 13.5f),
        SMALL(9f, false, 0, 12f),
    }

    data class Line(val text: String, val style: Style, val color: Int, val spaceBefore: Float = 0f)

    private fun paint(style: Style, color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = style.size
        typeface = if (style.bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        this.color = color
    }

    /** Bungkus teks per kata terhadap lebar; kata tunggal terlalu panjang dipecah. */
    fun wrap(text: String, style: Style, maxWidth: Float = CONTENT_WIDTH): List<String> {
        val p = paint(style, textPrimary)
        val lines = mutableListOf<String>()
        var current = ""
        fun fits(s: String) = p.measureText(s) <= maxWidth
        for (rawWord in text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }) {
            var word = rawWord
            while (!fits(word)) {
                var cut = word.length - 1
                while (cut > 1 && !fits(word.substring(0, cut))) cut--
                if (current.isNotEmpty()) {
                    lines += current
                    current = ""
                }
                lines += word.substring(0, cut)
                word = word.substring(cut)
            }
            current = when {
                current.isEmpty() -> word
                fits("$current $word") -> "$current $word"
                else -> {
                    lines += current
                    word
                }
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines.ifEmpty { listOf("") }
    }

    private fun block(
        text: String,
        style: Style,
        color: Int = textPrimary,
        spaceBefore: Float = 0f,
    ): List<Line> = wrap(text, style).mapIndexed { i, line ->
        Line(line, style, color, if (i == 0) spaceBefore else 0f)
    }

    /** Seluruh baris dokumen, dikelompokkan per blok agar blok tidak terbelah halaman. */
    fun blocks(
        attempt: QuizAttempt,
        participantName: String,
        isFirstAttempt: Boolean,
    ): List<List<Line>> {
        val categoryColor = when (attempt.category) {
            "Baik" -> success
            "Cukup" -> warning
            else -> error
        }
        val date = formatAttemptDate(attempt.completedAt)
        val result = mutableListOf<List<Line>>()
        result += block("PAKAR — Edukasi Kanker Payudara", Style.BRAND, primary)
        result += block("Hasil Kuis Kanker Payudara", Style.TITLE, primary, spaceBefore = 6f)
        result += block(
            "Peserta: ${participantName.trim().ifEmpty { "-" }}",
            Style.BODY_BOLD, spaceBefore = 10f,
        )
        if (date.isNotEmpty()) {
            result += block("Tanggal pengerjaan: $date", Style.BODY, textSecondary)
        }
        result += block(
            "${formatScorePercent(attempt.scorePercent)} — Kategori ${attempt.category}",
            Style.SCORE, categoryColor, spaceBefore = 14f,
        )
        result += block(
            "${attempt.correctCount} jawaban benar • ${attempt.wrongCount} jawaban salah " +
                "dari ${PakarContent.quizQuestions.size} pernyataan",
            Style.BODY,
        )
        result += block(
            if (isFirstAttempt) {
                "Pengerjaan pertama: skor ini yang dipakai untuk analisis penelitian."
            } else {
                "Pengerjaan ulangan untuk belajar. Skor analisis penelitian memakai " +
                    "pengerjaan pertama."
            },
            Style.BODY, textSecondary, spaceBefore = 6f,
        )
        result += block("Lembar Jawaban & Pembahasan", Style.HEADING, primary, spaceBefore = 18f)
        PakarContent.quizQuestions.forEachIndexed { i, question ->
            val mine = attempt.answers.getOrNull(i)
            val correct = mine == question.answerKey
            val lines = mutableListOf<Line>()
            lines += block(
                "Pernyataan ${i + 1} • ${if (correct) "Tepat" else "Belum tepat"}",
                Style.SMALL, if (correct) success else error, spaceBefore = 9f,
            )
            lines += block(question.statement, Style.BODY_BOLD)
            lines += block(
                "Jawabanmu: ${if (mine == true) "Benar" else "Salah"} • " +
                    "Kunci: ${if (question.answerKey) "Benar" else "Salah"}",
                Style.BODY,
            )
            lines += block(question.explanation, Style.BODY, textSecondary)
            result += lines
        }
        result += block(
            "Dokumen ini adalah hasil kuis edukasi PAKAR dan bukan hasil pemeriksaan " +
                "atau diagnosis oleh tenaga kesehatan. Bila ada keluhan atau perubahan " +
                "pada payudara, segera periksakan diri ke tenaga kesehatan.",
            Style.SMALL, textSecondary, spaceBefore = 18f,
        )
        return result
    }

    /** Bagi blok ke halaman A4; blok utuh pindah halaman bila tidak muat. */
    fun paginate(blocks: List<List<Line>>): List<List<Line>> {
        val pages = mutableListOf<MutableList<Line>>()
        var page = mutableListOf<Line>()
        var y = TOP
        for (block in blocks) {
            val height = block.sumOf { (it.style.leading + it.spaceBefore).toDouble() }.toFloat()
            if (page.isNotEmpty() && y + height > BOTTOM) {
                pages += page
                page = mutableListOf()
                y = TOP
            }
            page += block
            y += height
        }
        if (page.isNotEmpty()) pages += page
        return pages.ifEmpty { listOf(emptyList()) }
    }

    fun pages(
        attempt: QuizAttempt,
        participantName: String,
        isFirstAttempt: Boolean,
    ): List<List<Line>> = paginate(blocks(attempt, participantName, isFirstAttempt))

    /** Gambar satu halaman (koordinat A4) ke canvas apa pun. */
    fun drawPage(canvas: Canvas, lines: List<Line>, pageNumber: Int, pageCount: Int) {
        canvas.drawColor(background)
        // Pita merek gradasi token di tepi atas halaman.
        val band = Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, PAGE_WIDTH.toFloat(), 0f,
                intArrayOf(primaryDark, primary, primarySoft), null,
                android.graphics.Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 8f, band)
        var y = TOP
        for (line in lines) {
            y += line.spaceBefore
            canvas.drawText(line.text, MARGIN, y + line.style.size, paint(line.style, line.color))
            y += line.style.leading
        }
        val footer = paint(Style.SMALL, textSecondary)
        val footerText = "PAKAR — Hasil Kuis • Halaman $pageNumber dari $pageCount"
        canvas.drawLine(
            MARGIN, PAGE_HEIGHT - 40f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 40f,
            Paint().apply { color = outline; strokeWidth = 1f },
        )
        canvas.drawText(footerText, MARGIN, PAGE_HEIGHT - 24f, footer)
    }

    fun buildPdfBytes(
        attempt: QuizAttempt,
        participantName: String,
        isFirstAttempt: Boolean,
    ): ByteArray {
        val pages = pages(attempt, participantName, isFirstAttempt)
        val document = PdfDocument()
        try {
            pages.forEachIndexed { index, lines ->
                val page = document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create(),
                )
                drawPage(page.canvas, lines, index + 1, pages.size)
                document.finishPage(page)
            }
            return ByteArrayOutputStream().also { document.writeTo(it) }.toByteArray()
        } finally {
            document.close()
        }
    }

    /** Nama berkas stabil per pengerjaan; unduh ulang menimpa, tidak menumpuk. */
    fun fileName(attempt: QuizAttempt): String {
        val date = attempt.completedAt?.take(10)?.filter { it.isDigit() || it == '-' }
            ?.takeIf { it.length == 10 } ?: "tanpa-tanggal"
        val id = attempt.id.filter { it.isLetterOrDigit() }.take(8).ifEmpty { "kuis" }
        return "PAKAR-Hasil-Kuis-$date-$id.pdf"
    }

    /**
     * Simpan ke folder Downloads publik. Android 10+ lewat MediaStore tanpa
     * izin; berkas lama bernama sama milik aplikasi dihapus dulu agar unduh
     * ulang menimpa. Android 9 ke bawah menulis berkas langsung (izin
     * WRITE_EXTERNAL_STORAGE diminta UI sebelum memanggil ini).
     */
    fun saveToDownloads(
        context: Context,
        attempt: QuizAttempt,
        participantName: String,
        isFirstAttempt: Boolean,
    ): Uri {
        val name = fileName(attempt)
        val bytes = buildPdfBytes(attempt, participantName, isFirstAttempt)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            resolver.query(
                collection,
                arrayOf(MediaStore.Downloads._ID),
                "${MediaStore.Downloads.DISPLAY_NAME} = ?",
                arrayOf(name),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(0)
                    runCatching {
                        resolver.delete(
                            Uri.withAppendedPath(collection, id.toString()), null, null,
                        )
                    }
                }
            }
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(collection, values)
                ?: throw IllegalStateException("Downloads tidak bisa diakses")
            try {
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: throw IllegalStateException("Berkas PDF tidak bisa ditulis")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
            return uri
        }
        @Suppress("DEPRECATION")
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        dir.mkdirs()
        val file = File(dir, name)
        file.writeBytes(bytes)
        return Uri.fromFile(file)
    }

    /** Tulis ke cache aplikasi lalu bagikan lewat FileProvider. */
    fun share(context: Context, attempt: QuizAttempt, participantName: String, isFirstAttempt: Boolean) {
        val dir = File(context.cacheDir, "pdf").apply { mkdirs() }
        val file = File(dir, fileName(attempt))
        file.writeBytes(buildPdfBytes(attempt, participantName, isFirstAttempt))
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", file,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Hasil Kuis PAKAR")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Hasil Kuis"))
    }
}
