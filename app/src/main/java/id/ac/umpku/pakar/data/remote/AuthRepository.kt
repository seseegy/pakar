package id.ac.umpku.pakar.data.remote

import android.content.Context
import java.net.URLDecoder
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
)

data class UserProfile(
    val id: String,
    val fullName: String,
    val role: String,
    val onboardingCompleted: Boolean,
    val consentAt: String?,
    val consentVersion: String? = null,
)

/** Versi teks persetujuan yang ditampilkan saat daftar (P5). Naikkan
 *  versi ini setiap teks persetujuan di strings.xml berubah. */
const val CONSENT_VERSION = "v1-2026-12-12"

data class SignUpResult(
    val session: AuthSession?,
    val profile: UserProfile?,
    val needsEmailConfirmation: Boolean,
)

/** Error auth yang sudah diterjemahkan ramah untuk pasien. */
class AuthException(
    val friendlyMessage: String,
    val code: String? = null,
    val isNetwork: Boolean = false,
    val httpStatus: Int? = null,
) : Exception(friendlyMessage) {
    /**
     * Token akses kedaluwarsa/ditolak server: aman dicoba ulang sekali setelah
     * refresh token dipakai, karena permintaan pertama ditolak sebelum diproses
     * (tidak ada data ganda). 403 bukan sesi kedaluwarsa: itu penolakan akses.
     */
    val isSessionExpired: Boolean
        get() = !isNetwork && (httpStatus == 401 || code in SESSION_EXPIRED_CODES)

    private companion object {
        val SESSION_EXPIRED_CODES = setOf(
            "PGRST303", "refresh_token_not_found", "refresh_token_already_used",
            "session_not_found", "session_expired", "bad_jwt", "no_authorization",
        )
    }
}

/** Terjemahan kode error Supabase Auth; pesan mentah server tidak diteruskan. */
fun friendlyAuthError(code: String?, httpStatus: Int): String = when (code) {
    "invalid_credentials" -> "Email atau password salah. Periksa lagi ya."
    "email_not_confirmed" ->
        "Email kamu belum terverifikasi. Buka tautan verifikasi di email lalu masuk lagi."
    "user_already_exists", "email_exists" ->
        "Email ini sudah terdaftar. Silakan masuk, atau pakai lupa password."
    "weak_password" -> "Password terlalu lemah. Pakai minimal 8 karakter yang lebih beragam."
    "over_request_rate_limit", "over_email_send_rate_limit" ->
        "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
    "validation_failed" -> "Data yang kamu isi belum benar. Periksa kembali."
    "signup_disabled" -> "Pendaftaran sedang ditutup. Hubungi petugas untuk bantuan."
    else -> when {
        httpStatus == 401 -> "Sesi kamu berakhir. Silakan masuk lagi."
        httpStatus == 403 -> "Kamu tidak punya akses untuk itu. Coba masuk lagi ya."
        httpStatus >= 500 -> "Server sedang bermasalah. Coba lagi sebentar lagi."
        else -> "Terjadi kendala. Coba lagi ya."
    }
}

fun parseSession(json: JSONObject): AuthSession? {
    val access = json.optString("access_token")
    val refresh = json.optString("refresh_token")
    val user = json.optJSONObject("user") ?: return null
    val id = user.optString("id")
    if (access.isEmpty() || refresh.isEmpty() || id.isEmpty()) return null
    return AuthSession(access, refresh, id, user.optString("email"))
}

/** Tautan email Supabase diarahkan kembali ke aplikasi (Fase A1, K1/K2). */
const val RESET_PASSWORD_REDIRECT = "pakar://reset-password"
const val AUTH_CALLBACK_REDIRECT = "pakar://auth-callback"

/** Hasil membaca tautan email yang membuka aplikasi. */
sealed interface AuthDeepLink {
    /** Tautan reset password: token akses sekali pakai untuk password baru. */
    data class Recovery(val accessToken: String) : AuthDeepLink
    /** Tautan verifikasi email selesai: pasien tinggal masuk. */
    data object EmailConfirmed : AuthDeepLink
    /** Tautan kedaluwarsa/sudah dipakai atau tidak dikenal. */
    data object Invalid : AuthDeepLink
}

/**
 * Baca parameter tautan Supabase (implicit flow): token dan type ada di
 * fragment `#access_token=...&type=recovery`, error di `error_code`.
 * Fungsi murni supaya teruji unit tanpa Android Uri.
 */
fun parseAuthDeepLink(uri: String): AuthDeepLink {
    val params = mutableMapOf<String, String>()
    listOf(uri.substringAfter('#', ""), uri.substringAfter('?', "")
        .substringBefore('#')).forEach { part ->
        part.split('&').forEach { pair ->
            val key = pair.substringBefore('=', "")
            if (key.isNotEmpty()) {
                params[key] = runCatching {
                    URLDecoder.decode(pair.substringAfter('=', ""), "UTF-8")
                }.getOrDefault(pair.substringAfter('=', ""))
            }
        }
    }
    if (params.containsKey("error") || params.containsKey("error_code")) {
        return AuthDeepLink.Invalid
    }
    val token = params["access_token"].orEmpty()
    return when (params["type"]) {
        "recovery" -> if (token.isNotEmpty()) {
            AuthDeepLink.Recovery(token)
        } else {
            AuthDeepLink.Invalid
        }
        "signup", "email_change" -> AuthDeepLink.EmailConfirmed
        else -> AuthDeepLink.Invalid
    }
}

fun parseProfile(json: JSONObject): UserProfile = UserProfile(
    id = json.optString("id"),
    fullName = json.optString("full_name"),
    role = json.optString("role", "patient"),
    onboardingCompleted = json.optBoolean("onboarding_completed", false),
    consentAt = json.optString("consent_at").ifEmpty { null },
    consentVersion = if (json.isNull("consent_version")) null
    else json.optString("consent_version").ifEmpty { null },
)

/**
 * Pintu data auth untuk UI (Fase 2 plan.md).
 *
 * Memakai REST Supabase langsung (Auth + PostgREST) supaya tidak menambah
 * dependensi klien yang berat; seluruh akses dibatasi RLS di server.
 * Keputusan ini dicatat di docs/sofar.md (flaky butir 7).
 */
interface AuthRepository {
    /** Pulihkan sesi tersimpan; null bila belum pernah masuk / sesi ditolak. */
    suspend fun restoreSession(): Pair<AuthSession, UserProfile>?
    suspend fun signIn(email: String, password: String): Pair<AuthSession, UserProfile>
    suspend fun signUp(name: String, email: String, password: String): SignUpResult
    suspend fun sendPasswordReset(email: String)
    /** Kirim ulang email verifikasi pendaftaran (K2). */
    suspend fun resendVerification(email: String)
    /** Simpan password baru memakai token dari tautan reset (K1). */
    suspend fun updatePassword(accessToken: String, newPassword: String)
    /** Tukar refresh token menjadi sesi baru (token akses kedaluwarsa). */
    suspend fun refreshSession(session: AuthSession): AuthSession
    suspend fun completeOnboarding(session: AuthSession): UserProfile
    suspend fun signOut(session: AuthSession?)
}

class SupabaseAuthRepository(context: Context) : AuthRepository {
    private val prefs = context.applicationContext
        .getSharedPreferences("pakar_session", Context.MODE_PRIVATE)

    override suspend fun restoreSession(): Pair<AuthSession, UserProfile>? {
        val refresh = prefs.getString(KEY_REFRESH, null) ?: return null
        return try {
            val session = refreshWith(refresh) ?: run {
                clearSession(); return null
            }
            session to fetchProfile(session)
        } catch (e: AuthException) {
            // Jaringan putus bukan berarti sesi hangus: simpan token agar bisa
            // dicoba lagi. Penolakan server (401/403) baru membersihkan sesi.
            if (!e.isNetwork) clearSession()
            throw e
        }
    }

    override suspend fun refreshSession(session: AuthSession): AuthSession =
        refreshWith(session.refreshToken)
            ?: throw AuthException(
                "Sesi kamu berakhir. Silakan masuk lagi.", httpStatus = 401,
            )

    private suspend fun refreshWith(refreshToken: String): AuthSession? {
        val json = request(
            "POST", "/auth/v1/token?grant_type=refresh_token",
            JSONObject().put("refresh_token", refreshToken),
        ) as JSONObject
        val session = parseSession(json) ?: return null
        saveSession(session)
        return session
    }

    override suspend fun signIn(
        email: String,
        password: String,
    ): Pair<AuthSession, UserProfile> {
        val json = request(
            "POST", "/auth/v1/token?grant_type=password",
            JSONObject().put("email", email.trim()).put("password", password),
        ) as JSONObject
        val session = parseSession(json)
            ?: throw AuthException("Terjadi kendala saat masuk. Coba lagi ya.")
        saveSession(session)
        return session to fetchProfile(session)
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
    ): SignUpResult {
        // Metadata dibaca trigger handle_new_user di server: profil tercipta
        // lengkap dengan consent_at waktu server.
        val body = JSONObject()
            .put("email", email.trim())
            .put("password", password)
            .put(
                "data",
                JSONObject().put("full_name", name.trim())
                    .put("consent", "true")
                    .put("consent_version", CONSENT_VERSION),
            )
        val json = request(
            "POST",
            "/auth/v1/signup?redirect_to=" +
                "pakar%3A%2F%2Fauth-callback",
            body,
        ) as JSONObject
        val user = json.optJSONObject("user")
        val identities = user?.optJSONArray("identities")
        if (identities != null && identities.length() == 0) {
            // Supabase menyamarkan email yang sudah terdaftar saat konfirmasi
            // email aktif; identitas kosong adalah tandanya.
            throw AuthException(friendlyAuthError("user_already_exists", 422),
                "user_already_exists")
        }
        val session = parseSession(json)
            ?: return SignUpResult(null, null, needsEmailConfirmation = true)
        saveSession(session)
        return SignUpResult(session, fetchProfile(session), false)
    }

    override suspend fun sendPasswordReset(email: String) {
        request(
            "POST",
            "/auth/v1/recover?redirect_to=" +
                "pakar%3A%2F%2Freset-password",
            JSONObject().put("email", email.trim()),
        )
    }

    override suspend fun resendVerification(email: String) {
        request(
            "POST",
            "/auth/v1/resend?redirect_to=" +
                "pakar%3A%2F%2Fauth-callback",
            JSONObject().put("type", "signup").put("email", email.trim()),
        )
    }

    override suspend fun updatePassword(accessToken: String, newPassword: String) {
        request(
            "PUT", "/auth/v1/user",
            JSONObject().put("password", newPassword),
            bearer = accessToken,
        )
    }

    override suspend fun completeOnboarding(session: AuthSession): UserProfile {
        val result = request(
            "PATCH",
            "/rest/v1/profiles?id=eq.${session.userId}" +
                "&select=id,full_name,role,onboarding_completed,consent_at",
            JSONObject().put("onboarding_completed", true),
            bearer = session.accessToken,
            prefer = "return=representation",
        )
        val array = result as? JSONArray
        if (array == null || array.length() == 0) {
            throw AuthException("Panduan belum bisa disimpan. Coba lagi ya.")
        }
        return parseProfile(array.getJSONObject(0))
    }

    override suspend fun signOut(session: AuthSession?) {
        try {
            if (session != null) {
                request("POST", "/auth/v1/logout", JSONObject(),
                    bearer = session.accessToken)
            }
        } catch (_: Exception) {
            // Keluar lokal tetap jalan walau server tidak terjangkau.
        } finally {
            clearSession()
        }
    }

    private suspend fun fetchProfile(session: AuthSession): UserProfile {
        // Profil dibuat trigger server; beri satu kali kesempatan menyusul.
        repeat(2) { attempt ->
            val result = try {
                request(
                    "GET",
                    "/rest/v1/profiles?select=id,full_name,role," +
                        "onboarding_completed,consent_at,consent_version" +
                        "&id=eq.${session.userId}",
                    null,
                    bearer = session.accessToken,
                )
            } catch (e: AuthException) {
                // Migration A2 belum diterapkan live: kolom belum ada.
                if (e.code !in setOf("PGRST204", "42703")) throw e
                request(
                    "GET",
                    "/rest/v1/profiles?select=id,full_name,role," +
                        "onboarding_completed,consent_at" +
                        "&id=eq.${session.userId}",
                    null,
                    bearer = session.accessToken,
                )
            }
            val array = result as? JSONArray
            if (array != null && array.length() > 0) {
                return parseProfile(array.getJSONObject(0))
            }
            if (attempt == 0) delay(600)
        }
        throw AuthException("Profil kamu belum ditemukan. Coba masuk lagi.")
    }

    private fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_REFRESH, session.refreshToken)
            .putString(KEY_EMAIL, session.email)
            .apply()
    }

    private fun clearSession() {
        prefs.edit().clear().apply()
    }

    private suspend fun request(
        method: String,
        path: String,
        body: JSONObject?,
        bearer: String? = null,
        prefer: String? = null,
    ): Any = SupabaseHttp.request(method, path, body, bearer, prefer)

    private companion object {
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EMAIL = "email"
    }
}
