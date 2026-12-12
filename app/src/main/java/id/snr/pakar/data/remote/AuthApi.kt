package id.snr.pakar.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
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

    /** Menukar ID token Google menjadi sesi Supabase. */
    suspend fun masukGoogle(idToken: String): AuthSessionDto =
        http.post("auth/v1/token?grant_type=id_token") {
            setBody(IdTokenRequest(idToken = idToken))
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

    suspend fun pulihkan(email: String, redirectTo: String) {
        http.post("auth/v1/recover") {
            setBody(RecoverRequest(email, redirectTo))
        }.pastikanBerhasil()
    }

    /** Mengganti kata sandi memakai access token dari tautan pemulihan email. */
    suspend fun gantiKataSandiDenganToken(accessToken: String, kataSandiBaru: String) {
        http.put("auth/v1/user") {
            bearerAuth(accessToken)
            setBody(UpdatePasswordRequest(kataSandiBaru))
        }.pastikanBerhasil()
    }
}
