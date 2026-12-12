package id.snr.pakar.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.TimeZone

class FormattersTest {

    @Test
    fun bacaBerbagaiBentukWaktuSupabase() {
        val harapan = 1_800_000_000_000L // 2027-01-15T08:00:00Z
        assertEquals(harapan, Formatters.bacaIso("2027-01-15T08:00:00Z"))
        assertEquals(harapan, Formatters.bacaIso("2027-01-15T08:00:00+00:00"))
        assertEquals(harapan, Formatters.bacaIso("2027-01-15T08:00:00.654321+00:00"))
        assertEquals(harapan, Formatters.bacaIso("2027-01-15T15:00:00+07:00"))
        assertEquals(harapan, Formatters.bacaIso("2027-01-15 08:00:00+00"))
        assertNull(Formatters.bacaIso("bukan tanggal"))
        assertNull(Formatters.bacaIso(null))
    }

    @Test
    fun isoUtcBolakBalik() {
        assertEquals("2027-01-15T08:00:00Z", Formatters.isoUtc(1_800_000_000_000))
    }

    @Test
    fun tanggalJamWaktuIndonesiaBarat() {
        assertEquals("15 Jan 2027, 15.00", Formatters.tanggalJam(1_800_000_000_000, TimeZone.getTimeZone("Asia/Jakarta")))
    }
}
