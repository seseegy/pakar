package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.domain.Materi
import id.snr.pakar.ui.components.ItemNavigasi
import id.snr.pakar.ui.components.KeadaanPopUp
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARBottomBar
import id.snr.pakar.ui.components.PopUpMateriSelesaiKonten
import id.snr.pakar.ui.components.TinggiNavigasiBawah
import id.snr.pakar.ui.screens.home.GuideKonten
import id.snr.pakar.ui.screens.home.HomeKonten
import id.snr.pakar.ui.theme.PAKARTheme
import id.snr.pakar.ui.theme.PutihKrem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tangkapan layar Tahap 3 (plan.md 4.10). Hasil: berkas PNG di app/build/outputs/roborazzi/ */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class MateriScreenshotTest {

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

    private val tab = listOf(
        ItemNavigasi("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
        ItemNavigasi("Materi", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Rounded.MenuBook),
        ItemNavigasi("Kuis", Icons.Outlined.Quiz, Icons.Rounded.Quiz),
        ItemNavigasi("Profil", Icons.Outlined.Person, Icons.Rounded.Person),
    )

    @Composable
    private fun DenganNavigasi(terpilih: Int, isi: @Composable () -> Unit) {
        Box(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalRuangBawah provides TinggiNavigasiBawah) { isi() }
            PAKARBottomBar(tab, terpilih, onPilih = {}, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }

    @Test
    fun panduan() = ambil("materi_panduan") { GuideKonten(memuat = false, galat = null, onLanjut = {}) }

    @Test
    fun beranda() = ambil("materi_beranda") {
        DenganNavigasi(0) { HomeKonten("Siti Aminah", setOf(1), onMulaiBelajar = {}, onBukaModul = {}) }
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun berandaPenuh() = ambil("materi_beranda_penuh") {
        HomeKonten("Siti Aminah Rahmawati Kusumaningrum", setOf(1, 2), onMulaiBelajar = {}, onBukaModul = {})
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun berandaMemuatFontBesar() = ambil("materi_beranda_font_besar", skalaFont = 1.3f) {
        HomeKonten("Siti", null, onMulaiBelajar = {}, onBukaModul = {})
    }

    @Test
    fun daftarMateri() = ambil("materi_daftar") {
        DenganNavigasi(1) { MaterialListKonten(setOf(1, 3), galat = null, onCobaLagi = {}, onBukaModul = {}) }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun daftarMateriGagalLayarKecil() = ambil("materi_daftar_galat_kecil") {
        DenganNavigasi(1) {
            MaterialListKonten(null, galat = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.", onCobaLagi = {}, onBukaModul = {})
        }
    }

    @Composable
    private fun Detail(id: Int, selesai: Boolean?) = MaterialDetailKonten(
        modul = Materi.modul(id)!!,
        selesai = selesai,
        gulir = rememberScrollState(),
        onKembali = {},
        onTandai = {},
        onLanjut = {},
        labelLanjut = if (id < 4) "Lanjut ke Materi ${id + 1}" else "Kerjakan kuis",
    )

    @Test
    @Config(qualifiers = "w411dp-h2600dp-xxhdpi")
    fun modul1Penuh() = ambil("materi_modul1_penuh") { Detail(1, selesai = true) }

    @Test
    @Config(qualifiers = "w411dp-h7000dp-xxhdpi")
    fun modul2Penuh() = ambil("materi_modul2_penuh") { Detail(2, selesai = false) }

    @Test
    @Config(qualifiers = "w411dp-h3600dp-xxhdpi")
    fun modul3Penuh() = ambil("materi_modul3_penuh") { Detail(3, selesai = false) }

    @Test
    @Config(qualifiers = "w411dp-h3200dp-xxhdpi")
    fun modul4Penuh() = ambil("materi_modul4_penuh") { Detail(4, selesai = false) }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun modul2FontBesar() = ambil("materi_modul2_font_besar", skalaFont = 1.3f) { Detail(2, selesai = null) }

    @Composable
    private fun PopUp(k: KeadaanPopUp) = PAKARBackground {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Column(Modifier.background(PutihKrem, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))) {
                PopUpMateriSelesaiKonten("Kenali Kondisimu", k, "Lanjut ke Materi 3", onTandai = {}, onLanjut = {}, onTutup = {})
            }
        }
    }

    @Test
    fun popUpSiap() = ambil("materi_popup_siap") { PopUp(KeadaanPopUp.Siap) }

    @Test
    fun popUpGalat() = ambil("materi_popup_galat") {
        PopUp(KeadaanPopUp.Galat("Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi."))
    }

    @Test
    fun popUpTersimpan() = ambil("materi_popup_tersimpan") { PopUp(KeadaanPopUp.Tersimpan) }
}
