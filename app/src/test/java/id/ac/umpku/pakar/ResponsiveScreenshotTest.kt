package id.ac.umpku.pakar

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.home.HomeScreen
import id.ac.umpku.pakar.feature.progress.ProgressScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Fase 8: layar kecil, layar lebar, huruf besar sistem, data kosong. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ResponsiveScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val profile = UserProfile(
        id = "u1",
        fullName = "Siti Aminah",
        role = "patient",
        onboardingCompleted = true,
        consentAt = "2026-12-12T00:00:00Z",
    )

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun homeSmallEmpty() {
        compose.setContent {
            PakarTheme {
                HomeScreen(profile, emptySet(), emptyList(), {}, {}, {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/home-small-empty.png")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-xhdpi")
    fun homeWide() {
        compose.setContent {
            PakarTheme {
                HomeScreen(profile, emptySet(), emptyList(), {}, {}, {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/home-wide.png")
    }

    @Test
    @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun loginLargeFont() {
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.5f),
            ) {
                PakarTheme {
                    LoginScreen(false, null, { _, _ -> }, {}, {})
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/login-large-font.png")
    }

    @Test
    @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun progressEmpty() {
        compose.setContent {
            PakarTheme {
                ProgressScreen(emptyList(), emptyList(), {}, {}, {})
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/progress-empty.png")
    }
}
