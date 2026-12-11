package id.snr.pakar.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.snr.pakar.ui.screens.LayarAkunSementara
import id.snr.pakar.ui.screens.LayarSementara
import id.snr.pakar.ui.screens.auth.ForgotPasswordScreen
import id.snr.pakar.ui.screens.auth.LoginScreen
import id.snr.pakar.ui.screens.auth.RegisterScreen
import id.snr.pakar.ui.screens.auth.SplashScreen
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Navigasi PAKAR. Splash memeriksa sesi lalu mengarahkan (plan.md 4.5): belum masuk →
 * Login; admin → Dashboard admin; pasien → Panduan (sekali) atau Beranda. Layar yang
 * belum dibangun masih memakai layar sementara.
 */
@Composable
fun PAKARNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val kurangiGerak = LocalKurangiGerak.current
    val keLogin = { navController.bukaBersih(Route.Login.pola) }
    NavHost(
        navController = navController,
        startDestination = Route.Splash.pola,
        modifier = modifier,
        enterTransition = { if (kurangiGerak) EnterTransition.None else TransisiLayar.masuk },
        exitTransition = { if (kurangiGerak) ExitTransition.None else TransisiLayar.keluar },
        popEnterTransition = { if (kurangiGerak) EnterTransition.None else TransisiLayar.masukKembali },
        popExitTransition = { if (kurangiGerak) ExitTransition.None else TransisiLayar.keluarKembali },
    ) {
        composable(
            Route.Splash.pola,
            exitTransition = { if (kurangiGerak) ExitTransition.None else fadeOut(tween(PAKARMotion.SEDANG)) },
        ) {
            SplashScreen(onSelesai = { navController.bukaBersih(it.pola) })
        }
        composable(Route.Login.pola) {
            LoginScreen(
                onBerhasil = { navController.bukaBersih(it.pola) },
                onDaftar = { navController.navigate(Route.Register.pola) { launchSingleTop = true } },
                onLupaSandi = { navController.navigate(Route.ForgotPassword.pola) { launchSingleTop = true } },
            )
        }
        composable(Route.Register.pola) {
            val kembali = { if (!navController.popBackStack()) keLogin() }
            RegisterScreen(
                onBerhasil = { navController.bukaBersih(it.pola) },
                onKembali = kembali,
                onMasuk = kembali,
            )
        }
        composable(Route.ForgotPassword.pola) {
            ForgotPasswordScreen(onKembali = { if (!navController.popBackStack()) keLogin() })
        }

        // Sementara: menampilkan akun yang masuk dan tombol Keluar (Tahap 3 dan 6 menggantinya).
        listOf(Route.Guide, Route.Home, Route.AdminDashboard).forEach { route ->
            composable(route.pola) {
                LayarAkunSementara(judul = route.judul, onKeluar = keLogin)
            }
        }

        val sudahAda = setOf(
            Route.Splash, Route.Login, Route.Register, Route.ForgotPassword,
            Route.Guide, Route.Home, Route.AdminDashboard,
            Route.MaterialDetail, Route.AdminPatientDetail,
        )
        Route.semua.filterNot { it in sudahAda }.forEach { route ->
            composable(route.pola) {
                LayarSementara(judul = route.judul, onBack = { navController.popBackStack() })
            }
        }

        composable(
            route = Route.MaterialDetail.pola,
            arguments = listOf(navArgument(Route.ARG_MODUL) { type = NavType.IntType }),
        ) { entry ->
            val modulId = entry.arguments?.getInt(Route.ARG_MODUL) ?: 0
            LayarSementara(
                judul = "${Route.MaterialDetail.judul} $modulId",
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Route.AdminPatientDetail.pola,
            arguments = listOf(navArgument(Route.ARG_PASIEN) { type = NavType.StringType }),
        ) {
            LayarSementara(
                judul = Route.AdminPatientDetail.judul,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

/** Pindah ke [rute] dan membersihkan seluruh tumpukan layar (setelah masuk atau keluar). */
fun NavHostController.bukaBersih(rute: String) {
    navigate(rute) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/**
 * Perpindahan layar (plan.md 4.9): maju = layar baru bergeser 8 % dari kanan sambil
 * memudar masuk, layar lama bergeser 4 % ke kiri sambil memudar keluar; kembali =
 * kebalikannya.
 */
internal object TransisiLayar {
    private const val GESER_MASUK = 0.08f
    private const val GESER_KELUAR = 0.04f

    val masuk: EnterTransition =
        slideInHorizontally(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) {
            (it * GESER_MASUK).toInt()
        } + fadeIn(tween(PAKARMotion.SEDANG, delayMillis = 60, easing = PAKARMotion.Standar))

    val keluar: ExitTransition =
        slideOutHorizontally(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) {
            -(it * GESER_KELUAR).toInt()
        } + fadeOut(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMempercepat))

    val masukKembali: EnterTransition =
        slideInHorizontally(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) {
            -(it * GESER_KELUAR).toInt()
        } + fadeIn(tween(PAKARMotion.SEDANG, delayMillis = 60, easing = PAKARMotion.Standar))

    val keluarKembali: ExitTransition =
        slideOutHorizontally(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) {
            (it * GESER_MASUK).toInt()
        } + fadeOut(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMempercepat))
}
