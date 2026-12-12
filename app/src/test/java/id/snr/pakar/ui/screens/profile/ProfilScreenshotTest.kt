package id.snr.pakar.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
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
import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.domain.HitungProgres
import id.snr.pakar.ui.components.LembarKonfirmasiKonten
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.TinggiNavigasiBawah
import id.snr.pakar.ui.theme.PAKARTheme
import id.snr.pakar.ui.theme.PutihKrem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import id.snr.pakar.domain.Materi

/** Tangkapan layar Tahap 5 (plan.md 4.10). Hasil: berkas PNG di app/build/outputs/roborazzi/ */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ProfilScreenshotTest {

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

    private val sesi = Sesi("a", "r", 0, "u1", "siti.aminah@contoh.id", fullName = "Siti Aminah", peran = Peran.PASIEN)

    @Composable
    private fun Profil(galat: String? = null, mengekspor: Boolean = false) = CompositionLocalProvider(LocalRuangBawah provides TinggiNavigasiBawah) {
        ProfileKonten(sesi, mengekspor, galat, {}, {}, {}, {}, {}, {}, {}, {})
    }

    @Test
    @Config(qualifiers = "w411dp-h1700dp-xxhdpi")
    fun profilPenuh() = ambil("profil_penuh") { Profil() }

    /** Pasien Google: menu Ganti kata sandi tidak tampil (tidak punya kata sandi aplikasi). */
    @Test
    @Config(qualifiers = "w411dp-h1700dp-xxhdpi")
    fun profilGoogle() = ambil("profil_google") {
        CompositionLocalProvider(LocalRuangBawah provides TinggiNavigasiBawah) {
            ProfileKonten(sesi.copy(authProvider = "google"), false, null, {}, {}, {}, {}, {}, {}, {}, {})
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h1700dp-xxhdpi")
    fun profilEksporGagal() = ambil("profil_ekspor_galat") {
        Profil(galat = "Belum ada hasil kuis untuk diekspor. Kerjakan kuis lebih dulu.", mengekspor = false)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun profilKecilFontBesar() = ambil("profil_kecil_font_besar", skalaFont = 1.3f) { Profil(mengekspor = true) }

    @Test
    fun progres() = ambil("profil_progress") {
        ProgressKonten(
            KeadaanProgres.Ada(
                HitungProgres.hitung(
                    setOf("m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup", "m2-faktor-risiko", "m2-faktor-lain"),
                    kuisDikerjakan = true,
                    waktuSelesaiBagian = mapOf(
                        "m1-apa-itu" to 1_800_000_000_000,
                        "m1-mengapa-penting" to 1_800_010_000_000,
                        "m1-proses-terjadinya" to 1_800_020_000_000,
                        "m1-kualitas-hidup" to 1_800_030_000_000,
                        "m2-faktor-risiko" to 1_800_040_000_000,
                        "m2-faktor-lain" to 1_800_050_000_000,
                    ),
                    kuisTerakhir = 1_800_090_000_000,
                ),
            ),
            {}, {},
        )
    }

    @Test
    fun progresMemuat() = ambil("profil_progress_memuat") { ProgressKonten(KeadaanProgres.Memuat, {}, {}) }

    @Test
    @Config(qualifiers = "w411dp-h1500dp-xxhdpi")
    fun progresFontBesar() = ambil("profil_progress_font_besar", skalaFont = 1.3f) {
        ProgressKonten(KeadaanProgres.Ada(HitungProgres.hitung(Materi.semuaBagianId.toSet(), kuisDikerjakan = false)), {}, {})
    }

    @Test
    @Config(qualifiers = "w411dp-h1600dp-xxhdpi")
    fun tentang() = ambil("profil_tentang") { AboutScreen(onKembali = {}) }

    @Test
    fun sumber() = ambil("profil_sumber") { SourcesScreen(onKembali = {}) }

    @Test
    fun sumberCari() = ambil("profil_sumber_cari") { SourcesScreen(onKembali = {}, kueriAwal = "2024") }

    @Test
    fun sumberCariKosong() = ambil("profil_sumber_cari_kosong") {
        SourcesScreen(onKembali = {}, kueriAwal = "tidakada")
    }

    @Test
    fun bagikanAplikasi() = ambil("profil_bagikan") {
        PAKARBackground {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier.background(PutihKrem, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                ) {
                    BagikanAplikasiKonten(
                        memuat = false,
                        status = "Berkas APK tersimpan di Unduhan/PAKAR/PAKAR.apk.",
                        galat = null,
                        adaSplit = false,
                        onBagikanBerkas = {},
                        onSimpanFolder = {},
                        onSimpanUnduhan = {},
                        onBagikanPesan = {},
                        onTutup = {},
                    )
                }
            }
        }
    }

    @Test
    fun konfirmasiKeluar() = ambil("profil_keluar") {
        PAKARBackground {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Box(Modifier.background(PutihKrem, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))) {
                    LembarKonfirmasiKonten(Icons.AutoMirrored.Rounded.Logout, "Keluar dari akun?", TEKS_KELUAR, "Keluar", {}, {})
                }
            }
        }
    }

    @Test
    fun ubahNama() = ambil("profil_ubah_nama") {
        UbahNamaKonten(KeadaanUbahNama(nama = "Siti Aminah Rahmawati", namaAwal = "Siti Aminah"), {}, {}, {})
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun ubahNamaGalatFontBesar() = ambil("profil_ubah_nama_galat", skalaFont = 1.3f) {
        UbahNamaKonten(
            KeadaanUbahNama(nama = "", namaAwal = "Siti Aminah", galatNama = "Nama lengkap wajib diisi.", galat = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi."),
            {}, {}, {},
        )
    }

    @Test
    fun ubahNamaTersimpan() = ambil("profil_ubah_nama_tersimpan") {
        UbahNamaKonten(KeadaanUbahNama(nama = "Siti Aminah Rahmawati", namaAwal = "Siti Aminah Rahmawati", tersimpan = true), {}, {}, {})
    }

    @Test
    @Config(qualifiers = "w411dp-h1000dp-xxhdpi")
    fun gantiSandiGalat() = ambil("profil_ganti_sandi_galat") {
        GantiSandiKonten(
            KeadaanGantiSandi(lama = "salah12", baru = "baru", ulang = "baru4", galatLama = "Kata sandi saat ini salah.", galatBaru = "Kata sandi minimal 6 karakter.", galatUlang = "Kata sandi tidak sama dengan kata sandi baru."),
            {}, {}, {}, {}, {},
        )
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun gantiSandiKecilFontBesar() = ambil("profil_ganti_sandi_kecil", skalaFont = 1.3f) {
        GantiSandiKonten(KeadaanGantiSandi(lama = "lama123", memuat = true), {}, {}, {}, {}, {})
    }

    @Test
    fun gantiSandiBerhasil() = ambil("profil_ganti_sandi_berhasil") {
        GantiSandiKonten(KeadaanGantiSandi(berhasil = true), {}, {}, {}, {}, {})
    }
}
