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
