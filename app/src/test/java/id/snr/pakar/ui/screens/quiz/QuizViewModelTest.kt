package id.snr.pakar.ui.screens.quiz

import androidx.lifecycle.SavedStateHandle
import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.domain.BankSoal
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper
import java.io.IOException

/** Kirim ulang setelah gagal memakai id pengerjaan yang sama (tidak tercatat dua kali). */
@RunWith(RobolectricTestRunner::class)
class QuizViewModelTest {

    private fun tunggu(selesai: () -> Boolean) {
        repeat(300) {
            ShadowLooper.idleMainLooper()
            if (selesai()) return
            Thread.sleep(10)
        }
    }

    @Test
    fun kirimUlangMemakaiIdSama() {
        val badanPost = mutableListOf<String>()
        var gagalkan = true
        var nomorId = 0
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { r ->
            if (r.method == HttpMethod.Get) return@MockEngine respond("[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
            badanPost += (r.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            if (gagalkan) throw IOException("putus")
            respond("", HttpStatusCode.Created)
        })
        val simpan = PenyimpananSesiMemori(Sesi("a", "r", Long.MAX_VALUE / 2, "u1", null))
        val rest = RestApi(http)
        val repo = LearningRepository(AuthRepository(AuthApi(http), rest, simpan), rest, idBaru = { "id-${++nomorId}" })
        val vm = QuizViewModel(repo, SavedStateHandle())

        BankSoal.semua.forEach { vm.jawab(it.nomor, true) }
        vm.kirim()
        tunggu { !vm.memuat && vm.galat != null }
        assertNotNull(vm.galat)
        assertFalse(vm.terkirim)

        gagalkan = false
        vm.kirim()
        tunggu { vm.terkirim }
        assertTrue(vm.terkirim)
        assertEquals(2, badanPost.size)
        assertTrue(badanPost.all { "\"id\":\"id-1\"" in it })

        vm.mulaiUlang()
        assertEquals(0, vm.jawaban.size)
    }

    /** Repository tiruan: GET mengembalikan daftar kosong, POST dicatat lalu diputus atau diterima. */
    private fun repoTiruan(badanPost: MutableList<String>, gagal: () -> Boolean): LearningRepository {
        var nomorId = 0
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci"), MockEngine { r ->
            if (r.method == HttpMethod.Get) return@MockEngine respond("[]", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
            badanPost += (r.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
            if (gagal()) throw IOException("putus")
            respond("", HttpStatusCode.Created)
        })
        val simpan = PenyimpananSesiMemori(Sesi("a", "r", Long.MAX_VALUE / 2, "u1", null))
        val rest = RestApi(http)
        return LearningRepository(AuthRepository(AuthApi(http), rest, simpan), rest, idBaru = { "id-${++nomorId}" })
    }

    /** Meniru Android memulihkan ViewModel dari Bundle setelah aplikasi ditutup sistem. */
    private fun dipulihkan(lama: SavedStateHandle): SavedStateHandle =
        SavedStateHandle(lama.keys().associateWith { lama.get<Any>(it) })

    @Test
    fun jawabanBertahanSaatAplikasiDitutupSistem() {
        val repo = repoTiruan(mutableListOf()) { true }
        val simpanan = SavedStateHandle()
        val vm = QuizViewModel(repo, simpanan)
        assertFalse(vm.adaJawabanBelumTerkirim)

        vm.jawab(1, true)
        vm.jawab(9, false)
        vm.jawab(14, true)
        assertTrue(vm.adaJawabanBelumTerkirim)

        val baru = QuizViewModel(repo, dipulihkan(simpanan))
        assertEquals(mapOf(1 to true, 9 to false, 14 to true), baru.jawaban.toMap())
        assertTrue(baru.adaJawabanBelumTerkirim)
    }

    @Test
    fun idPengerjaanBertahanSehinggaKirimUlangTidakGanda() {
        val badanPost = mutableListOf<String>()
        var gagalkan = true
        val repo = repoTiruan(badanPost) { gagalkan }
        val simpanan = SavedStateHandle()
        val vm = QuizViewModel(repo, simpanan)
        BankSoal.semua.forEach { vm.jawab(it.nomor, it.nomor % 2 == 0) }
        vm.kirim()
        tunggu { !vm.memuat && vm.galat != null }

        gagalkan = false
        val baru = QuizViewModel(repo, dipulihkan(simpanan))
        baru.kirim()
        tunggu { baru.terkirim }
        assertTrue(baru.terkirim)
        assertFalse("jawaban terkirim tidak perlu konfirmasi keluar", baru.adaJawabanBelumTerkirim)
        assertEquals(2, badanPost.size)
        assertTrue(badanPost.all { "\"id\":\"id-1\"" in it })
    }

    @Test
    fun mulaiUlangMengosongkanSimpanan() {
        val simpanan = SavedStateHandle()
        val vm = QuizViewModel(repoTiruan(mutableListOf()) { true }, simpanan)
        vm.jawab(3, false)
        vm.mulaiUlang()
        assertEquals(0, QuizViewModel(repoTiruan(mutableListOf()) { true }, dipulihkan(simpanan)).jawaban.size)
    }

    @Test
    fun soalKiniBertahanDanKosongPertamaBenar() {
        val simpanan = SavedStateHandle()
        val vm = QuizViewModel(repoTiruan(mutableListOf()) { true }, simpanan)
        vm.keSoal(13)
        assertEquals(13, vm.soalKini)
        vm.keSoal(99)
        assertEquals(13, vm.soalKini)
        assertEquals(13, QuizViewModel(repoTiruan(mutableListOf()) { true }, dipulihkan(simpanan)).soalKini)
        vm.mulaiUlang()
        assertEquals(0, vm.soalKini)
        assertEquals(1, nomorKosongPertama(emptyMap()))
        assertEquals(3, nomorKosongPertama(mapOf(1 to true, 2 to false, 4 to true)))
        assertEquals(null, nomorKosongPertama(BankSoal.semua.associate { it.nomor to true }))
        assertEquals("Benar", labelJawaban(true))
        assertEquals("Salah", labelJawaban(false))
    }

    @Test
    fun larikJawabanBolakBalik() {
        val j = mapOf(1 to true, 2 to false, 14 to false)
        assertEquals(j, QuizViewModel.bacaJawaban(QuizViewModel.tulisJawaban(j)))
        assertEquals(emptyMap<Int, Boolean>(), QuizViewModel.bacaJawaban(null))
        assertEquals("Kuis belum dikirim. Jika keluar sekarang, 3 jawaban yang sudah kamu pilih akan hilang.", teksTinggalkanKuis(3))
    }
}
