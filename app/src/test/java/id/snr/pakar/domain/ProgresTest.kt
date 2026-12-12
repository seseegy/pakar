package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Revisi R2: persen tiap materi dari bagian selesai (3/5/5/4), plus Kuis. */
class ProgresTest {

    private fun bagianModul(vararg modul: Int): Set<String> =
        Materi.semua.filter { it.id in modul }.flatMap { m -> m.bagian.map { it.id } }.toSet()

    @Test
    fun limaBarisSesuaiDokumen() {
        val r = HitungProgres.hitung(emptySet(), kuisDikerjakan = false)
        assertEquals(
            listOf("Kenali Kanker Payudara", "Kenali Kondisimu", "Perawatan dan Dukungan", "Gaya Hidup dan Kesejahteraan", "Kuis"),
            r.bagian.map { it.judul },
        )
        assertEquals(0, r.jumlahSelesai)
        assertEquals(0, r.persen)
        assertEquals(5, r.jumlahBagian)
        assertEquals(listOf(0, 0, 0, 0, 0), r.bagian.map { it.persen })
    }

    @Test
    fun persenTiapMateriDariBagian() {
        // Modul 1 tuntas (3/3), modul 2 dua dari lima bagian, kuis sudah.
        val r = HitungProgres.hitung(
            bagianModul(1) + setOf("m2-faktor-risiko", "m2-faktor-lain"),
            kuisDikerjakan = true,
        )
        assertEquals(listOf(100, 40, 0, 0, 100), r.bagian.map { it.persen })
        assertEquals(listOf(true, false, false, false, true), r.bagian.map { it.selesai })
        assertEquals(2, r.jumlahSelesai)
        assertEquals(40, r.persen)
    }

    @Test
    fun persenBagianDibulatkan() {
        // 1 dari 3 bagian = 33%, 2 dari 3 = 67%.
        assertEquals(33, HitungProgres.hitung(setOf("m1-apa-itu"), false).bagian[0].persen)
        assertEquals(67, HitungProgres.hitung(setOf("m1-apa-itu", "m1-gen-penyebab"), false).bagian[0].persen)
    }

    @Test
    fun semuaSelesai() {
        val r = HitungProgres.hitung(Materi.semuaBagianId.toSet(), kuisDikerjakan = true)
        assertEquals(5, r.jumlahSelesai)
        assertEquals(100, r.persen)
        assertEquals(listOf(100, 100, 100, 100, 100), r.bagian.map { it.persen })
    }
}
