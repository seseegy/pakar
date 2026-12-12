package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.ApiException
import id.snr.pakar.data.remote.JawabanDto
import id.snr.pakar.data.remote.LearningProgressInsertDto
import id.snr.pakar.data.remote.QuizAttemptDto
import id.snr.pakar.data.remote.QuizAttemptInsertDto
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import id.snr.pakar.domain.NilaiKuis
import id.snr.pakar.domain.SkorKuis
import id.snr.pakar.util.Formatters
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Progres materi (plan.md 3.5): modul yang sudah diselesaikan pasien, dari tabel
 * learning_progress. Satu baris per modul per pasien; hasil terakhir disimpan di
 * [selesai] agar Beranda, daftar materi, dan detail menampilkan tanda yang sama.
 */
/** Satu pengerjaan kuis yang sudah tersimpan. */
data class HasilKuis(
    val id: String,
    val nilai: NilaiKuis,
    /** Waktu selesai, epoch milidetik; null bila format dari server tidak terbaca. */
    val selesaiPada: Long?,
    /** Nomor soal → jawaban pasien (true = "Benar"). */
    val jawaban: Map<Int, Boolean>,
)

class LearningRepository(
    private val auth: AuthRepository,
    private val restApi: RestApi,
    private val jamMillis: () -> Long = System::currentTimeMillis,
    private val idBaru: () -> String = { UUID.randomUUID().toString() },
) {
    private val _hasilTerakhir = MutableStateFlow<HasilKuis?>(null)

    /** Hasil kuis yang baru dikirim, untuk layar Hasil Kuis. */
    val hasilTerakhir: StateFlow<HasilKuis?> = _hasilTerakhir.asStateFlow()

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

    /** Membuat id untuk satu pengerjaan; id yang sama dipakai ulang saat "Coba lagi". */
    fun idPengerjaanBaru(): String = idBaru()

    /**
     * Menilai dan mengirim hasil kuis (plan.md 4.4). [idPengerjaan] dibuat sekali per
     * pengerjaan; bila pengiriman diulang dan server menjawab 409, baris itu sudah tersimpan.
     */
    suspend fun kirimKuis(idPengerjaan: String, jawaban: Map<Int, Boolean>): Result<HasilKuis> = auth.jalankanAman {
        val nilai = SkorKuis.nilai(jawaban)
        val userId = auth.idPengguna()
        val waktu = jamMillis()
        val baris = QuizAttemptInsertDto(
            id = idPengerjaan,
            userId = userId,
            correctCount = nilai.benar,
            wrongCount = nilai.salah,
            scorePercent = nilai.skor,
            category = nilai.kategori.label,
            answers = BankSoal.semua.map { soal ->
                val jawabBenar = jawaban.getValue(soal.nomor)
                JawabanDto(
                    item = soal.nomor,
                    answer = if (jawabBenar) "Benar" else "Salah",
                    correct = jawabBenar == soal.kunciBenar,
                )
            },
            completedAt = Formatters.isoUtc(waktu),
        )
        try {
            auth.denganToken { token -> restApi.kirimKuis(token, baris) }
        } catch (e: ApiException) {
            if (e.status != 409) throw e
        }
        HasilKuis(idPengerjaan, nilai, waktu, jawaban).also { _hasilTerakhir.value = it }
    }

    /** Riwayat kuis milik sendiri, terbaru dulu. */
    suspend fun riwayatKuis(): Result<List<HasilKuis>> = auth.jalankanAman {
        val userId = auth.idPengguna()
        auth.denganToken { token -> restApi.ambilRiwayatKuis(token, userId) }.map { it.keHasil() }
    }

    private fun QuizAttemptDto.keHasil() = HasilKuis(
        id = id,
        nilai = NilaiKuis(correctCount, wrongCount, scorePercent, Kategori.dari(category)),
        selesaiPada = Formatters.bacaIso(completedAt),
        jawaban = answers.associate { it.item to (it.answer == "Benar") },
    )

    /** Dipanggil saat keluar agar progres dan hasil akun lain tidak terbawa. */
    fun bersihkan() {
        _selesai.value = null
        _hasilTerakhir.value = null
    }
}
