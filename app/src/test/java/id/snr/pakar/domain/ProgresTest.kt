package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** plan.md 5.1: perhitungan 5 bagian (4 materi + kuis). */
class ProgresTest {

    @Test
    fun limaBagianSesuaiDokumen() {
        val r = HitungProgres.hitung(emptySet(), kuisDikerjakan = false)
        assertEquals(
            listOf("Kenali Kanker Payudara", "Kenali Kondisimu", "Perawatan dan Dukungan", "Gaya Hidup dan Kesejahteraan", "Kuis"),
            r.bagian.map { it.judul },
        )
        assertEquals(0, r.jumlahSelesai)
        assertEquals(0, r.persen)
        assertEquals(5, r.jumlahBagian)
    }

    @Test
    fun persenKeseluruhanDanTiapBagian() {
        val r = HitungProgres.hitung(setOf(1, 3), kuisDikerjakan = true)
        assertEquals(3, r.jumlahSelesai)
        assertEquals(60, r.persen)
        assertEquals(listOf(100, 0, 100, 0, 100), r.bagian.map { it.persen })
    }

    @Test
    fun semuaSelesai() {
        val r = HitungProgres.hitung(setOf(1, 2, 3, 4), kuisDikerjakan = true)
        assertEquals(5, r.jumlahSelesai)
        assertEquals(100, r.persen)
    }

    @Test
    fun setiapLangkahLimaBagian() {
        assertEquals(listOf(0, 20, 40, 60, 80, 100), (0..5).map { n ->
            HitungProgres.hitung((1..minOf(n, 4)).toSet(), kuisDikerjakan = n == 5).persen
        })
    }
}
