package id.ac.umpku.pakar

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.quiz.QuizScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Fase 8: tes UI alur utama (masuk, kuis sampai kirim, peringatan kosong). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class FlowUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun loginSubmitsTypedCredentials() {
        var submitted: Pair<String, String>? = null
        compose.setContent {
            PakarTheme {
                LoginScreen(
                    loading = false,
                    errorMessage = null,
                    onLogin = { email, password -> submitted = email to password },
                    onRegister = {},
                    onForgotPassword = {},
                )
            }
        }
        compose.onNodeWithText("Email").performTextInput("pasien@example.com")
        compose.onNodeWithText("Password").performTextInput("rahasia123")
        compose.onNodeWithText("Masuk").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("pasien@example.com" to "rahasia123", submitted)
    }

    @Test
    fun quizWarnsOnUnansweredThenSubmitsAllAnswers() {
        var submitted: List<Boolean>? = null
        compose.setContent {
            PakarTheme {
                QuizScreen(
                    submitting = false,
                    errorMessage = null,
                    onExit = {},
                    onSubmit = { submitted = it },
                )
            }
        }
        // Selesai sebelum menjawab: peringatan, belum terkirim.
        compose.onNodeWithText("Selesai").performScrollTo().performClick()
        compose.onNodeWithText("Masih ada pernyataan kosong").assertIsDisplayed()
        assertNull(submitted)
        compose.onNodeWithText("Jawab Dulu").performClick()

        // Jawab 14 pernyataan Benar, maju satu per satu.
        repeat(14) { i ->
            compose.onNodeWithText("Benar").performScrollTo().performClick()
            if (i < 13) {
                compose.onNodeWithText("Selanjutnya").performScrollTo().performClick()
            }
        }
        compose.onNodeWithText("Selesai").performScrollTo().performClick()
        compose.onNodeWithText("Kirim jawaban kuis?").assertIsDisplayed()
        compose.onNodeWithText("Kirim Jawaban").performClick()
        compose.waitForIdle()
        assertEquals(List(14) { true }, submitted)
    }

    @Test
    fun quizSubmitErrorKeepsAnswersForRetry() {
        // Jaringan putus di tengah submit: pesan error tampil, jawaban tetap
        // terpilih sehingga pasien bisa mengirim ulang tanpa mengisi lagi.
        compose.setContent {
            PakarTheme {
                QuizScreen(
                    submitting = false,
                    errorMessage = "Koneksi terputus. Periksa koneksimu lalu coba lagi.",
                    onExit = {},
                    onSubmit = {},
                )
            }
        }
        compose.onNodeWithText("Benar").performScrollTo().performClick()
        compose.onNodeWithText("Benar").assertIsSelected()
        compose.onNodeWithText("Koneksi terputus. Periksa koneksimu lalu coba lagi.")
            .performScrollTo().assertIsDisplayed()
    }
}
