package id.snr.pakar.domain

/**
 * Satu baris layar Progress: satu modul materi atau Kuis.
 *
 * [terakhirDibaca] adalah waktu selesai bagian terakhir yang tercatat untuk
 * modul ini (epoch milidetik), atau waktu pengerjaan kuis terakhir untuk
 * baris Kuis; null bila belum pernah atau waktunya tidak terbaca.
 */
data class BagianProgres(
    val judul: String,
    val selesai: Boolean,
    val persen: Int,
    val jumlahSelesai: Int = 0,
    val jumlahTotal: Int = 0,
    val terakhirDibaca: Long? = null,
)

/** Ringkasan progres belajar. */
data class RingkasanProgres(val bagian: List<BagianProgres>) {
    val jumlahSelesai: Int get() = bagian.count { it.selesai }
    val jumlahBagian: Int get() = bagian.size

    /** Persentase keseluruhan, dibulatkan ke bilangan bulat terdekat. */
    val persen: Int get() = (jumlahSelesai * 100 + jumlahBagian / 2) / jumlahBagian
}

/**
 * Perhitungan progres (dokumen revisi bagian 7; revisi R2 dan R5): 5 baris,
 * yaitu 4 materi (Kenali Kanker Payudara, Kenali Kondisimu, Perawatan dan
 * Dukungan, Gaya Hidup dan Kesejahteraan) dan Kuis. Persen tiap materi dari
 * bagian yang selesai (18 bagian: 4/5/5/4); materi selesai bila semua
 * bagiannya selesai. Kuis selesai bila sudah dikerjakan setidaknya sekali.
 *
 * [waktuSelesaiBagian] memetakan section_id ke waktu selesai (epoch
 * milidetik, null bila tidak terbaca) untuk tanggal terakhir dibaca per
 * modul; [kuisTerakhir] waktu pengerjaan kuis terakhir.
 */
object HitungProgres {
    const val JUDUL_KUIS = "Kuis"

    fun hitung(
        bagianSelesai: Set<String>,
        kuisDikerjakan: Boolean,
        waktuSelesaiBagian: Map<String, Long?> = emptyMap(),
        kuisTerakhir: Long? = null,
    ): RingkasanProgres = RingkasanProgres(
        Materi.semua.map { modul ->
            val jumlah = Materi.jumlahSelesai(modul, bagianSelesai)
            BagianProgres(
                judul = modul.judul,
                selesai = jumlah == modul.bagian.size,
                persen = (jumlah * 100 + modul.bagian.size / 2) / modul.bagian.size,
                jumlahSelesai = jumlah,
                jumlahTotal = modul.bagian.size,
                terakhirDibaca = modul.bagian
                    .filter { it.id in bagianSelesai }
                    .mapNotNull { waktuSelesaiBagian[it.id] }
                    .maxOrNull(),
            )
        } + BagianProgres(
            judul = JUDUL_KUIS,
            selesai = kuisDikerjakan,
            persen = if (kuisDikerjakan) 100 else 0,
            jumlahSelesai = if (kuisDikerjakan) 1 else 0,
            jumlahTotal = 1,
            terakhirDibaca = kuisTerakhir,
        ),
    )
}
