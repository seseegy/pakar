package id.snr.pakar.domain

/** Kategori pengetahuan (dokumen revisi): Baik 76–100, Cukup 56–75, Kurang < 56. */
enum class Kategori(val label: String) {
    BAIK("Baik"),
    CUKUP("Cukup"),
    KURANG("Kurang"),
    ;

    companion object {
        fun dari(label: String?): Kategori = entries.firstOrNull { it.label == label } ?: KURANG
    }
}

/** Hasil penilaian satu pengerjaan kuis. */
data class NilaiKuis(
    val benar: Int,
    val salah: Int,
    val skor: Int,
    val kategori: Kategori,
)

/**
 * Perhitungan skor kuis (plan.md 4.1). Rumus dan ambang mengikuti dokumen revisi dan
 * sama persis dengan pemeriksaan di database:
 * skor = round(benar × 100 ÷ 14); Baik ≥ 76, Cukup 56–75, Kurang < 56.
 */
object SkorKuis {

    /** Skor 0–100, dibulatkan ke bilangan bulat terdekat (setengah ke atas). */
    fun skor(benar: Int): Int {
        require(benar in 0..BankSoal.JUMLAH) { "jumlah benar harus 0–${BankSoal.JUMLAH}" }
        // Bilangan bulat agar tidak ada galat pembulatan pecahan: round(x/14) = (x + 7) / 14.
        return (benar * 100 + BankSoal.JUMLAH / 2) / BankSoal.JUMLAH
    }

    fun kategori(skor: Int): Kategori = when {
        skor >= 76 -> Kategori.BAIK
        skor >= 56 -> Kategori.CUKUP
        else -> Kategori.KURANG
    }

    /**
     * Menilai jawaban pasien. [jawaban]: nomor soal → true bila menjawab "Benar".
     * Semua 14 soal wajib terjawab.
     */
    fun nilai(jawaban: Map<Int, Boolean>): NilaiKuis {
        require(BankSoal.semua.all { it.nomor in jawaban }) { "semua soal wajib dijawab" }
        val benar = BankSoal.semua.count { jawaban[it.nomor] == it.kunciBenar }
        val skor = skor(benar)
        return NilaiKuis(benar = benar, salah = BankSoal.JUMLAH - benar, skor = skor, kategori = kategori(skor))
    }
}
