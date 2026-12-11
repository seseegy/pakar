package id.snr.pakar.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody

/** Pemanggilan PostgREST Supabase (plan.md 3.4). Pembatas akses dijaga RLS di server. */
class RestApi(private val http: HttpClient) {

    suspend fun ambilProfil(accessToken: String, userId: String): ProfileDto? =
        http.get("rest/v1/profiles") {
            bearerAuth(accessToken)
            parameter("id", "eq.$userId")
            parameter("select", KOLOM_PROFIL)
        }.pastikanBerhasil().body<List<ProfileDto>>().firstOrNull()

    suspend fun buatProfil(accessToken: String, profil: ProfileInsertDto): ProfileDto =
        http.post("rest/v1/profiles") {
            bearerAuth(accessToken)
            header("Prefer", "return=representation")
            parameter("select", KOLOM_PROFIL)
            setBody(profil)
        }.pastikanBerhasil().body<List<ProfileDto>>().first()

    private companion object {
        const val KOLOM_PROFIL = "id,full_name,role,onboarding_completed,consent_given_at,created_at"
    }
}
