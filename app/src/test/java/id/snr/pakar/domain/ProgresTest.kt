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
        assertEquals(18, r.jumlahBagian)
        assertEquals(17, r.bagian.count { it.modulId != null })
        assertEquals("Kuis", r.bagian.last().judul)
        assertEquals(0, r.jumlahSelesai)
        assertEquals(0, r.persen)
    }

    @Test
    fun persenKeseluruhanDanTiapBagian() {
        val r = HitungProgres.hitung(setOf("m1_p1", "m1_p2", "m1_p3"), kuisDikerjakan = true)
        assertEquals(4, r.jumlahSelesai)
        assertEquals(22, r.persen) // (4 × 100 + 9) ÷ 18 = 22
        assertEquals(listOf(100, 100, 100, 0), r.bagian.take(4).map { it.persen })
        assertEquals(100, r.bagian.last().persen)
    }

    @Test
    fun semuaSelesai() {
        val r = HitungProgres.hitung(semuaBagian(), kuisDikerjakan = true)
        assertEquals(18, r.jumlahSelesai)
        assertEquals(100, r.persen)
    }

    @Test
    fun setiapLangkahNaikSesuaiPembulatan() {
        val ids = semuaBagian().toList()
        val harapan = listOf(0, 6, 11, 17, 22, 28, 33, 39, 44, 50, 56, 61, 67, 72, 78, 83, 89, 94, 100)
        assertEquals(harapan, (0..18).map { n ->
            HitungProgres.hitung(ids.take(if (n == 18) 17 else n).toSet(), kuisDikerjakan = n == 18).persen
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
