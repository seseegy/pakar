package id.ac.umpku.pakar

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.ext.junit.runners.AndroidJUnit4
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.feature.quiz.QuizPdf
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Fase 6: PDF hasil kuis A4 dua halaman untuk nama pendek dan panjang,
 * teruji visual lewat render halaman yang sama persis dengan isi PDF.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class QuizPdfTest {
    private val attempt = QuizAttempt(
        id = "cccccccc-cccc-cccc-cccc-cccccccccccc",
        correctCount = 11,
        wrongCount = 3,
        scorePercent = 78.57,
        category = "Baik",
        answers = List(14) { true },
        completedAt = "2026-12-12T03:00:00Z",
    )

    private val longName =
        "Siti Nurhaliza binti Muhammad Abdurrahman Al-Anshariyah Putri " +
            "Maharani Kusumawardhani Dewi Lestari Anggraini"

    @Test
    fun shortNameIsTwoPages() {
        val pages = QuizPdf.pages(attempt, "Siti Aminah", isFirstAttempt = true)
        assertEquals(2, pages.size)
    }

    @Test
    fun longNameIsTwoPagesAndNothingOverflows() {
        assertTrue(longName.length >= 100)
        val pages = QuizPdf.pages(attempt, longName, isFirstAttempt = false)
        assertEquals(2, pages.size)
        // Nama panjang utuh terbungkus, tidak terpotong.
        val allText = pages.flatten().joinToString(" ") { it.text }
        assertTrue(allText.contains("Anggraini"))
        assertTrue(allText.contains("Pernyataan 14"))
    }

    @Test
    fun singleVeryLongWordWraps() {
        val lines = QuizPdf.wrap("A".repeat(200), QuizPdf.Style.BODY_BOLD)
        assertTrue(lines.size > 1)
        assertEquals(200, lines.joinToString("").length)
    }

    @Test
    fun fileNameIsDeterministicWithoutParticipantName() {
        assertEquals(
            "PAKAR-Hasil-Kuis-2026-12-12-cccccccc.pdf",
            QuizPdf.fileName(attempt),
        )
        assertEquals(QuizPdf.fileName(attempt), QuizPdf.fileName(attempt))
    }

    @Test
    fun renderPagesForVisualCheck() {
        val pages = QuizPdf.pages(attempt, longName, isFirstAttempt = true)
        assertEquals(2, pages.size)
        val dir = File("screenshots").apply { mkdirs() }
        pages.forEachIndexed { index, lines ->
            val bitmap = Bitmap.createBitmap(
                QuizPdf.PAGE_WIDTH * 2, QuizPdf.PAGE_HEIGHT * 2, Bitmap.Config.ARGB_8888,
            )
            val canvas = Canvas(bitmap)
            canvas.scale(2f, 2f)
            QuizPdf.drawPage(canvas, lines, index + 1, pages.size)
            FileOutputStream(File(dir, "pdf-hasil-${index + 1}.png")).use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
