package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.home.HomeScreen
import id.ac.umpku.pakar.feature.materials.MaterialDetailScreen
import id.ac.umpku.pakar.feature.materials.MaterialsHubScreen
import id.ac.umpku.pakar.feature.materials.ModuleOverviewScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class MaterialsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val completed = setOf("m1-apa-itu", "m1-gen-penyebab", "m1-kualitas-hidup")

    @Test
    fun home() {
        compose.setContent {
            PakarTheme {
                HomeScreen(
                    profile = UserProfile("u1", "Siti Aminah", "patient", true, null),
                    completed = completed,
                    quizAttempts = emptyList(),
                    onStartLearning = {},
                    onOpenModule = {},
                    onOpenQuiz = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/home.png")
    }

    @Test
    fun materialsHub() {
        compose.setContent {
            PakarTheme { MaterialsHubScreen(completed) {} }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/materials-hub.png")
    }

    @Test
    fun moduleOverview() {
        compose.setContent {
            PakarTheme {
                ModuleOverviewScreen(
                    module = PakarContent.module(2)!!,
                    completed = completed,
                    onBack = {},
                    onOpenSection = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/module-overview.png")
    }

    @Test
    fun materialDetail() {
        val (module, section) = PakarContent.section("m2-sadari")!!
        compose.setContent {
            PakarTheme {
                MaterialDetailScreen(
                    module = module,
                    section = section,
                    completed = completed,
                    saving = false,
                    errorMessage = null,
                    onBack = {},
                    onOpenSection = {},
                    onComplete = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/material-detail.png")
    }

    @Test
    fun materialDetailAccordion() {
        val (module, section) = PakarContent.section("m2-tanda-gejala")!!
        compose.setContent {
            PakarTheme {
                MaterialDetailScreen(
                    module = module,
                    section = section,
                    completed = completed,
                    saving = false,
                    errorMessage = null,
                    onBack = {},
                    onOpenSection = {},
                    onComplete = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Benjolan pada payudara").performClick()
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/material-detail-accordion.png")
    }
}
