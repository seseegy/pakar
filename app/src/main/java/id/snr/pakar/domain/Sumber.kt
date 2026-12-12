package id.snr.pakar.domain

/**
 * Halaman Sumber: 13 rujukan aplikasi lama (keputusan pemilik 2026-12-12, revisi R5),
 * urut alfabetis. Delapan di antaranya dari dokumen revisi; lima tambahan lama
 * (Futriani & Irsadi, Galesha, MedlinePlus, National Cancer Institute, Susanti et al.)
 * dikembalikan apa adanya. Rincian pustaka lengkap (judul, jurnal) belum ada;
 * lihat flaky.md.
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

    /** Pencarian penulis/tahun; kueri kosong berarti tampilkan semua. */
    fun cari(kueri: String): List<String> {
        val jarum = kueri.trim().lowercase()
        if (jarum.isEmpty()) return daftar
        return daftar.filter { it.lowercase().contains(jarum) }
    }
}
