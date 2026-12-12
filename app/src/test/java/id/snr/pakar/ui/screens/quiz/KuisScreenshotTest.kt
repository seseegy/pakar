package id.snr.pakar.ui.screens.quiz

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
    private fun Kuis(jawaban: Map<Int, Boolean>, galat: String? = null, memuat: Boolean = false) =
        QuizKonten(jawaban, modulSelesai = 2, memuat = memuat, galat = galat, onJawab = { _, _ -> }, onKirim = {}, onRiwayat = {})

    @Test
    fun kuisAwal() = ambil("kuis_awal") { Kuis(emptyMap()) }

    @Test
    @Config(qualifiers = "w411dp-h5200dp-xxhdpi")
    fun kuisSebagianPenuh() = ambil("kuis_sebagian_penuh") { Kuis(jawabanSebagian()) }

    @Test
    @Config(qualifiers = "w411dp-h5200dp-xxhdpi")
    fun kuisLengkapGagalKirim() = ambil("kuis_lengkap_galat_penuh") {
        Kuis(jawabanLengkap(), galat = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.")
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
}
