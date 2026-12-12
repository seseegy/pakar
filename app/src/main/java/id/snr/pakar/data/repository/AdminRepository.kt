package id.snr.pakar.data.repository

import id.snr.pakar.data.model.AdminModul
import id.snr.pakar.data.model.AdminOverview
import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.data.model.DataDashboard
import id.snr.pakar.data.remote.AdminPatientDto
import id.snr.pakar.data.remote.QuizAttemptDto
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.domain.Kategori
import id.snr.pakar.domain.NilaiKuis
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import id.snr.pakar.domain.Materi

/** Detail satu pasien untuk admin. */
data class DetailPasien(
    val pasien: AdminPatient,
    /** module_id → waktu bagian terakhir selesai (epoch milidetik); hanya modul tuntas. */
    val modul: Map<Int, Long?>,
    /** Semua pengerjaan, pertama dulu. */
    val kuis: List<HasilKuis>,
    /** section_id → waktu selesai (epoch milidetik); hanya bagian yang sudah selesai. */
    val bagian: Map<String, Long?> = emptyMap(),
)

/**
 * Dashboard admin (plan.md 6.1): membaca tiga view admin dan data detail pasien.
 * Pembatasan akses dijaga server: untuk akun pasien, view mengembalikan kosong dan RLS
 * hanya membuka baris milik sendiri.
 */
class AdminRepository(
    private val auth: AuthRepository,
    private val restApi: RestApi,
) {
    suspend fun muatDashboard(): Result<DataDashboard> = auth.jalankanAman {
        auth.denganToken { token ->
            coroutineScope {
                val ringkasan = async { restApi.adminOverview(token) }
                val modul = async { restApi.adminModuleProgress(token) }
                val pasien = async { restApi.adminPatients(token) }
                val r = ringkasan.await()
                DataDashboard(
                    ringkasan = AdminOverview(
                        totalPasien = r?.totalPatients ?: 0,
                        sudahKuis = r?.patientsWithQuiz ?: 0,
                        mengulang = r?.patientsRepeated ?: 0,
                        rataRataSkorPertama = r?.averageFirstScore,
                        baik = r?.firstBaik ?: 0,
                        cukup = r?.firstCukup ?: 0,
                        kurang = r?.firstKurang ?: 0,
                    ),
                    modul = modul.await().map { AdminModul(it.moduleId, it.patientsCompleted, it.totalPatients) },
                    pasien = pasien.await().map { it.keModel() },
                )
            }
        }
    }

    suspend fun muatDetail(pasienId: String): Result<DetailPasien> = auth.jalankanAman {
        auth.denganToken { token ->
            coroutineScope {
                val p = async { restApi.adminPatients(token, pasienId) }
                val m = async { restApi.progresPasien(token, pasienId) }
                val k = async { restApi.kuisPasien(token, pasienId) }
                val pasien = p.await().firstOrNull()?.keModel()
                    ?: throw GalatAkun.Ditolak("Data pasien tidak ditemukan atau akun ini bukan admin.")
                val baris = m.await()
                DetailPasien(
                    pasien = pasien,
                    // Modul dihitung selesai bila bagian terakhirnya tercatat,
                    // sama dengan turunan view admin_patients di server.
                    modul = Materi.semua.mapNotNull { modul ->
                        val terakhir = modul.bagian.last()
                        baris.firstOrNull { it.sectionId == terakhir.id }
                            ?.let { modul.id to Formatters.bacaIso(it.completedAt) }
                    }.toMap(),
                    kuis = k.await().map { it.keHasil() },
                    bagian = baris.associate { it.sectionId to Formatters.bacaIso(it.completedAt) },
                )
            }
        }
    }

    private fun AdminPatientDto.keModel() = AdminPatient(
        id = id,
        nama = fullName,
        terdaftar = Formatters.bacaIso(registeredAt),
        panduanSelesai = onboardingCompleted,
        setujuPada = Formatters.bacaIso(consentGivenAt),
        modulSelesai = modulesCompleted,
        jumlahKuis = quizAttemptCount,
        skorPertama = firstScore,
        kategoriPertama = firstCategory?.let(Kategori::dari),
        kuisPertamaPada = Formatters.bacaIso(firstQuizAt),
        skorTerakhir = latestScore,
        kategoriTerakhir = latestCategory?.let(Kategori::dari),
        kuisTerakhirPada = Formatters.bacaIso(latestQuizAt),
        caraMasuk = authProvider,
        versiPersetujuan = consentVersion,
        bagianSelesai = sectionsCompleted,
    )

    private fun QuizAttemptDto.keHasil() = HasilKuis(
        id = id,
        nilai = NilaiKuis(correctCount, wrongCount, scorePercent, Kategori.dari(category)),
        selesaiPada = Formatters.bacaIso(completedAt),
        jawaban = answers.associate { it.item to (it.answer == "Benar") },
    )
}
