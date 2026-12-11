package id.snr.pakar.ui.navigation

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
    NavHost(
        navController = navController,
        startDestination = Route.Splash.pola,
        modifier = modifier,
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
