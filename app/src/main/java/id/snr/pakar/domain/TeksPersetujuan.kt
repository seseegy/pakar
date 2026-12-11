package id.snr.pakar.domain

/**
 * Teks persetujuan penggunaan data, disalin apa adanya dari PROJECT.md bagian 7
 * (usulan pengembang). Harus dicocokkan pemilik dengan formulir persetujuan di
 * proposal, dan kontak peneliti masih placeholder (flaky.md butir 2).
 */
object TeksPersetujuan {
    const val JUDUL = "Persetujuan penggunaan data"

    const val PEMBUKA = "Aplikasi PAKAR adalah media edukasi kanker payudara untuk penelitian di " +
        "Universitas Muhammadiyah PKU Surakarta. Sebelum mendaftar, baca penjelasan ini."

    /** Pasangan judul bagian dan isinya. */
    val BAGIAN: List<Pair<String, String>> = listOf(
        "Data yang dikumpulkan" to "nama lengkap, email, waktu kamu menyelesaikan setiap " +
            "modul, serta jawaban dan skor kuis.",
        "Penggunaan data" to "data hanya dipakai untuk keperluan penelitian dan hanya dapat " +
            "dilihat oleh peneliti. Hasil penelitian disajikan dalam bentuk ringkasan, tanpa " +
            "mencantumkan nama kamu.",
        "Penyimpanan" to "data disimpan di server milik proyek penelitian ini. Data tidak " +
            "diberikan kepada pihak lain.",
        "Keluar dari akun" to "keluar hanya mengakhiri sesi di HP. Data yang sudah terkirim " +
            "tetap tersimpan.",
        "Menghentikan partisipasi" to "kamu boleh berhenti menggunakan aplikasi kapan saja " +
            "tanpa penjelasan. Karena data penelitian tidak dapat dihapus dari aplikasi, " +
            "sampaikan ke peneliti bila kamu ingin data kamu dihapus.",
        "Yang tidak dikumpulkan" to "aplikasi tidak meminta diagnosis, riwayat penyakit, " +
            "usia, alamat, atau nomor telepon.",
        "Kontak peneliti" to "[nama peneliti, nomor yang dapat dihubungi]",
    )

    const val PENUTUP = "Dengan mencentang kotak ini, kamu menyetujui hal-hal di atas."

    const val KOTAK_CENTANG =
        "Saya telah membaca dan menyetujui penggunaan data saya untuk penelitian."
}
