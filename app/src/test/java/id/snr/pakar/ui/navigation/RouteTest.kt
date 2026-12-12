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
        // 17 layar plan + Ubah nama, Ganti kata sandi, Persetujuan Google,
        // Kata sandi baru, dan dua layar materi per bagian.
        assertEquals(22, Route.semua.size)
    }

    @Test
    fun bukaMengisiArgumen() {
        assertEquals("materials/3/overview", Route.MaterialOverview.buka(3))
        assertEquals("materials/3/section/1", Route.MaterialSection.buka(3, 1))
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
