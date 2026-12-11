package id.ac.umpku.pakar.data.remote

import android.content.Context
import id.ac.umpku.pakar.core.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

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
)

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
) : Exception(friendlyMessage)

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
        httpStatus == 401 || httpStatus == 403 -> "Sesi kamu berakhir. Silakan masuk lagi."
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

fun parseProfile(json: JSONObject): UserProfile = UserProfile(
    id = json.optString("id"),
    fullName = json.optString("full_name"),
    role = json.optString("role", "patient"),
    onboardingCompleted = json.optBoolean("onboarding_completed", false),
    consentAt = json.optString("consent_at").ifEmpty { null },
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
    suspend fun completeOnboarding(session: AuthSession): UserProfile
    suspend fun signOut(session: AuthSession?)
}

class SupabaseAuthRepository(context: Context) : AuthRepository {
    private val prefs = context.applicationContext
        .getSharedPreferences("pakar_session", Context.MODE_PRIVATE)

    override suspend fun restoreSession(): Pair<AuthSession, UserProfile>? {
        val refresh = prefs.getString(KEY_REFRESH, null) ?: return null
        return try {
            val json = request(
                "POST", "/auth/v1/token?grant_type=refresh_token",
                JSONObject().put("refresh_token", refresh),
            ) as JSONObject
            val session = parseSession(json) ?: run {
                clearSession(); return null
            }
            saveSession(session)
            session to fetchProfile(session)
        } catch (e: AuthException) {
            // Jaringan putus bukan berarti sesi hangus: simpan token agar bisa
            // dicoba lagi. Penolakan server (401/403) baru membersihkan sesi.
            if (!e.isNetwork) clearSession()
            throw e
        }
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
                JSONObject().put("full_name", name.trim()).put("consent", "true"),
            )
        val json = request("POST", "/auth/v1/signup", body) as JSONObject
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
            "POST", "/auth/v1/recover",
            JSONObject().put("email", email.trim()),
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
            val result = request(
                "GET",
                "/rest/v1/profiles?select=id,full_name,role,onboarding_completed,consent_at" +
                    "&id=eq.${session.userId}",
                null,
                bearer = session.accessToken,
            )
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
    ): Any = withContext(Dispatchers.IO) {
        val connection = try {
            (URL(SupabaseConfig.URL + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty(
                    "Authorization",
                    "Bearer ${bearer ?: SupabaseConfig.PUBLISHABLE_KEY}",
                )
                setRequestProperty("Content-Type", "application/json")
                if (prefer != null) setRequestProperty("Prefer", prefer)
                if (body != null) {
                    doOutput = true
                    outputStream.use { it.write(body.toString().toByteArray()) }
                }
            }
        } catch (e: IOException) {
            throw AuthException(
                "Tidak ada koneksi internet. Periksa koneksimu lalu coba lagi.",
                isNetwork = true,
            )
        }
        try {
            val status = connection.responseCode
            val text = try {
                (if (status in 200..299) connection.inputStream
                else connection.errorStream)?.bufferedReader()?.readText().orEmpty()
            } catch (e: IOException) {
                throw AuthException(
                    "Koneksi terputus. Periksa koneksimu lalu coba lagi.",
                    isNetwork = true,
                )
            }
            if (status !in 200..299) {
                val error = runCatching { JSONObject(text) }.getOrNull()
                val code = error?.optString("error_code")?.ifEmpty { null }
                    ?: error?.optString("code")?.ifEmpty { null }
                throw AuthException(friendlyAuthError(code, status), code)
            }
            when {
                text.isBlank() -> JSONObject()
                text.trimStart().startsWith("[") -> JSONArray(text)
                else -> JSONObject(text)
            }
        } catch (e: IOException) {
            throw AuthException(
                "Tidak ada koneksi internet. Periksa koneksimu lalu coba lagi.",
                isNetwork = true,
            )
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EMAIL = "email"
    }
}
