package id.snr.pakar.ui.screens.admin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.data.model.AdminModul
import id.snr.pakar.data.model.AdminOverview
import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.data.model.DataDashboard
import id.snr.pakar.data.repository.DetailPasien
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

/** Tangkapan layar Tahap 6 (plan.md 4.10). Hasil: berkas PNG di app/build/outputs/roborazzi/ */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AdminScreenshotTest {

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

    private fun pasien(nama: String, modul: Int, kuis: Int, pertama: Int?, terakhir: Int?) = AdminPatient(
        id = nama, nama = nama, terdaftar = 1_800_000_000_000, panduanSelesai = modul > 0, setujuPada = 1_800_000_000_000,
        modulSelesai = modul, jumlahKuis = kuis,
        skorPertama = pertama, kategoriPertama = pertama?.let(SkorKuis::kategori), kuisPertamaPada = pertama?.let { 1_800_003_600_000 },
        skorTerakhir = terakhir, kategoriTerakhir = terakhir?.let(SkorKuis::kategori), kuisTerakhirPada = terakhir?.let { 1_800_090_000_000 },
        caraMasuk = if (nama.startsWith("Siti")) "google" else "email",
        bagianSelesai = listOf(0, 4, 9, 13, 18)[modul],
    )

    private val data = DataDashboard(
        ringkasan = AdminOverview(totalPasien = 5, sudahKuis = 4, mengulang = 2, rataRataSkorPertama = 62.3, baik = 1, cukup = 2, kurang = 1),
        modul = listOf(AdminModul(1, 5, 5), AdminModul(2, 4, 5), AdminModul(3, 3, 5), AdminModul(4, 2, 5)),
        pasien = listOf(
            pasien("Siti Aminah", 4, 2, 57, 79),
            pasien("Dewi Lestari Kusumawardani", 4, 1, 79, 79),
            pasien("Rina", 1, 0, null, null),
            pasien("Ayu Wulandari", 3, 3, 50, 64),
            pasien("Nur Hasanah", 2, 1, 64, 64),
        ),
    )

    @Composable
    private fun Dashboard(k: KeadaanDashboard, cari: String = "", filter: FilterPasien = FilterPasien.SEMUA) =
        AdminDashboardKonten(k, cari, filter, false, false, null, {}, {}, {}, {}, {}, {}, {}, {})

    @Test
    @Config(qualifiers = "w411dp-h2800dp-xxhdpi")
    fun dashboardPenuh() = ambil("admin_dashboard_penuh") { Dashboard(KeadaanDashboard.Ada(data)) }

    @Test
    fun dashboardAtas() = ambil("admin_dashboard") { Dashboard(KeadaanDashboard.Ada(data)) }

    @Test
    @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun dashboardDisaring() = ambil("admin_dashboard_saring") { Dashboard(KeadaanDashboard.Ada(data), cari = "a", filter = FilterPasien.CUKUP) }

    @Test
    fun dashboardMemuat() = ambil("admin_dashboard_memuat") { Dashboard(KeadaanDashboard.Memuat) }

    @Test
    fun dashboardGalat() = ambil("admin_dashboard_galat") {
        Dashboard(KeadaanDashboard.Galat("Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi."))
    }

    @Test
    @Config(qualifiers = "w411dp-h1900dp-xxhdpi")
    fun dashboardKosong() = ambil("admin_dashboard_kosong") {
        Dashboard(KeadaanDashboard.Ada(DataDashboard(AdminOverview(0, 0, 0, null, 0, 0, 0), (1..4).map { AdminModul(it, 0, 0) }, emptyList())))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun dashboardKecilFontBesar() = ambil("admin_dashboard_kecil_font_besar", skalaFont = 1.3f) { Dashboard(KeadaanDashboard.Ada(data)) }

    private fun hasil(benar: Int, waktu: Long): HasilKuis {
        val j = BankSoal.semua.associate { it.nomor to if (it.nomor <= benar) it.kunciBenar else !it.kunciBenar }
        return HasilKuis("q$benar", SkorKuis.nilai(j), waktu, j)
    }

    @Test
    @Config(qualifiers = "w411dp-h4600dp-xxhdpi")
    fun detailPasien() = ambil("admin_detail_penuh") {
        AdminPatientDetailKonten(
            KeadaanDetail.Ada(
                DetailPasien(
                    pasien = data.pasien[0].copy(modulSelesai = 2, bagianSelesai = 11),
                    modul = mapOf(1 to 1_800_000_500_000, 2 to 1_800_001_000_000),
                    kuis = listOf(hasil(8, 1_800_003_600_000), hasil(11, 1_800_090_000_000)),
                    bagian = listOf(
                        "m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup",
                        "m2-faktor-risiko", "m2-faktor-lain", "m2-tanda-gejala", "m2-sadari", "m2-kapan-konsultasi",
                        "m3-pengobatan-utama", "m3-terapi-hormon-target",
                    ).associateWith { 1_800_000_500_000L },
                ),
            ),
            {}, {},
        )
    }

    @Test
    fun detailPasienBelumKuis() = ambil("admin_detail_belum_kuis") {
        AdminPatientDetailKonten(KeadaanDetail.Ada(DetailPasien(data.pasien[2], mapOf(1 to 1_800_000_500_000), emptyList())), {}, {})
    }

    @Test
    fun detailMemuat() = ambil("admin_detail_memuat") { AdminPatientDetailKonten(KeadaanDetail.Memuat, {}, {}) }

}
