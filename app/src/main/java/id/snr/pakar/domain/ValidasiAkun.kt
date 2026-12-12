package id.snr.pakar.domain

/**
 * Pemeriksaan isian akun di HP sebelum dikirim. Aturan mengikuti server: nama 1–80
 * karakter (cek di tabel profiles), kata sandi minimal 6 (bawaan project Supabase).
 */
object ValidasiAkun {
    const val PANJANG_NAMA_MAKS = 80
    const val PANJANG_SANDI_MIN = 6

    private val polaEmail = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")

    fun nama(nilai: String): String? {
        val n = nilai.trim()
        return when {
            n.isEmpty() -> "Nama lengkap wajib diisi."
            n.length > PANJANG_NAMA_MAKS -> "Nama terlalu panjang (maksimal $PANJANG_NAMA_MAKS karakter)."
            else -> null
        }
    }

    fun email(nilai: String): String? {
        val e = nilai.trim()
        return when {
            e.isEmpty() -> "Email wajib diisi."
            !polaEmail.matches(e) -> "Format email belum benar, contoh: nama@email.com."
            else -> null
        }
    }

    fun kataSandi(nilai: String): String? = when {
        nilai.isEmpty() -> "Kata sandi wajib diisi."
        nilai.length < PANJANG_SANDI_MIN -> "Kata sandi minimal $PANJANG_SANDI_MIN karakter."
        else -> null
    }

    /** Kata sandi baru: aturan panjang sama, dan harus berbeda dari kata sandi saat ini. */
    fun kataSandiBaru(baru: String, lama: String): String? =
        kataSandi(baru) ?: if (lama.isNotEmpty() && baru == lama) "Kata sandi baru harus berbeda dari kata sandi saat ini." else null

    fun ulangiKataSandi(ulang: String, baru: String): String? = when {
        ulang.isEmpty() -> "Ulangi kata sandi baru."
        ulang != baru -> "Kata sandi tidak sama dengan kata sandi baru."
        else -> null
    }
}
