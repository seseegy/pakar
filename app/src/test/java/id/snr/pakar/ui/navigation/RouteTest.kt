package id.snr.pakar.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class RouteTest {

    @Test
    fun polaTidakAdaYangSama() {
        val pola = Route.semua.map { it.pola }
        assertEquals(pola.size, pola.toSet().size)
    }

    @Test
    fun semuaLayarDiPlanTerdaftar() {
        // plan.md bagian 4.6: 17 layar, ditambah Ubah nama dan Ganti kata sandi (keputusan pemilik).
        assertEquals(23, Route.semua.size) // + Persetujuan data pasien Google (revisi R4)
    }

    @Test
    fun bukaMengisiArgumen() {
        assertEquals("materials/3", Route.MaterialDetail.buka(3))
        assertEquals("materials/2/m2-sadari", Route.MaterialSection.buka(2, "m2-sadari"))
        assertEquals("admin/patients/abc", Route.AdminPatientDetail.buka("abc"))
    }
}

class TujuanSetelahMasukTest {
    private fun profil(peran: id.snr.pakar.data.model.Peran, panduan: Boolean) =
        id.snr.pakar.data.model.Profile("u1", "Siti", peran, panduan, "2027-01-15T08:00:00Z")

    @Test
    fun adminKeDashboard() {
        assertEquals(Route.AdminDashboard, Route.tujuanSetelahMasuk(profil(id.snr.pakar.data.model.Peran.ADMIN, false)))
    }

    @Test
    fun pasienBaruKePanduan() {
        assertEquals(Route.Guide, Route.tujuanSetelahMasuk(profil(id.snr.pakar.data.model.Peran.PASIEN, false)))
    }

    @Test
    fun pasienLamaKeBeranda() {
        assertEquals(Route.Home, Route.tujuanSetelahMasuk(profil(id.snr.pakar.data.model.Peran.PASIEN, true)))
    }
}

class ArahTabTest {
    @Test
    fun arahMengikutiUrutanTab() {
        assertEquals(true, arahTab(Route.Home.pola, Route.Quiz.pola))
        assertEquals(false, arahTab(Route.Profile.pola, Route.MaterialList.pola))
        assertEquals(null, arahTab(Route.Home.pola, Route.About.pola))
        assertEquals(null, arahTab(Route.Home.pola, Route.Home.pola))
        assertEquals(null, arahTab(null, Route.Home.pola))
    }
}
