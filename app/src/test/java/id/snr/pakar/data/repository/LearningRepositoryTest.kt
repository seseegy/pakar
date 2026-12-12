package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.SupabaseJson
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
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** plan.md 3.5 + revisi 2026-12-12: progres per bagian, bukan per modul. */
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
        return LearningRepository(auth, rest, jamMillis = { 1_800_000_000_000 }) to simpan
    }

    private fun baris(modul: Int, bagian: String, selesai: String? = "2027-01-15T08:00:00Z") =
        """{"module_id":$modul,"section_id":"$bagian","completed_at":${if (selesai == null) "null" else "\"$selesai\""},"last_read_at":"2027-01-15T08:00:00Z"}"""

    @Test
    fun tandaiSelesaiMemperbaruiBarisYangSudahAda() = runBlocking {
        val (r, _) = repo { HttpStatusCode.Created to "[${baris(2, "m2_p1")}]" }
        assertTrue(r.tandaiSelesai(2, "m2_p1").isSuccess)
        val req = dicatat.single()
        assertEquals(HttpMethod.Patch, req.method)
        assertEquals("/rest/v1/learning_progress", req.url.encodedPath)
        assertTrue(req.url.encodedQuery.contains("user_id=eq.u1"))
        assertTrue(req.url.encodedQuery.contains("module_id=eq.2"))
        assertTrue(req.url.encodedQuery.contains("section_id=eq.m2_p1"))
        val json = SupabaseJson.parseToJsonElement(badan(req)) as JsonObject
        assertEquals("2027-01-15T08:00:00Z", json["completed_at"]!!.jsonPrimitive.content)
        assertEquals("Bearer akses", req.headers[HttpHeaders.Authorization])
        assertNotNull(r.bagian.value?.get("m2_p1")?.selesaiPada)
        // Modul 2 punya 4 bagian; satu bagian belum menuntaskan modul.
        assertFalse(r.selesai.value.orEmpty().contains(2))
    }

    @Test
    fun tandaiSelesaiMembuatBarisBaruBilaBelumAda() = runBlocking {
        val (r, _) = repo { req ->
            if (req.method == HttpMethod.Patch) HttpStatusCode.OK to "[]"
            else HttpStatusCode.Created to "[${baris(3, "m3_p1")}]"
        }
        assertTrue(r.tandaiSelesai(3, "m3_p1").isSuccess)
        assertEquals(2, dicatat.size)
        assertEquals(HttpMethod.Patch, dicatat[0].method)
        assertEquals(HttpMethod.Post, dicatat[1].method)
        val json = SupabaseJson.parseToJsonElement(badan(dicatat[1])) as JsonObject
        assertEquals("u1", json["user_id"]!!.jsonPrimitive.content)
        assertEquals("3", json["module_id"]!!.jsonPrimitive.content)
        assertEquals("m3_p1", json["section_id"]!!.jsonPrimitive.content)
    }

    @Test
    fun tandaiDibacaTidakMengisiCompletedAt() = runBlocking {
        val (r, _) = repo { HttpStatusCode.Created to "[${baris(3, "m3_p1", selesai = null)}]" }
        assertTrue(r.tandaiDibaca(3, "m3_p1").isSuccess)
        val json = SupabaseJson.parseToJsonElement(badan(dicatat.single())) as JsonObject
        assertNull(json["completed_at"])
        assertNotNull(r.bagian.value?.get("m3_p1")?.terakhirDibaca)
        assertNull(r.bagian.value?.get("m3_p1")?.selesaiPada)
    }

    @Test
    fun modulSelesaiBilaSemuaBagianSelesai() = runBlocking {
        val semua = listOf(baris(1, "m1_p1"), baris(1, "m1_p2"), baris(1, "m1_p3"), baris(1, "m1_p4")).joinToString(",")
        val (r, _) = repo { HttpStatusCode.OK to "[$semua]" }
        assertEquals(setOf(1), r.muat().getOrThrow())
        assertEquals(setOf(1), r.selesai.value)
    }

    @Test
    fun barisSudahAdaDianggapBerhasil() = runBlocking {
        val (r, _) = repo { req ->
            when {
                req.method == HttpMethod.Patch && dicatat.size == 1 -> HttpStatusCode.OK to "[]"
                req.method == HttpMethod.Post -> HttpStatusCode.Conflict to """{"code":"23505","message":"duplicate key"}"""
                else -> HttpStatusCode.OK to "[${baris(1, "m1_p1")}]"
            }
        }
        assertTrue(r.tandaiSelesai(1, "m1_p1").isSuccess)
        assertNotNull(r.bagian.value?.get("m1_p1")?.selesaiPada)
    }

    @Test
    fun gagalJaringanTidakMenandai() = runBlocking {
        val (r, _) = repo { throw java.io.IOException("tidak ada jaringan") }
        assertTrue(r.tandaiSelesai(3, "m3_p1").exceptionOrNull() is GalatAkun.TanpaKoneksi)
        assertNull(r.bagian.value)
    }

    @Test
    fun muatMembacaSeluruhBagianMilikSendiri() = runBlocking {
        val isi = listOf(baris(1, "m1_p1"), baris(1, "m1_p2"), baris(1, "m1_p3"), baris(1, "m1_p4"), baris(3, "m3_p1")).joinToString(",")
        val (r, _) = repo { HttpStatusCode.OK to "[$isi]" }
        assertEquals(setOf(1), r.muat().getOrThrow())
        assertEquals(5, r.bagian.value!!.size)
        assertEquals(
            "user_id=eq.u1&select=module_id%2Csection_id%2Ccompleted_at%2Clast_read_at&order=module_id.asc%2Csection_id.asc",
            dicatat.single().url.encodedQuery,
        )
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
