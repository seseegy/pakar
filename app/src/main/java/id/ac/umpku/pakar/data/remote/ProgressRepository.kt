package id.ac.umpku.pakar.data.remote

import org.json.JSONArray
import org.json.JSONObject

/** Satu baris learning_progress milik pasien yang sedang masuk. */
data class SectionProgress(
    val moduleId: Int,
    val optionId: String,
    val completed: Boolean,
    val completedAt: String?,
)

fun parseProgress(array: JSONArray): List<SectionProgress> =
    (0 until array.length()).map { i ->
        val row = array.getJSONObject(i)
        SectionProgress(
            moduleId = row.optInt("module_id"),
            optionId = row.optString("option_id"),
            completed = row.optBoolean("completed", false),
            completedAt = if (row.isNull("completed_at")) null
            else row.optString("completed_at").ifEmpty { null },
        )
    }

/**
 * Progress materi langsung ke Supabase (online only, Fase 3 plan.md).
 * Waktu selesai diisi trigger server, bukan jam perangkat.
 */
class ProgressRepository {
    suspend fun fetchProgress(session: AuthSession): List<SectionProgress> {
        val result = SupabaseHttp.request(
            "GET",
            "/rest/v1/learning_progress" +
                "?select=module_id,option_id,completed,completed_at" +
                "&user_id=eq.${session.userId}",
            null,
            bearer = session.accessToken,
        )
        val array = result as? JSONArray
            ?: throw AuthException("Kemajuan belajarmu belum bisa dimuat. Coba lagi ya.")
        return parseProgress(array)
    }

    /** Tandai bagian selesai; idempoten lewat upsert unik (user_id, option_id). */
    suspend fun markCompleted(
        session: AuthSession,
        moduleId: Int,
        optionId: String,
    ): SectionProgress {
        val body = JSONObject()
            .put("user_id", session.userId)
            .put("module_id", moduleId)
            .put("option_id", optionId)
            .put("completed", true)
        val result = SupabaseHttp.request(
            "POST",
            "/rest/v1/learning_progress?on_conflict=user_id,option_id" +
                "&select=module_id,option_id,completed,completed_at",
            body,
            bearer = session.accessToken,
            prefer = "resolution=merge-duplicates,return=representation",
        )
        val array = result as? JSONArray
        if (array == null || array.length() == 0) {
            throw AuthException("Kemajuanmu belum bisa disimpan. Coba lagi ya.")
        }
        return parseProgress(array).first()
    }
}
