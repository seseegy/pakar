package id.snr.pakar.data.repository

import id.snr.pakar.data.remote.ApiException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import java.io.IOException

/** Galat yang bisa ditampilkan ke pengguna (plan.md 4.7). [pesan] sudah dalam bahasa Indonesia. */
sealed class GalatAkun(val pesan: String) : Exception(pesan) {
    /** Tidak ada koneksi internet; layar menampilkan tombol "Coba lagi". */
    class TanpaKoneksi : GalatAkun("Tidak ada koneksi internet. Periksa koneksimu, lalu coba lagi.")

    /** Isian ditolak server (email/kata sandi salah, email sudah terdaftar, dsb.). */
    class Ditolak(pesan: String) : GalatAkun(pesan)

    /** Sesi tidak berlaku lagi; pengguna perlu masuk ulang. */
    class SesiBerakhir : GalatAkun("Sesimu sudah berakhir. Silakan masuk lagi.")

    /** Akun ada tetapi belum punya profil dan persetujuan; perlu daftar ulang. */
    class ProfilTidakLengkap : GalatAkun(
        "Data akunmu belum lengkap. Silakan daftar ulang dengan email yang sama.",
    )

    /** Akun Google masuk tetapi profil dan persetujuan belum dibuat (revisi R4). */
    class PerluPersetujuan : GalatAkun(
        "Baca dan setujui penggunaan data penelitian untuk melanjutkan.",
    )

    /** URL atau kunci Supabase belum diisi di local.properties saat build. */
    class BelumDikonfigurasi : GalatAkun("Aplikasi belum terhubung ke server. Coba lagi nanti.")

    /** Galat server atau galat lain yang tidak terduga. */
    class Server : GalatAkun("Server sedang bermasalah. Coba lagi beberapa saat lagi.")

    companion object {
        /** Mengubah galat apa pun menjadi [GalatAkun]. Pembatalan coroutine diteruskan. */
        fun dari(e: Throwable): GalatAkun = when (e) {
            is CancellationException -> throw e
            is GalatAkun -> e
            is HttpRequestTimeoutException -> TanpaKoneksi()
            is IOException -> TanpaKoneksi()
            is ApiException -> dariApi(e)
            else -> Server()
        }

        private fun dariApi(e: ApiException): GalatAkun {
            val kode = e.kode.orEmpty()
            val pesan = e.pesanServer.orEmpty().lowercase()
            return when {
                kode == "invalid_credentials" || kode == "invalid_grant" && "credentials" in pesan ->
                    Ditolak("Email atau kata sandi salah.")
                kode == "email_not_confirmed" ->
                    Ditolak("Email belum dikonfirmasi. Cek kotak masuk emailmu.")
                kode == "user_already_exists" || kode == "email_exists" || "already registered" in pesan ->
                    Ditolak("Email ini sudah terdaftar. Silakan masuk.")
                kode == "same_password" ->
                    Ditolak("Kata sandi baru harus berbeda dari kata sandi saat ini.")
                kode == "weak_password" ->
                    Ditolak("Kata sandi terlalu lemah. Gunakan minimal 6 karakter.")
                kode == "email_address_invalid" || kode == "validation_failed" ->
                    Ditolak("Format email tidak valid.")
                kode == "signup_disabled" ->
                    Ditolak("Pendaftaran sedang ditutup. Coba lagi nanti.")
                e.status == 429 || kode.startsWith("over_") ->
                    Ditolak("Terlalu banyak percobaan. Tunggu sebentar, lalu coba lagi.")
                kode == "refresh_token_not_found" || kode == "session_not_found" ||
                    kode == "invalid_grant" || e.status == 401 || e.status == 403 -> SesiBerakhir()
                else -> Server()
            }
        }
    }
}
