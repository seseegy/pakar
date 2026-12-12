package id.snr.pakar.ui.navigation

import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.model.Profile as ProfilPengguna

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
    data object Consent : Route("consent", "Persetujuan data")
    data object ResetPassword : Route("reset-password", "Kata sandi baru")

    // Pasien
    data object Guide : Route("guide", "Tata cara penggunaan")
    data object Home : Route("home", "Beranda")
    data object MaterialList : Route("materials", "Materi")
    data object MaterialOverview : Route("materials/{$ARG_MODUL}/overview", "Materi") {
        fun buka(modulId: Int): String = "materials/$modulId/overview"
    }
    data object MaterialSection : Route("materials/{$ARG_MODUL}/section/{$ARG_BAGIAN}", "Materi") {
        fun buka(modulId: Int, indeksBagian: Int): String = "materials/$modulId/section/$indeksBagian"
    }
    data object Quiz : Route("quiz", "Kuis")
    data object QuizResult : Route("quiz/result", "Hasil kuis")
    data object QuizHistory : Route("quiz/history", "Riwayat kuis")
    data object Progress : Route("progress", "Progress")
    data object Profile : Route("profile", "Profil")
    data object About : Route("about", "Tentang aplikasi")
    data object Sources : Route("sources", "Sumber")
    data object EditName : Route("profile/name", "Ubah nama")

    // Akun (pasien dan admin)
    data object ChangePassword : Route("account/password", "Ganti kata sandi")

    // Admin
    data object AdminDashboard : Route("admin", "Dashboard admin")
    data object AdminPatientDetail : Route("admin/patients/{$ARG_PASIEN}", "Detail pasien") {
        fun buka(pasienId: String): String = "admin/patients/$pasienId"
    }

    companion object {
        const val ARG_MODUL = "modulId"
        const val ARG_BAGIAN = "bagian"
        const val ARG_PASIEN = "pasienId"

        /**
         * Layar tujuan setelah masuk (plan.md 4.5): admin → dashboard; pasien yang belum
         * melihat panduan → panduan; pasien lain → beranda.
         */
        fun tujuanSetelahMasuk(profil: ProfilPengguna): Route = when {
            profil.peran == Peran.ADMIN -> AdminDashboard
            !profil.onboardingCompleted -> Guide
            else -> Home
        }

        /** Semua layar, untuk pendaftaran di NavHost dan pengujian. */
        val semua: List<Route> by lazy {
            listOf(
                Splash, Login, Register, ForgotPassword, Consent, ResetPassword,
                Guide, Home, MaterialList, MaterialOverview, MaterialSection,
                Quiz, QuizResult, QuizHistory,
                Progress, Profile, About, Sources, EditName, ChangePassword,
                AdminDashboard, AdminPatientDetail,
            )
        }
    }
}
