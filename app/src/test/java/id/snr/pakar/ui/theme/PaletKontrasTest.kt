package id.snr.pakar.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/** Aturan plan.md bagian 4.1: kontras teks minimal 4,5:1 terhadap latarnya. */
class PaletKontrasTest {

    private fun kanal(c: Float): Double =
        if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)

    private fun luminans(warna: Color): Double =
        0.2126 * kanal(warna.red) + 0.7152 * kanal(warna.green) + 0.0722 * kanal(warna.blue)

    private fun kontras(a: Color, b: Color): Double {
        val la = luminans(a)
        val lb = luminans(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private fun cek(teks: Color, latar: Color, nama: String) {
        val rasio = kontras(teks, latar)
        assertTrue("$nama: kontras ${"%.2f".format(rasio)} < 4,5", rasio >= 4.5)
    }

    @Test
    fun teksUtamaDanSekunderCukupKontras() {
        cek(CokelatTua, KremHangat, "teks utama di latar")
        cek(CokelatTua, PutihKrem, "teks utama di kartu")
        cek(AbuHangat, KremHangat, "teks sekunder di latar")
        cek(AbuHangat, PutihKrem, "teks sekunder di kartu")
    }

    @Test
    fun warnaAnggurCukupKontras() {
        cek(Putih, Anggur, "teks putih di tombol anggur")
        cek(Anggur, KremHangat, "judul anggur di latar")
        cek(Anggur, PutihKrem, "judul anggur di kartu")
        cek(AnggurTua, MerahMudaLembut, "anggur tua di merah muda")
    }
}
