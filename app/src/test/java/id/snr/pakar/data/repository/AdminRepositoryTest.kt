package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.domain.Kategori
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** plan.md 6.1: membaca tiga view admin dan detail pasien. Tanpa server sungguhan. */
class AdminRepositoryTest {

    private val dicatat = mutableListOf<HttpRequestData>()

    private fun repo(jawab: (String) -> String): AdminRepository {
        val simpan = PenyimpananSesiMemori(Sesi("akses", "segar", Long.MAX_VALUE / 2, "admin1", null))
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { r ->
            dicatat += r
            respond(jawab(r.url.encodedPath), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        })
        val rest = RestApi(http)
        return AdminRepository(AuthRepository(AuthApi(http), rest, simpan), rest)
    }

    @Test
    fun dashboardMembacaTigaView() = runBlocking {
        val r = repo { jalur ->
            when (jalur) {
                "/rest/v1/admin_overview" -> """[{"total_patients":3,"patients_with_quiz":2,"patients_repeated":1,
                    "average_first_score":53.5,"first_baik":0,"first_cukup":1,"first_kurang":1}]"""
                "/rest/v1/admin_module_progress" -> """[{"module_id":1,"patients_completed":2,"total_patients":3},
                    {"module_id":2,"patients_completed":1,"total_patients":3}]"""
                "/rest/v1/admin_patients" -> """[
                    {"id":"p1","full_name":"Siti","registered_at":"2027-01-15T08:00:00+00:00","onboarding_completed":true,
                     "consent_given_at":"2027-01-15T08:00:00+00:00","consent_version":1,"auth_provider":"google",
                     "sections_completed":9,"modules_completed":2,"quiz_attempt_count":2,
                     "first_score":57,"first_category":"Cukup","first_quiz_at":"2027-01-15T09:00:00+00:00",
                     "latest_score":79,"latest_category":"Baik","latest_quiz_at":"2027-01-16T09:00:00+00:00"},
                    {"id":"p2","full_name":"Rina","registered_at":"2027-01-14T08:00:00+00:00","onboarding_completed":false,
                     "consent_given_at":null,"modules_completed":0,"quiz_attempt_count":0,"first_score":null,
                     "first_category":null,"first_quiz_at":null,"latest_score":null,"latest_category":null,"latest_quiz_at":null}]"""
                else -> error("tak terduga $jalur")
            }
        }
        val d = r.muatDashboard().getOrThrow()
        assertEquals(3, d.ringkasan.totalPasien)
        assertEquals(53.5, d.ringkasan.rataRataSkorPertama!!, 0.0001)
        assertEquals(listOf(2, 1), d.modul.map { it.selesai })
        assertEquals(Kategori.CUKUP, d.pasien[0].kategoriPertama)
        assertEquals(1_800_000_000_000, d.pasien[0].terdaftar)
        assertEquals("google", d.pasien[0].caraMasuk)
        assertEquals("Google", d.pasien[0].labelCaraMasuk)
        assertEquals(9, d.pasien[0].bagianSelesai)
        assertEquals(1, d.pasien[0].versiPersetujuan)
        assertEquals("email", d.pasien[1].caraMasuk)
        assertNull(d.pasien[1].skorPertama)
        assertNull(d.pasien[1].setujuPada)
        assertTrue(dicatat.all { it.headers[HttpHeaders.Authorization] == "Bearer akses" })
    }

    @Test
    fun dashboardKosongUntukProjectBaru() = runBlocking {
        val r = repo { "[]" }
        val d = r.muatDashboard().getOrThrow()
        assertEquals(0, d.ringkasan.totalPasien)
        assertNull(d.ringkasan.rataRataSkorPertama)
        assertTrue(d.pasien.isEmpty())
    }

    @Test
    fun detailPasienDenganKuisUrutPertamaDulu() = runBlocking {
        val r = repo { jalur ->
            when (jalur) {
                "/rest/v1/admin_patients" -> """[{"id":"p1","full_name":"Siti","modules_completed":1,"quiz_attempt_count":1}]"""
                "/rest/v1/learning_progress" -> """[{"module_id":1,"section_id":"m1-apa-itu","completed_at":"2027-01-15T07:00:00+00:00"},{"module_id":1,"section_id":"m1-mengapa-penting","completed_at":"2027-01-15T07:20:00+00:00"},{"module_id":1,"section_id":"m1-proses-terjadinya","completed_at":"2027-01-15T07:40:00+00:00"},{"module_id":1,"section_id":"m1-kualitas-hidup","completed_at":"2027-01-15T08:00:00+00:00"},{"module_id":2,"section_id":"m2-faktor-risiko","completed_at":"2027-01-15T08:30:00+00:00"}]"""
                "/rest/v1/quiz_attempts" -> """[{"id":"q1","correct_count":7,"wrong_count":7,"score_percent":50,"category":"Kurang",
                    "completed_at":"2027-01-15T09:00:00+00:00","answers":[{"item":1,"answer":"Benar","correct":true}]}]"""
                else -> error("tak terduga $jalur")
            }
        }
        val d = r.muatDetail("p1").getOrThrow()
        assertEquals("Siti", d.pasien.nama)
        assertEquals(setOf(1), d.modul.keys)
        assertEquals(
            setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup", "m2-faktor-risiko"),
            d.bagian.keys,
        )
        assertEquals(Kategori.KURANG, d.kuis.single().nilai.kategori)
        assertEquals(mapOf(1 to true), d.kuis.single().jawaban)
        val kuis = dicatat.first { it.url.encodedPath == "/rest/v1/quiz_attempts" }
        assertTrue(kuis.url.encodedQuery.contains("order=completed_at.asc%2Ccreated_at.asc"))
    }

    @Test
    fun akunBukanAdminMendapatPesanJelas() = runBlocking {
        // RLS: untuk pasien, view admin kosong sehingga pasien lain tidak terlihat.
        val r = repo { "[]" }
        val galat = r.muatDetail("p-lain").exceptionOrNull() as GalatAkun
        assertEquals("Data pasien tidak ditemukan atau akun ini bukan admin.", galat.pesan)
    }
}
