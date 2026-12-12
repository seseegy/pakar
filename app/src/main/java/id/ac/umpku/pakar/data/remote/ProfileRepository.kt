package id.ac.umpku.pakar.data.remote

import org.json.JSONArray
import org.json.JSONObject

/**
 * Data diri pasien (Fase 5 plan.md). Hanya nama yang bisa diubah dari
 * aplikasi; email dipegang Supabase Auth, role dan consent_at dijaga
 * trigger guard_profile_update() di server.
 */
class ProfileRepository {
    suspend fun updateFullName(session: AuthSession, fullName: String): UserProfile {
        val result = SupabaseHttp.request(
            "PATCH",
            "/rest/v1/profiles?id=eq.${session.userId}" +
                "&select=id,full_name,role,onboarding_completed,consent_at",
            JSONObject().put("full_name", fullName.trim()),
            bearer = session.accessToken,
            prefer = "return=representation",
        )
        val array = result as? JSONArray
        if (array == null || array.length() == 0) {
            throw AuthException("Nama belum bisa disimpan. Coba lagi ya.")
        }
        return parseProfile(array.getJSONObject(0))
    }
}

/** Konfigurasi versi aplikasi dari server (P8 Fase A4). */
data class AppConfig(
    val minVersionCode: Int,
    val latestVersionName: String?,
    val updateMessage: String?,
)

fun parseAppConfig(array: JSONArray): AppConfig? {
    if (array.length() == 0) return null
    val row = array.getJSONObject(0)
    return AppConfig(
        minVersionCode = row.optInt("min_version_code", 1),
        latestVersionName = if (row.isNull("latest_version_name")) null
        else row.optString("latest_version_name").ifEmpty { null },
        updateMessage = if (row.isNull("update_message")) null
        else row.optString("update_message").ifEmpty { null },
    )
}

/** Perlu pemberitahuan perbarui aplikasi atau tidak. Murni. */
fun needsAppUpdate(currentVersionCode: Int, config: AppConfig?): Boolean =
    config != null && currentVersionCode < config.minVersionCode

class AppConfigRepository {
    /** Null bila tabel belum ada live atau server tidak terjangkau:
     *  cek versi tidak boleh menghalangi pasien belajar. */
    suspend fun fetch(session: AuthSession): AppConfig? = try {
        val result = SupabaseHttp.request(
            "GET",
            "/rest/v1/app_config?select=min_version_code," +
                "latest_version_name,update_message&id=eq.1",
            null,
            bearer = session.accessToken,
        )
        (result as? JSONArray)?.let { parseAppConfig(it) }
    } catch (_: AuthException) {
        null
    }
}
