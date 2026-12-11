package id.snr.pakar.domain

/**
 * Kuis 14 pernyataan Benar/Salah (plan.md 3.2), sama dengan kuesioner penelitian.
 * Teks dan kunci disalin dari docs/revisi_materi.txt dan TIDAK boleh diubah:
 * - Favorable, kunci Benar: item 1, 3, 4, 5, 6, 7, 8, 10, 11, 13, 14.
 * - Unfavorable, kunci Salah: item 2, 9, 12.
 */
data class Soal(val nomor: Int, val pernyataan: String, val kunciBenar: Boolean)

object BankSoal {
    const val SUMBER = "Sumber soal: diadaptasi dari Sugiharto (2014)."

    private val unfavorable = setOf(2, 9, 12)

    private val pernyataan = listOf(
        "Keluarnya cairan saat tidak menyusui pada puting payudara merupakan tanda dari kanker payudara",
        "Adanya benjolan pada payudara merupakan tanda pasti kanker payudara",
        "Bengkak dan luka yang tidak sembuh-sembuh pada payudara merupakan tanda dari kanker payudara",
        "Menyusui menurunkan risiko kanker payudara",
        "Salah satu keluarga yang pernah sakit kanker payudara merupakan risiko terjadinya kanker payudara",
        "Mual muntah merupakan akibat dari kemoterapi",
        "Olahraga merupakan salah satu pencegahan kanker payudara",
        "Terapi sinar merupakan salah satu penanganan kanker payudara",
        "Penanganan kanker payudara adalah dengan operasi saja",
        "Kemoterapi merupakan salah satu penanganan kanker payudara",
        "Pemeriksaan payudara sendiri adalah melihat dan memeriksa payudara sendiri setiap bulan",
        "Pemeriksaan payudara sendiri secara rutin, tidak dapat mengetahui perubahan payudara",
        "Pemeriksaan payudara sendiri bermanfaat untuk pencegahan kanker payudara",
        "Pemeriksaan payudara sendiri mengajarkan perempuan untuk mengetahui payudara normal",
    )

    val semua: List<Soal> = pernyataan.mapIndexed { i, teks ->
        val nomor = i + 1
        Soal(nomor = nomor, pernyataan = teks, kunciBenar = nomor !in unfavorable)
    }

    const val JUMLAH = 14
}
