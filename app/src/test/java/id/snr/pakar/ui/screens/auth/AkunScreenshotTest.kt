package id.snr.pakar.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.KotakCentang
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tangkapan layar layar akun (Tahap 2) menurut daftar periksa plan.md 4.10.
 * Hasil: berkas PNG di app/build/outputs/roborazzi/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AkunScreenshotTest {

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
        composeRule.mainClock.advanceTimeBy(2_000)
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$nama.png")
    }

    private val kosong: (String) -> Unit = {}

    @Test
    fun splashMemuat() = ambil("akun_splash") { SplashKonten(KeadaanSplash.Memuat, onCobaLagi = {}) }

    @Test
    fun splashTanpaKoneksi() = ambil("akun_splash_galat") {
        SplashKonten(
            KeadaanSplash.Galat("Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.", bisaCobaLagi = true),
            onCobaLagi = {},
        )
    }

    @Composable
    private fun Login(k: KeadaanLogin) =
        LoginKonten(k, kosong, kosong, onMasuk = {}, onDaftar = {})

    @Test
    fun login() = ambil("akun_login") { Login(KeadaanLogin()) }

    @Test
    fun loginGalat() = ambil("akun_login_galat") {
        Login(
            KeadaanLogin(
                email = "siti@contoh",
                galatEmail = "Format email belum benar, contoh: nama@email.com.",
                galat = "Email atau kata sandi salah.",
            ),
        )
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun loginLayarKecil() = ambil("akun_login_layar_kecil") { Login(KeadaanLogin()) }

    @Composable
    private fun Register(k: KeadaanRegister) =
        RegisterKonten(k, kosong, kosong, kosong, onSetuju = {}, onDaftar = {}, onKembali = {}, onMasuk = {})

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun registerHalamanPenuh() = ambil("akun_register_penuh") { Register(KeadaanRegister()) }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun registerDisetujuiMemuat() = ambil("akun_register_setuju_memuat") {
        Register(KeadaanRegister(nama = "Siti Aminah", email = "siti@contoh.id", kataSandi = "rahasia1", setuju = true, memuat = true))
    }

    @Test
    @Config(qualifiers = "w411dp-h2600dp-xxhdpi")
    fun registerFontBesar() = ambil("akun_register_font_besar", skalaFont = 1.3f) {
        Register(KeadaanRegister(galatNama = "Nama lengkap wajib diisi.", galat = "Email ini sudah terdaftar. Silakan masuk."))
    }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun persetujuanGoogle() = ambil("akun_persetujuan_google") {
        PersetujuanGoogleKonten(
            KeadaanPersetujuanGoogle(nama = "Siti Aminah"),
            onNama = kosong, onSetuju = {}, onLanjut = {}, onBatal = {},
        )
    }

    @Test
    fun lupaSandi() = ambil("akun_lupa_sandi") {
        ForgotPasswordKonten(KeadaanLupaSandi(), onEmail = kosong, onKirim = {}, onKembali = {})
    }

    @Test
    fun kataSandiBaru() = ambil("akun_kata_sandi_baru") {
        KataSandiBaruKonten(KeadaanSandiBaru(), tautanSah = true, onBaru = kosong, onUlang = kosong, onSimpan = {}, onKeMasuk = {}, onLupaSandi = {})
    }

    @Test
    fun kataSandiBaruKedaluwarsa() = ambil("akun_kata_sandi_baru_kedaluwarsa") {
        KataSandiBaruKonten(KeadaanSandiBaru(), tautanSah = false, onBaru = kosong, onUlang = kosong, onSimpan = {}, onKeMasuk = {}, onLupaSandi = {})
    }

    @Test
    fun lupaSandiTerkirim() = ambil("akun_lupa_sandi_terkirim") {
        ForgotPasswordKonten(KeadaanLupaSandi(email = "siti@contoh.id", terkirim = true), onEmail = kosong, onKirim = {}, onKembali = {})
    }

    @Test
    @Config(qualifiers = "w411dp-h1300dp-xxhdpi")
    fun keadaanKomponen() = ambil("komponen_akun") {
        PAKARBackground {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionCard {
                    PAKARTextField("", {}, "Email", jenis = JenisIsian.EMAIL, ikon = Icons.Rounded.MailOutline, placeholder = "nama@email.com")
                    PAKARTextField("rahasia", {}, "Kata sandi", jenis = JenisIsian.KATA_SANDI_BARU, bantuan = "Minimal 6 karakter.")
                    PAKARTextField("siti@", {}, "Email", jenis = JenisIsian.EMAIL, galat = "Format email belum benar.")
                }
                KotakCentang(dicentang = false, onUbah = {}, teks = "Belum dicentang")
                KotakCentang(dicentang = true, onUbah = {}, teks = "Sudah dicentang")
                BannerGalat("Terlalu banyak percobaan. Tunggu sebentar, lalu coba lagi.")
                PAKARButton("Masuk", onClick = {})
                PAKARButton("Daftar", onClick = {}, enabled = false)
                PAKARSecondaryButton("Keluar", onClick = {})
                InfoNote("Catatan singkat dengan garis aksen.")
                Text("")
            }
        }
    }
}
