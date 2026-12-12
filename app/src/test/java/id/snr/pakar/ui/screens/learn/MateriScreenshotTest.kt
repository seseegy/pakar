package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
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
        DenganNavigasi(0) { HomeKonten("Siti Aminah", setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup"), onMulaiBelajar = {}, onBukaModul = {}) }
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun berandaPenuh() = ambil("materi_beranda_penuh") {
        HomeKonten("Siti Aminah Rahmawati Kusumaningrum", setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup", "m2-faktor-risiko", "m2-faktor-lain"), onMulaiBelajar = {}, onBukaModul = {})
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun berandaMemuatFontBesar() = ambil("materi_beranda_font_besar", skalaFont = 1.3f) {
        HomeKonten("Siti", null, onMulaiBelajar = {}, onBukaModul = {})
    }

    @Test
    fun daftarMateri() = ambil("materi_daftar") {
        DenganNavigasi(1) { MaterialListKonten(setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup", "m2-faktor-risiko", "m3-pengobatan-utama", "m3-terapi-hormon-target", "m3-jadwal-kontrol", "m3-komunikasi", "m3-dukungan-keluarga"), galat = null, onCobaLagi = {}, onBukaModul = {}) }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun daftarMateriGagalLayarKecil() = ambil("materi_daftar_galat_kecil") {
        DenganNavigasi(1) {
            MaterialListKonten(null, galat = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.", onCobaLagi = {}, onBukaModul = {})
        }
    }

    @Composable
    private fun Overview(id: Int, selesai: Set<String>?) = MaterialOverviewKonten(
        modul = Materi.modul(id)!!,
        selesai = selesai,
        galat = null,
        onKembali = {},
        onCobaLagi = {},
        onBukaBagian = {},
    )

    @Composable
    private fun Bagian(modulId: Int, bagianId: String, selesai: Set<String>?, akordeonTerbukaAwal: Int = -1) {
        val modul = Materi.modul(modulId)!!
        MaterialSectionKonten(
            modul = modul,
            bagian = Materi.bagian(modulId, bagianId)!!,
            selesai = selesai,
            menyimpan = false,
            galatSimpan = null,
            onKembali = {},
            onBagianSebelumnya = {},
            onSelesaiLanjut = {},
            onBukaBagian = {},
            akordeonTerbukaAwal = akordeonTerbukaAwal,
        )
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun overviewModul2Sebagian() = ambil("materi_overview_modul2") {
        Overview(2, setOf("m2-faktor-risiko", "m2-faktor-lain"))
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun overviewModul1Tuntas() = ambil("materi_overview_modul1_tuntas") {
        Overview(1, setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup"))
    }

    @Test
    // Modul 1 empat bagian revisi Udin 2026-12-12: render keempatnya penuh
    // untuk dibandingkan konteks tangkapan layar aplikasi lama pemilik.
    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun modul1Bagian1ApaItu() = ambil("materi_modul1_bagian1_apa_itu") {
        Bagian(1, "m1-apa-itu", emptySet())
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun modul1Bagian2MengapaPenting() = ambil("materi_modul1_bagian2_mengapa_penting") {
        Bagian(1, "m1-mengapa-penting", setOf("m1-apa-itu"))
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun modul1Bagian3ProsesTerjadinya() = ambil("materi_modul1_bagian3_proses") {
        Bagian(1, "m1-proses-terjadinya", setOf("m1-apa-itu", "m1-mengapa-penting"))
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun modul1Bagian4KualitasHidup() = ambil("materi_modul1_bagian4_kualitas_hidup") {
        Bagian(1, "m1-kualitas-hidup", setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya"))
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun bagianTandaGejalaAkordeonTerbuka() = ambil("materi_bagian_gejala_akordeon") {
        Bagian(2, "m2-tanda-gejala", setOf("m2-faktor-risiko", "m2-faktor-lain"), akordeonTerbukaAwal = 0)
    }

    @Test
    @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun bagianSadari() = ambil("materi_bagian_sadari") {
        Bagian(2, "m2-sadari", setOf("m2-faktor-risiko", "m2-faktor-lain", "m2-tanda-gejala"))
    }

    @Test
    fun bagianTerakhirModul4() = ambil("materi_bagian_terakhir") {
        Bagian(4, "m4-istirahat", setOf("m4-pola-makan", "m4-aktivitas-fisik", "m4-mengelola-stres"))
    }

    @Test
    fun bagianFontBesar() = ambil("materi_bagian_font_besar", skalaFont = 1.3f) {
        Bagian(2, "m2-faktor-risiko", null)
    }

    @Test
    fun lembarInfoGen() = ambil("materi_lembar_info_gen") {
        PAKARBackground {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Column(Modifier.background(PutihKrem, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))) {
                    LembarInfoGenKonten()
                }
            }
        }
    }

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
