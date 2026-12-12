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
import androidx.compose.runtime.LaunchedEffect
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
import id.snr.pakar.ui.components.TransisiLayar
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
import id.snr.pakar.ui.screens.quiz.QuizAnswersScreen
import id.snr.pakar.ui.screens.quiz.QuizHistoryScreen
import id.snr.pakar.ui.screens.quiz.QuizResultScreen
import id.snr.pakar.ui.screens.quiz.QuizScreen
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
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
import id.snr.pakar.domain.TautanAuth
import id.snr.pakar.ui.screens.auth.ForgotPasswordScreen
import id.snr.pakar.ui.screens.auth.KataSandiBaruScreen
import id.snr.pakar.ui.screens.auth.LoginScreen
import id.snr.pakar.ui.screens.auth.PersetujuanGoogleScreen
import id.snr.pakar.ui.screens.auth.RegisterScreen
import id.snr.pakar.ui.screens.auth.SplashScreen
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.screens.learn.MaterialSectionScreen

/** Tab navigasi bawah pasien (plan.md 4.5): Beranda, Materi, Kuis, Profil. */
internal val TabPasien = listOf(Route.Home, Route.MaterialList, Route.Quiz, Route.Profile)

private val ItemTab = listOf(
    ItemNavigasi("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
    ItemNavigasi("Materi", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Rounded.MenuBook),
    ItemNavigasi("Kuis", Icons.Outlined.Quiz, Icons.Rounded.Quiz),
    ItemNavigasi("Profil", Icons.Outlined.Person, Icons.Rounded.Person),
)

/**
 * Arah perpindahan antar-tab: true bila tab tujuan di kanan tab asal (layar bergeser ke
 * kiri), false bila di kiri; null bila salah satunya bukan tab.
 */
internal fun arahTab(ruteAsal: String?, ruteTujuan: String?): Boolean? {
    val a = TabPasien.indexOfFirst { it.pola == ruteAsal }
    val t = TabPasien.indexOfFirst { it.pola == ruteTujuan }
    return if (a < 0 || t < 0 || a == t) null else t > a
}

private fun arahTab(asal: NavBackStackEntry, tujuan: NavBackStackEntry): Boolean? =
    arahTab(asal.destination.route, tujuan.destination.route)

/**
 * Navigasi PAKAR. Splash memeriksa sesi lalu mengarahkan (plan.md 4.5): belum masuk →
 * Login; admin → Dashboard admin; pasien → Panduan (sekali) atau Beranda. Pasien punya
 * navigasi bawah melayang; perpindahan antar-tab memakai pudar-silang tanpa geser.
 */
@Composable
fun PAKARNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    tautanAuth: TautanAuth = TautanAuth.Bukan,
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
    // Tautan reset kata sandi dari email membuka layar kata sandi baru (revisi R4),
    // juga bila aplikasi sedang terbuka. Rotasi tidak mengulang navigasi karena
    // layar tujuan sudah aktif.
    LaunchedEffect(tautanAuth) {
        if (tautanAuth != TautanAuth.Bukan && navController.currentDestination?.route != Route.NewPassword.pola) {
            navController.bukaBersih(Route.NewPassword.pola)
        }
    }

    Box(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalRuangBawah provides if (tabAktif >= 0) TinggiNavigasiBawah else 0.dp) {
            NavHost(
                navController = navController,
                startDestination = if (tautanAuth == TautanAuth.Bukan) Route.Splash.pola else Route.NewPassword.pola,
                enterTransition = {
                    val arah = arahTab(initialState, targetState)
                    when {
                        kurangiGerak -> EnterTransition.None
                        arah != null -> TransisiLayar.tabMasuk(arah)
                        else -> TransisiLayar.masuk
                    }
                },
                exitTransition = {
                    val arah = arahTab(initialState, targetState)
                    when {
                        kurangiGerak -> ExitTransition.None
                        arah != null -> TransisiLayar.tabKeluar(arah)
                        else -> TransisiLayar.keluar
                    }
                },
                popEnterTransition = {
                    val arah = arahTab(initialState, targetState)
                    when {
                        kurangiGerak -> EnterTransition.None
                        arah != null -> TransisiLayar.tabMasuk(arah)
                        else -> TransisiLayar.masukKembali
                    }
                },
                popExitTransition = {
                    val arah = arahTab(initialState, targetState)
                    when {
                        kurangiGerak -> ExitTransition.None
                        arah != null -> TransisiLayar.tabKeluar(arah)
                        else -> TransisiLayar.keluarKembali
                    }
                },
            ) {
                composable(Route.Splash.pola) {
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
                // Pasien Google baru: persetujuan dulu, baru profil dibuat (revisi R4).
                composable(Route.Consent.pola) {
                    PersetujuanGoogleScreen(
                        onBerhasil = { navController.bukaBersih(it.pola) },
                        onKeluar = keLogin,
                    )
                }
                // Terjangkau dari Login sejak revisi R4; tautan email membuka
                // aplikasi lewat deep link pakar://reset-password.
                composable(Route.ForgotPassword.pola) {
                    ForgotPasswordScreen(onKembali = { if (!navController.popBackStack()) keLogin() })
                }
                composable(Route.NewPassword.pola) {
                    KataSandiBaruScreen(
                        accessToken = (tautanAuth as? TautanAuth.Pemulihan)?.accessToken,
                        onKeMasuk = keLogin,
                        onLupaSandi = { navController.bukaBersih(Route.ForgotPassword.pola) },
                    )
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
                        onBukaBagian = { modulId, bagianId ->
                            navController.navigate(Route.MaterialSection.buka(modulId, bagianId))
                        },
                    )
                }
                composable(
                    route = Route.MaterialSection.pola,
                    arguments = listOf(
                        navArgument(Route.ARG_MODUL) { type = NavType.IntType },
                        navArgument(Route.ARG_BAGIAN) { type = NavType.StringType },
                    ),
                ) { e ->
                    MaterialSectionScreen(
                        modulId = e.arguments?.getInt(Route.ARG_MODUL) ?: 1,
                        bagianId = e.arguments?.getString(Route.ARG_BAGIAN).orEmpty(),
                        onKembali = { navController.popBackStack() },
                        onBukaBagian = { modulId, bagianId ->
                            // Next-next: bagian baru menggantikan bagian kini di
                            // tumpukan, jadi Kembali sistem selalu ke overview.
                            navController.navigate(Route.MaterialSection.buka(modulId, bagianId)) {
                                popUpTo(Route.MaterialSection.pola) { inclusive = true }
                            }
                        },
                        onBukaModul = { id ->
                            navController.navigate(Route.MaterialDetail.buka(id)) {
                                popUpTo(Route.MaterialDetail.pola) { inclusive = true }
                            }
                        },
                        onKeKuis = { bukaTab(Route.Quiz) },
                        onKeDaftarMateri = {
                            navController.popBackStack(Route.MaterialList.pola, inclusive = false)
                        },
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
                        onLihatJawaban = { navController.navigate(Route.QuizAnswers.pola) { launchSingleTop = true } },
                        onUlangi = { bukaTab(Route.Quiz) },
                    )
                }
                composable(Route.QuizAnswers.pola) {
                    QuizAnswersScreen(
                        onKembali = { navController.popBackStack() },
                        onRiwayat = {
                            navController.navigate(Route.QuizHistory.pola) {
                                popUpTo(Route.QuizResult.pola) { inclusive = true }
                            }
                        },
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
            // Tanpa pudar: navigasi yang setengah transparan di atas layar yang bergeser
            // terlihat seperti berkedip. Cukup turun/naik dengan kecepatan geser layar.
            enter = if (kurangiGerak) EnterTransition.None else slideInVertically(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) { it },
            exit = if (kurangiGerak) ExitTransition.None else slideOutVertically(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) { it },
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
