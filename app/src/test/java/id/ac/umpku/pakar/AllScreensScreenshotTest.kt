package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.feature.auth.CheckEmailScreen
import id.ac.umpku.pakar.feature.auth.ForgotPasswordScreen
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.auth.SessionErrorScreen
import id.ac.umpku.pakar.feature.profile.AboutScreen
import id.ac.umpku.pakar.feature.profile.HelpScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Render layar yang belum punya golden, dengan data mock.
 * Melengkapi daftar semua layar untuk ditinjau visual.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class AllScreensScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun forgotPassword() {
        compose.setContent {
            PakarTheme {
                ForgotPasswordScreen(
                    loading = false,
                    errorMessage = null,
                    sent = false,
                    onSend = {},
                    onBack = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/forgot-password.png")
    }

    @Test
    fun checkEmail() {
        compose.setContent {
            PakarTheme {
                CheckEmailScreen(email = "sari.pasien@example.com", onBackToLogin = {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/check-email.png")
    }

    @Test
    fun help() {
        compose.setContent {
            PakarTheme { HelpScreen(onBack = {}) }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/help.png")
    }

    @Test
    fun about() {
        compose.setContent {
            PakarTheme { AboutScreen(versionName = "1.0.0", onBack = {}) }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/about.png")
    }

    @Test
    fun loading() {
        compose.setContent {
            PakarTheme { LoadingScreen(message = "Memuat data kamu...") }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/loading.png")
    }

    @Test
    fun sessionError() {
        compose.setContent {
            PakarTheme {
                SessionErrorScreen(
                    message = "PAKAR membutuhkan koneksi internet. " +
                        "Periksa koneksimu lalu coba lagi.",
                    onRetry = {},
                    onLogin = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/session-error.png")
    }
}
