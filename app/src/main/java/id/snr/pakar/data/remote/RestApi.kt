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
            parameter("select", "module_id,section_id,completed_at,last_read_at")
            parameter("order", "module_id.asc,section_id.asc")
        }.pastikanBerhasil().body()

    /**
     * Mencatat satu bagian. Baris yang sudah ada diperbarui dengan PATCH (hanya kolom
     * waktu yang diizinkan), baris baru dibuat dengan POST. Upsert PostgREST tidak dipakai
     * karena menuntut hak UPDATE seluruh kolom, sedangkan pasien hanya boleh mengubah
     * completed_at dan last_read_at.
     */
    suspend fun simpanProgres(accessToken: String, baris: LearningProgressInsertDto): LearningProgressDto? {
        val patch = LearningProgressUpdateDto(
            completedAt = baris.completedAt,
            lastReadAt = baris.lastReadAt ?: if (baris.completedAt == null) null else baris.lastReadAt,
        )
        // PATCH hanya dilakukan bila ada kolom waktu yang berubah.
        if (patch.completedAt != null || patch.lastReadAt != null) {
            val hasil = http.patch("rest/v1/learning_progress") {
                bearerAuth(accessToken)
                parameter("user_id", "eq.${baris.userId}")
                parameter("module_id", "eq.${baris.moduleId}")
                parameter("section_id", "eq.${baris.sectionId}")
                parameter("select", "module_id,section_id,completed_at,last_read_at")
                header("Prefer", "return=representation")
                setBody(patch)
            }.pastikanBerhasil().body<List<LearningProgressDto>>()
            if (hasil.isNotEmpty()) return hasil.first()
        }
        val dibuat = try {
            http.post("rest/v1/learning_progress") {
                bearerAuth(accessToken)
                parameter("select", "module_id,section_id,completed_at,last_read_at")
                header("Prefer", "return=representation")
                setBody(baris)
            }.pastikanBerhasil().body<List<LearningProgressDto>>().firstOrNull()
        } catch (e: ApiException) {
            if (e.status != 409) throw e
            // Baris dibuat pemanggil lain di antara PATCH dan POST: ulangi PATCH.
            http.patch("rest/v1/learning_progress") {
                bearerAuth(accessToken)
                parameter("user_id", "eq.${baris.userId}")
                parameter("module_id", "eq.${baris.moduleId}")
                parameter("section_id", "eq.${baris.sectionId}")
                parameter("select", "module_id,section_id,completed_at,last_read_at")
                header("Prefer", "return=representation")
                setBody(patch)
            }.pastikanBerhasil().body<List<LearningProgressDto>>().firstOrNull()
        }
        return dibuat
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

    /** True bila ada akun lain dengan email yang sama (untuk mencegah pasien ganda). */
    suspend fun emailSudahDipakai(accessToken: String, email: String): Boolean =
        http.post("rest/v1/rpc/email_sudah_dipakai") {
            bearerAuth(accessToken)
            setBody(EmailRequest(email))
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
        const val KOLOM_PROFIL = "id,full_name,role,onboarding_completed,consent_given_at,created_at"
    }
}
