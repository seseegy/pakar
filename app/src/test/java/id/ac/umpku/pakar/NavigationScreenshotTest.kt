package id.ac.umpku.pakar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarBottomBar
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarNavItem
import id.ac.umpku.pakar.core.designsystem.PakarNavRail
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Fase U3: pill navigasi bawah dan rail layar lebar. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Composable
    private fun items() = listOf(
        PakarNavItem(PakarIcons.Home, "Beranda"),
        PakarNavItem(PakarIcons.Materials, "Materi"),
        PakarNavItem(PakarIcons.Progress, "Progress"),
        PakarNavItem(PakarIcons.Profile, "Profil"),
    )

    @Test
    @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun bottomBar() {
        compose.setContent {
            PakarTheme {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(PakarTokens.Background),
                ) {
                    Text(
                        "Beranda",
                        modifier = Modifier.align(Alignment.Center),
                    )
                    PakarBottomBar(
                        items = items(),
                        selectedIndex = 1,
                        onSelect = {},
                        modifier = Modifier.align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/navigation-bottom.png")
    }

    @Test
    @Config(qualifiers = "w900dp-h700dp-xhdpi")
    fun navRail() {
        compose.setContent {
            PakarTheme {
                Row(
                    modifier = Modifier.fillMaxSize()
                        .background(PakarTokens.Background),
                ) {
                    PakarNavRail(
                        items = items(),
                        selectedIndex = 2,
                        onSelect = {},
                    )
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Progress")
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/navigation-rail.png")
    }
}
