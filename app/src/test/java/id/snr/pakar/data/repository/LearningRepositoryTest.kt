package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** plan.md 3.5: tombol pada pop-up menambah baris learning_progress. Tanpa server sungguhan. */
class LearningRepositoryTest {

    private val dicatat = mutableListOf<HttpRequestData>()
    private fun badan(r: HttpRequestData) = (r.body as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString().orEmpty()

    private fun repo(jawab: (HttpRequestData) -> Pair<HttpStatusCode, String>): Pair<LearningRepository, PenyimpananSesiMemori> {
        val simpan = PenyimpananSesiMemori(Sesi("akses", "segar", expiresAt = Long.MAX_VALUE / 2, userId = "u1", email = null))
        val engine = MockEngine { r ->
            dicatat += r
            val (status, isi) = jawab(r)
            respond(isi, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), engine)
        val rest = RestApi(http)
        val auth = AuthRepository(AuthApi(http), rest, simpan)
        return LearningRepository(auth, rest) to simpan
    }

    @Test
    fun tandaiSelesaiMengirimUserIdModulIdDanSectionId() = runBlocking {
        val (r, _) = repo { HttpStatusCode.Created to "" }
        assertTrue(r.tandaiSelesai(2, "m2-sadari").isSuccess)
        val req = dicatat.single()
        assertEquals(HttpMethod.Post, req.method)
        assertEquals("/rest/v1/learning_progress", req.url.encodedPath)
        assertEquals("""{"user_id":"u1","module_id":2,"section_id":"m2-sadari"}""", badan(req))
        assertEquals("Bearer akses", req.headers[HttpHeaders.Authorization])
        assertEquals(setOf("m2-sadari"), r.selesai.value)
    }

    @Test
    fun barisSudahAdaDianggapBerhasil() = runBlocking {
        val (r, _) = repo { HttpStatusCode.Conflict to """{"code":"23505","message":"duplicate key"}""" }
        assertTrue(r.tandaiSelesai(1, "m1-apa-itu").isSuccess)
        assertEquals(setOf("m1-apa-itu"), r.selesai.value)
    }

    @Test
    fun gagalJaringanTidakMenandai() = runBlocking {
        val (r, _) = repo { throw java.io.IOException("tidak ada jaringan") }
        assertTrue(r.tandaiSelesai(3, "m3-komunikasi").exceptionOrNull() is GalatAkun.TanpaKoneksi)
        assertEquals(null, r.selesai.value)
    }

    @Test
    fun muatMembacaBagianSelesaiMilikSendiri() = runBlocking {
        val (r, _) = repo { HttpStatusCode.OK to """[{"module_id":1,"section_id":"m1-apa-itu"},{"module_id":3,"section_id":"m3-komunikasi"}]""" }
        assertEquals(setOf("m1-apa-itu", "m3-komunikasi"), r.muat().getOrThrow())
        assertEquals("user_id=eq.u1&select=module_id%2Csection_id%2Ccompleted_at&order=module_id.asc", dicatat.single().url.encodedQuery)
    }

    @Test
    fun panduanSelesaiHanyaMengubahKolomPanduan() = runBlocking {
        val (r, simpan) = repo { HttpStatusCode.NoContent to "" }
        val auth = AuthRepository(
            AuthApi(buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { error("tak dipakai") })),
            RestApi(buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { req ->
                dicatat += req
                respond("", HttpStatusCode.NoContent)
            })),
            simpan,
        )
        assertTrue(auth.selesaikanPanduan().isSuccess)
        val req = dicatat.last()
        assertEquals(HttpMethod.Patch, req.method)
        assertEquals("id=eq.u1", req.url.encodedQuery)
        assertEquals("""{"onboarding_completed":true}""", badan(req))
        assertTrue(simpan.ambil()!!.onboardingCompleted)
        r.bersihkan()
    }
}
