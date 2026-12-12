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
    /** Bagian materi selesai saat submit, dihitung server (K4). */
    val sectionsCompletedBefore: Int? = null,
    /** Seluruh materi sudah tuntas sebelum pengerjaan ini (K4). */
    val materialsCompletedBefore: Boolean? = null,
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
            sectionsCompletedBefore =
                if (row.isNull("sections_completed_before")) null
                else row.optInt("sections_completed_before"),
            materialsCompletedBefore =
                if (row.isNull("materials_completed_before")) null
                else row.optBoolean("materials_completed_before"),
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
    private val columnsA2 = "$columns,sections_completed_before," +
        "materials_completed_before"

    /** Migration A2 belum live: kolom baru belum dikenal PostgREST. */
    private fun isMissingColumn(e: AuthException): Boolean =
        e.code in setOf("PGRST204", "42703")

    /** Seluruh pengerjaan pasien, terlama dulu (pertama = skor analisis). */
    suspend fun fetchAttempts(session: AuthSession): List<QuizAttempt> {
        val result = try {
            SupabaseHttp.request(
                "GET",
                "/rest/v1/quiz_attempts?select=$columnsA2" +
                    "&user_id=eq.${session.userId}&order=created_at.asc,id.asc",
                null,
                bearer = session.accessToken,
            )
        } catch (e: AuthException) {
            if (!isMissingColumn(e)) throw e
            SupabaseHttp.request(
                "GET",
                "/rest/v1/quiz_attempts?select=$columns" +
                    "&user_id=eq.${session.userId}&order=created_at.asc,id.asc",
                null,
                bearer = session.accessToken,
            )
        }
        val array = result as? JSONArray
            ?: throw AuthException("Riwayat kuismu belum bisa dimuat. Coba lagi ya.")
        return parseQuizAttempts(array)
    }

    /**
     * Kirim 14 jawaban; kembalikan baris tersimpan dengan skor server.
     * [clientAttemptId] tetap sama untuk satu sesi pengerjaan (P2):
     * kiriman ulang karena koneksi putus ditolak server sebagai duplikat
     * dan baris yang sudah tercatat dikembalikan, bukan pengerjaan baru.
     */
    suspend fun submit(
        session: AuthSession,
        answers: List<Boolean>,
        clientAttemptId: String,
    ): QuizAttempt {
        require(answers.size == PakarContent.quizQuestions.size) {
            "answers harus ${PakarContent.quizQuestions.size} boolean"
        }
        val local = PakarContent.scoreQuiz(answers)
        fun body(withClientId: Boolean) = JSONObject()
            .put("user_id", session.userId)
            .put("correct_count", local.correctCount)
            .put("wrong_count", local.wrongCount)
            .put("score_percent", local.scorePercent)
            .put("category", local.category)
            .put("answers", JSONArray(answers))
            .apply {
                if (withClientId) put("client_attempt_id", clientAttemptId)
            }
        val result = try {
            SupabaseHttp.request(
                "POST",
                "/rest/v1/quiz_attempts?select=$columnsA2",
                body(withClientId = true),
                bearer = session.accessToken,
                prefer = "return=representation",
            )
        } catch (e: AuthException) {
            when {
                // Duplikat idempoten: pengerjaan ini sudah tercatat.
                e.httpStatus == 409 || e.code == "23505" -> {
                    return fetchByClientAttemptId(session, clientAttemptId)
                        ?: throw e
                }
                // Migration A2 belum live: kirim skema lama.
                isMissingColumn(e) -> SupabaseHttp.request(
                    "POST",
                    "/rest/v1/quiz_attempts?select=$columns",
                    body(withClientId = false),
                    bearer = session.accessToken,
                    prefer = "return=representation",
                )
                else -> throw e
            }
        }
        val array = result as? JSONArray
        if (array == null || array.length() == 0) {
            throw AuthException("Jawaban kuismu belum bisa dikirim. Coba lagi ya.")
        }
        return parseQuizAttempts(array).first()
    }

    private suspend fun fetchByClientAttemptId(
        session: AuthSession,
        clientAttemptId: String,
    ): QuizAttempt? {
        val result = SupabaseHttp.request(
            "GET",
            "/rest/v1/quiz_attempts?select=$columnsA2" +
                "&user_id=eq.${session.userId}" +
                "&client_attempt_id=eq.$clientAttemptId",
            null,
            bearer = session.accessToken,
        )
        val array = result as? JSONArray ?: return null
        return parseQuizAttempts(array).firstOrNull()
    }
}
