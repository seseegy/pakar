package id.snr.pakar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tangkapan layar Roborazzi untuk layar contoh Tahap 1B (plan.md 4.10: ukuran normal,
 * layar kecil, dan font besar). Hasil: berkas PNG di app/build/outputs/roborazzi/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class KerangkaScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun ambil(nama: String, isi: @Composable () -> Unit) {
        composeRule.setContent { PAKARTheme(kurangiGerak = false) { isi() } }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/$nama.png")
    }

    @Test
    fun kerangkaScreen() = ambil("kerangka_screen") { KerangkaScreen(onBukaLayar = {}) }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun kerangkaScreenLayarKecil() = ambil("kerangka_screen_layar_kecil") {
        KerangkaScreen(onBukaLayar = {})
    }

    @Test
    fun kerangkaScreenFontBesar() = ambil("kerangka_screen_font_besar") {
        val kepadatan = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(kepadatan.density, fontScale = 1.3f)) {
            KerangkaScreen(onBukaLayar = {})
        }
    }

    @Test
    fun layarSementara() = ambil("layar_sementara") {
        LayarSementara(judul = "Tata cara penggunaan", onBack = {})
    }

    @Test
    fun keadaanKomponen() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PAKARTheme(kurangiGerak = true) {
                PAKARBackground {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PAKARButton(text = "Masuk", onClick = {})
                        PAKARButton(text = "Masuk", onClick = {}, memuat = true)
                        PAKARButton(text = "Daftar", onClick = {}, enabled = false)
                        PAKARSecondaryButton(text = "Daftar akun baru", onClick = {})
                        PAKARSecondaryButton(text = "Nonaktif", onClick = {}, enabled = false)
                        SectionCard(title = "Kartu yang bisa ditekan", onClick = {}) {
                            androidx.compose.material3.Text("Isi kartu.")
                        }
                        InfoNote(text = "Catatan singkat dengan garis aksen.")
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.onRoot().captureRoboImage("build/outputs/roborazzi/keadaan_komponen.png")
    }
}
