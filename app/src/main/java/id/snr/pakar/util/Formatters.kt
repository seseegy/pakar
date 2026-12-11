package id.snr.pakar.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Format tanggal-waktu. java.time tidak dipakai karena minSdk 24. */
object Formatters {

    /** Waktu UTC dalam format ISO 8601 untuk kolom timestamptz, mis. 2026-12-11T21:00:00Z. */
    fun isoUtc(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(epochMillis))
}
