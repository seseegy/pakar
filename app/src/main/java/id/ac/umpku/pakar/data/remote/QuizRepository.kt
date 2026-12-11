package id.ac.umpku.pakar.data.remote

import id.ac.umpku.pakar.data.content.PakarContent
import org.json.JSONArray
import org.json.JSONObject

/** Satu pengerjaan kuis tercatat di Supabase (skor resmi dari server). */
data class QuizAttempt(
    val id: String,
    val correctCount: Int,
    val wrongCount: Int,
    val scorePercent: Double,
    val category: String,
    /** 14 jawaban pasien, true = dijawab Benar. */
    val answers: List<Boolean>,
    val completedAt: String?,
)

fun parseQuizAttempts(array: JSONArray): List<QuizAttempt> =
    (0 until array.length()).map { i ->
        val row = array.getJSONObject(i)
        val answers = row.optJSONArray("answers") ?: JSONArray()
        QuizAttempt(
            id = row.optString("id"),
            correctCount = row.optInt("correct_count"),
            wrongCount = row.optInt("wrong_count"),
            scorePercent = row.optDouble("score_percent", 0.0),
            category = row.optString("category"),
            answers = (0 until answers.length()).map { answers.optBoolean(it) },
            completedAt = if (row.isNull("completed_at")) null
            else row.optString("completed_at").ifEmpty { null },
        )
    }

/**
 * Kuis langsung ke Supabase (online only, Fase 4 plan.md). Kuis bisa
 * dikerjakan kapan saja dan berulang; pengerjaan pertama adalah skor
 * analisis penelitian. Skor dihitung ulang trigger server dari answers,
 * nilai kiriman klien diabaikan.
 */
class QuizRepository {
    private val columns =
        "id,correct_count,wrong_count,score_percent,category,answers,completed_at"

    /** Seluruh pengerjaan pasien, terlama dulu (pertama = skor analisis). */
    suspend fun fetchAttempts(session: AuthSession): List<QuizAttempt> {
        val result = SupabaseHttp.request(
            "GET",
            "/rest/v1/quiz_attempts?select=$columns" +
                "&user_id=eq.${session.userId}&order=created_at.asc,id.asc",
            null,
            bearer = session.accessToken,
        )
        val array = result as? JSONArray
            ?: throw AuthException("Riwayat kuismu belum bisa dimuat. Coba lagi ya.")
        return parseQuizAttempts(array)
    }

    /** Kirim 14 jawaban; kembalikan baris tersimpan dengan skor server. */
    suspend fun submit(session: AuthSession, answers: List<Boolean>): QuizAttempt {
        require(answers.size == PakarContent.quizQuestions.size) {
            "answers harus ${PakarContent.quizQuestions.size} boolean"
        }
        val local = PakarContent.scoreQuiz(answers)
        val body = JSONObject()
            .put("user_id", session.userId)
            .put("correct_count", local.correctCount)
            .put("wrong_count", local.wrongCount)
            .put("score_percent", local.scorePercent)
            .put("category", local.category)
            .put("answers", JSONArray(answers))
        val result = SupabaseHttp.request(
            "POST",
            "/rest/v1/quiz_attempts?select=$columns",
            body,
            bearer = session.accessToken,
            prefer = "return=representation",
        )
        val array = result as? JSONArray
        if (array == null || array.length() == 0) {
            throw AuthException("Jawaban kuismu belum bisa dikirim. Coba lagi ya.")
        }
        return parseQuizAttempts(array).first()
    }
}
