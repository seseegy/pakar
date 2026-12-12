package id.snr.pakar.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** Pemanggilan PostgREST Supabase (plan.md 3.4). Pembatas akses dijaga RLS di server. */
class RestApi(private val http: HttpClient) {

    suspend fun ambilProfil(accessToken: String, userId: String): ProfileDto? =
        http.get("rest/v1/profiles") {
            bearerAuth(accessToken)
            parameter("id", "eq.$userId")
            parameter("select", KOLOM_PROFIL)
        }.pastikanBerhasil().body<List<ProfileDto>>().firstOrNull()

    suspend fun buatProfil(accessToken: String, profil: ProfileInsertDto): ProfileDto =
        http.post("rest/v1/profiles") {
            bearerAuth(accessToken)
            header("Prefer", "return=representation")
            parameter("select", KOLOM_PROFIL)
            setBody(profil)
        }.pastikanBerhasil().body<List<ProfileDto>>().first()

    /** Menandai panduan sudah dilihat (kolom yang boleh diubah pasien: lihat migration). */
    suspend fun tandaiPanduanSelesai(accessToken: String, userId: String) {
        http.patch("rest/v1/profiles") {
            bearerAuth(accessToken)
            parameter("id", "eq.$userId")
            header("Prefer", "return=minimal")
            setBody(ProfileUpdateDto(onboardingCompleted = true))
        }.pastikanBerhasil()
    }

    /** Mengubah nama lengkap sendiri; baris yang diubah dikembalikan untuk memastikan RLS mengizinkan. */
    suspend fun ubahNama(accessToken: String, userId: String, nama: String): ProfileDto? =
        http.patch("rest/v1/profiles") {
            bearerAuth(accessToken)
            parameter("id", "eq.$userId")
            parameter("select", KOLOM_PROFIL)
            header("Prefer", "return=representation")
            setBody(ProfileNameUpdateDto(nama))
        }.pastikanBerhasil().body<List<ProfileDto>>().firstOrNull()

    suspend fun ambilProgres(accessToken: String, userId: String): List<LearningProgressDto> =
        http.get("rest/v1/learning_progress") {
            bearerAuth(accessToken)
            parameter("user_id", "eq.$userId")
            parameter("select", "module_id,section_id,completed_at")
            parameter("order", "module_id.asc")
        }.pastikanBerhasil().body()

    suspend fun tambahProgres(accessToken: String, baris: LearningProgressInsertDto) {
        http.post("rest/v1/learning_progress") {
            bearerAuth(accessToken)
            header("Prefer", "return=minimal")
            setBody(baris)
        }.pastikanBerhasil()
    }

    suspend fun kirimKuis(accessToken: String, hasil: QuizAttemptInsertDto) {
        http.post("rest/v1/quiz_attempts") {
            bearerAuth(accessToken)
            header("Prefer", "return=minimal")
            setBody(hasil)
        }.pastikanBerhasil()
    }

    /** Riwayat kuis milik sendiri, terbaru dulu (plan.md 3.4). */
    suspend fun ambilRiwayatKuis(accessToken: String, userId: String): List<QuizAttemptDto> =
        http.get("rest/v1/quiz_attempts") {
            bearerAuth(accessToken)
            parameter("user_id", "eq.$userId")
            parameter("select", "id,correct_count,wrong_count,score_percent,category,completed_at,answers")
            parameter("order", "completed_at.desc")
        }.pastikanBerhasil().body()

    suspend fun adminOverview(accessToken: String): AdminOverviewDto? =
        http.get("rest/v1/admin_overview") { bearerAuth(accessToken) }
            .pastikanBerhasil().body<List<AdminOverviewDto>>().firstOrNull()

    suspend fun adminPatients(accessToken: String, id: String? = null): List<AdminPatientDto> =
        http.get("rest/v1/admin_patients") {
            bearerAuth(accessToken)
            if (id != null) parameter("id", "eq.$id")
            parameter("order", "registered_at.desc")
        }.pastikanBerhasil().body()

    suspend fun adminModuleProgress(accessToken: String): List<AdminModuleProgressDto> =
        http.get("rest/v1/admin_module_progress") {
            bearerAuth(accessToken)
            parameter("order", "module_id.asc")
        }.pastikanBerhasil().body()

    /** Progres modul seorang pasien (admin boleh membaca semua lewat RLS). */
    suspend fun progresPasien(accessToken: String, userId: String): List<LearningProgressDto> = ambilProgres(accessToken, userId)

    /** Semua pengerjaan kuis seorang pasien, pertama dulu (admin). */
    suspend fun kuisPasien(accessToken: String, userId: String): List<QuizAttemptDto> =
        http.get("rest/v1/quiz_attempts") {
            bearerAuth(accessToken)
            parameter("user_id", "eq.$userId")
            parameter("select", "id,correct_count,wrong_count,score_percent,category,completed_at,answers")
            parameter("order", "completed_at.asc,created_at.asc")
        }.pastikanBerhasil().body()

    private companion object {
        const val KOLOM_PROFIL = "id,full_name,role,onboarding_completed,consent_given_at,created_at,auth_provider,consent_version"
    }
}
