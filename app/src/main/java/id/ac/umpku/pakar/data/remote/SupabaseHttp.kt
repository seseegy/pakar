package id.ac.umpku.pakar.data.remote

import id.ac.umpku.pakar.core.SupabaseConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Klien REST Supabase bersama (Auth + PostgREST). Pesan error selalu
 * diterjemahkan ramah; pesan mentah server tidak diteruskan ke pasien.
 */
object SupabaseHttp {
    suspend fun request(
        method: String,
        path: String,
        body: JSONObject?,
        bearer: String? = null,
        prefer: String? = null,
    ): Any = withContext(Dispatchers.IO) {
        val connection = try {
            (URL(SupabaseConfig.URL + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("apikey", SupabaseConfig.PUBLISHABLE_KEY)
                setRequestProperty(
                    "Authorization",
                    "Bearer ${bearer ?: SupabaseConfig.PUBLISHABLE_KEY}",
                )
                setRequestProperty("Content-Type", "application/json")
                if (prefer != null) setRequestProperty("Prefer", prefer)
                if (body != null) {
                    doOutput = true
                    outputStream.use { it.write(body.toString().toByteArray()) }
                }
            }
        } catch (e: IOException) {
            throw AuthException(
                "Tidak ada koneksi internet. Periksa koneksimu lalu coba lagi.",
                isNetwork = true,
            )
        }
        try {
            val status = connection.responseCode
            val text = try {
                (if (status in 200..299) connection.inputStream
                else connection.errorStream)?.bufferedReader()?.readText().orEmpty()
            } catch (e: IOException) {
                throw AuthException(
                    "Koneksi terputus. Periksa koneksimu lalu coba lagi.",
                    isNetwork = true,
                )
            }
            if (status !in 200..299) {
                val error = runCatching { JSONObject(text) }.getOrNull()
                val code = error?.optString("error_code")?.ifEmpty { null }
                    ?: error?.optString("code")?.ifEmpty { null }
                throw AuthException(friendlyAuthError(code, status), code, httpStatus = status)
            }
            when {
                text.isBlank() -> JSONObject()
                text.trimStart().startsWith("[") -> JSONArray(text)
                else -> JSONObject(text)
            }
        } catch (e: IOException) {
            throw AuthException(
                "Tidak ada koneksi internet. Periksa koneksimu lalu coba lagi.",
                isNetwork = true,
            )
        } finally {
            connection.disconnect()
        }
    }
}
