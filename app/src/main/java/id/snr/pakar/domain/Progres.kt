package id.snr.pakar.domain

/** Satu baris layar Progress: satu modul materi atau Kuis. */
data class BagianProgres(val judul: String, val selesai: Boolean, val persen: Int)

/** Ringkasan progres belajar. */
data class RingkasanProgres(val bagian: List<BagianProgres>) {
    val jumlahSelesai: Int get() = bagian.count { it.selesai }
    val jumlahBagian: Int get() = bagian.size

    /** Persentase keseluruhan, dibulatkan ke bilangan bulat terdekat. */
    val persen: Int get() = (jumlahSelesai * 100 + jumlahBagian / 2) / jumlahBagian
}

/**
 * Perhitungan progres (dokumen revisi bagian 7; revisi R2): 5 baris, yaitu 4 materi
 * (Kenali Kanker Payudara, Kenali Kondisimu, Perawatan dan Dukungan, Gaya Hidup dan
 * Kesejahteraan) dan Kuis. Persen tiap materi dari bagian yang selesai
 * (18 bagian: 4/5/5/4); materi selesai bila semua bagiannya selesai.
 * Kuis selesai bila sudah dikerjakan setidaknya sekali.
 */
object HitungProgres {
    const val JUDUL_KUIS = "Kuis"

    fun hitung(bagianSelesai: Set<String>, kuisDikerjakan: Boolean): RingkasanProgres = RingkasanProgres(
        Materi.semua.map { modul ->
            val jumlah = Materi.jumlahSelesai(modul, bagianSelesai)
            BagianProgres(
                judul = modul.judul,
                selesai = jumlah == modul.bagian.size,
                persen = (jumlah * 100 + modul.bagian.size / 2) / modul.bagian.size,
            )
        } + BagianProgres(JUDUL_KUIS, kuisDikerjakan, if (kuisDikerjakan) 100 else 0),
    )
}
