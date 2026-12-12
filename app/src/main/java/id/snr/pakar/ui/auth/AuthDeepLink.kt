package id.snr.pakar.ui.auth

import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Isi tautan kembali dari email Supabase (pemulihan kata sandi). */
data class TautanAuth(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val type: String? = null,
    val error: String? = null,
    val errorDescription: String? = null,
) {
    val pesanGalat: String?
        get() = when {
            errorDescription != null -> errorDescription
            error != null -> "Tautan tidak berlaku: $error"
            accessToken == null -> "Tautan pemulihan tidak memuat token. Minta tautan baru."
            else -> null
        }
}

/**
 * Menyimpan tautan terakhir yang membuka aplikasi. MainActivity mengisi dari Intent;
 * layar atur ulang kata sandi mengambil dan membersihkannya setelah dipakai.
 */
object AuthDeepLink {
    private val _tautan = MutableStateFlow<TautanAuth?>(null)
    val tautan: StateFlow<TautanAuth?> = _tautan.asStateFlow()

    fun terima(uri: Uri?) {
        if (uri == null || uri.host != "auth-callback") return
        val fragmen = uri.fragment.orEmpty()
        val dariFragmen = if (fragmen.isBlank()) null else Uri.parse("pakar://x?$fragmen")
        fun nilai(nama: String): String? =
            uri.getQueryParameter(nama) ?: dariFragmen?.getQueryParameter(nama)
        _tautan.value = TautanAuth(
            accessToken = nilai("access_token"),
            refreshToken = nilai("refresh_token"),
            type = nilai("type"),
            error = nilai("error"),
            errorDescription = nilai("error_description"),
        )
    }

    fun ambil(): TautanAuth? = _tautan.value

    fun bersihkan() { _tautan.value = null }
}
