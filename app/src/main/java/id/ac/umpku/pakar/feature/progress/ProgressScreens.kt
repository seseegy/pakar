package id.ac.umpku.pakar.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarColors
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.data.content.MaterialModule
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.SectionProgress
import id.ac.umpku.pakar.feature.quiz.formatAttemptDate
import id.ac.umpku.pakar.feature.quiz.formatScorePercent

/** Persen jujur dari bagian selesai; 0 bila total kosong. */
fun percentOf(done: Int, total: Int): Int =
    if (total <= 0) 0 else done * 100 / total

/**
 * Waktu selesai modul: waktu penyelesaian bagian terakhir, hanya bila
 * seluruh bagian modul selesai (plan.md 4.2). Null bila belum tuntas
 * atau server belum memberi waktu.
 */
fun moduleCompletedAt(
    module: MaterialModule,
    rows: List<SectionProgress>,
): String? {
    val byOption = rows.filter { it.completed }.associateBy { it.optionId }
    if (module.sections.any { it.optionId !in byOption }) return null
    return module.sections.mapNotNull { byOption[it.optionId]?.completedAt }
        .maxOrNull()
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun InfoCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

/**
 * Progress (Fase 5): persen keseluruhan dari bagian, per modul dengan
 * waktu selesai, status kuis, jalan ke riwayat. Angka selalu dari data
 * server yang dimuat MainShell, bukan tebakan lokal.
 */
@Composable
fun ProgressScreen(
    rows: List<SectionProgress>,
    quizAttempts: List<QuizAttempt>,
    onOpenModule: (Int) -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val completed = rows.filter { it.completed }.map { it.optionId }.toSet()
    val total = PakarContent.totalSections
    val done = PakarContent.modules.sumOf { module ->
        module.sections.count { it.optionId in completed }
    }
    val modulesDone = PakarContent.modules.count { module ->
        module.sections.all { it.optionId in completed }
    }
    ScreenColumn {
        Text(
            stringResource(R.string.tab_progress),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.progress_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))
        InfoCard {
            Text(
                "${percentOf(done, total)}%",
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
            Text(
                stringResource(
                    R.string.home_progress_modules,
                    modulesDone, PakarContent.modules.size,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (done == 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.progress_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        PakarContent.modules.forEach { module ->
            val moduleDone = module.sections.count { it.optionId in completed }
            val finishedAt = moduleCompletedAt(module, rows)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) { onOpenModule(module.id) },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            module.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            "${percentOf(moduleDone, module.sections.size)}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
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
                    if (finishedAt != null) {
                        Text(
                            stringResource(
                                R.string.progress_module_done_at,
                                formatAttemptDate(finishedAt),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = PakarColors.Success,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        InfoCard {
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
            Button(
                onClick = onOpenQuiz,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                Text(
                    stringResource(
                        if (quizAttempts.isEmpty()) R.string.quiz_start
                        else R.string.quiz_retry,
                    ),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = onOpenHistory,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.Clock, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.history_open))
        }
    }
}

/**
 * Riwayat (Fase 5): status materi per modul dan bagian, daftar pengerjaan
 * kuis yang membuka lembar jawaban. Unduh PDF menyusul Fase 6.
 */
@Composable
fun HistoryScreen(
    rows: List<SectionProgress>,
    quizAttempts: List<QuizAttempt>,
    onBack: () -> Unit,
    onOpenModule: (Int) -> Unit,
    onOpenAttempt: (QuizAttempt) -> Unit,
) {
    val byOption = rows.associateBy { it.optionId }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                PakarIcon(
                    PakarIcons.Back,
                    contentDescription = null,
                    size = PakarTokens.IconSizeSmall,
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.back))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.history_materials_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(10.dp))
        PakarContent.modules.forEach { module ->
            val finishedAt = moduleCompletedAt(module, rows)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) { onOpenModule(module.id) },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(module.title, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (finishedAt != null) {
                            stringResource(
                                R.string.progress_module_done_at,
                                formatAttemptDate(finishedAt),
                            )
                        } else {
                            stringResource(R.string.module_not_done)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (finishedAt != null) PakarColors.Success
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    module.sections.forEach { section ->
                        val row = byOption[section.optionId]
                        val doneAt = row?.takeIf { it.completed }?.completedAt
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PakarIcon(
                                if (row?.completed == true) {
                                    PakarIcons.CircleCheck
                                } else {
                                    PakarIcons.Clock
                                },
                                contentDescription = null,
                                tint = if (row?.completed == true) {
                                    PakarColors.Success
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                size = PakarTokens.IconSizeSmall,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(
                                    if (row?.completed == true) {
                                        R.string.history_section_done
                                    } else {
                                        R.string.history_section_pending
                                    },
                                    section.title,
                                ) + if (doneAt != null) {
                                    " • " + formatAttemptDate(doneAt)
                                } else {
                                    ""
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.quiz_history_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(10.dp))
        if (quizAttempts.isEmpty()) {
            InfoCard {
                Text(
                    stringResource(R.string.quiz_history_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.quiz_history_empty_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            quizAttempts.forEachIndexed { index, attempt ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                        .clickable(role = Role.Button) { onOpenAttempt(attempt) },
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.quiz_history_item, index + 1) +
                                if (index == 0) {
                                    " • " + stringResource(R.string.quiz_history_first)
                                } else {
                                    ""
                                },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(
                                R.string.quiz_answers_summary,
                                formatScorePercent(attempt.scorePercent),
                                attempt.category,
                                attempt.correctCount,
                                attempt.correctCount + attempt.wrongCount,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        val date = formatAttemptDate(attempt.completedAt)
                        if (date.isNotEmpty()) {
                            Text(
                                date,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
