package id.snr.pakar.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.layout.widthIn
import id.snr.pakar.ui.components.ItemNavigasi
import id.snr.pakar.ui.components.LebarMaksIsi
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBottomBar
import id.snr.pakar.ui.components.TekanLagiUntukKeluar
import id.snr.pakar.ui.components.TinggiNavigasiBawah
import id.snr.pakar.ui.screens.home.GuideScreen
import id.snr.pakar.ui.screens.home.HomeScreen
import id.snr.pakar.ui.screens.learn.MaterialDetailScreen
import id.snr.pakar.ui.screens.learn.MaterialListScreen
import id.snr.pakar.ui.screens.profile.AboutScreen
import id.snr.pakar.ui.screens.profile.GantiSandiScreen
import id.snr.pakar.ui.screens.profile.UbahNamaScreen
import id.snr.pakar.ui.screens.profile.ProfileScreen
import id.snr.pakar.ui.screens.profile.ProgressScreen
import id.snr.pakar.ui.screens.profile.SourcesScreen
import id.snr.pakar.ui.screens.quiz.QuizHistoryScreen
import id.snr.pakar.ui.screens.quiz.QuizResultScreen
import id.snr.pakar.ui.screens.quiz.QuizScreen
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
import id.snr.pakar.ui.screens.admin.AdminDashboardScreen
import id.snr.pakar.ui.screens.admin.AdminPatientDetailScreen
import id.snr.pakar.ui.screens.auth.ForgotPasswordScreen
import id.snr.pakar.ui.screens.auth.LoginScreen
import id.snr.pakar.ui.screens.auth.RegisterScreen
import id.snr.pakar.ui.screens.auth.SplashScreen
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion

/** Tab navigasi bawah pasien (plan.md 4.5): Beranda, Materi, Kuis, Profil. */
internal val TabPasien = listOf(Route.Home, Route.MaterialList, Route.Quiz, Route.Profile)

private val ItemTab = listOf(
    ItemNavigasi("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
    ItemNavigasi("Materi", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Rounded.MenuBook),
    ItemNavigasi("Kuis", Icons.Outlined.Quiz, Icons.Rounded.Quiz),
    ItemNavigasi("Profil", Icons.Outlined.Person, Icons.Rounded.Person),
)

private fun NavBackStackEntry.adalahTab(): Boolean = TabPasien.any { it.pola == destination.route }

/**
 * Navigasi PAKAR. Splash memeriksa sesi lalu mengarahkan (plan.md 4.5): belum masuk →
 * Login; admin → Dashboard admin; pasien → Panduan (sekali) atau Beranda. Pasien punya
 * navigasi bawah melayang; perpindahan antar-tab memakai pudar-silang tanpa geser.
 */
@Composable
fun PAKARNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val kurangiGerak = LocalKurangiGerak.current
    val keLogin = { navController.bukaBersih(Route.Login.pola) }
    val entri by navController.currentBackStackEntryAsState()
    val tabAktif = TabPasien.indexOfFirst { it.pola == entri?.destination?.route }
    val bukaTab = { route: Route ->
        navController.navigate(route.pola) {
            popUpTo(Route.Home.pola) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val bukaModul = { id: Int -> navController.navigate(Route.MaterialDetail.buka(id)) }
    val bukaGantiSandi = { navController.navigate(Route.ChangePassword.pola) { launchSingleTop = true } }
    val rute = entri?.destination?.route

    Box(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalRuangBawah provides if (tabAktif >= 0) TinggiNavigasiBawah else 0.dp) {
            NavHost(
                navController = navController,
                startDestination = Route.Splash.pola,
                enterTransition = {
                    when {
                        kurangiGerak -> EnterTransition.None
                        initialState.adalahTab() && targetState.adalahTab() -> TransisiLayar.pudarMasuk
                        else -> TransisiLayar.masuk
                    }
                },
                exitTransition = {
                    when {
                        kurangiGerak -> ExitTransition.None
                        initialState.adalahTab() && targetState.adalahTab() -> TransisiLayar.pudarKeluar
                        else -> TransisiLayar.keluar
                    }
                },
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
                // Tidak terjangkau dari Login (keputusan pemilik: disembunyikan). Disimpan bila nanti
                // SMTP dan halaman atur-ulang sandi disiapkan (flaky.md butir 22).
                composable(Route.ForgotPassword.pola) {
                    ForgotPasswordScreen(onKembali = { if (!navController.popBackStack()) keLogin() })
                }

                composable(Route.Guide.pola) {
                    GuideScreen(onSelesai = { navController.bukaBersih(Route.Home.pola) })
                }
                composable(Route.Home.pola) {
                    HomeScreen(onBukaModul = bukaModul, onDaftarMateri = { bukaTab(Route.MaterialList) })
                }
                composable(Route.MaterialList.pola) {
                    MaterialListScreen(onBukaModul = bukaModul)
                }
                composable(
                    route = Route.MaterialDetail.pola,
                    arguments = listOf(navArgument(Route.ARG_MODUL) { type = NavType.IntType }),
                ) { e ->
                    MaterialDetailScreen(
                        modulId = e.arguments?.getInt(Route.ARG_MODUL) ?: 1,
                        onKembali = { navController.popBackStack() },
                        onBukaModul = { id ->
                            navController.navigate(Route.MaterialDetail.buka(id)) {
                                popUpTo(Route.MaterialDetail.pola) { inclusive = true }
                            }
                        },
                        onKeKuis = { bukaTab(Route.Quiz) },
                    )
                }
                composable(Route.Quiz.pola) {
                    QuizScreen(
                        onSelesai = { navController.navigate(Route.QuizResult.pola) { launchSingleTop = true } },
                        onRiwayat = { navController.navigate(Route.QuizHistory.pola) { launchSingleTop = true } },
                        onTinggalkan = { navController.popBackStack() },
                    )
                }
                composable(Route.QuizResult.pola) {
                    QuizResultScreen(
                        onKembali = { navController.popBackStack() },
                        onRiwayat = {
                            navController.navigate(Route.QuizHistory.pola) {
                                popUpTo(Route.QuizResult.pola) { inclusive = true }
                            }
                        },
                        onBeranda = { bukaTab(Route.Home) },
                    )
                }
                composable(Route.QuizHistory.pola) {
                    QuizHistoryScreen(
                        onKembali = { navController.popBackStack() },
                        onKerjakan = { bukaTab(Route.Quiz) },
                    )
                }
                composable(Route.Profile.pola) {
                    ProfileScreen(
                        onProgress = { navController.navigate(Route.Progress.pola) { launchSingleTop = true } },
                        onRiwayat = { navController.navigate(Route.QuizHistory.pola) { launchSingleTop = true } },
                        onTentang = { navController.navigate(Route.About.pola) { launchSingleTop = true } },
                        onSumber = { navController.navigate(Route.Sources.pola) { launchSingleTop = true } },
                        onUbahNama = { navController.navigate(Route.EditName.pola) { launchSingleTop = true } },
                        onGantiSandi = bukaGantiSandi,
                        onKeluar = keLogin,
                    )
                }
                composable(Route.EditName.pola) { UbahNamaScreen(onKembali = { navController.popBackStack() }) }
                composable(Route.ChangePassword.pola) { GantiSandiScreen(onKembali = { navController.popBackStack() }) }
                composable(Route.Progress.pola) { ProgressScreen(onKembali = { navController.popBackStack() }) }
                composable(Route.About.pola) { AboutScreen(onKembali = { navController.popBackStack() }) }
                composable(Route.Sources.pola) { SourcesScreen(onKembali = { navController.popBackStack() }) }
                composable(Route.AdminDashboard.pola) {
                    AdminDashboardScreen(
                        onBukaPasien = { id -> navController.navigate(Route.AdminPatientDetail.buka(id)) },
                        onGantiSandi = bukaGantiSandi,
                        onKeluar = keLogin,
                    )
                }

                composable(
                    route = Route.AdminPatientDetail.pola,
                    arguments = listOf(navArgument(Route.ARG_PASIEN) { type = NavType.StringType }),
                ) { e ->
                    AdminPatientDetailScreen(
                        pasienId = e.arguments?.getString(Route.ARG_PASIEN).orEmpty(),
                        onKembali = { navController.popBackStack() },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = tabAktif >= 0,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = if (kurangiGerak) EnterTransition.None else slideInVertically(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) { it } + fadeIn(),
            exit = if (kurangiGerak) ExitTransition.None else slideOutVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMempercepat)) { it } + fadeOut(),
        ) {
            PAKARBottomBar(
                modifier = Modifier.widthIn(max = LebarMaksIsi),
                item = ItemTab,
                terpilih = tabAktif.coerceAtLeast(0),
                onPilih = { bukaTab(TabPasien[it]) },
            )
        }

        // Didaftarkan setelah NavHost agar didahulukan; hanya aktif di layar utama.
        TekanLagiUntukKeluar(
            aktif = rute == Route.Home.pola || rute == Route.AdminDashboard.pola,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (tabAktif >= 0) TinggiNavigasiBawah else 24.dp),
        )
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

    /** Pindah antar-tab: pudar-silang tanpa geser. */
    val pudarMasuk: EnterTransition = fadeIn(tween(PAKARMotion.SEDANG, delayMillis = 90, easing = PAKARMotion.Standar))
    val pudarKeluar: ExitTransition = fadeOut(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMempercepat))

    val keluarKembali: ExitTransition =
        slideOutHorizontally(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat)) {
            (it * GESER_MASUK).toInt()
        } + fadeOut(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMempercepat))
}
