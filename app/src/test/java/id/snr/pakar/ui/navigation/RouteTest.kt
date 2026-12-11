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
        // plan.md bagian 4.6: 17 layar.
        assertEquals(17, Route.semua.size)
    }

    @Test
    fun bukaMengisiArgumen() {
        assertEquals("materials/3", Route.MaterialDetail.buka(3))
        assertEquals("admin/patients/abc", Route.AdminPatientDetail.buka("abc"))
    }
}
