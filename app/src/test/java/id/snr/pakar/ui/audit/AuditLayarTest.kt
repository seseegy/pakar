package id.snr.pakar.ui.audit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.data.model.AdminModul
import id.snr.pakar.data.model.AdminOverview
import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.data.model.DataDashboard
import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.repository.DetailPasien
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.HitungProgres
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.SkorKuis
import id.snr.pakar.ui.components.ItemNavigasi
import id.snr.pakar.ui.components.KeadaanPopUp
import id.snr.pakar.ui.components.LembarKonfirmasiKonten
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARBottomBar
import id.snr.pakar.ui.components.PopUpMateriSelesaiKonten
import id.snr.pakar.ui.components.TinggiNavigasiBawah
import id.snr.pakar.ui.screens.admin.AdminDashboardKonten
import id.snr.pakar.ui.screens.admin.AdminPatientDetailKonten
import id.snr.pakar.ui.screens.admin.FilterPasien
import id.snr.pakar.ui.screens.admin.KeadaanDashboard
import id.snr.pakar.ui.screens.admin.KeadaanDetail
import id.snr.pakar.ui.screens.auth.ForgotPasswordKonten
import id.snr.pakar.ui.screens.auth.KeadaanLogin
import id.snr.pakar.ui.screens.auth.KeadaanLupaSandi
import id.snr.pakar.ui.screens.auth.KeadaanRegister
import id.snr.pakar.ui.screens.auth.KeadaanSplash
import id.snr.pakar.ui.screens.auth.KeadaanResetSandi
import id.snr.pakar.ui.screens.auth.ConsentKonten
import id.snr.pakar.ui.screens.auth.ResetPasswordKonten
import id.snr.pakar.ui.screens.auth.LoginKonten
import id.snr.pakar.ui.screens.auth.RegisterKonten
import id.snr.pakar.ui.screens.auth.SplashKonten
import id.snr.pakar.ui.screens.home.GuideKonten
import id.snr.pakar.ui.screens.home.HomeKonten
import id.snr.pakar.ui.screens.learn.MaterialOverviewKonten
import id.snr.pakar.ui.screens.learn.MaterialSectionKonten
import id.snr.pakar.ui.screens.learn.MaterialListKonten
import id.snr.pakar.ui.screens.profile.AboutScreen
import id.snr.pakar.ui.screens.profile.KeadaanProgres
import id.snr.pakar.ui.screens.profile.ProfileKonten
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.rounded.Quiz
import id.snr.pakar.ui.components.PilTekanLagi
import id.snr.pakar.ui.screens.profile.GantiSandiKonten
import id.snr.pakar.ui.screens.profile.KeadaanGantiSandi
import id.snr.pakar.ui.screens.profile.KeadaanUbahNama
import id.snr.pakar.ui.screens.profile.UbahNamaKonten
import id.snr.pakar.ui.screens.quiz.teksTinggalkanKuis
import id.snr.pakar.ui.screens.profile.ProgressKonten
import id.snr.pakar.ui.screens.profile.SourcesScreen
import id.snr.pakar.ui.screens.profile.TEKS_KELUAR
import id.snr.pakar.ui.screens.quiz.KeadaanRiwayat
import id.snr.pakar.ui.screens.quiz.QuizHistoryKonten
import id.snr.pakar.ui.screens.quiz.QuizKonten
import id.snr.pakar.ui.screens.quiz.QuizResultKonten
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Audit tampilan Tahap 7 (plan.md 7.1, 7.3, 4.10): semua layar pada beberapa ukuran dan
 * skala font. Selain menyimpan tangkapan layar, uji ini GAGAL bila:
 * - ada teks yang dipotong ("…") atau meluber keluar wadahnya;
 * - ada elemen yang keluar dari layar ke samping (kecuali di dalam deret yang bisa digeser);
 * - ada elemen yang bisa ditekan dengan ukuran di bawah 48 × 48 dp.
 * Data contoh sengaja memakai nama panjang dan pesan galat agar kasus terburuk teruji.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuditLayarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class Layar(val nama: String, val tab: Int? = null, val isi: @Composable () -> Unit)

    private val namaPanjang = "Siti Aminah Rahmawati Kusumaningrum"
    private val galatKoneksi = "Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi."
    private val sesi = Sesi("a", "r", 0, "u1", "siti.aminah.rahmawati@contoh-universitas.ac.id", namaPanjang, Peran.PASIEN)

    private fun hasil(benar: Int, waktu: Long): HasilKuis {
        val j = BankSoal.semua.associate { it.nomor to if (it.nomor <= benar) it.kunciBenar else !it.kunciBenar }
        return HasilKuis("q$benar$waktu", SkorKuis.nilai(j), waktu, j)
    }

    private fun pasien(nama: String, modul: Int, kuis: Int, pertama: Int?) = AdminPatient(
        nama, nama, 1_800_000_000_000, modul > 0, 1_800_000_000_000, modul, kuis,
        pertama, pertama?.let(SkorKuis::kategori), pertama?.let { 1_800_003_600_000 },
        pertama, pertama?.let(SkorKuis::kategori), pertama?.let { 1_800_003_600_000 },
    )

    private val dataAdmin = DataDashboard(
        AdminOverview(128, 97, 23, 64.8, 31, 40, 26, bagianSelesai = 482),
        listOf(
            AdminModul(1, 120, 128, bagianSelesai = 240, totalBagian = 2),
            AdminModul(2, 101, 128, bagianSelesai = 410, totalBagian = 4),
            AdminModul(3, 88, 128, bagianSelesai = 360, totalBagian = 4),
            AdminModul(4, 79, 128, bagianSelesai = 300, totalBagian = 4),
        ),
        listOf(pasien(namaPanjang, 4, 3, 57), pasien("Rina", 0, 0, null), pasien("Dewi Lestari", 4, 1, 100)),
    )

    private val semua: List<Layar> = listOf(
        Layar("01_splash") { SplashKonten(KeadaanSplash.Memuat, {}) },
        Layar("02_splash_galat") { SplashKonten(KeadaanSplash.Galat(galatKoneksi, true), {}) },
        Layar("03_masuk_galat") {
            LoginKonten(
                KeadaanLogin(email = "siti.aminah.rahmawati@contoh-universitas.ac.id", galatEmail = "Format email belum benar, contoh: nama@email.com.", galat = "Email atau kata sandi salah."),
                {}, {}, {}, {},
            )
        },
        Layar("04_daftar_galat") {
            RegisterKonten(
                KeadaanRegister(nama = namaPanjang, galatEmail = "Email wajib diisi.", galatSandi = "Kata sandi minimal 6 karakter.", setuju = true, galat = "Email ini sudah terdaftar. Silakan masuk."),
                {}, {}, {}, {}, {}, {}, {},
            )
        },
        Layar("05_lupa_sandi_terkirim") { ForgotPasswordKonten(KeadaanLupaSandi(email = "siti.aminah.rahmawati@contoh-universitas.ac.id", terkirim = true), {}, {}, {}) },
        Layar("05b_persetujuan_google") {
            ConsentKonten(
                nama = namaPanjang,
                email = "siti.aminah.rahmawati@contoh-universitas.ac.id",
                setuju = false,
                galatNama = null,
                galat = galatKoneksi,
                memuat = false,
                onNama = {},
                onSetuju = {},
                onSimpan = {},
                onBatal = {},
            )
        },
        Layar("05c_kata_sandi_baru") {
            ResetPasswordKonten(
                keadaan = KeadaanResetSandi(baru = "", ulang = "", galat = galatKoneksi),
                onBaru = {},
                onUlang = {},
                onSimpan = {},
                onSelesai = {},
                onBatal = {},
            )
        },
        Layar("05d_kata_sandi_baru_berhasil") {
            ResetPasswordKonten(
                keadaan = KeadaanResetSandi(berhasil = true),
                onBaru = {},
                onUlang = {},
                onSimpan = {},
                onSelesai = {},
                onBatal = {},
            )
        },
        Layar("06_panduan_galat") { GuideKonten(memuat = false, galat = galatKoneksi, onLanjut = {}) },
        Layar("07_beranda", tab = 0) { HomeKonten(namaPanjang, setOf(1, 2), {}, {}) },
        Layar("08_beranda_galat", tab = 0) { HomeKonten("Siti", null, {}, {}, galat = galatKoneksi) },
        Layar("09_materi_daftar", tab = 1) { MaterialListKonten(setOf(1), null, {}, {}) },
        Layar("10_materi_daftar_galat", tab = 1) { MaterialListKonten(null, galatKoneksi, {}, {}) },
    ) + Materi.semua.map { m ->
        Layar("1${m.id}_modul${m.id}_gambaran") {
            MaterialOverviewKonten(
                modul = m,
                bagian = emptyMap(),
                modulSelesai = m.id % 2 == 0,
                galat = null,
                onCobaLagi = {},
                onKembali = {},
                onBukaBagian = {},
            )
        }
        Layar("1${m.id}_modul${m.id}_bagian") {
            MaterialSectionKonten(
                modul = m,
                indeks = 0,
                sudahSelesai = m.id % 2 == 0,
                memuat = false,
                galat = null,
                onKembali = {},
                onTandai = {},
                onBukaBagian = {},
                onBukaPopUp = {},
            )
        }
    } + listOf(
        Layar("12b_modul2_sadari") {
            MaterialSectionKonten(
                modul = Materi.modul(2)!!,
                indeks = 4,
                sudahSelesai = false,
                memuat = false,
                galat = null,
                onKembali = {},
                onTandai = {},
                onBukaBagian = {},
                onBukaPopUp = {},
            )
        },
        Layar("15_popup_selesai") {
            PAKARBackground { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { PopUpMateriSelesaiKonten("Gaya Hidup dan Kesejahteraan", KeadaanPopUp.Galat(galatKoneksi), "Kerjakan kuis", {}, {}, {}) } }
        },
        Layar("16_kuis", tab = 2) {
            QuizKonten(
                jawaban = BankSoal.semua.take(13).associate { it.nomor to true },
                indeks = 2,
                jumlahTerjawab = 13,
                modulSelesai = 3,
                memuat = false,
                galat = galatKoneksi,
                peringatan = true,
                onJawab = { _, _ -> },
                onKe = {},
                onSebelumnya = {},
                onSelanjutnya = {},
                onSelesai = {},
                onRiwayat = {},
            )
        },
        Layar("17_kuis_hasil") { QuizResultKonten(hasil(10, 1_800_000_000_000), {}, {}, {}) },
        Layar("18_kuis_riwayat") { QuizHistoryKonten(KeadaanRiwayat.Ada(listOf(hasil(14, 1_800_090_000_000), hasil(0, 1_800_000_000_000))), {}, {}, {}) },
        Layar("19_progress") { ProgressKonten(KeadaanProgres.Ada(HitungProgres.hitung(setOf("m1_p1", "m4_p1"), true)), {}, {}) },
        Layar("20_profil", tab = 3) { ProfileKonten(sesi, true, "Belum ada hasil kuis untuk diekspor. Kerjakan kuis lebih dulu.", {}, {}, {}, {}, {}, {}, {}, {}) },
        Layar("21_tentang") { AboutScreen({}) },
        Layar("22_sumber") { SourcesScreen({}) },
        Layar("23_keluar") {
            PAKARBackground { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { LembarKonfirmasiKonten(Icons.AutoMirrored.Rounded.Logout, "Keluar dari akun?", TEKS_KELUAR, "Keluar", {}, {}) } }
        },
        Layar("26_ubah_nama") {
            UbahNamaKonten(KeadaanUbahNama(nama = namaPanjang, namaAwal = "Siti", galat = galatKoneksi), {}, {}, {})
        },
        Layar("27_ubah_nama_tersimpan") { UbahNamaKonten(KeadaanUbahNama(nama = namaPanjang, namaAwal = namaPanjang, tersimpan = true), {}, {}, {}) },
        Layar("28_ganti_sandi_galat") {
            GantiSandiKonten(
                KeadaanGantiSandi(
                    lama = "salah12", baru = "baru", ulang = "baru4",
                    galatLama = "Kata sandi saat ini salah.", galatBaru = "Kata sandi minimal 6 karakter.",
                    galatUlang = "Kata sandi tidak sama dengan kata sandi baru.", galat = galatKoneksi,
                ),
                {}, {}, {}, {}, {},
            )
        },
        Layar("29_ganti_sandi_berhasil") { GantiSandiKonten(KeadaanGantiSandi(berhasil = true), {}, {}, {}, {}, {}) },
        Layar("30_kuis_tinggalkan") {
            PAKARBackground {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    LembarKonfirmasiKonten(Icons.Rounded.Quiz, "Tinggalkan kuis?", teksTinggalkanKuis(13), "Tinggalkan kuis", {}, {}, labelBatal = "Lanjutkan mengerjakan")
                }
            }
        },
        Layar("31_beranda_tekan_lagi", tab = 0) {
            Box(Modifier.fillMaxSize()) {
                HomeKonten(namaPanjang, setOf(1, 2), {}, {})
                PilTekanLagi(Modifier.align(Alignment.BottomCenter).padding(bottom = TinggiNavigasiBawah))
            }
        },
        Layar("24_admin") { AdminDashboardKonten(KeadaanDashboard.Ada(dataAdmin), "", FilterPasien.SEMUA, false, false, null, {}, {}, {}, {}, {}, {}, {}, {}) },
        Layar("25_admin_detail") {
            AdminPatientDetailKonten(
                KeadaanDetail.Ada(
                    DetailPasien(
                        dataAdmin.pasien[0],
                        mapOf(1 to 1_800_000_500_000, 2 to null),
                        listOf(hasil(8, 1_800_003_600_000), hasil(11, 1_800_090_000_000)),
                        bagian = mapOf(
                            "m1_p1" to 1_800_000_500_000,
                            "m1_p2" to 1_800_000_600_000,
                            "m2_p1" to null,
                        ),
                    ),
                ),
                {}, {},
            )
        },
    )

    private val itemTab = listOf(
        ItemNavigasi("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
        ItemNavigasi("Materi", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Rounded.MenuBook),
        ItemNavigasi("Kuis", Icons.Outlined.Quiz, Icons.Rounded.Quiz),
        ItemNavigasi("Profil", Icons.Outlined.Person, Icons.Rounded.Person),
    )

    private fun label(n: SemanticsNode): String =
        n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")?.take(50)
            ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")?.take(50)
            ?: "node#${n.id}"

    private fun diDalamGeserSamping(n: SemanticsNode): Boolean {
        var p = n.parent
        while (p != null) {
            if (p.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) != null) return true
            p = p.parent
        }
        return false
    }

    private fun periksa(nama: String): List<String> {
        val masalah = mutableListOf<String>()
        val akar = composeRule.onRoot().fetchSemanticsNode()
        val lebar = akar.size.width
        val dp = akar.layoutInfo.density.density

        // 1. Teks terpotong atau meluber.
        composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().forEach { n ->
                val hasil = mutableListOf<TextLayoutResult>()
                n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(hasil)
                hasil.forEach { r ->
                    // hasVisualOverflow tidak dipakai: untuk teks yang lebarnya mengikuti isi,
                    // paragraf ditata selebar batas maksimum sehingga selalu dianggap "lebih lebar".
                    val elipsis = (0 until r.lineCount).any { r.isLineEllipsized(it) }
                    val lebihLebar = (0 until r.lineCount).any { r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1f }
                    val lebihTinggi = r.didOverflowHeight
                    if (elipsis || lebihLebar || lebihTinggi) {
                        masalah += "$nama: teks terpotong \"${label(n)}\" [elipsis=$elipsis lebih-lebar=$lebihLebar lebih-tinggi=$lebihTinggi]"
                    }
                }
            }

        // 2. Keluar layar ke samping.
        composeRule.onAllNodes(SemanticsMatcher("semua") { true }, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
            val b: Rect = n.boundsInRoot
            if (b.width > 0 && (b.right > lebar + 2 || b.left < -2) && !diDalamGeserSamping(n)) {
                masalah += "$nama: keluar layar \"${label(n)}\" (${b.left.toInt()}..${b.right.toInt()} dari $lebar px)"
            }
        }

        // 3. Target sentuh minimal 48 dp.
        composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)).fetchSemanticsNodes().forEach { n ->
            // Ukuran asli elemen (bukan bagian yang terlihat), agar kartu yang sebagian berada
            // di luar layar tidak dianggap kecil.
            val w = n.size.width / dp
            val h = n.size.height / dp
            if (n.size.width > 0 && (w < 47.5f || h < 47.5f)) {
                masalah += "$nama: target sentuh ${w.toInt()}×${h.toInt()} dp \"${label(n)}\""
            }
        }
        return masalah.distinct()
    }

    private fun audit(konfig: String, skalaFont: Float, simpan: Boolean) {
        var indeks by mutableIntStateOf(0)
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PAKARTheme(kurangiGerak = false) {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = skalaFont)) {
                    val l = semua[indeks]
                    key(indeks) {
                        if (l.tab != null) {
                            Box(Modifier.fillMaxSize()) {
                                CompositionLocalProvider(LocalRuangBawah provides TinggiNavigasiBawah) { l.isi() }
                                PAKARBottomBar(itemTab, l.tab, {}, Modifier.align(Alignment.BottomCenter))
                            }
                        } else {
                            l.isi()
                        }
                    }
                }
            }
        }
        val masalah = mutableListOf<String>()
        semua.forEachIndexed { i, l ->
            // Terapkan pergantian layar segera, lalu majukan jam sampai semua animasi masuk selesai.
            composeRule.runOnUiThread { Snapshot.withMutableSnapshot { indeks = i } }
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.mainClock.advanceTimeBy(2_500)
            masalah += periksa(l.nama)
            if (simpan) composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/audit/$konfig/${l.nama}.png")
        }
        println("AUDIT $konfig: ${semua.size} layar, ${masalah.size} masalah")
        masalah.forEach { println("  - $it") }
        assertTrue("Masalah tampilan ($konfig):\n" + masalah.joinToString("\n"), masalah.isEmpty())
    }

    /** Uji negatif: pemeriksaan audit benar-benar menangkap teks terpotong dan tombol kecil. */
    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun auditMendeteksiMasalahSungguhan() {
        composeRule.setContent {
            PAKARTheme {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.Text(
                        "Teks yang sangat panjang sekali dan pasti tidak muat",
                        modifier = Modifier.width(80.dp),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                    Box(Modifier.size(30.dp).clickable(onClickLabel = "kecil") {})
                }
            }
        }
        val masalah = periksa("uji")
        assertTrue(masalah.toString(), masalah.any { "teks terpotong" in it })
        assertTrue(masalah.toString(), masalah.any { "target sentuh 30×30" in it })
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun normal() = audit("1_normal_411x891", 1f, simpan = true)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun layarKecil() = audit("2_kecil_360x640", 1f, simpan = true)

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun layarKecilFontBesar() = audit("3_kecil_font_1_3", 1.3f, simpan = true)

    @Test
    @Config(qualifiers = "w800dp-h1280dp-mdpi")
    fun tablet() = audit("4_tablet_800x1280", 1f, simpan = true)

    /** Layar sangat tinggi agar semua isi daftar (LazyColumn) ikut dibentuk dan diperiksa. */
    @Test
    @Config(qualifiers = "w360dp-h7000dp-mdpi")
    fun seluruhIsiFontBesar() = audit("5_penuh_font_1_3", 1.3f, simpan = false)

    /** HP diputar mendatar: tinggi layar tinggal sekitar 400 dp. */
    @Test
    @Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
    fun mendatar() = audit("6_mendatar_891x411", 1f, simpan = true)

    /**
     * Ukuran font terbesar Android 14 (200 %). Di HP sungguhan pembesaran di atas 1,3 tidak
     * linear untuk teks besar; di sini dibuat linear sehingga pemeriksaannya lebih ketat.
     */
    @Test
    @Config(qualifiers = "w360dp-h7000dp-mdpi")
    fun seluruhIsiFontTerbesar() = audit("7_penuh_font_2_0", 2f, simpan = false)
}
