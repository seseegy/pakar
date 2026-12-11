package id.snr.pakar.ui.navigation

/**
 * Daftar layar PAKAR (plan.md bagian 4.5 dan 4.6). [pola] dipakai saat mendaftarkan
 * layar di NavHost; fungsi `buka(...)` dipakai saat berpindah ke layar berargumen.
 */
sealed class Route(val pola: String, val judul: String) {
    // Akun
    data object Splash : Route("splash", "PAKAR")
    data object Login : Route("login", "Masuk")
    data object Register : Route("register", "Daftar")
    data object ForgotPassword : Route("forgot_password", "Lupa kata sandi")

    // Pasien
    data object Guide : Route("guide", "Tata cara penggunaan")
    data object Home : Route("home", "Beranda")
    data object MaterialList : Route("materials", "Materi")
    data object MaterialDetail : Route("materials/{$ARG_MODUL}", "Materi") {
        fun buka(modulId: Int): String = "materials/$modulId"
    }
    data object Quiz : Route("quiz", "Kuis")
    data object QuizResult : Route("quiz/result", "Hasil kuis")
    data object QuizHistory : Route("quiz/history", "Riwayat kuis")
    data object Progress : Route("progress", "Progress")
    data object Profile : Route("profile", "Profil")
    data object About : Route("about", "Tentang aplikasi")
    data object Sources : Route("sources", "Sumber")

    // Admin
    data object AdminDashboard : Route("admin", "Dashboard admin")
    data object AdminPatientDetail : Route("admin/patients/{$ARG_PASIEN}", "Detail pasien") {
        fun buka(pasienId: String): String = "admin/patients/$pasienId"
    }

    companion object {
        const val ARG_MODUL = "modulId"
        const val ARG_PASIEN = "pasienId"

        /** Semua layar, untuk pendaftaran di NavHost dan pengujian. */
        val semua: List<Route> by lazy {
            listOf(
                Splash, Login, Register, ForgotPassword,
                Guide, Home, MaterialList, MaterialDetail,
                Quiz, QuizResult, QuizHistory,
                Progress, Profile, About, Sources,
                AdminDashboard, AdminPatientDetail,
            )
        }
    }
}
