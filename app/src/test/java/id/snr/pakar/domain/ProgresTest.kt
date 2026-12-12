package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Revisi R2: persen tiap materi dari bagian selesai (4/5/5/4), plus Kuis. */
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
        // Modul 1 tuntas (4/4), modul 2 dua dari lima bagian, kuis sudah.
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
        // 1 dari 4 bagian = 25%, 3 dari 4 = 75%; modul 2: 1 dari 5 = 20%.
        assertEquals(25, HitungProgres.hitung(setOf("m1-apa-itu"), false).bagian[0].persen)
        assertEquals(75, HitungProgres.hitung(
            setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya"), false).bagian[0].persen)
        assertEquals(20, HitungProgres.hitung(setOf("m2-faktor-risiko"), false).bagian[1].persen)
    }

    @Test
    fun riwayatStatusDanTanggalTerakhirDibaca() {
        // Modul 1 tuntas, modul 2 sedang dibaca, kuis sudah dikerjakan.
        val r = HitungProgres.hitung(
            bagianSelesai = bagianModul(1) + setOf("m2-faktor-risiko", "m2-tanda-gejala"),
            kuisDikerjakan = true,
            waktuSelesaiBagian = mapOf(
                "m1-apa-itu" to 1_000L,
                "m1-mengapa-penting" to 2_000L,
                "m1-proses-terjadinya" to 3_000L,
                "m1-kualitas-hidup" to 4_000L,
                "m2-faktor-risiko" to 5_000L,
                "m2-tanda-gejala" to null,
            ),
            kuisTerakhir = 9_000L,
        )
        assertEquals(4, r.bagian[0].jumlahSelesai)
        assertEquals(4, r.bagian[0].jumlahTotal)
        assertEquals(4_000L, r.bagian[0].terakhirDibaca)
        assertEquals(2, r.bagian[1].jumlahSelesai)
        assertEquals(5, r.bagian[1].jumlahTotal)
        // Waktu yang tidak terbaca (null) tidak menutupi waktu yang terbaca.
        assertEquals(5_000L, r.bagian[1].terakhirDibaca)
        assertEquals(0, r.bagian[2].jumlahSelesai)
        assertEquals(null, r.bagian[2].terakhirDibaca)
        assertEquals(9_000L, r.bagian[4].terakhirDibaca)
    }

    @Test
    fun semuaSelesai() {
        val r = HitungProgres.hitung(Materi.semuaBagianId.toSet(), kuisDikerjakan = true)
        assertEquals(5, r.jumlahSelesai)
        assertEquals(100, r.persen)
        assertEquals(listOf(100, 100, 100, 100, 100), r.bagian.map { it.persen })
    }
}
