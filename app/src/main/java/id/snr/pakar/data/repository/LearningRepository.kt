package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.ApiException
import id.snr.pakar.data.remote.LearningProgressInsertDto
import id.snr.pakar.data.remote.RestApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Progres materi (plan.md 3.5): modul yang sudah diselesaikan pasien, dari tabel
 * learning_progress. Satu baris per modul per pasien; hasil terakhir disimpan di
 * [selesai] agar Beranda, daftar materi, dan detail menampilkan tanda yang sama.
 */
class LearningRepository(
    private val auth: AuthRepository,
    private val restApi: RestApi,
) {
    private val _selesai = MutableStateFlow<Set<Int>?>(null)

    /** Id modul yang sudah selesai; null bila belum pernah dimuat. */
    val selesai: StateFlow<Set<Int>?> = _selesai.asStateFlow()

    /** Memuat ulang progres dari server. */
    suspend fun muat(): Result<Set<Int>> = auth.jalankanAman {
        val id = auth.idPengguna()
        val hasil = auth.denganToken { token -> restApi.ambilProgres(token, id) }
            .map { it.moduleId }
            .toSet()
        _selesai.value = hasil
        hasil
    }

    /**
     * Menandai modul selesai (dipanggil dari tombol pada pop-up "Materi sudah selesai
     * dibaca"). Bila baris sudah ada (409, kunci unik user_id+module_id), dianggap berhasil.
     */
    suspend fun tandaiSelesai(modulId: Int): Result<Unit> = auth.jalankanAman {
        require(modulId in 1..4) { "module_id harus 1–4" }
        val id = auth.idPengguna()
        try {
            auth.denganToken { token -> restApi.tambahProgres(token, LearningProgressInsertDto(id, modulId)) }
        } catch (e: ApiException) {
            if (e.status != 409) throw e
        }
        _selesai.value = (_selesai.value ?: emptySet()) + modulId
    }

    /** Dipanggil saat keluar agar progres akun lain tidak terbawa. */
    fun bersihkan() {
        _selesai.value = null
    }
}
