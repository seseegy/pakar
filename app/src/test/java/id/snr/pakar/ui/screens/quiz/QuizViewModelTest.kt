package id.snr.pakar.ui.screens.quiz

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
        val vm = QuizViewModel(repo)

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
}
