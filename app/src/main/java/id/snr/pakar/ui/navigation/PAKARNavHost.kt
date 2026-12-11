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
import id.snr.pakar.ui.screens.KerangkaScreen
import id.snr.pakar.ui.screens.LayarSementara
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Kerangka navigasi PAKAR. Semua layar sudah terdaftar; isinya masih layar sementara
 * dan diganti satu per satu mulai Tahap 2. Pengarahan berdasarkan status masuk dan
 * peran (Splash → Login/Beranda/Dashboard) ditambahkan di langkah 2.5.
 */
@Composable
fun PAKARNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val kurangiGerak = LocalKurangiGerak.current
    NavHost(
        navController = navController,
        startDestination = Route.Splash.pola,
        modifier = modifier,
        enterTransition = { if (kurangiGerak) EnterTransition.None else TransisiLayar.masuk },
        exitTransition = { if (kurangiGerak) ExitTransition.None else TransisiLayar.keluar },
        popEnterTransition = { if (kurangiGerak) EnterTransition.None else TransisiLayar.masukKembali },
        popExitTransition = { if (kurangiGerak) ExitTransition.None else TransisiLayar.keluarKembali },
    ) {
        composable(Route.Splash.pola) {
            KerangkaScreen(onBukaLayar = { route -> navController.navigate(route) })
        }

        Route.semua
            .filterNot { it == Route.Splash || it == Route.MaterialDetail || it == Route.AdminPatientDetail }
            .forEach { route ->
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
