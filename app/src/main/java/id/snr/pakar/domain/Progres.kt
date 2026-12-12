package id.snr.pakar.domain

/** Satu bagian yang dihitung di layar Progress. */
data class BagianProgres(
    val judul: String,
    val selesai: Boolean,
    /** Id modul asal; null untuk kuis. */
    val modulId: Int? = null,
    /** Waktu terakhir bagian dibaca, epoch milidetik; null bila belum. */
    val terakhirDibaca: Long? = null,
) {
    /** Persentase bagian: materi dan kuis dihitung selesai atau belum (0 atau 100). */
    val persen: Int get() = if (selesai) 100 else 0
}

/** Ringkasan progres belajar. */
data class RingkasanProgres(val bagian: List<BagianProgres>) {
    val jumlahSelesai: Int get() = bagian.count { it.selesai }
    val jumlahBagian: Int get() = bagian.size

    /** Persentase keseluruhan, dibulatkan ke bilangan bulat terdekat. */
    val persen: Int get() = if (jumlahBagian == 0) 0 else (jumlahSelesai * 100 + jumlahBagian / 2) / jumlahBagian
}

/**
 * Perhitungan progres (keputusan pemilik 2026-12-12): per bagian materi, bukan per
 * modul. Semua bagian dari 4 modul dihitung satu per satu, ditambah satu bagian Kuis.
 */
object HitungProgres {
    const val JUDUL_KUIS = "Kuis"

    fun hitung(
        bagianSelesai: Set<String>,
        kuisDikerjakan: Boolean,
        terakhirDibaca: Map<String, Long?> = emptyMap(),
    ): RingkasanProgres = RingkasanProgres(
        Materi.semua.flatMap { modul ->
            modul.bagian.mapIndexed { i, bagian ->
                val id = modul.idBagian(i)
                BagianProgres(
                    judul = bagian.judul ?: "Bagian ${i + 1}",
                    selesai = id in bagianSelesai,
                    modulId = modul.id,
                    terakhirDibaca = terakhirDibaca[id],
                )
            }
        } + BagianProgres(JUDUL_KUIS, kuisDikerjakan),
    )
}
