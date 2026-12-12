package id.snr.pakar.domain

/**
 * Halaman Sumber: 13 rujukan seperti versi aplikasi lama (keputusan pemilik 2026-12-12).
 * Dokumen revisi hanya memuat 8 nama; 5 rujukan tambahan berasal dari APK lama yang
 * dipakai kembali atas permintaan pemilik.
 */
object Sumber {
    val daftar: List<String> = listOf(
        "Futriani & Irsadi (2025)",
        "Galesha (2022)",
        "Khaerunnisa et al. (2023)",
        "Khayati et al. (2021)",
        "MedlinePlus (2020)",
        "Muna et al. (2025)",
        "National Cancer Institute (2024)",
        "Samad et al. (2025)",
        "Sofa et al. (2024)",
        "Sugiharto (2014)",
        "Susanti et al. (2024)",
        "Winarti et al. (2026)",
        "Xiong et al. (2025)",
    )

    /** Menyaring rujukan menurut penulis, tahun, atau potongan teks apa pun. */
    fun cari(kata: String): List<String> {
        val k = kata.trim().lowercase()
        return if (k.isEmpty()) daftar else daftar.filter { it.lowercase().contains(k) }
    }
}
