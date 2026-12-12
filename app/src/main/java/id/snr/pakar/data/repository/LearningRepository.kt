package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.ApiException
import id.snr.pakar.data.remote.JawabanDto
import id.snr.pakar.data.remote.LearningProgressInsertDto
import id.snr.pakar.data.remote.QuizAttemptDto
import id.snr.pakar.data.remote.QuizAttemptInsertDto
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.NilaiKuis
import id.snr.pakar.domain.SkorKuis
import id.snr.pakar.domain.idBagian
import id.snr.pakar.util.Formatters
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Progres satu bagian materi. Waktu dalam epoch milidetik; null bila belum. */
data class ProgresBagian(
    /** Waktu bagian ditandai selesai; null bila baru dibaca. */
    val selesaiPada: Long? = null,
    /** Waktu terakhir bagian dibuka. */
    val terakhirDibaca: Long? = null,
)

/** Satu pengerjaan kuis yang sudah tersimpan. */
data class HasilKuis(
    val id: String,
    val nilai: NilaiKuis,
    /** Waktu selesai, epoch milidetik; null bila format dari server tidak terbaca. */
    val selesaiPada: Long?,
    /** Nomor soal → jawaban pasien (true = "Benar"). */
    val jawaban: Map<Int, Boolean>,
)

/**
 * Progres materi per bagian (keputusan pemilik 2026-12-12): satu baris per bagian per
 * pasien di learning_progress. Modul dianggap selesai bila seluruh bagiannya selesai.
 * Hasil disimpan di [bagian] dan [selesai] agar Beranda, daftar materi, dan detail
 * menampilkan tanda yang sama.
 */
class LearningRepository(
    private val auth: AuthRepository,
    private val restApi: RestApi,
    private val jamMillis: () -> Long = System::currentTimeMillis,
    private val idBaru: () -> String = { UUID.randomUUID().toString() },
) {
    private val _hasilTerakhir = MutableStateFlow<HasilKuis?>(null)

    /** Hasil kuis yang baru dikirim, untuk layar Hasil Kuis. */
    val hasilTerakhir: StateFlow<HasilKuis?> = _hasilTerakhir.asStateFlow()

    private val _bagian = MutableStateFlow<Map<String, ProgresBagian>?>(null)

    /** Progres tiap bagian (id bagian → progres); null bila belum pernah dimuat. */
    val bagian: StateFlow<Map<String, ProgresBagian>?> = _bagian.asStateFlow()

    private val _selesai = MutableStateFlow<Set<Int>?>(null)

    /** Id modul yang seluruh bagiannya selesai; null bila belum pernah dimuat. */
    val selesai: StateFlow<Set<Int>?> = _selesai.asStateFlow()

    /** Memuat ulang progres dari server. */
    suspend fun muat(): Result<Set<Int>> = auth.jalankanAman {
        val id = auth.idPengguna()
        val hasil = auth.denganToken { token -> restApi.ambilProgres(token, id) }
        val peta = hasil.associate { baris ->
            baris.sectionId to ProgresBagian(
                selesaiPada = Formatters.bacaIso(baris.completedAt),
                terakhirDibaca = Formatters.bacaIso(baris.lastReadAt),
            )
        }
        _bagian.value = peta
        val selesai = selesaiDari(peta)
        _selesai.value = selesai
        selesai
    }

    /**
     * Mencatat bahwa satu bagian sudah dibaca. Tidak menandai selesai; baris baru dibuat
     * bila belum ada (upsert), atau last_read_at diperbarui bila sudah ada.
     */
    suspend fun tandaiDibaca(modulId: Int, sectionId: String): Result<Unit> = auth.jalankanAman {
        validasi(modulId, sectionId)
        val id = auth.idPengguna()
        val baris = LearningProgressInsertDto(
            userId = id,
            moduleId = modulId,
            sectionId = sectionId,
            lastReadAt = Formatters.isoUtc(jamMillis()),
        )
        val tersimpan = try {
            auth.denganToken { token -> restApi.simpanProgres(token, baris) }
        } catch (e: ApiException) {
            if (e.status != 409) throw e
            null
        }
        val waktu = tersimpan?.let { Formatters.bacaIso(it.lastReadAt) } ?: jamMillis()
        val peta = _bagian.value.orEmpty().toMutableMap()
        peta[sectionId] = (peta[sectionId] ?: ProgresBagian()).copy(terakhirDibaca = waktu)
        _bagian.value = peta
        _selesai.value = selesaiDari(peta)
    }

    /**
     * Menandai satu bagian selesai. completed_at hanya diisi sekali di database
     * (trigger keep_completed_at), jadi pengiriman ulang tidak mengubah waktu pertama.
     */
    suspend fun tandaiSelesai(modulId: Int, sectionId: String): Result<Unit> = auth.jalankanAman {
        validasi(modulId, sectionId)
        val id = auth.idPengguna()
        val baris = LearningProgressInsertDto(
            userId = id,
            moduleId = modulId,
            sectionId = sectionId,
            completedAt = Formatters.isoUtc(jamMillis()),
        )
        val tersimpan = try {
            auth.denganToken { token -> restApi.simpanProgres(token, baris) }
        } catch (e: ApiException) {
            if (e.status != 409) throw e
            null
        }
        val selesaiPada = tersimpan?.let { Formatters.bacaIso(it.completedAt) } ?: jamMillis()
        val peta = _bagian.value.orEmpty().toMutableMap()
        peta[sectionId] = (peta[sectionId] ?: ProgresBagian()).copy(
            selesaiPada = peta[sectionId]?.selesaiPada ?: selesaiPada,
            terakhirDibaca = tersimpan?.let { Formatters.bacaIso(it.lastReadAt) } ?: jamMillis(),
        )
        _bagian.value = peta
        _selesai.value = selesaiDari(peta)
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

    private fun validasi(modulId: Int, sectionId: String) {
        require(modulId in 1..4) { "module_id harus 1–4" }
        require(sectionId.startsWith("m${modulId}_")) { "section_id tidak cocok dengan modul" }
    }

    /** Modul selesai bila semua bagiannya punya selesaiPada. */
    private fun selesaiDari(peta: Map<String, ProgresBagian>): Set<Int> = Materi.semua
        .filter { modul ->
            modul.bagian.indices.all { i -> peta[modul.idBagian(i)]?.selesaiPada != null }
        }
        .map { it.id }
        .toSet()

    /** Dipanggil saat keluar agar progres dan hasil akun lain tidak terbawa. */
    fun bersihkan() {
        _bagian.value = null
        _selesai.value = null
        _hasilTerakhir.value = null
    }
}
