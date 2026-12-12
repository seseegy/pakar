package id.ac.umpku.pakar

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.feature.quiz.QuizAnswerSheetScreen
import id.ac.umpku.pakar.feature.quiz.QuizHistoryScreen
import id.ac.umpku.pakar.feature.quiz.QuizResultScreen
import id.ac.umpku.pakar.feature.quiz.QuizScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h852dp-xxhdpi")
class QuizScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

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
    fun quiz() {
        compose.setContent {
            PakarTheme {
                QuizScreen(
                    submitting = false,
                    errorMessage = null,
                    onExit = {},
                    onSubmit = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz.png")
    }

    @Test
    fun quizAnswered() {
        compose.setContent {
            PakarTheme {
                QuizScreen(
                    submitting = false,
                    errorMessage = null,
                    onExit = {},
                    onSubmit = {},
                )
            }
        }
        compose.onNodeWithText("Benar").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz-answered.png")
    }

    @Test
    fun quizResult() {
        // Reduced-motion: Lottie langsung bingkai akhir dan gerak lain
        // pudar singkat, supaya golden tidak bergantung waktu bingkai.
        val context = ApplicationProvider.getApplicationContext<Context>()
        Settings.Global.putFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            0f,
        )
        compose.setContent {
            PakarTheme {
                QuizResultScreen(
                    attempt = attempt,
                    participantName = "Siti Aminah",
                    isFirstAttempt = true,
                    onShowAnswers = {},
                    onRetry = {},
                    onHome = {},
                )
            }
        }
        // Lottie perayaan 2 detik tidak ditunggu waitForIdle; majukan
        // jam sampai bingkai akhir supaya golden deterministik.
        compose.mainClock.advanceTimeBy(2_500)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz-result.png")
    }

    @Test
    fun quizAnswers() {
        compose.setContent {
            PakarTheme { QuizAnswerSheetScreen(attempt = attempt, onBack = {}) }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz-answers.png")
    }

    @Test
    fun quizHistory() {
        compose.setContent {
            PakarTheme {
                QuizHistoryScreen(
                    attempts = listOf(attempt),
                    onBack = {},
                    onStart = {},
                    onOpen = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz-history.png")
    }

    @Test
    fun quizHistoryEmpty() {
        compose.setContent {
            PakarTheme {
                QuizHistoryScreen(
                    attempts = emptyList(),
                    onBack = {},
                    onStart = {},
                    onOpen = {},
                )
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/quiz-history-empty.png")
    }
}
