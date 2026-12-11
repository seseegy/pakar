package id.snr.pakar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Kelas permintaan dan jawaban REST Supabase (plan.md 3.4). Nama kolom mengikuti server.

// ---------- Auth ----------

@Serializable
data class SignUpRequest(
    val email: String,
    val password: String,
    /** Disimpan Supabase sebagai user_metadata; cadangan bila baris profil gagal dibuat. */
    val data: SignUpMetadata,
)

@Serializable
data class SignUpMetadata(
    @SerialName("full_name") val fullName: String,
    @SerialName("consent_given_at") val consentGivenAt: String,
)

@Serializable
data class PasswordGrantRequest(val email: String, val password: String)

@Serializable
data class RefreshGrantRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class RecoverRequest(val email: String)

/**
 * Jawaban /token dan /signup. Saat konfirmasi email dimatikan, /signup juga
 * mengembalikan sesi; bila tidak, hanya data pengguna (token kosong).
 */
@Serializable
data class AuthSessionDto(
    @SerialName("access_token") val accessToken: String? = null,
    @SerialName("refresh_token") val refreshToken: String? = null,
    @SerialName("expires_in") val expiresIn: Long? = null,
    @SerialName("expires_at") val expiresAt: Long? = null,
    val user: AuthUserDto? = null,
    // /signup tanpa sesi mengembalikan objek pengguna langsung.
    val id: String? = null,
    val email: String? = null,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val email: String? = null,
    @SerialName("user_metadata") val userMetadata: JsonObject? = null,
)

/** Bentuk galat Supabase Auth (baru: code/error_code/msg; lama: error/error_description). */
@Serializable
data class AuthErrorDto(
    val code: Int? = null,
    @SerialName("error_code") val errorCode: String? = null,
    val msg: String? = null,
    val message: String? = null,
    val error: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
)

// ---------- REST ----------

@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val role: String,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false,
    @SerialName("consent_given_at") val consentGivenAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

/** Hanya kolom yang boleh ditulis pasien (lihat migration: grant insert). */
@Serializable
data class ProfileInsertDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("consent_given_at") val consentGivenAt: String?,
)

@Serializable
data class ProfileUpdateDto(@SerialName("onboarding_completed") val onboardingCompleted: Boolean)

@Serializable
data class LearningProgressDto(
    @SerialName("module_id") val moduleId: Int,
    @SerialName("completed_at") val completedAt: String? = null,
)

/** Hanya user_id dan module_id; completed_at diisi server (default now()). */
@Serializable
data class LearningProgressInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("module_id") val moduleId: Int,
)
