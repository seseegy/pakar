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
import id.snr.pakar.domain.Materi

/**
 * Progres materi (revisi R2): bagian yang sudah diselesaikan pasien, dari tabel
 * learning_progress. Satu baris per bagian per pasien (18 section_id); hasil
 * terakhir disimpan di [selesai] agar Beranda, daftar materi, overview, dan
 * detail bagian menampilkan tanda yang sama.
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

    private val _selesai = MutableStateFlow<Set<String>?>(null)

    /** section_id bagian yang sudah selesai; null bila belum pernah dimuat. */
    val selesai: StateFlow<Set<String>?> = _selesai.asStateFlow()

    /** Memuat ulang progres dari server. */
    suspend fun muat(): Result<Set<String>> = muatRinci().map { it.keys }

    /**
     * Memuat ulang progres dari server beserta waktu selesai tiap bagian
     * (section_id → epoch milidetik, null bila format server tidak terbaca),
     * untuk riwayat pembelajaran (revisi R5).
     */
    suspend fun muatRinci(): Result<Map<String, Long?>> = auth.jalankanAman {
        val id = auth.idPengguna()
        val hasil = auth.denganToken { token -> restApi.ambilProgres(token, id) }
            .associate { it.sectionId to Formatters.bacaIso(it.completedAt) }
        _selesai.value = hasil.keys
        hasil
    }

    /**
     * Menandai satu bagian selesai (tombol "Selesai & Lanjut" di detail bagian).
     * Bila baris sudah ada (409, kunci unik user_id+section_id), dianggap berhasil.
     */
    suspend fun tandaiSelesai(modulId: Int, bagianId: String): Result<Unit> = auth.jalankanAman {
        require(modulId in 1..4) { "module_id harus 1–4" }
        require(bagianId in Materi.semuaBagianId) { "section_id tidak dikenal: $bagianId" }
        val id = auth.idPengguna()
        try {
            auth.denganToken { token ->
                restApi.tambahProgres(token, LearningProgressInsertDto(id, modulId, bagianId))
            }
        } catch (e: ApiException) {
            if (e.status != 409) throw e
        }
        _selesai.value = (_selesai.value ?: emptySet()) + bagianId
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
            clientAttemptId = idPengerjaan,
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
