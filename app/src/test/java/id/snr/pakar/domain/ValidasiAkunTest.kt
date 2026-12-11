package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidasiAkunTest {

    @Test
    fun nama() {
        assertNotNull(ValidasiAkun.nama("   "))
        assertNull(ValidasiAkun.nama("Siti Aminah"))
        assertNull(ValidasiAkun.nama("a".repeat(80)))
        assertNotNull(ValidasiAkun.nama("a".repeat(81)))
    }

    @Test
    fun email() {
        assertNotNull(ValidasiAkun.email(""))
        assertNotNull(ValidasiAkun.email("siti"))
        assertNotNull(ValidasiAkun.email("siti@contoh"))
        assertNotNull(ValidasiAkun.email("si ti@contoh.id"))
        assertNull(ValidasiAkun.email("siti@contoh.id"))
        assertNull(ValidasiAkun.email("  siti.aminah@mail.co.id  "))
    }

    @Test
    fun kataSandiMinimalEnam() {
        assertEquals("Kata sandi wajib diisi.", ValidasiAkun.kataSandi(""))
        assertNotNull(ValidasiAkun.kataSandi("12345"))
        assertNull(ValidasiAkun.kataSandi("123456"))
    }
}
