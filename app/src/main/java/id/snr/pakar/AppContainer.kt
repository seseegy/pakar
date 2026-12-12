package id.snr.pakar

import android.content.Context
import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.repository.AdminRepository
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.data.session.SessionManager
import io.ktor.client.engine.android.Android

/** Penyusun objek bersama aplikasi (tanpa pustaka injeksi dependensi). */
class AppContainer(context: Context) {
    /** Context aplikasi (bukan Activity), untuk menulis berkas ekspor. */
    val konteks: Context = context.applicationContext

    private val config = SupabaseConfig.dariBuildConfig()
    private val http by lazy { buatHttpClient(config, Android.create()) }

    val sessionManager = SessionManager(context)

    private val restApi by lazy { RestApi(http) }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            authApi = AuthApi(http),
            restApi = restApi,
            penyimpanan = sessionManager,
            terkonfigurasi = config.siap,
        )
    }

    val learningRepository: LearningRepository by lazy { LearningRepository(authRepository, restApi) }

    val adminRepository: AdminRepository by lazy { AdminRepository(authRepository, restApi) }
}
