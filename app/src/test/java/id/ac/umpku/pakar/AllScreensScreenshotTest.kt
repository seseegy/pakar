package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.core.designsystem.PakarEmptyState
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.feature.auth.CheckEmailScreen
import id.ac.umpku.pakar.feature.auth.ForgotPasswordScreen
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.auth.NewPasswordScreen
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
                CheckEmailScreen(
                    email = "sari.pasien@example.com",
                    onBackToLogin = {},
                    onResend = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/check-email.png")
    }

    @Test
    fun newPassword() {
        compose.setContent {
            PakarTheme {
                NewPasswordScreen(
                    loading = false,
                    errorMessage = null,
                    onSave = {},
                    onBackToLogin = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/new-password.png")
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

    @Test
    fun loginError() {
        compose.setContent {
            PakarTheme {
                LoginScreen(
                    loading = false,
                    errorMessage = "Email atau password tidak cocok. " +
                        "Periksa kembali lalu coba lagi.",
                    onLogin = { _, _ -> },
                    onRegister = {},
                    onForgotPassword = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/login-error.png")
    }

    @Test
    fun emptyState() {
        compose.setContent {
            PakarTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PakarTokens.Background)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PakarEmptyState(
                        icon = PakarIcons.Search,
                        title = "Tidak ditemukan",
                        body = "Belum ada hasil untuk pencarian ini. " +
                            "Coba kata kunci lain.",
                        actionText = "Lihat Semua",
                        onAction = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/empty-state.png")
    }
}
