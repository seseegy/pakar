package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.SupabaseJson
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** plan.md 4.4: kirim hasil kuis dan baca riwayat. Tanpa server sungguhan. */
class KuisRepositoryTest {

    private val dicatat = mutableListOf<HttpRequestData>()
    private fun badan(r: HttpRequestData) = (r.body as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString().orEmpty()

    private fun repo(jawab: (HttpRequestData) -> Pair<HttpStatusCode, String>): LearningRepository {
        val simpan = PenyimpananSesiMemori(Sesi("akses", "segar", expiresAt = Long.MAX_VALUE / 2, userId = "u1", email = null))
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { r ->
            dicatat += r
            val (status, isi) = jawab(r)
            respond(isi, status, headersOf(HttpHeaders.ContentType, "application/json"))
        })
        val rest = RestApi(http)
        return LearningRepository(
            AuthRepository(AuthApi(http), rest, simpan),
            rest,
            jamMillis = { 1_800_000_000_000 },
            idBaru = { "00000000-0000-4000-8000-000000000001" },
        )
    }

    /** Semua dijawab "Benar": 11 benar (item 2, 9, 12 berkunci Salah). */
    private val semuaBenar = BankSoal.semua.associate { it.nomor to true }

    @Test
    fun kirimKuisMengirimBarisYangLolosPemeriksaanDatabase() = runBlocking {
        val r = repo { HttpStatusCode.Created to "" }
        val hasil = r.kirimKuis(r.idPengerjaanBaru(), semuaBenar).getOrThrow()
        assertEquals(79, hasil.nilai.skor)
        assertEquals(Kategori.BAIK, hasil.nilai.kategori)

        val req = dicatat.single()
        assertEquals("/rest/v1/quiz_attempts", req.url.encodedPath)
        val json = SupabaseJson.parseToJsonElement(badan(req)) as JsonObject
        assertEquals("00000000-0000-4000-8000-000000000001", json["id"]!!.jsonPrimitive.content)
        assertEquals("u1", json["user_id"]!!.jsonPrimitive.content)
        assertEquals("00000000-0000-4000-8000-000000000001", json["client_attempt_id"]!!.jsonPrimitive.content)
        val benar = json["correct_count"]!!.jsonPrimitive.content.toInt()
        val salah = json["wrong_count"]!!.jsonPrimitive.content.toInt()
        assertEquals(11, benar)
        assertEquals(14, benar + salah)
        // Sama dengan check di migration: round(correct_count * 100.0 / 14).
        assertEquals(Math.round(benar * 100.0 / 14).toInt(), json["score_percent"]!!.jsonPrimitive.content.toInt())
        assertEquals("Baik", json["category"]!!.jsonPrimitive.content)
        assertEquals("2027-01-15T08:00:00Z", json["completed_at"]!!.jsonPrimitive.content)

        val jawaban = json["answers"]!!.jsonArray
        assertEquals(14, jawaban.size)
        val item2 = jawaban[1].jsonObject
        assertEquals(2, item2["item"]!!.jsonPrimitive.content.toInt())
        assertEquals("Benar", item2["answer"]!!.jsonPrimitive.content)
        assertEquals("false", item2["correct"]!!.jsonPrimitive.content)
        assertEquals(r.hasilTerakhir.value, hasil)
    }

    @Test
    fun kirimUlangDenganIdSamaDanSudahTersimpanDianggapBerhasil() = runBlocking {
        val r = repo { HttpStatusCode.Conflict to """{"code":"23505","message":"duplicate key"}""" }
        assertTrue(r.kirimKuis("id-sama", semuaBenar).isSuccess)
    }

    @Test
    fun jawabanBelumLengkapTidakDikirim() = runBlocking {
        val r = repo { error("tidak boleh dipanggil") }
        assertTrue(r.kirimKuis("x", mapOf(1 to true)).isFailure)
        assertTrue(dicatat.isEmpty())
    }

    @Test
    fun riwayatTerbacaTerbaruDulu() = runBlocking {
        val r = repo {
            HttpStatusCode.OK to """[
              {"id":"b","correct_count":8,"wrong_count":6,"score_percent":57,"category":"Cukup","completed_at":"2027-01-16T08:00:00.123456+00:00","answers":[]},
              {"id":"a","correct_count":7,"wrong_count":7,"score_percent":50,"category":"Kurang","completed_at":"2027-01-15T08:00:00+00:00","answers":[{"item":1,"answer":"Salah","correct":false}]}
            ]"""
        }
        val daftar = r.riwayatKuis().getOrThrow()
        assertEquals(listOf("b", "a"), daftar.map { it.id })
        assertEquals(Kategori.CUKUP, daftar[0].nilai.kategori)
        assertEquals(1_800_086_400_000, daftar[0].selesaiPada)
        assertEquals(mapOf(1 to false), daftar[1].jawaban)
        assertEquals("user_id=eq.u1&select=id%2Ccorrect_count%2Cwrong_count%2Cscore_percent%2Ccategory%2Ccompleted_at%2Canswers&order=completed_at.desc", dicatat.single().url.encodedQuery)
    }
}
