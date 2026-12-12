package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Deep link reset kata sandi dari email (revisi R4). */
class TautanAuthTest {

    @Test
    fun tautanPemulihanSah() {
        val hasil = bacaTautanAuth(
            "pakar://reset-password#access_token=abc.def&expires_in=3600&refresh_token=xyz&type=recovery",
        )
        assertEquals(TautanAuth.Pemulihan("abc.def"), hasil)
    }

    @Test
    fun tautanKedaluwarsa() {
        assertEquals(
            TautanAuth.Kedaluwarsa,
            bacaTautanAuth("pakar://reset-password#error=access_denied&error_code=otp_expired"),
        )
        assertEquals(TautanAuth.Kedaluwarsa, bacaTautanAuth("pakar://reset-password"))
        assertEquals(
            TautanAuth.Kedaluwarsa,
            bacaTautanAuth("pakar://auth-callback#access_token=abc&type=signup"),
        )
    }

    @Test
    fun bukanTautanAuth() {
        assertEquals(TautanAuth.Bukan, bacaTautanAuth(null))
        assertEquals(TautanAuth.Bukan, bacaTautanAuth(""))
        assertEquals(TautanAuth.Bukan, bacaTautanAuth("https://contoh.id/reset-password#access_token=abc&type=recovery"))
        assertEquals(TautanAuth.Bukan, bacaTautanAuth("pakar://lain#access_token=abc&type=recovery"))
    }
}
