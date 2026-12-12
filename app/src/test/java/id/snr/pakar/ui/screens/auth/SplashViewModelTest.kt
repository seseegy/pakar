package id.snr.pakar.ui.screens.auth

import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.ui.navigation.Route
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper
import java.io.IOException

/** plan.md 2.5: Splash mengarahkan sesuai status masuk dan peran. */
@RunWith(RobolectricTestRunner::class)
class SplashViewModelTest {

    private val sesiBerlaku = Sesi("akses", "segar", expiresAt = Long.MAX_VALUE / 2, userId = "u1", email = "siti@contoh.id")

    private fun vm(sesi: Sesi?, jawabProfil: String? = null, gagalJaringan: Boolean = false): SplashViewModel {
        val engine = MockEngine {
            if (gagalJaringan) throw IOException("tidak ada jaringan")
            respond(jawabProfil ?: "[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), engine)
        val repo = AuthRepository(AuthApi(http), RestApi(http), PenyimpananSesiMemori(sesi))
        return SplashViewModel(repo, jedaMinimum = 0)
    }

    private fun tunggu(selesai: () -> Boolean) {
        repeat(200) {
            ShadowLooper.idleMainLooper()
            if (selesai()) return
            Thread.sleep(10)
        }
    }

    private fun profil(role: String, panduan: Boolean) =
        """[{"id":"u1","full_name":"Siti","role":"$role","onboarding_completed":$panduan}]"""

    @Test
    fun tanpaSesiKeLogin() {
        val v = vm(sesi = null)
        tunggu { v.tujuan != null }
        assertEquals(Route.Login, v.tujuan)
    }

    @Test
    fun pasienBaruKePanduan() {
        val v = vm(sesiBerlaku, profil("patient", panduan = false))
        tunggu { v.tujuan != null }
        assertEquals(Route.Guide, v.tujuan)
    }

    @Test
    fun adminKeDashboard() {
        val v = vm(sesiBerlaku, profil("admin", panduan = false))
        tunggu { v.tujuan != null }
        assertEquals(Route.AdminDashboard, v.tujuan)
    }

    @Test
    fun tanpaKoneksiMenampilkanCobaLagi() {
        val v = vm(sesiBerlaku, gagalJaringan = true)
        tunggu { v.keadaan is KeadaanSplash.Galat }
        val k = v.keadaan
        assertTrue(k is KeadaanSplash.Galat && k.bisaCobaLagi)
        assertEquals(null, v.tujuan)
    }
}
