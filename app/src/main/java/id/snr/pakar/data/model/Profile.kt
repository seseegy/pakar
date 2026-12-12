package id.snr.pakar.data.model

/** Peran akun (kolom profiles.role). Admin hanya ditetapkan pemilik di dashboard Supabase. */
enum class Peran(val nilaiServer: String) {
    PASIEN("patient"),
    ADMIN("admin"),
    ;

    companion object {
        fun dari(nilai: String?): Peran = entries.firstOrNull { it.nilaiServer == nilai } ?: PASIEN
    }
}

/** Profil pengguna yang sudah masuk. */
data class Profile(
    val id: String,
    val fullName: String,
    val peran: Peran,
    val onboardingCompleted: Boolean,
    val consentGivenAt: String?,
    /** "email" atau "google"; pasien Google tidak punya kata sandi aplikasi. */
    val authProvider: String = "email",
)
