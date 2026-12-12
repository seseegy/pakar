package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Keputusan pemilik 2026-12-12: progres per bagian (14 bagian + kuis). */
class ProgresTest {

    private fun semuaBagian() = Materi.semua.flatMap { m -> m.bagian.indices.map { m.idBagian(it) } }.toSet()

    @Test
    fun semuaBagianMateriDanKuisDihitung() {
        val r = HitungProgres.hitung(emptySet(), kuisDikerjakan = false)
        assertEquals(17, r.jumlahBagian)
        assertEquals(16, r.bagian.count { it.modulId != null })
        assertEquals("Kuis", r.bagian.last().judul)
        assertEquals(0, r.jumlahSelesai)
        assertEquals(0, r.persen)
    }

    @Test
    fun persenKeseluruhanDanTiapBagian() {
        val r = HitungProgres.hitung(setOf("m1_p1", "m1_p2", "m1_p3"), kuisDikerjakan = true)
        assertEquals(4, r.jumlahSelesai)
        assertEquals(24, r.persen) // (4 × 100 + 8) ÷ 17 = 24
        assertEquals(listOf(100, 100, 100, 0), r.bagian.take(4).map { it.persen })
        assertEquals(100, r.bagian.last().persen)
    }

    @Test
    fun semuaSelesai() {
        val r = HitungProgres.hitung(semuaBagian(), kuisDikerjakan = true)
        assertEquals(17, r.jumlahSelesai)
        assertEquals(100, r.persen)
    }

    @Test
    fun setiapLangkahNaikSesuaiPembulatan() {
        val ids = semuaBagian().toList()
        val harapan = listOf(0, 6, 12, 18, 24, 29, 35, 41, 47, 53, 59, 65, 71, 76, 82, 88, 94, 100)
        assertEquals(harapan, (0..17).map { n ->
            HitungProgres.hitung(ids.take(if (n == 17) 16 else n).toSet(), kuisDikerjakan = n == 17).persen
        })
    }

    @Test
    fun waktuTerakhirDibacaIkutTerbawa() {
        val r = HitungProgres.hitung(
            setOf("m1_p1"),
            kuisDikerjakan = false,
            terakhirDibaca = mapOf("m1_p1" to 1_800_000_000_000, "m2_p1" to null),
        )
        assertEquals(1_800_000_000_000, r.bagian.first().terakhirDibaca)
        assertNull(r.bagian[4].terakhirDibaca)
    }
}
