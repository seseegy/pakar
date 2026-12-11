package id.ac.umpku.pakar.feature.home

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.AuthException
import id.ac.umpku.pakar.data.remote.AuthSession
import id.ac.umpku.pakar.data.remote.ProgressRepository
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.QuizRepository
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.materials.MaterialDetailScreen
import id.ac.umpku.pakar.feature.materials.MaterialsHubScreen
import id.ac.umpku.pakar.feature.materials.ModuleOverviewScreen
import id.ac.umpku.pakar.feature.quiz.QuizAnswerSheetScreen
import id.ac.umpku.pakar.feature.quiz.QuizHistoryScreen
import id.ac.umpku.pakar.feature.quiz.QuizResultScreen
import id.ac.umpku.pakar.feature.quiz.QuizScreen
import id.ac.umpku.pakar.feature.quiz.formatScorePercent
import kotlinx.coroutines.launch

private enum class Tab { HOME, MATERIALS, PROGRESS, PROFILE }

private sealed interface Route {
    data object Root : Route
    data class Overview(val moduleId: Int) : Route
    data class Detail(val optionId: String) : Route
    data object Quiz : Route
    data class QuizResult(val attemptId: String) : Route
    data class QuizAnswers(val attemptId: String, val fromHistory: Boolean) : Route
    data object QuizHistory : Route
}

/**
 * Kerangka utama setelah masuk (Fase 3): tab Beranda/Materi/Progress/Profil,
 * progress dimuat dari Supabase. Progress rinci dan profil lengkap Fase 5.
 */
@Composable
fun MainShell(
    session: AuthSession,
    profile: UserProfile,
    onLogout: () -> Unit,
) {
    val repository = remember { ProgressRepository() }
    val quizRepository = remember { QuizRepository() }
    val scope = rememberCoroutineScope()
    var completed by remember { mutableStateOf<Set<String>?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var route by remember { mutableStateOf<Route>(Route.Root) }
    var saving by remember { mutableStateOf(false) }
    var detailError by remember { mutableStateOf<String?>(null) }
    var finishedModuleTitle by remember { mutableStateOf<String?>(null) }
    var confirmLogout by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }
    var quizAttempts by remember { mutableStateOf<List<QuizAttempt>?>(null) }
    var quizSubmitting by remember { mutableStateOf(false) }
    var quizError by remember { mutableStateOf<String?>(null) }
    var quizSession by remember { mutableStateOf(0) }

    LaunchedEffect(session.userId, reloadKey) {
        loadError = null
        try {
            completed = repository.fetchProgress(session)
                .filter { it.completed }
                .map { it.optionId }
                .toSet()
            quizAttempts = quizRepository.fetchAttempts(session)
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
        val current = completed ?: return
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
                repository.markCompleted(session, module.id, section.optionId)
                val updated = current + optionId
                completed = updated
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
        route = Route.Quiz
    }

    fun submitQuiz(answers: List<Boolean>) {
        quizSubmitting = true
        quizError = null
        scope.launch {
            try {
                val attempt = quizRepository.submit(session, answers)
                quizAttempts = (quizAttempts.orEmpty() + attempt)
                route = Route.QuizResult(attempt.id)
            } catch (e: AuthException) {
                quizError = e.friendlyMessage
            } finally {
                quizSubmitting = false
            }
        }
    }

    val content: @Composable () -> Unit = {
        when {
            loadError != null && completed == null -> Column(
                modifier = Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    stringResource(R.string.progress_error_title),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    loadError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { reloadKey++ },
                    modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(99.dp),
                ) { Text(stringResource(R.string.retry)) }
            }
            completed == null || quizAttempts == null ->
                LoadingScreen(stringResource(R.string.progress_loading))
            else -> {
                val done = completed.orEmpty()
                val attempts = quizAttempts.orEmpty()
                when (val current = route) {
                    Route.Root -> when (tab) {
                        Tab.HOME -> HomeScreen(
                            profile = profile,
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
                        Tab.PROGRESS -> ProgressSummaryScreen(
                            completed = done,
                            quizAttempts = attempts,
                            onOpenQuizHistory = { route = Route.QuizHistory },
                        )
                        Tab.PROFILE -> ProfileSummaryScreen(
                            profile = profile,
                            email = session.email,
                            onLogout = { confirmLogout = true },
                        )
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
                                participantName = profile.fullName,
                                isFirstAttempt = attempts.firstOrNull()?.id ==
                                    attempt.id,
                                onShowAnswers = {
                                    route = Route.QuizAnswers(attempt.id, false)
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
                            val back: () -> Unit = {
                                route = if (current.fromHistory) {
                                    Route.QuizHistory
                                } else {
                                    Route.QuizResult(attempt.id)
                                }
                            }
                            BackHandler { back() }
                            QuizAnswerSheetScreen(attempt = attempt, onBack = back)
                        }
                    }
                    Route.QuizHistory -> {
                        BackHandler { route = Route.Root }
                        QuizHistoryScreen(
                            attempts = attempts,
                            onBack = { route = Route.Root },
                            onStart = { startQuiz() },
                            onOpen = {
                                route = Route.QuizAnswers(it.id, true)
                            },
                        )
                    }
                }
            }
        }
    }

    val tabs = listOf(
        Tab.HOME to R.string.tab_home,
        Tab.MATERIALS to R.string.tab_materials,
        Tab.PROGRESS to R.string.tab_progress,
        Tab.PROFILE to R.string.tab_profile,
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth >= 840.dp) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail {
                    tabs.forEach { (item, labelRes) ->
                        NavigationRailItem(
                            selected = tab == item && route == Route.Root,
                            onClick = { tab = item; route = Route.Root },
                            icon = { Text(stringResource(labelRes).take(1)) },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) { content() }
            }
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        tabs.forEach { (item, labelRes) ->
                            NavigationBarItem(
                                selected = tab == item && route == Route.Root,
                                onClick = { tab = item; route = Route.Root },
                                icon = { Text(stringResource(labelRes).take(1)) },
                                label = { Text(stringResource(labelRes)) },
                            )
                        }
                    }
                },
            ) { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding)) { content() }
            }
        }
    }

    if (finishedModuleTitle != null) {
        AlertDialog(
            onDismissRequest = { finishedModuleTitle = null },
            title = { Text(stringResource(R.string.module_finished_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.module_finished_body, finishedModuleTitle.orEmpty(),
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = { finishedModuleTitle = null }) {
                    Text(stringResource(R.string.module_finished_ok))
                }
            },
        )
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text(stringResource(R.string.auth_logout_title)) },
            text = { Text(stringResource(R.string.auth_logout_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    onLogout()
                }) { Text(stringResource(R.string.auth_logout)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun ProgressSummaryScreen(
    completed: Set<String>,
    quizAttempts: List<QuizAttempt>,
    onOpenQuizHistory: () -> Unit,
) {
    val total = PakarContent.totalSections
    val done = PakarContent.modules.sumOf { module ->
        module.sections.count { it.optionId in completed }
    }
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Text(
                stringResource(R.string.tab_progress),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "${if (total == 0) 0 else done * 100 / total}%",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { if (total == 0) 0f else done.toFloat() / total },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.home_progress_sections, done, total),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            PakarContent.modules.forEach { module ->
                val moduleDone = module.sections.count { it.optionId in completed }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(module.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = {
                                moduleDone.toFloat() / module.sections.size
                            },
                            modifier = Modifier.fillMaxWidth().height(8.dp)
                                .clip(RoundedCornerShape(99.dp)),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(
                                R.string.home_module_sections,
                                moduleDone, module.sections.size,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            QuizProgressCard(quizAttempts, onOpenQuizHistory)
        }
    }
}

@Composable
private fun QuizProgressCard(
    quizAttempts: List<QuizAttempt>,
    onOpenQuizHistory: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.quiz_progress_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (quizAttempts.isEmpty()) {
                    stringResource(R.string.quiz_progress_not_done)
                } else {
                    stringResource(
                        R.string.quiz_progress_done,
                        formatScorePercent(quizAttempts.first().scorePercent),
                        quizAttempts.first().category,
                        quizAttempts.size,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenQuizHistory,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) { Text(stringResource(R.string.quiz_open_history)) }
        }
    }
}

@Composable
private fun ProfileSummaryScreen(
    profile: UserProfile,
    email: String,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Text(
                stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(profile.fullName, style = MaterialTheme.typography.titleLarge)
                    if (email.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.profile_email, email),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) { Text(stringResource(R.string.auth_logout)) }
        }
    }
}
