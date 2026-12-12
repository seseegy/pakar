package id.snr.pakar.ui.auth

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Tautan pemulihan Supabase membawa token di fragmen (#...), bukan query biasa. */
@RunWith(RobolectricTestRunner::class)
class AuthDeepLinkTest {

    @Test
    fun membacaTokenDanTypeDariFragmen() {
        AuthDeepLink.bersihkan()
        AuthDeepLink.terima(
            Uri.parse("pakar://auth-callback#access_token=akses&refresh_token=segar&type=recovery"),
        )
        val t = AuthDeepLink.ambil()!!
        assertEquals("akses", t.accessToken)
        assertEquals("segar", t.refreshToken)
        assertEquals("recovery", t.type)
        assertNull(t.pesanGalat)
        AuthDeepLink.bersihkan()
    }

    @Test
    fun hostLainDiabaikan() {
        AuthDeepLink.bersihkan()
        AuthDeepLink.terima(Uri.parse("pakar://lain#access_token=akses&type=recovery"))
        assertNull(AuthDeepLink.ambil())
    }

    @Test
    fun galatDariSupabaseDibaca() {
        AuthDeepLink.bersihkan()
        AuthDeepLink.terima(
            Uri.parse("pakar://auth-callback#error=access_denied&error_description=Tautan%20kedaluwarsa"),
        )
        assertEquals("Tautan kedaluwarsa", AuthDeepLink.ambil()!!.pesanGalat)
        AuthDeepLink.bersihkan()
    }
}
