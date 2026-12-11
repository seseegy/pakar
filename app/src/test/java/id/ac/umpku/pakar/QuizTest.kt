package id.ac.umpku.pakar

import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.parseQuizAttempts
import id.ac.umpku.pakar.feature.quiz.formatAttemptDate
import id.ac.umpku.pakar.feature.quiz.formatScorePercent
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizTest {
    @Test
    fun questionsMatchRevisionKey() {
        assertEquals(14, PakarContent.quizQuestions.size)
        val falseKey = PakarContent.quizQuestions.indices
            .filter { !PakarContent.quizQuestions[it].answerKey }
            .map { it + 1 }
        assertEquals(listOf(2, 9, 12), falseKey)
        PakarContent.quizQuestions.forEach {
            assertTrue(it.statement.isNotBlank())
            assertTrue(it.explanation.isNotBlank())
        }
    }

    @Test
    fun scoringMirrorsServer() {
        val key = PakarContent.quizQuestions.map { it.answerKey }
        val perfect = PakarContent.scoreQuiz(key)
        assertEquals(14, perfect.correctCount)
        assertEquals(0, perfect.wrongCount)
        assertEquals(100.0, perfect.scorePercent, 0.001)
        assertEquals("Baik", perfect.category)

        // Semua dijawab Benar: 11 tepat (sama dengan uji trigger Supabase).
        val allTrue = PakarContent.scoreQuiz(List(14) { true })
        assertEquals(11, allTrue.correctCount)
        assertEquals(78.57, allTrue.scorePercent, 0.001)
        assertEquals("Baik", allTrue.category)

        fun withCorrect(n: Int) = PakarContent.scoreQuiz(
            key.mapIndexed { i, k -> if (i < n) k else !k },
        )
        assertEquals("Cukup", withCorrect(10).category) // 71,43
        assertEquals("Cukup", withCorrect(8).category) // 57,14
        assertEquals("Kurang", withCorrect(7).category) // 50
        assertEquals(50.0, withCorrect(7).scorePercent, 0.001)
    }

    @Test
    fun parseAttemptsAndFormatting() {
        val rows = parseQuizAttempts(
            JSONArray(
                """[{"id":"a1","correct_count":11,"wrong_count":3,""" +
                    """"score_percent":78.57,"category":"Baik",""" +
                    """"answers":[true,true,true,true,true,true,true,true,""" +
                    """true,true,true,true,true,true],""" +
                    """"completed_at":"2026-12-12T00:00:00Z"}]""",
            ),
        )
        assertEquals(1, rows.size)
        assertEquals(11, rows[0].correctCount)
        assertEquals(14, rows[0].answers.size)
        assertEquals("78,57%", formatScorePercent(78.57))
        assertEquals("100%", formatScorePercent(100.0))
        assertEquals("50%", formatScorePercent(50.0))
        assertTrue(formatAttemptDate(rows[0].completedAt).contains("2026"))
        assertEquals("", formatAttemptDate(null))
    }
}
