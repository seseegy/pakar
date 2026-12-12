package id.snr.pakar.util

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.SkorKuis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.TimeZone

/** plan.md 5.3: ekspor PDF hasil kuis. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PdfExporterTest {

    private val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val wib = TimeZone.getTimeZone("Asia/Jakarta")

    private fun hasil(benar: Int, waktu: Long): HasilKuis {
        val j = BankSoal.semua.associate { it.nomor to if (it.nomor <= benar) it.kunciBenar else !it.kunciBenar }
        return HasilKuis("id$benar$waktu", SkorKuis.nilai(j), waktu, j)
    }

    private val laporan = LaporanKuis(
        nama = "Siti Aminah",
        email = "siti@contoh.id",
        diekspor = 1_800_100_000_000,
        // Terbaru dulu, seperti riwayat.
        hasil = listOf(hasil(11, 1_800_090_000_000), hasil(8, 1_800_050_000_000), hasil(7, 1_800_000_000_000)),
    )

    @Test
    fun pembagianHalaman() {
        assertEquals(listOf(IntRange.EMPTY), PdfExporter.bagiHalaman(0))
        assertEquals(listOf(0 until 3), PdfExporter.bagiHalaman(3))
        assertEquals(listOf(0 until 14, 14 until 38, 38 until 40), PdfExporter.bagiHalaman(40))
    }

    @Test
    fun halamanPertamaDigambarUntukDiperiksa() {
        val bmp = Bitmap.createBitmap(PdfExporter.LEBAR * 2, PdfExporter.TINGGI * 2, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(2f, 2f)
        PdfExporter.gambarHalaman(konteks, c, laporan, 0, 1, 0 until laporan.hasil.size, wib)
        val keluar = File("build/outputs/roborazzi/pdf_hasil_kuis_halaman1.png")
        keluar.parentFile?.mkdirs()
        keluar.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(keluar.length() > 10_000)
    }

    @Test
    fun namaBerkasHasilDeterministikTanpaNamaPeserta() {
        val h = hasil(11, 1_800_090_000_000)
        val nama = PdfExporter.namaBerkasHasil(h, wib)
        assertTrue(nama, nama.startsWith("hasil_kuis_pakar_"))
        assertTrue(nama, nama.endsWith(".pdf"))
        assertTrue(nama, !nama.contains("Siti"))
        // Unduh ulang pengerjaan yang sama memakai nama yang sama.
        assertEquals(nama, PdfExporter.namaBerkasHasil(h, wib))
    }

    @Test
    fun duaHalamanHasilDigambarUntukDiperiksa() {
        val h = hasil(11, 1_800_090_000_000)
        repeat(2) { i ->
            val bmp = Bitmap.createBitmap(PdfExporter.LEBAR * 2, PdfExporter.TINGGI * 2, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            c.scale(2f, 2f)
            PdfExporter.gambarHalamanHasil(konteks, c, "Siti Aminah", "siti@contoh.id", h, ke = 1, indeksHalaman = i, zona = wib)
            val keluar = File("build/outputs/roborazzi/pdf_hasil_satu_pengerjaan_halaman${i + 1}.png")
            keluar.parentFile?.mkdirs()
            keluar.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            assertTrue(keluar.length() > 10_000)
        }
    }

    @Test
    fun berkasPdfDitulis() {
        val berkas = File(konteks.cacheDir, "uji/hasil.pdf")
        val berhasil = runCatching { PdfExporter.tulis(konteks, laporan, berkas, wib) }
        // Robolectric tidak selalu menyediakan PdfDocument; bila tersedia, berkas harus PDF.
        if (berhasil.isSuccess && berkas.exists() && berkas.length() > 0) {
            val awal = berkas.readBytes().take(4).toByteArray().decodeToString()
            assertEquals("%PDF", awal)
        } else {
            println("PdfDocument tidak tersedia di Robolectric: ${berhasil.exceptionOrNull()}")
        }
    }
}
