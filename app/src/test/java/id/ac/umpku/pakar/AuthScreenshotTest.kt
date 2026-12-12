package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.feature.auth.GuideScreen
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.auth.RegisterScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class AuthScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun login() {
        compose.setContent {
            PakarTheme {
                LoginScreen(false, null, { _, _ -> }, {}, {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/login.png")
    }

    @Test
    fun register() {
        compose.setContent {
            PakarTheme {
                RegisterScreen(false, null, { _, _, _ -> }, {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/register.png")
    }

    @Test
    fun guide() {
        compose.setContent {
            PakarTheme {
                GuideScreen(false, null) {}
            }
        }
        // Stagger masuk + gambar Coil async sempat membuat golden
        // flaky (CI 48926730160 gagal sekali, rerun hijau); majukan
        // jam sampai keadaan akhir supaya deterministik.
        compose.mainClock.advanceTimeBy(2_500)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/guide.png")
    }
}
