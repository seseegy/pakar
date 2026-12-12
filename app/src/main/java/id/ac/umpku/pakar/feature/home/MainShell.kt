package id.ac.umpku.pakar.feature.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarBottomBar
import id.ac.umpku.pakar.core.designsystem.PakarDialog
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarMotion
import id.ac.umpku.pakar.core.designsystem.PakarNavItem
import id.ac.umpku.pakar.core.designsystem.PakarNavRail
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.rememberReducedMotion
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.AppConfig
import id.ac.umpku.pakar.data.remote.AppConfigRepository
import id.ac.umpku.pakar.data.remote.AuthException
import id.ac.umpku.pakar.data.remote.needsAppUpdate
import id.ac.umpku.pakar.data.remote.AuthSession
import id.ac.umpku.pakar.data.remote.ProfileRepository
import id.ac.umpku.pakar.data.remote.ProgressRepository
import id.ac.umpku.pakar.data.remote.SectionProgress
import id.ac.umpku.pakar.data.remote.SupabaseAuthRepository
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.QuizRepository
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.auth.GuideScreen
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.profile.AboutScreen
import id.ac.umpku.pakar.feature.profile.HelpScreen
import id.ac.umpku.pakar.feature.profile.ProfileScreen
import id.ac.umpku.pakar.feature.profile.SourcesScreen
import id.ac.umpku.pakar.feature.progress.HistoryScreen
import id.ac.umpku.pakar.feature.progress.ProgressScreen
import id.ac.umpku.pakar.feature.materials.MaterialDetailScreen
import id.ac.umpku.pakar.feature.materials.MaterialsHubScreen
import id.ac.umpku.pakar.feature.materials.ModuleOverviewScreen
import id.ac.umpku.pakar.feature.quiz.QuizAnswerSheetScreen
import id.ac.umpku.pakar.feature.quiz.QuizHistoryScreen
import id.ac.umpku.pakar.feature.quiz.QuizResultScreen
import id.ac.umpku.pakar.feature.quiz.QuizScreen
import java.util.UUID
import kotlinx.coroutines.launch

private enum class Tab { HOME, MATERIALS, PROGRESS, PROFILE }

private sealed interface Route {
    data object Root : Route
    data class Overview(val moduleId: Int) : Route
    data class Detail(val optionId: String) : Route
    data object Quiz : Route
    data class QuizResult(val attemptId: String) : Route
    data class QuizAnswers(val attemptId: String, val backTo: Route) : Route
    data object QuizHistory : Route
    data object History : Route
    data object GuideInfo : Route
    data object Help : Route
    data object About : Route
    data object Sources : Route
}

/** K3: rute disimpan sebagai teks agar tahan rotasi/proses mati. */
private fun Route.encode(): String = when (this) {
    Route.Root -> "root"
    is Route.Overview -> "overview:$moduleId"
    is Route.Detail -> "detail:$optionId"
    Route.Quiz -> "quiz"
    is Route.QuizResult -> "quizResult:$attemptId"
    is Route.QuizAnswers -> "quizAnswers:$attemptId|${backTo.encode()}"
    Route.QuizHistory -> "quizHistory"
    Route.History -> "history"
    Route.GuideInfo -> "guide"
    Route.Help -> "help"
    Route.About -> "about"
    Route.Sources -> "sources"
}

private fun decodeRoute(encoded: String): Route {
    val (kind, rest) = encoded.substringBefore(':') to
        encoded.substringAfter(':', "")
    return when (kind) {
        "overview" -> rest.toIntOrNull()?.let { Route.Overview(it) } ?: Route.Root
        "detail" -> if (rest.isNotEmpty()) Route.Detail(rest) else Route.Root
        "quiz" -> Route.Quiz
        "quizResult" -> if (rest.isNotEmpty()) {
            Route.QuizResult(rest)
        } else {
            Route.Root
        }
        "quizAnswers" -> {
            val attemptId = rest.substringBefore('|')
            if (attemptId.isEmpty()) {
                Route.Root
            } else {
                Route.QuizAnswers(
                    attemptId,
                    decodeRoute(rest.substringAfter('|', "root")),
                )
            }
        }
        "quizHistory" -> Route.QuizHistory
        "history" -> Route.History
        "guide" -> Route.GuideInfo
        "help" -> Route.Help
        "about" -> Route.About
        "sources" -> Route.Sources
        else -> Route.Root
    }
}

private val RouteSaver = Saver<Route, String>(
    save = { it.encode() },
    restore = { decodeRoute(it) },
)

/**
 * Kerangka utama setelah masuk: tab Beranda/Materi/Progress/Profil,
 * progress, kuis, dan profil dimuat dari Supabase (Fase 3-5).
 */
@Composable
fun MainShell(
    session: AuthSession,
    profile: UserProfile,
    onLogout: () -> Unit,
    onSessionExpired: () -> Unit = {},
) {
    val context = LocalContext.current
    val authRepository = remember { SupabaseAuthRepository(context) }
    // Token akses berumur pendek: sesi aktif bisa berganti lewat refresh
    // di tengah pemakaian tanpa mengeluarkan pasien dari aplikasi.
    var currentSession by remember(session.userId) { mutableStateOf(session) }
    val repository = remember { ProgressRepository() }
    val quizRepository = remember { QuizRepository() }
    val profileRepository = remember { ProfileRepository() }
    var currentProfile by remember(profile.id) { mutableStateOf(profile) }
    var savingName by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var nameSaved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var progressRows by remember { mutableStateOf<List<SectionProgress>?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var route by rememberSaveable(stateSaver = RouteSaver) {
        mutableStateOf<Route>(Route.Root)
    }
    var saving by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf<String?>(null) }
    var finishedModuleTitle by remember { mutableStateOf<String?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var quizAttempts by remember { mutableStateOf<List<QuizAttempt>?>(null) }
    var quizSubmitting by remember { mutableStateOf(false) }
    var quizError by remember { mutableStateOf<String?>(null) }
    var quizSession by rememberSaveable { mutableStateOf(0) }
    // P2: satu id per sesi pengerjaan, tahan proses mati agar kiriman
    // ulang sesudah koneksi putus tetap idempoten di server.
    var quizClientAttemptId by rememberSaveable {
        mutableStateOf(UUID.randomUUID().toString())
    }
    // P8: pemberitahuan versi minimum dari server, sekali per sesi.
    var appConfig by remember { mutableStateOf<AppConfig?>(null) }
    var updateDismissed by rememberSaveable { mutableStateOf(false) }
    val appConfigRepository = remember { AppConfigRepository() }
    val currentVersionCode = remember {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
                .versionCode
        }.getOrDefault(1)
    }

    /**
     * Jalankan panggilan server; bila token akses kedaluwarsa (401), tukar
     * refresh token sekali lalu ulangi panggilan yang sama. Permintaan yang
     * ditolak 401 belum diproses server, jadi pengulangan tidak menggandakan
     * data. Kegagalan jaringan tidak diulang otomatis: hasil kiriman tidak
     * diketahui, pasien yang memutuskan mencoba lagi dari layar.
     */
    suspend fun <T> withFreshSession(block: suspend (AuthSession) -> T): T =
        try {
            block(currentSession)
        } catch (e: AuthException) {
            if (!e.isSessionExpired) throw e
            val fresh = try {
                authRepository.refreshSession(currentSession)
            } catch (refreshError: AuthException) {
                if (!refreshError.isNetwork) onSessionExpired()
                throw refreshError
            }
            currentSession = fresh
            block(fresh)
        }

    LaunchedEffect(session.userId) {
        appConfig = appConfigRepository.fetch(currentSession)
    }

    LaunchedEffect(session.userId, reloadKey) {
        loadError = null
        try {
            val (rows, attempts) = withFreshSession { active ->
                repository.fetchProgress(active) to quizRepository.fetchAttempts(active)
            }
            progressRows = rows
            quizAttempts = attempts
        } catch (e: AuthException) {
            loadError = e.friendlyMessage
        }
    }

    fun openSection(optionId: String) {
        detailError = null
        route = Route.Detail(optionId)
    }

    fun completeCurrent(optionId: String) {
        val found = PakarContent.section(optionId) ?: return
        val (module, section) = found
        val current = progressRows?.filter { it.completed }
            ?.map { it.optionId }?.toSet() ?: return
        fun advance(newCompleted: Set<String>) {
            val next = module.sections.firstOrNull {
                it.optionId !in newCompleted && it.optionId != optionId
            }
            if (module.sections.all { it.optionId in newCompleted }) {
                finishedModuleTitle = module.title
                route = Route.Overview(module.id)
            } else if (next != null) {
                openSection(next.optionId)
            } else {
                route = Route.Overview(module.id)
            }
        }
        if (optionId in current) {
            advance(current)
            return
        }
        saving = true
        detailError = null
        scope.launch {
            try {
                val row = withFreshSession { active ->
                    repository.markCompleted(active, module.id, section.optionId)
                }
                progressRows = progressRows.orEmpty()
                    .filterNot { it.optionId == optionId } + row
                val updated = current + optionId
                advance(updated)
            } catch (e: AuthException) {
                detailError = e.friendlyMessage
            } finally {
                saving = false
            }
        }
    }

    fun startQuiz() {
        quizError = null
        quizSession++
        quizClientAttemptId = UUID.randomUUID().toString()
        route = Route.Quiz
    }

    fun submitQuiz(answers: List<Boolean>) {
        quizSubmitting = true
        quizError = null
        scope.launch {
            try {
                val attempt = withFreshSession { active ->
                    quizRepository.submit(active, answers, quizClientAttemptId)
                }
                // Kiriman idempoten bisa mengembalikan baris lama:
                // jangan tampilkan pengerjaan yang sama dua kali.
                quizAttempts = quizAttempts.orEmpty()
                    .filterNot { it.id == attempt.id } + attempt
                route = Route.QuizResult(attempt.id)
            } catch (e: AuthException) {
                quizError = e.friendlyMessage
            } finally {
                quizSubmitting = false
            }
        }
    }

    fun saveName(name: String) {
        savingName = true
        nameError = null
        nameSaved = false
        scope.launch {
            try {
                currentProfile = withFreshSession { active ->
                    profileRepository.updateFullName(active, name)
                }
                nameSaved = true
            } catch (e: AuthException) {
                nameError = e.friendlyMessage
            } finally {
                savingName = false
            }
        }
    }

    val content: @Composable () -> Unit = {
        when {
            loadError != null && progressRows == null -> Column(
                modifier = Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = PakarTokens.Space6, vertical = PakarTokens.Space8),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    stringResource(R.string.progress_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(PakarTokens.Space3))
                Text(
                    loadError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(PakarTokens.Space6))
                PakarPrimaryButton(
                    text = stringResource(R.string.retry),
                    onClick = { reloadKey++ },
                    icon = PakarIcons.Refresh,
                    modifier = Modifier.widthIn(max = PakarTokens.HeroContentMaxWidth),
                )
            }
            progressRows == null || quizAttempts == null ->
                LoadingScreen(stringResource(R.string.progress_loading))
            else -> {
                val rows = progressRows.orEmpty()
                val done = rows.filter { it.completed }
                    .map { it.optionId }.toSet()
                val attempts = quizAttempts.orEmpty()
                when (val current = route) {
                    Route.Root -> {
                        val reducedMotion = rememberReducedMotion()
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val forward = targetState.ordinal > initialState.ordinal
                                val direction = if (forward) 1 else -1
                                if (reducedMotion) {
                                    fadeIn(tween(PakarTokens.DurationFast)) togetherWith
                                        fadeOut(tween(PakarTokens.DurationFast))
                                } else {
                                    (fadeIn(
                                        tween(
                                            PakarTokens.DurationNormal,
                                            easing = PakarMotion.EaseOut,
                                        ),
                                    ) + slideInHorizontally(
                                        tween(
                                            PakarTokens.DurationNormal,
                                            easing = PakarMotion.EaseOut,
                                        ),
                                    ) { direction * it / 10 }) togetherWith
                                        (fadeOut(
                                            tween(
                                                PakarTokens.DurationFast,
                                                easing = PakarMotion.EaseIn,
                                            ),
                                        ) + slideOutHorizontally(
                                            tween(
                                                PakarTokens.DurationFast,
                                                easing = PakarMotion.EaseIn,
                                            ),
                                        ) { -direction * it / 12 })
                                }
                            },
                            label = "pakarTabTransition",
                        ) { activeTab ->
                        when (activeTab) {
                        Tab.HOME -> HomeScreen(
                            profile = currentProfile,
                            completed = done,
                            quizAttempts = attempts,
                            onStartLearning = {
                                val next = PakarContent.firstIncomplete(done)
                                if (next == null) {
                                    tab = Tab.MATERIALS
                                } else {
                                    openSection(next.second.optionId)
                                }
                            },
                            onOpenModule = { route = Route.Overview(it) },
                            onOpenQuiz = { startQuiz() },
                        )
                        Tab.MATERIALS -> MaterialsHubScreen(done) {
                            route = Route.Overview(it)
                        }
                        Tab.PROGRESS -> ProgressScreen(
                            rows = rows,
                            quizAttempts = attempts,
                            onOpenModule = { route = Route.Overview(it) },
                            onOpenQuiz = { startQuiz() },
                            onOpenHistory = { route = Route.History },
                        )
                        Tab.PROFILE -> ProfileScreen(
                            profile = currentProfile,
                            email = currentSession.email,
                            savingName = savingName,
                            nameError = nameError,
                            nameSaved = nameSaved,
                            onSaveName = { saveName(it) },
                            onOpenHistory = { route = Route.History },
                            onOpenGuide = { route = Route.GuideInfo },
                            onOpenHelp = { route = Route.Help },
                            onOpenAbout = { route = Route.About },
                            onOpenSources = { route = Route.Sources },
                            onLogout = { confirmLogout = true },
                        )
                        }
                        }
                    }
                    is Route.Overview -> {
                        val module = PakarContent.module(current.moduleId)
                        if (module == null) {
                            route = Route.Root
                        } else {
                            BackHandler { route = Route.Root }
                            ModuleOverviewScreen(
                                module = module,
                                completed = done,
                                onBack = { route = Route.Root },
                                onOpenSection = { openSection(it) },
                            )
                        }
                    }
                    is Route.Detail -> {
                        val found = PakarContent.section(current.optionId)
                        if (found == null) {
                            route = Route.Root
                        } else {
                            val (module, section) = found
                            BackHandler { route = Route.Overview(module.id) }
                            MaterialDetailScreen(
                                module = module,
                                section = section,
                                completed = done,
                                saving = saving,
                                errorMessage = detailError,
                                onBack = { route = Route.Overview(module.id) },
                                onOpenSection = { openSection(it) },
                                onComplete = { completeCurrent(section.optionId) },
                            )
                        }
                    }
                    Route.Quiz -> {
                        BackHandler(enabled = !quizSubmitting) {
                            route = Route.Root
                        }
                        key(quizSession) {
                            QuizScreen(
                                submitting = quizSubmitting,
                                errorMessage = quizError,
                                onExit = { route = Route.Root },
                                onSubmit = { submitQuiz(it) },
                            )
                        }
                    }
                    is Route.QuizResult -> {
                        val attempt = attempts.firstOrNull {
                            it.id == current.attemptId
                        }
                        if (attempt == null) {
                            route = Route.Root
                        } else {
                            BackHandler { route = Route.Root }
                            QuizResultScreen(
                                attempt = attempt,
                                participantName = currentProfile.fullName,
                                isFirstAttempt = attempts.firstOrNull()?.id ==
                                    attempt.id,
                                onShowAnswers = {
                                    route = Route.QuizAnswers(attempt.id, Route.QuizResult(attempt.id))
                                },
                                onRetry = { startQuiz() },
                                onHome = { tab = Tab.HOME; route = Route.Root },
                            )
                        }
                    }
                    is Route.QuizAnswers -> {
                        val attempt = attempts.firstOrNull {
                            it.id == current.attemptId
                        }
                        if (attempt == null) {
                            route = Route.Root
                        } else {
                            val back: () -> Unit = { route = current.backTo }
                            BackHandler { back() }
                            QuizAnswerSheetScreen(
                                attempt = attempt,
                                onBack = back,
                                participantName = currentProfile.fullName,
                                isFirstAttempt = attempts.firstOrNull()?.id ==
                                    attempt.id,
                            )
                        }
                    }
                    Route.QuizHistory -> {
                        BackHandler { route = Route.Root }
                        QuizHistoryScreen(
                            attempts = attempts,
                            onBack = { route = Route.Root },
                            onStart = { startQuiz() },
                            onOpen = {
                                route = Route.QuizAnswers(it.id, Route.QuizHistory)
                            },
                        )
                    }
                    Route.History -> {
                        BackHandler { route = Route.Root }
                        HistoryScreen(
                            rows = rows,
                            quizAttempts = attempts,
                            onBack = { route = Route.Root },
                            onOpenModule = { route = Route.Overview(it) },
                            onOpenAttempt = {
                                route = Route.QuizAnswers(it.id, Route.History)
                            },
                        )
                    }
                    Route.GuideInfo -> {
                        BackHandler { route = Route.Root }
                        GuideScreen(
                            loading = false,
                            errorMessage = null,
                            onStartLearning = { route = Route.Root },
                            buttonLabel = stringResource(
                                R.string.guide_back_profile,
                            ),
                            onBack = { route = Route.Root },
                        )
                    }
                    Route.Help -> {
                        BackHandler { route = Route.Root }
                        HelpScreen(onBack = { route = Route.Root })
                    }
                    Route.About -> {
                        BackHandler { route = Route.Root }
                        AboutScreen(
                            versionName = run {
                                val info = LocalContext.current.packageManager
                                    .getPackageInfo(
                                        LocalContext.current.packageName, 0,
                                    )
                                @Suppress("DEPRECATION")
                                "${info.versionName.orEmpty()} " +
                                    "(build ${info.versionCode})"
                            },
                            onBack = { route = Route.Root },
                        )
                    }
                    Route.Sources -> {
                        BackHandler { route = Route.Root }
                        SourcesScreen(onBack = { route = Route.Root })
                    }
                }
            }
        }
    }

    val tabOrder = listOf(Tab.HOME, Tab.MATERIALS, Tab.PROGRESS, Tab.PROFILE)
    val navItems = listOf(
        PakarNavItem(PakarIcons.Home, stringResource(R.string.tab_home)),
        PakarNavItem(PakarIcons.Materials, stringResource(R.string.tab_materials)),
        PakarNavItem(PakarIcons.Progress, stringResource(R.string.tab_progress)),
        PakarNavItem(PakarIcons.Profile, stringResource(R.string.tab_profile)),
    )
    val selectTab: (Int) -> Unit = { index ->
        tab = tabOrder[index]
        route = Route.Root
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth >= PakarTokens.WideBreakpoint) {
            Row(modifier = Modifier.fillMaxSize()) {
                PakarNavRail(
                    items = navItems,
                    selectedIndex = tab.ordinal,
                    onSelect = selectTab,
                    indicatorDimmed = route != Route.Root,
                )
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        } else {
            // Susunan sendiri tanpa Scaffold standar: isi mengisi sisa
            // ruang, navigasi bawah PAKAR menempel di bawah (Fase U7).
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) { content() }
                PakarBottomBar(
                    items = navItems,
                    selectedIndex = tab.ordinal,
                    onSelect = selectTab,
                    indicatorDimmed = route != Route.Root,
                )
            }
        }
    }

    if (finishedModuleTitle != null) {
        PakarDialog(
            title = stringResource(R.string.module_finished_title),
            body = stringResource(
                R.string.module_finished_body, finishedModuleTitle.orEmpty(),
            ),
            confirmText = stringResource(R.string.module_finished_ok),
            onConfirm = { finishedModuleTitle = null },
            onDismiss = { finishedModuleTitle = null },
            icon = PakarIcons.CircleCheck,
        )
    }
    if (!updateDismissed &&
        needsAppUpdate(currentVersionCode, appConfig)
    ) {
        PakarDialog(
            title = stringResource(R.string.app_update_title),
            body = appConfig?.updateMessage
                ?: stringResource(R.string.app_update_body),
            confirmText = stringResource(R.string.app_update_ok),
            onConfirm = { updateDismissed = true },
            onDismiss = { updateDismissed = true },
            icon = PakarIcons.Refresh,
        )
    }
    if (confirmLogout) {
        PakarDialog(
            title = stringResource(R.string.auth_logout_title),
            body = stringResource(R.string.auth_logout_body),
            confirmText = stringResource(R.string.auth_logout),
            onConfirm = {
                confirmLogout = false
                onLogout()
            },
            onDismiss = { confirmLogout = false },
            dismissText = stringResource(R.string.cancel),
            icon = PakarIcons.Logout,
        )
    }
}

