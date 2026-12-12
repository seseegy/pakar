package id.snr.pakar.ui.screens.admin

import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.domain.Kategori
import org.junit.Assert.assertEquals
import org.junit.Test

class SaringPasienTest {

    private fun p(nama: String, kuis: Int, k: Kategori?) =
        AdminPatient(nama, nama, null, false, null, 0, kuis, null, k, null, null, null, null)

    private val daftar = listOf(
        p("Siti Aminah", 2, Kategori.BAIK),
        p("Rina", 0, null),
        p("Dewi Siti", 1, Kategori.KURANG),
        p("Ayu", 1, Kategori.CUKUP),
    )

    @Test
    fun cariNamaTanpaBedaHuruf() {
        assertEquals(listOf("Siti Aminah", "Dewi Siti"), saringPasien(daftar, "  sITi ", FilterPasien.SEMUA).map { it.nama })
    }

    @Test
    fun filterKategoriPertamaDanStatusKuis() {
        assertEquals(listOf("Rina"), saringPasien(daftar, "", FilterPasien.BELUM_KUIS).map { it.nama })
        assertEquals(listOf("Siti Aminah"), saringPasien(daftar, "", FilterPasien.BAIK).map { it.nama })
        assertEquals(listOf("Ayu"), saringPasien(daftar, "", FilterPasien.CUKUP).map { it.nama })
        assertEquals(listOf("Dewi Siti"), saringPasien(daftar, "", FilterPasien.KURANG).map { it.nama })
        assertEquals(listOf("Siti Aminah"), saringPasien(daftar, "", FilterPasien.MENGULANG).map { it.nama })
    }

    @Test
    fun cariDanFilterBersamaan() {
        assertEquals(emptyList<String>(), saringPasien(daftar, "siti", FilterPasien.CUKUP).map { it.nama })
    }
}
