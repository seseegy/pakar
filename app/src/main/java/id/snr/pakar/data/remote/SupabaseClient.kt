package id.snr.pakar.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Galat dari server Supabase: status HTTP, kode galat (bila ada), dan pesan aslinya. */
class ApiException(
    val status: Int,
    val kode: String?,
    val pesanServer: String?,
) : Exception("HTTP $status ${kode.orEmpty()} ${pesanServer.orEmpty()}".trim())

/** Konfigurasi JSON bersama: abaikan kolom tak dikenal, jangan kirim nilai null. */
val SupabaseJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
}

/**
 * Klien HTTP untuk Supabase. [engine] diganti MockEngine di unit test.
 * Setiap permintaan membawa header `apikey`; token pengguna ditambahkan per panggilan.
 */
fun buatHttpClient(config: SupabaseConfig, engine: HttpClientEngine): HttpClient =
    HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(SupabaseJson) }
        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 30_000
        }
        defaultRequest {
            url(config.url.trimEnd('/') + "/")
            headers.append("apikey", config.anonKey)
            contentType(ContentType.Application.Json)
        }
    }

/** Melempar [ApiException] bila status bukan 2xx. */
internal suspend fun HttpResponse.pastikanBerhasil(): HttpResponse {
    if (status.isSuccess()) return this
    val teks = runCatching { bodyAsText() }.getOrNull()
    val galat = teks?.let { runCatching { SupabaseJson.decodeFromString(AuthErrorDto.serializer(), it) }.getOrNull() }
    throw ApiException(
        status = status.value,
        kode = galat?.errorCode ?: galat?.error,
        pesanServer = galat?.msg ?: galat?.message ?: galat?.errorDescription ?: teks?.take(200),
    )
}
