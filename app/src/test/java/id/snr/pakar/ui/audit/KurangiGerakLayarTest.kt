package id.snr.pakar.ui.audit

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.rules.TestName
import java.io.File
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import id.snr.pakar.data.model.AdminModul
import id.snr.pakar.data.model.AdminOverview
import id.snr.pakar.data.model.DataDashboard
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.SkorKuis
import id.snr.pakar.ui.screens.admin.AdminDashboardKonten
import id.snr.pakar.ui.screens.admin.FilterPasien
import id.snr.pakar.ui.screens.admin.KeadaanDashboard
import id.snr.pakar.ui.screens.home.HomeKonten
import id.snr.pakar.ui.screens.learn.MaterialDetailKonten
import id.snr.pakar.ui.screens.quiz.QuizResultKonten
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import id.snr.pakar.ui.screens.learn.MaterialSectionKonten

/**
 * plan.md 4.9 dan 7.5: bila "Hapus animasi" menyala, layar langsung tampil dalam keadaan
 * akhir (gambar frame pertama = gambar setelah 3 detik). Dengan animasi normal, frame
 * pertama memang berbeda (isi masih muncul berurutan), sebagai pembanding.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class KurangiGerakLayarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun hasil(): HasilKuis {
        val j = BankSoal.semua.associate { it.nomor to it.kunciBenar }
        return HasilKuis("q", SkorKuis.nilai(j), 1_800_000_000_000, j)
    }

    @get:Rule
    val nama = TestName()

    /** Merekam gambar frame pertama dan setelah 3 detik (lewat Roborazzi), lalu membacanya kembali. */
    private fun gambarAwalDanAkhir(kurangiGerak: Boolean, isi: @Composable () -> Unit): Pair<Bitmap, Bitmap> {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent { PAKARTheme(kurangiGerak = kurangiGerak) { isi() } }
        composeRule.mainClock.advanceTimeByFrame()
        val dasar = "build/outputs/roborazzi/gerak/${nama.methodName}"
        File(dasar).parentFile?.mkdirs()
        composeRule.onRoot().captureRoboImage("${dasar}_awal.png")
        composeRule.mainClock.advanceTimeBy(3_000)
        composeRule.onRoot().captureRoboImage("${dasar}_akhir.png")
        return BitmapFactory.decodeFile("${dasar}_awal.png") to BitmapFactory.decodeFile("${dasar}_akhir.png")
    }

    private fun sama(p: Pair<Bitmap, Bitmap>) = p.first.sameAs(p.second)

    @Test
    fun berandaTanpaAnimasi() = assertTrue(sama(gambarAwalDanAkhir(true) { HomeKonten("Siti Aminah", setOf("m1-apa-itu"), {}, {}) }))

    @Test
    fun berandaDenganAnimasiBerbedaDiAwal() =
        assertFalse(sama(gambarAwalDanAkhir(false) { HomeKonten("Siti Aminah", setOf("m1-apa-itu"), {}, {}) }))

    @Test
    fun detailMateriTanpaAnimasi() = assertTrue(
        sama(gambarAwalDanAkhir(true) {
            MaterialSectionKonten(Materi.semua[1], Materi.semua[1].bagian[3], emptySet(), false, null, {}, {}, {}, {})
        }),
    )

    @Test
    fun hasilKuisTanpaAnimasi() = assertTrue(sama(gambarAwalDanAkhir(true) { QuizResultKonten(hasil(), {}, {}, {}) }))

    @Test
    fun dashboardAdminTanpaAnimasi() = assertTrue(
        sama(gambarAwalDanAkhir(true) {
            AdminDashboardKonten(
                KeadaanDashboard.Ada(DataDashboard(AdminOverview(5, 4, 1, 62.0, 1, 2, 1), (1..4).map { AdminModul(it, 3, 5) }, emptyList())),
                "", FilterPasien.SEMUA, false, false, null, {}, {}, {}, {}, {}, {}, {}, {},
            )
        }),
    )
}
