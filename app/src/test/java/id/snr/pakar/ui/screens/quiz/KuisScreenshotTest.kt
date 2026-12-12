package id.snr.pakar.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.components.LembarKonfirmasiKonten
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PilTekanLagi
import id.snr.pakar.ui.components.TinggiNavigasiBawah
import id.snr.pakar.ui.screens.home.HomeKonten
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PutihKrem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.SkorKuis
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tangkapan layar Tahap 4 (plan.md 4.10). Hasil: berkas PNG di app/build/outputs/roborazzi/ */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class KuisScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ambil(nama: String, skalaFont: Float = 1f, isi: @Composable () -> Unit) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PAKARTheme(kurangiGerak = false) {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = skalaFont)) { isi() }
            }
        }
        composeRule.mainClock.advanceTimeBy(2_500)
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$nama.png")
    }

    private fun jawabanSebagian() = BankSoal.semua.take(5).associate { it.nomor to (it.nomor % 2 == 0) }
    private fun jawabanLengkap() = BankSoal.semua.associate { it.nomor to it.kunciBenar }

    @Composable
    private fun Kuis(jawaban: Map<Int, Boolean>, galat: String? = null, memuat: Boolean = false, soalKini: Int = 0) =
        QuizKonten(
            jawaban, modulSelesai = 2, memuat = memuat, galat = galat,
            onJawab = { _, _ -> }, onKirim = {}, onRiwayat = {}, soalKini = soalKini, onKeSoal = {},
        )

    @Test
    fun kuisAwal() = ambil("kuis_awal") { Kuis(emptyMap()) }

    @Test
    fun kuisSebagianSoalEnam() = ambil("kuis_sebagian_soal6") { Kuis(jawabanSebagian(), soalKini = 5) }

    @Test
    fun kuisTerakhirLengkapGagalKirim() = ambil("kuis_terakhir_galat") {
        Kuis(
            jawabanLengkap(),
            galat = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.",
            soalKini = BankSoal.JUMLAH - 1,
        )
    }

    @Test
    fun kuisTerakhirBelumLengkap() = ambil("kuis_terakhir_belum_lengkap") {
        Kuis(jawabanSebagian(), soalKini = BankSoal.JUMLAH - 1)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun kuisLayarKecilFontBesar() = ambil("kuis_kecil_font_besar", skalaFont = 1.3f) { Kuis(jawabanSebagian()) }

    private fun hasil(benar: Int): HasilKuis {
        // Jawaban dibuat agar tepat [benar] yang sesuai kunci.
        val jawaban = BankSoal.semua.associate { it.nomor to if (it.nomor <= benar) it.kunciBenar else !it.kunciBenar }
        return HasilKuis("x", SkorKuis.nilai(jawaban), 1_800_000_000_000, jawaban)
    }

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xxhdpi")
    fun hasilBaik() = ambil("kuis_hasil_baik") { QuizResultKonten(hasil(11), {}, {}, {}) }

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xxhdpi")
    fun hasilCukup() = ambil("kuis_hasil_cukup") { QuizResultKonten(hasil(8), {}, {}, {}) }

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xxhdpi")
    fun hasilKurangFontBesar() = ambil("kuis_hasil_kurang_font_besar", skalaFont = 1.3f) { QuizResultKonten(hasil(7), {}, {}, {}) }

    @Test
    fun hasilTidakTersedia() = ambil("kuis_hasil_kosong") { QuizResultKonten(null, {}, {}, {}) }

    @Test
    @Config(qualifiers = "w411dp-h5200dp-xxhdpi")
    fun lembarJawaban() = ambil("kuis_lembar_jawaban_penuh") { QuizAnswersKonten(hasil(11), {}, {}) }

    @Test
    fun lembarJawabanKosong() = ambil("kuis_lembar_jawaban_kosong") { QuizAnswersKonten(null, {}, {}) }

    @Test
    fun riwayat() = ambil("kuis_riwayat") {
        QuizHistoryKonten(KeadaanRiwayat.Ada(listOf(hasil(11), hasil(8), hasil(7))), {}, {}, {})
    }

    @Test
    fun riwayatKosong() = ambil("kuis_riwayat_kosong") { QuizHistoryKonten(KeadaanRiwayat.Ada(emptyList()), {}, {}, {}) }

    @Test
    fun riwayatMemuat() = ambil("kuis_riwayat_memuat") { QuizHistoryKonten(KeadaanRiwayat.Memuat, {}, {}, {}) }

    @Test
    fun riwayatGalat() = ambil("kuis_riwayat_galat") {
        QuizHistoryKonten(KeadaanRiwayat.Galat("Server sedang bermasalah. Coba lagi beberapa saat lagi."), {}, {}, {})
    }

    @Test
    fun konfirmasiTinggalkan() = ambil("kuis_tinggalkan") {
        Box(Modifier.fillMaxSize()) {
            Kuis(jawabanSebagian())
            Box(Modifier.fillMaxSize().background(AbuHangat.copy(alpha = 0.35f)))
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .background(PutihKrem, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            ) {
                LembarKonfirmasiKonten(
                    Icons.Rounded.Quiz, "Tinggalkan kuis?", teksTinggalkanKuis(5), "Tinggalkan kuis", {}, {},
                    labelBatal = "Lanjutkan mengerjakan",
                )
            }
        }
    }

    @Test
    fun pilTekanLagiUntukKeluar() = ambil("beranda_tekan_lagi") {
        CompositionLocalProvider(LocalRuangBawah provides TinggiNavigasiBawah) {
            Box(Modifier.fillMaxSize()) {
                HomeKonten("Siti Aminah", setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup"), {}, {})
                PilTekanLagi(Modifier.align(Alignment.BottomCenter).padding(bottom = TinggiNavigasiBawah))
            }
        }
    }
}
