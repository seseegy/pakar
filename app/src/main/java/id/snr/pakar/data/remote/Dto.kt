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
data class RecoverRequest(
    val email: String,
    @SerialName("redirect_to") val redirectTo: String? = null,
)

/** Isi RPC email_sudah_dipakai. */
@Serializable
data class EmailRequest(val email: String)

/** Isi POST /auth/v1/token?grant_type=id_token untuk masuk dengan Google. */
@Serializable
data class IdTokenRequest(
    val provider: String = "google",
    @SerialName("id_token") val idToken: String,
)

/** Isi PUT /auth/v1/user untuk mengganti kata sandi pengguna yang sedang masuk. */
@Serializable
data class UpdatePasswordRequest(val password: String)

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

/** Mengubah nama lengkap sendiri (kolom full_name boleh diubah pasien: lihat migration). */
@Serializable
data class ProfileNameUpdateDto(@SerialName("full_name") val fullName: String)

@Serializable
data class LearningProgressDto(
    @SerialName("module_id") val moduleId: Int,
    @SerialName("section_id") val sectionId: String,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("last_read_at") val lastReadAt: String? = null,
)

/**
 * Satu baris progres bagian. Saat hanya membaca, [completedAt] null dan dibiarkan
 * terlewat (explicitNulls=false); completed_at di database juga tidak punya default.
 */
@Serializable
data class LearningProgressInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("module_id") val moduleId: Int,
    @SerialName("section_id") val sectionId: String,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("last_read_at") val lastReadAt: String? = null,
)

/** Kolom yang boleh diperbarui pasien pada baris progresnya sendiri. */
@Serializable
data class LearningProgressUpdateDto(
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("last_read_at") val lastReadAt: String? = null,
)

/** Satu jawaban di kolom quiz_attempts.answers (jsonb, 14 item). */
@Serializable
data class JawabanDto(
    /** Nomor pernyataan 1–14. */
    val item: Int,
    /** Jawaban pasien: "Benar" atau "Salah". */
    val answer: String,
    /** Apakah jawaban sesuai kunci. */
    val correct: Boolean,
)

@Serializable
data class QuizAttemptInsertDto(
    /** Dibuat di HP agar pengiriman ulang tidak mencatat dua kali (409 = sudah ada). */
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("correct_count") val correctCount: Int,
    @SerialName("wrong_count") val wrongCount: Int,
    @SerialName("score_percent") val scorePercent: Int,
    val category: String,
    val answers: List<JawabanDto>,
    @SerialName("completed_at") val completedAt: String,
)

@Serializable
data class QuizAttemptDto(
    val id: String,
    @SerialName("correct_count") val correctCount: Int,
    @SerialName("wrong_count") val wrongCount: Int,
    @SerialName("score_percent") val scorePercent: Int,
    val category: String,
    @SerialName("completed_at") val completedAt: String,
    val answers: List<JawabanDto> = emptyList(),
)

// ---------- View dashboard admin (hanya mengembalikan data untuk admin) ----------

@Serializable
data class AdminOverviewDto(
    @SerialName("total_patients") val totalPatients: Int = 0,
    @SerialName("patients_with_quiz") val patientsWithQuiz: Int = 0,
    @SerialName("patients_repeated") val patientsRepeated: Int = 0,
    @SerialName("average_first_score") val averageFirstScore: Double? = null,
    @SerialName("first_baik") val firstBaik: Int = 0,
    @SerialName("first_cukup") val firstCukup: Int = 0,
    @SerialName("first_kurang") val firstKurang: Int = 0,
    @SerialName("sections_completed") val sectionsCompleted: Int = 0,
)

@Serializable
data class AdminPatientDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("registered_at") val registeredAt: String? = null,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false,
    @SerialName("consent_given_at") val consentGivenAt: String? = null,
    @SerialName("modules_completed") val modulesCompleted: Int = 0,
    @SerialName("sections_completed") val sectionsCompleted: Int = 0,
    @SerialName("last_read_at") val lastReadAt: String? = null,
    @SerialName("quiz_attempt_count") val quizAttemptCount: Int = 0,
    @SerialName("first_score") val firstScore: Int? = null,
    @SerialName("first_category") val firstCategory: String? = null,
    @SerialName("first_quiz_at") val firstQuizAt: String? = null,
    @SerialName("latest_score") val latestScore: Int? = null,
    @SerialName("latest_category") val latestCategory: String? = null,
    @SerialName("latest_quiz_at") val latestQuizAt: String? = null,
)

@Serializable
data class AdminModuleProgressDto(
    @SerialName("module_id") val moduleId: Int,
    @SerialName("sections_total") val sectionsTotal: Int = 0,
    @SerialName("sections_completed") val sectionsCompleted: Int = 0,
    @SerialName("patients_completed") val patientsCompleted: Int = 0,
    @SerialName("total_patients") val totalPatients: Int = 0,
)
