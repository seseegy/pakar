package id.snr.pakar.domain

import java.net.URLDecoder

/**
 * Hasil membaca deep link auth dari email Supabase (revisi R4).
 * Tautan pemulihan berbentuk `pakar://reset-password#access_token=...&type=recovery`;
 * tautan kedaluwarsa membawa `error`/`error_code` di fragment atau query.
 */
sealed interface TautanAuth {
    /** Tautan pemulihan sah: token akses sekali pakai untuk membuat kata sandi baru. */
    data class Pemulihan(val accessToken: String) : TautanAuth

    /** Tautan auth yang sudah kedaluwarsa atau sudah dipakai. */
    data object Kedaluwarsa : TautanAuth

    /** Bukan tautan auth PAKAR. */
    data object Bukan : TautanAuth
}

/** Membaca [uri] (teks Uri intent) menjadi [TautanAuth]. Murni, teruji unit. */
fun bacaTautanAuth(uri: String?): TautanAuth {
    if (uri.isNullOrBlank() || !uri.startsWith("pakar://")) return TautanAuth.Bukan
    val host = uri.removePrefix("pakar://").substringBefore('/').substringBefore('?').substringBefore('#')
    if (host != "reset-password" && host != "auth-callback") return TautanAuth.Bukan
    val params = mutableMapOf<String, String>()
    listOf(uri.substringAfter('#', ""), uri.substringAfter('?', "").substringBefore('#')).forEach { bagian ->
        bagian.split('&').forEach { pasangan ->
            val kunci = pasangan.substringBefore('=', "")
            val nilai = pasangan.substringAfter('=', "")
            if (kunci.isNotEmpty() && nilai.isNotEmpty()) {
                params[kunci] = runCatching { URLDecoder.decode(nilai, "UTF-8") }.getOrDefault(nilai)
            }
        }
    }
    if (params.containsKey("error") || params.containsKey("error_code")) return TautanAuth.Kedaluwarsa
    val token = params["access_token"]
    return if (params["type"] == "recovery" && !token.isNullOrBlank()) {
        TautanAuth.Pemulihan(token)
    } else {
        TautanAuth.Kedaluwarsa
    }
}
