package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class SplashScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun splash() {
        compose.setContent {
            PakarTheme { SplashScreen(onStart = {}) }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/splash.png")
    }
}
