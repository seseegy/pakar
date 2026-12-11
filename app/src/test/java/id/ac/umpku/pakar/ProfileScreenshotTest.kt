package id.ac.umpku.pakar

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.SectionProgress
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.profile.ProfileScreen
import id.ac.umpku.pakar.feature.profile.SourcesScreen
import id.ac.umpku.pakar.feature.progress.HistoryScreen
import id.ac.umpku.pakar.feature.progress.ProgressScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class ProfileScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val rows = PakarContent.modules.first().sections.map {
        SectionProgress(1, it.optionId, true, "2026-12-12T01:00:00Z")
    } + SectionProgress(
        2, PakarContent.modules[1].sections.first().optionId, true,
        "2026-12-12T02:00:00Z",
    )

    private val attempt = QuizAttempt(
        id = "a1",
        correctCount = 11,
        wrongCount = 3,
        scorePercent = 78.57,
        category = "Baik",
        answers = List(14) { true },
        completedAt = "2026-12-12T00:00:00Z",
    )

    @Test
    fun progress() {
        compose.setContent {
            PakarTheme {
                ProgressScreen(
                    rows = rows,
                    quizAttempts = listOf(attempt),
                    onOpenModule = {},
                    onOpenQuiz = {},
                    onOpenHistory = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/progress.png")
    }

    @Test
    fun history() {
        compose.setContent {
            PakarTheme {
                HistoryScreen(
                    rows = rows,
                    quizAttempts = listOf(attempt),
                    onBack = {},
                    onOpenModule = {},
                    onOpenAttempt = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/history.png")
    }

    @Test
    fun profile() {
        compose.setContent {
            PakarTheme {
                ProfileScreen(
                    profile = UserProfile(
                        id = "u1",
                        fullName = "Siti Aminah",
                        role = "patient",
                        onboardingCompleted = true,
                        consentAt = "2026-12-12T00:00:00Z",
                    ),
                    email = "siti@example.com",
                    savingName = false,
                    nameError = null,
                    nameSaved = false,
                    onSaveName = {},
                    onOpenHistory = {},
                    onOpenGuide = {},
                    onOpenHelp = {},
                    onOpenAbout = {},
                    onOpenSources = {},
                    onLogout = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/profile.png")
    }

    @Test
    fun sources() {
        compose.setContent {
            PakarTheme { SourcesScreen(onBack = {}) }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/sources.png")
    }
}
