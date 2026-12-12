package id.snr.pakar.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import id.snr.pakar.ui.components.JEDA_TEKAN_LAGI_MILLIS
import id.snr.pakar.ui.components.TEKS_TEKAN_LAGI
import id.snr.pakar.ui.components.TekanLagiUntukKeluar
import id.snr.pakar.ui.screens.quiz.QuizScreen
import id.snr.pakar.ui.theme.PAKARTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Perilaku tombol kembali: "tekan sekali lagi untuk keluar" di layar utama, dan
 * konfirmasi sebelum meninggalkan kuis yang sudah diisi tetapi belum dikirim.
 */
@RunWith(RobolectricTestRunner::class)
class TombolKembaliTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun tekanKembali() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    @Test
    fun tekanPertamaMemberiPeringatanTekanKeduaMenutup() {
        rule.setContent { PAKARTheme(kurangiGerak = true) { Box(Modifier.fillMaxSize()) { TekanLagiUntukKeluar(aktif = true) } } }

        tekanKembali()
        rule.onNodeWithText(TEKS_TEKAN_LAGI).assertExists()
        assertFalse(rule.activity.isFinishing)

        tekanKembali()
        assertTrue(rule.activity.isFinishing)
    }

    @Test
    fun peringatanHilangSetelahJedaDanPerluDuaTekanLagi() {
        rule.setContent { PAKARTheme(kurangiGerak = true) { Box(Modifier.fillMaxSize()) { TekanLagiUntukKeluar(aktif = true) } } }

        tekanKembali()
        rule.mainClock.advanceTimeBy(JEDA_TEKAN_LAGI_MILLIS + 500)
        rule.waitForIdle()
        rule.onAllNodesWithText(TEKS_TEKAN_LAGI).assertCountEquals(0)

        tekanKembali()
        assertFalse("tekan setelah jeda habis harus memberi peringatan lagi", rule.activity.isFinishing)
        rule.onNodeWithText(TEKS_TEKAN_LAGI).assertExists()
    }

    @Test
    fun tidakAktifDiLayarLain() {
        rule.setContent { PAKARTheme(kurangiGerak = true) { Box(Modifier.fillMaxSize()) { TekanLagiUntukKeluar(aktif = false) } } }
        tekanKembali()
        rule.onAllNodesWithText(TEKS_TEKAN_LAGI).assertCountEquals(0)
        assertTrue(rule.activity.isFinishing)
    }

    @Test
    fun kuisBelumDiisiLangsungKembali() {
        var ditinggalkan = 0
        rule.setContent { PAKARTheme(kurangiGerak = true) { QuizScreen({}, {}, onTinggalkan = { ditinggalkan++ }) } }
        tekanKembali()
        rule.onAllNodesWithText("Tinggalkan kuis?").assertCountEquals(0)
        // Tanpa jawaban, penjaga kuis menepi dan tombol kembali berjalan seperti biasa.
        assertTrue(rule.activity.isFinishing)
        assertEquals(0, ditinggalkan)
    }

    @Test
    fun kuisSudahDiisiMemintaKonfirmasi() {
        var ditinggalkan = 0
        rule.setContent { PAKARTheme(kurangiGerak = true) { QuizScreen({}, {}, onTinggalkan = { ditinggalkan++ }) } }
        rule.onAllNodesWithText("Benar").onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("1/14 terjawab").assertExists()

        tekanKembali()
        // Lembar bawah baru tersusun setelah animasi munculnya berjalan.
        rule.mainClock.advanceTimeBy(1_000)
        rule.onNodeWithText("Tinggalkan kuis?").assertExists()
        rule.onNodeWithText("Kuis belum dikirim. Jika keluar sekarang, 1 jawaban yang sudah kamu pilih akan hilang.").assertExists()
        assertFalse(rule.activity.isFinishing)

        rule.onNodeWithText("Lanjutkan mengerjakan").performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText("Tinggalkan kuis?").assertCountEquals(0)
        assertEquals(0, ditinggalkan)

        tekanKembali()
        rule.mainClock.advanceTimeBy(1_000)
        rule.onNodeWithText("Tinggalkan kuis").performClick()
        rule.waitForIdle()
        assertEquals(1, ditinggalkan)
    }
}
