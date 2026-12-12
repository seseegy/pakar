package id.snr.pakar.domain

/** Satu bagian yang dihitung di layar Progress. */
data class BagianProgres(val judul: String, val selesai: Boolean) {
    /** Persentase bagian: materi dan kuis dihitung selesai atau belum (0 atau 100). */
    val persen: Int get() = if (selesai) 100 else 0
}

/** Ringkasan progres belajar. */
data class RingkasanProgres(val bagian: List<BagianProgres>) {
    val jumlahSelesai: Int get() = bagian.count { it.selesai }
    val jumlahBagian: Int get() = bagian.size

    /** Persentase keseluruhan, dibulatkan ke bilangan bulat terdekat. */
    val persen: Int get() = (jumlahSelesai * 100 + jumlahBagian / 2) / jumlahBagian
}

/**
 * Perhitungan progres (dokumen revisi bagian 7; plan.md 5.1): 5 bagian, yaitu 4 materi
 * (Kenali Kanker Payudara, Kenali Kondisimu, Perawatan dan Dukungan, Gaya Hidup dan
 * Kesejahteraan) dan Kuis. Materi selesai bila ditandai pada pop-up; kuis selesai bila
 * sudah dikerjakan setidaknya sekali.
 */
object HitungProgres {
    const val JUDUL_KUIS = "Kuis"

    fun hitung(modulSelesai: Set<Int>, kuisDikerjakan: Boolean): RingkasanProgres = RingkasanProgres(
        Materi.semua.map { BagianProgres(it.judul, it.id in modulSelesai) } +
            BagianProgres(JUDUL_KUIS, kuisDikerjakan),
    )
}
