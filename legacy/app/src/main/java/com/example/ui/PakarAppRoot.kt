package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.InsertChart
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.content.PakarContent
import com.example.data.repository.PakarRepository
import com.example.data.repository.UserProfile
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningHistoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MaterialDetailScreen
import com.example.ui.screens.MaterialsHubScreen
import com.example.ui.screens.ModuleOverviewScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReferencesScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.PinkBackground
import com.example.ui.theme.PinkPastel
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkPrimaryDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.SessionGateState
import com.example.ui.viewmodel.UserSessionViewModel

private object PakarRoutes {
    const val HOME = "home"
    const val MATERIALS = "materials"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val MODULE_OVERVIEW = "module_overview/{moduleId}"
    const val MATERIAL_DETAIL = "material_detail/{moduleId}/{optionId}"
    const val QUIZ = "quiz"
    const val QUIZ_RESULT = "quiz_result"
    const val HISTORY = "history"
    const val GUIDE_REVIEW = "guide_review"
    const val ABOUT = "about"
    const val REFERENCES = "references"

    fun moduleOverview(moduleId: Int) = "module_overview/$moduleId"
    fun materialDetail(moduleId: Int, optionId: String) = "material_detail/$moduleId/$optionId"
}

private enum class AuthStage {
    SPLASH,
    LOGIN,
    REGISTER
}

private data class TopTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topTabs = listOf(
    TopTabItem(PakarRoutes.HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopTabItem(PakarRoutes.MATERIALS, "Materi", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_materials"),
    TopTabItem(PakarRoutes.PROGRESS, "Progress", Icons.Rounded.InsertChart, Icons.Outlined.InsertChart, "nav_progress"),
    TopTabItem(PakarRoutes.PROFILE, "Profil", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun PakarAppRoot() {
    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AuthViewModel(PakarRepository(app))
            }
        }
    )

    val gateState by authViewModel.sessionGateState.collectAsStateWithLifecycle()
    val authFeedback by authViewModel.authFeedback.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Crossfade(targetState = gateState, label = "pakar_gate_transition") { state ->
        when (state) {
            is SessionGateState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PinkBackground),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PinkPrimary)
                }
            }

            is SessionGateState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PinkBackground)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                        Button(
                            onClick = { authViewModel.signOut(credentialManager) },
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text("Kembali ke Login")
                        }
                    }
                }
            }

            is SessionGateState.Unauthenticated -> {
                UnauthenticatedFlow(
                    authViewModel = authViewModel,
                    feedback = authFeedback
                )
            }

            is SessionGateState.Authenticated -> {
                val user = state.session.user
                if (user != null) {
                    key(user.userId) {
                        AuthenticatedFlow(
                            user = user,
                            guidePendingForSession = state.session.guidePendingForSession,
                            onLogout = { authViewModel.signOut(credentialManager) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnauthenticatedFlow(
    authViewModel: AuthViewModel,
    feedback: com.example.ui.viewmodel.AuthFormFeedback
) {
    var stage by rememberSaveable { mutableStateOf(AuthStage.SPLASH) }

    when (stage) {
        AuthStage.SPLASH -> {
            SplashScreen(
                onStartClick = {
                    authViewModel.clearFeedback()
                    stage = AuthStage.LOGIN
                }
            )
        }

        AuthStage.LOGIN -> {
            BackHandler { stage = AuthStage.SPLASH }
            LoginScreen(
                feedback = feedback,
                onClearFeedback = authViewModel::clearFeedback,
                onLoginSubmit = authViewModel::loginLocal,
                onResetPassword = authViewModel::resetLocalPassword,
                onGoogleSignInSuccess = authViewModel::onGoogleFirebaseSignedIn,
                onGoogleSignInError = authViewModel::setAuthError,
                onNavigateToRegister = {
                    authViewModel.clearFeedback()
                    stage = AuthStage.REGISTER
                }
            )
        }

        AuthStage.REGISTER -> {
            BackHandler {
                authViewModel.clearFeedback()
                stage = AuthStage.LOGIN
            }
            RegisterScreen(
                feedback = feedback,
                onClearFeedback = authViewModel::clearFeedback,
                onRegisterSubmit = authViewModel::registerLocal,
                onGoogleSignInSuccess = authViewModel::onGoogleFirebaseSignedIn,
                onGoogleSignInError = authViewModel::setAuthError,
                onNavigateToLogin = {
                    authViewModel.clearFeedback()
                    stage = AuthStage.LOGIN
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedFlow(
    user: UserProfile,
    guidePendingForSession: Boolean,
    onLogout: () -> Unit
) {
    val userViewModel: UserSessionViewModel = viewModel(
        key = user.userId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                UserSessionViewModel(PakarRepository(app), user)
            }
        }
    )

    val progressUi by userViewModel.progressState.collectAsStateWithLifecycle()
    val attemptsUi by userViewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val quizState by userViewModel.quizState.collectAsStateWithLifecycle()
    val pdfState by userViewModel.pdfState.collectAsStateWithLifecycle()
    val completedModuleTitle by userViewModel.moduleCompletedDialogTitle.collectAsStateWithLifecycle()
    val toastMessage by userViewModel.toastMessage.collectAsStateWithLifecycle()

    if (guidePendingForSession) {
        GuideScreen(
            onStartLearningClick = { userViewModel.completeGuide() }
        )
        return
    }

    val progressMap = (progressUi as? DataUiState.Success)?.data ?: emptyMap()
    val quizAttempts = (attemptsUi as? DataUiState.Success)?.data ?: emptyList()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: PakarRoutes.HOME

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            userViewModel.clearToastMessage()
        }
    }

    val errorBanner = (progressUi as? DataUiState.Error)?.message
        ?: (attemptsUi as? DataUiState.Error)?.message
    LaunchedEffect(errorBanner) {
        if (errorBanner != null) {
            snackbarHostState.showSnackbar(errorBanner)
        }
    }

    val showTopLevelNavigation = currentRoute in topTabs.map { it.route }
    val context = LocalContext.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = PinkBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNavigation && !isWideScreen) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 6.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(PakarRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PinkPrimary,
                                    selectedTextColor = PinkPrimaryDark,
                                    indicatorColor = PinkPastel,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNavigation && isWideScreen) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(PakarRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PinkPrimary,
                                    selectedTextColor = PinkPrimaryDark,
                                    indicatorColor = PinkPastel,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                val topContentModifier = if (showTopLevelNavigation) {
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .statusBarsPadding()
                } else {
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                }

                Box(modifier = topContentModifier) {
                    NavHost(
                        navController = navController,
                        startDestination = PakarRoutes.HOME
                    ) {
                        composable(PakarRoutes.HOME) {
                            HomeScreen(
                                user = user,
                                progressMap = progressMap,
                                quizAttempts = quizAttempts,
                                onStartLearningClick = {
                                    val completedIds = progressMap.filterValues { it.completed }.keys
                                    val nextModule = PakarContent.modules.firstOrNull { m ->
                                        m.options.any { it.id !in completedIds }
                                    } ?: PakarContent.modules.first()
                                    navController.navigate(PakarRoutes.moduleOverview(nextModule.id))
                                },
                                onModuleClick = { moduleId ->
                                    navController.navigate(PakarRoutes.moduleOverview(moduleId))
                                },
                                onQuizClick = {
                                    userViewModel.startFreshQuiz()
                                    navController.navigate(PakarRoutes.QUIZ)
                                }
                            )
                        }

                        composable(PakarRoutes.MATERIALS) {
                            MaterialsHubScreen(
                                progressMap = progressMap,
                                onModuleClick = { moduleId ->
                                    navController.navigate(PakarRoutes.moduleOverview(moduleId))
                                }
                            )
                        }

                        composable(PakarRoutes.PROGRESS) {
                            ProgressScreen(
                                progressMap = progressMap,
                                quizAttempts = quizAttempts,
                                onOpenHistory = {
                                    userViewModel.clearPdfState()
                                    navController.navigate(PakarRoutes.HISTORY)
                                },
                                onOpenModule = { moduleId ->
                                    navController.navigate(PakarRoutes.moduleOverview(moduleId))
                                },
                                onOpenQuiz = {
                                    userViewModel.startFreshQuiz()
                                    navController.navigate(PakarRoutes.QUIZ)
                                }
                            )
                        }

                        composable(PakarRoutes.PROFILE) {
                            ProfileScreen(
                                user = user,
                                onUpdateFullName = userViewModel::updateFullName,
                                onOpenHistory = {
                                    userViewModel.clearPdfState()
                                    navController.navigate(PakarRoutes.HISTORY)
                                },
                                onOpenGuide = {
                                    navController.navigate(PakarRoutes.GUIDE_REVIEW)
                                },
                                onOpenAbout = {
                                    navController.navigate(PakarRoutes.ABOUT)
                                },
                                onOpenReferences = {
                                    navController.navigate(PakarRoutes.REFERENCES)
                                },
                                onLogout = onLogout
                            )
                        }

                        composable(
                            route = PakarRoutes.MODULE_OVERVIEW,
                            arguments = listOf(navArgument("moduleId") { type = NavType.IntType })
                        ) { entry ->
                            val moduleId = entry.arguments?.getInt("moduleId") ?: 1
                            ModuleOverviewScreen(
                                moduleId = moduleId,
                                progressMap = progressMap,
                                onBackClick = { navController.popBackStack() },
                                onOpenOption = { optionId ->
                                    navController.navigate(PakarRoutes.materialDetail(moduleId, optionId))
                                }
                            )
                        }

                        composable(
                            route = PakarRoutes.MATERIAL_DETAIL,
                            arguments = listOf(
                                navArgument("moduleId") { type = NavType.IntType },
                                navArgument("optionId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val moduleId = entry.arguments?.getInt("moduleId") ?: 1
                            val optionId = entry.arguments?.getString("optionId") ?: "m1_p1"
                            MaterialDetailScreen(
                                moduleId = moduleId,
                                optionId = optionId,
                                progressMap = progressMap,
                                completedDialogTitle = completedModuleTitle,
                                onDismissCompletedDialog = {
                                    userViewModel.dismissModuleCompletedDialog()
                                    navController.popBackStack()
                                },
                                onBackClick = { navController.popBackStack() },
                                onSelectOtherOption = { targetOptionId ->
                                    navController.navigate(PakarRoutes.materialDetail(moduleId, targetOptionId)) {
                                        popUpTo(PakarRoutes.moduleOverview(moduleId)) { inclusive = false }
                                    }
                                },
                                onCompleteAndContinue = { _ ->
                                    userViewModel.markOptionReadAndAdvance(
                                        moduleId = moduleId,
                                        optionId = optionId,
                                        onAdvanceToNextOption = { nextOptionId ->
                                            if (nextOptionId != null) {
                                                navController.navigate(PakarRoutes.materialDetail(moduleId, nextOptionId)) {
                                                    popUpTo(PakarRoutes.moduleOverview(moduleId)) { inclusive = false }
                                                }
                                            }
                                        }
                                    )
                                }
                            )
                        }

                        composable(PakarRoutes.QUIZ) {
                            QuizScreen(
                                quizState = quizState,
                                onSelectAnswer = userViewModel::selectQuizAnswer,
                                onJumpToQuestion = userViewModel::goToQuizQuestion,
                                onSubmitQuiz = {
                                    userViewModel.submitQuiz {
                                        navController.navigate(PakarRoutes.QUIZ_RESULT) {
                                            popUpTo(PakarRoutes.QUIZ) { inclusive = true }
                                        }
                                    }
                                },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(PakarRoutes.QUIZ_RESULT) {
                            val activeAttempt = quizState.activeResult ?: quizAttempts.firstOrNull()
                            if (activeAttempt != null) {
                                QuizResultScreen(
                                    attempt = activeAttempt,
                                    pdfState = pdfState,
                                    onDownloadPdfClick = { userViewModel.exportPdf(context, activeAttempt) },
                                    onClearPdfState = userViewModel::clearPdfState,
                                    onRetakeQuizClick = {
                                        userViewModel.startFreshQuiz()
                                        navController.navigate(PakarRoutes.QUIZ) {
                                            popUpTo(PakarRoutes.QUIZ_RESULT) { inclusive = true }
                                        }
                                    },
                                    onBackToHomeClick = {
                                        navController.navigate(PakarRoutes.HOME) {
                                            popUpTo(PakarRoutes.HOME) { inclusive = true }
                                        }
                                    }
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = PinkPrimary)
                                }
                            }
                        }

                        composable(PakarRoutes.HISTORY) {
                            LearningHistoryScreen(
                                progressMap = progressMap,
                                quizAttempts = quizAttempts,
                                pdfState = pdfState,
                                onRedownloadPdf = { attempt -> userViewModel.exportPdf(context, attempt) },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(PakarRoutes.GUIDE_REVIEW) {
                            GuideScreen(
                                showBackButton = true,
                                onBackClick = { navController.popBackStack() },
                                onStartLearningClick = {
                                    navController.navigate(PakarRoutes.HOME) {
                                        popUpTo(PakarRoutes.HOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(PakarRoutes.ABOUT) {
                            AboutScreen(
                                onOpenReferences = { navController.navigate(PakarRoutes.REFERENCES) },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(PakarRoutes.REFERENCES) {
                            ReferencesScreen(
                                onBackClick = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
