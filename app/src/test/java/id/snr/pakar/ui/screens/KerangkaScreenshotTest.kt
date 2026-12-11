package id.snr.pakar.ui.screens

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tangkapan layar Roborazzi untuk layar contoh Tahap 1.
 * Hasil: berkas PNG di app/build/outputs/roborazzi/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class KerangkaScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun kerangkaScreen() {
        composeRule.setContent {
            PAKARTheme {
                KerangkaScreen(onBukaLayar = {})
            }
        }
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/kerangka_screen.png")
    }

    @Test
    fun layarSementara() {
        composeRule.setContent {
            PAKARTheme {
                LayarSementara(judul = "Tata cara penggunaan", onBack = {})
            }
        }
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/layar_sementara.png")
    }
}
