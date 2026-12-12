package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.math.roundToInt

/** plan.md 4.2: 0 benar, 11 (79, Baik), 8 (57, Cukup), 7 (50, Kurang), batas 56/76, semua 0–14. */
class SkorKuisTest {

    @Test
    fun nolBenar() {
        assertEquals(0, SkorKuis.skor(0))
        assertEquals(Kategori.KURANG, SkorKuis.kategori(0))
    }

    @Test
    fun sebelasBenarBaik() {
        assertEquals(79, SkorKuis.skor(11))
        assertEquals(Kategori.BAIK, SkorKuis.kategori(79))
    }

    @Test
    fun delapanBenarCukup() {
        assertEquals(57, SkorKuis.skor(8))
        assertEquals(Kategori.CUKUP, SkorKuis.kategori(57))
    }

    @Test
    fun tujuhBenarKurang() {
        assertEquals(50, SkorKuis.skor(7))
        assertEquals(Kategori.KURANG, SkorKuis.kategori(50))
    }

    @Test
    fun batasKategori() {
        assertEquals(Kategori.KURANG, SkorKuis.kategori(55))
        assertEquals(Kategori.CUKUP, SkorKuis.kategori(56))
        assertEquals(Kategori.CUKUP, SkorKuis.kategori(75))
        assertEquals(Kategori.BAIK, SkorKuis.kategori(76))
        assertEquals(Kategori.BAIK, SkorKuis.kategori(100))
    }

    @Test
    fun semuaNilaiNolSampaiEmpatBelasSamaDenganRumusDatabase() {
        val harapan = listOf(0, 7, 14, 21, 29, 36, 43, 50, 57, 64, 71, 79, 86, 93, 100)
        for (benar in 0..14) {
            val skor = SkorKuis.skor(benar)
            // Postgres: round(correct_count * 100.0 / 14)::int (pembulatan setengah ke atas).
            assertEquals("benar=$benar", (benar * 100.0 / 14).roundToInt(), skor)
            assertEquals("benar=$benar", harapan[benar], skor)
            val kategori = SkorKuis.kategori(skor)
            val harapanKategori = when {
                skor >= 76 -> Kategori.BAIK
                skor in 56..75 -> Kategori.CUKUP
                else -> Kategori.KURANG
            }
            assertEquals("benar=$benar", harapanKategori, kategori)
        }
    }

    @Test
    fun menilaiJawabanMemakaiKunci() {
        val semuaSesuaiKunci = BankSoal.semua.associate { it.nomor to it.kunciBenar }
        assertEquals(NilaiKuis(14, 0, 100, Kategori.BAIK), SkorKuis.nilai(semuaSesuaiKunci))

        val semuaBenar = BankSoal.semua.associate { it.nomor to true }
        // Item 2, 9, 12 berkunci Salah → 11 benar.
        assertEquals(NilaiKuis(11, 3, 79, Kategori.BAIK), SkorKuis.nilai(semuaBenar))

        val semuaSalah = BankSoal.semua.associate { it.nomor to false }
        assertEquals(NilaiKuis(3, 11, 21, Kategori.KURANG), SkorKuis.nilai(semuaSalah))
    }

    @Test
    fun jawabanTidakLengkapDitolak() {
        assertThrows(IllegalArgumentException::class.java) { SkorKuis.nilai(mapOf(1 to true)) }
        assertThrows(IllegalArgumentException::class.java) { SkorKuis.skor(15) }
    }
}
