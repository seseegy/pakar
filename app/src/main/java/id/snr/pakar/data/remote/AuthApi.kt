package id.snr.pakar.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

/** Pemanggilan Supabase Auth (plan.md 3.4). */
class AuthApi(private val http: HttpClient) {

    suspend fun daftar(permintaan: SignUpRequest): AuthSessionDto =
        http.post("auth/v1/signup") { setBody(permintaan) }.pastikanBerhasil().body()

    suspend fun masuk(email: String, kataSandi: String): AuthSessionDto =
        http.post("auth/v1/token?grant_type=password") {
            setBody(PasswordGrantRequest(email, kataSandi))
        }.pastikanBerhasil().body()

    /** Masuk dengan ID token Google dari Credential Manager (revisi R4). */
    suspend fun masukGoogle(idToken: String): AuthSessionDto =
        http.post("auth/v1/token?grant_type=id_token") {
            setBody(IdTokenGrantRequest(idToken = idToken))
        }.pastikanBerhasil().body()

    suspend fun segarkan(refreshToken: String): AuthSessionDto =
        http.post("auth/v1/token?grant_type=refresh_token") {
            setBody(RefreshGrantRequest(refreshToken))
        }.pastikanBerhasil().body()

    suspend fun keluar(accessToken: String) {
        http.post("auth/v1/logout") { bearerAuth(accessToken) }.pastikanBerhasil()
    }

    /** Mengganti kata sandi pengguna pemilik [accessToken]. */
    suspend fun gantiKataSandi(accessToken: String, kataSandiBaru: String) {
        http.put("auth/v1/user") {
            bearerAuth(accessToken)
            setBody(UpdatePasswordRequest(kataSandiBaru))
        }.pastikanBerhasil()
    }

    suspend fun pulihkan(email: String) {
        // Tautan email membuka aplikasi (deep link), bukan website (revisi R4).
        http.post("auth/v1/recover") {
            parameter("redirect_to", "pakar://reset-password")
            setBody(RecoverRequest(email))
        }.pastikanBerhasil()
    }
}
