package id.snr.pakar.ui.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Rangkaian bingkai perpindahan layar dari NavHost sungguhan (plan.md 4.9), untuk
 * memeriksa bahwa layar bergeser tanpa saat kosong. Hasil: build/outputs/roborazzi/transisi/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class TransisiScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var nav: NavHostController
    private val bingkai = listOf(0L, 64L, 128L, 192L, 256L, 352L, 480L)

    private fun bukaBeranda() {
        rule.setContent {
            PAKARTheme(kurangiGerak = false) {
                nav = rememberNavController()
                PAKARNavHost(navController = nav)
            }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread { nav.bukaBersih(Route.Home.pola) }
        rule.mainClock.advanceTimeBy(3_000)
    }

    private fun rekam(nama: String, aksi: () -> Unit) {
        rule.runOnUiThread(aksi)
        var lalu = 0L
        bingkai.forEach { t ->
            rule.mainClock.advanceTimeBy(t - lalu)
            lalu = t
            rule.onRoot().captureRoboImage("build/outputs/roborazzi/transisi/${nama}_${"%03d".format(t)}.png")
        }
        rule.mainClock.advanceTimeBy(2_000)
    }

    @Test
    fun pindahTabDanLayar() {
        bukaBeranda()
        rekam("1_tab_beranda_ke_kuis") {
            nav.navigate(Route.Quiz.pola) {
                popUpTo(Route.Home.pola) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        rekam("2_kembali_kuis_ke_beranda") { nav.popBackStack() }
        rekam("3_maju_ke_tentang") { nav.navigate(Route.About.pola) }
        rekam("4_kembali_dari_tentang") { nav.popBackStack() }
    }
}
