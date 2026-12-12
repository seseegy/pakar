package id.snr.pakar.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.snr.pakar.data.model.Peran
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Sesi masuk yang tersimpan di HP. Kata sandi tidak pernah disimpan. */
data class Sesi(
    val accessToken: String,
    val refreshToken: String,
    /** Waktu kedaluwarsa access token, detik sejak epoch. */
    val expiresAt: Long,
    val userId: String,
    val email: String?,
    val fullName: String? = null,
    val peran: Peran? = null,
    val onboardingCompleted: Boolean = false,
    /** "email" atau "google"; pasien Google tidak punya kata sandi aplikasi. */
    val authProvider: String = "email",
)

/** Tempat menyimpan sesi. Di aplikasi memakai DataStore; di unit test memakai memori. */
interface PenyimpananSesi {
    val sesi: Flow<Sesi?>
    suspend fun ambil(): Sesi? = sesi.first()
    suspend fun simpan(sesi: Sesi)
    suspend fun hapus()
}

private val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi_pakar")

/**
 * Menyimpan sesi dengan DataStore (plan.md 3.3): token, status masuk, peran.
 * Berkas berada di penyimpanan privat aplikasi; cadangan otomatis dimatikan
 * (allowBackup=false).
 */
class SessionManager(context: Context) : PenyimpananSesi {
    private val store = context.applicationContext.dataStoreSesi

    override val sesi: Flow<Sesi?> = store.data.map { p ->
        val access = p[ACCESS] ?: return@map null
        val refresh = p[REFRESH] ?: return@map null
        val userId = p[USER_ID] ?: return@map null
        Sesi(
            accessToken = access,
            refreshToken = refresh,
            expiresAt = p[EXPIRES_AT] ?: 0L,
            userId = userId,
            email = p[EMAIL],
            fullName = p[NAMA],
            peran = p[PERAN]?.let(Peran::dari),
            onboardingCompleted = p[ONBOARDING] ?: false,
            authProvider = p[AUTH_PROVIDER] ?: "email",
        )
    }

    override suspend fun simpan(sesi: Sesi) {
        store.edit { p ->
            p[ACCESS] = sesi.accessToken
            p[REFRESH] = sesi.refreshToken
            p[EXPIRES_AT] = sesi.expiresAt
            p[USER_ID] = sesi.userId
            if (sesi.email != null) p[EMAIL] = sesi.email else p.remove(EMAIL)
            if (sesi.fullName != null) p[NAMA] = sesi.fullName else p.remove(NAMA)
            if (sesi.peran != null) p[PERAN] = sesi.peran.nilaiServer else p.remove(PERAN)
            p[ONBOARDING] = sesi.onboardingCompleted
            p[AUTH_PROVIDER] = sesi.authProvider
        }
    }

    override suspend fun hapus() {
        store.edit { it.clear() }
    }

    private companion object {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val EXPIRES_AT = longPreferencesKey("expires_at")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val NAMA = stringPreferencesKey("full_name")
        val PERAN = stringPreferencesKey("role")
        val ONBOARDING = booleanPreferencesKey("onboarding_completed")
        val AUTH_PROVIDER = stringPreferencesKey("auth_provider")
    }
}

/** Penyimpanan sesi di memori, untuk unit test dan pratinjau. */
class PenyimpananSesiMemori(awal: Sesi? = null) : PenyimpananSesi {
    private val state = MutableStateFlow(awal)
    override val sesi: Flow<Sesi?> = state
    override suspend fun simpan(sesi: Sesi) { state.value = sesi }
    override suspend fun hapus() { state.value = null }
}
