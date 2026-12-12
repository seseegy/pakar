package id.snr.pakar.data.remote

import id.snr.pakar.BuildConfig

/**
 * Alamat project Supabase dan kunci anon. Nilainya dibaca dari local.properties saat build
 * (lihat app/build.gradle.kts), tidak pernah ditulis di repo. Kunci service role tidak
 * pernah masuk aplikasi.
 */
data class SupabaseConfig(val url: String, val anonKey: String) {
    val siap: Boolean get() = url.isNotBlank() && anonKey.isNotBlank()

    companion object {
        fun dariBuildConfig() = SupabaseConfig(
            url = BuildConfig.SUPABASE_URL.trimEnd('/'),
            anonKey = BuildConfig.SUPABASE_ANON_KEY,
        )
    }
}
