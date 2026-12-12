package id.snr.pakar.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Format tanggal-waktu. java.time tidak dipakai karena minSdk 24. */
object Formatters {

    private val lokalIndonesia = Locale.forLanguageTag("id-ID")

    /**
     * Membaca waktu ISO 8601 dari Supabase (misalnya 2026-12-12T07:30:15.123456+00:00 atau
     * ...Z) menjadi epoch milidetik. Null bila formatnya tidak dikenali.
     */
    fun bacaIso(teks: String?): Long? {
        if (teks.isNullOrBlank()) return null
        val cocok = Regex("""^(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2}:\d{2})(?:\.\d+)?(Z|[+-]\d{2}(?::?\d{2})?)?$""")
            .find(teks.trim()) ?: return null
        val (tanggal, jam, zonaAsli) = cocok.destructured
        val zona = when {
            zonaAsli.isEmpty() || zonaAsli == "Z" -> "+0000"
            zonaAsli.length == 3 -> zonaAsli + "00"
            else -> zonaAsli.replace(":", "")
        }
        return runCatching {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).parse("${tanggal}T$jam$zona")?.time
        }.getOrNull()
    }

    /** Tanggal dan jam untuk ditampilkan, mis. "12 Des 2026, 14.30" (zona waktu HP). */
    fun tanggalJam(epochMillis: Long, zona: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("d MMM yyyy, HH.mm", lokalIndonesia).apply { timeZone = zona }.format(Date(epochMillis))

    /** Waktu UTC dalam format ISO 8601 untuk kolom timestamptz, mis. 2026-12-11T21:00:00Z. */
    fun isoUtc(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(epochMillis))
}
