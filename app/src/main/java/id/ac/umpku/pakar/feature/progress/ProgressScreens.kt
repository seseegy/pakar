package id.ac.umpku.pakar.feature.progress

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarEmptyState
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIconBadge
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarMotion
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarProgressBar
import id.ac.umpku.pakar.core.designsystem.PakarProgressRing
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.PakarTopBar
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.core.designsystem.rememberReducedMotion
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
            .background(PakarTokens.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.ScreenPadding,
                vertical = PakarTokens.Space6,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun PillLabel(
    text: String,
    containerColor: Color = PakarTokens.PrimaryPastel,
    contentColor: Color = PakarTokens.PrimaryDark,
) {
    Box(
        modifier = Modifier
            .clip(PakarTokens.ShapePill)
            .background(containerColor)
            .padding(
                horizontal = PakarTokens.Space3,
                vertical = PakarTokens.Space1,
            ),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun categoryColor(category: String): Color = when (category) {
    "Baik" -> PakarTokens.Success
    "Cukup" -> PakarTokens.Warning
    else -> PakarTokens.Error
}

private fun categoryPastel(category: String): Color = when (category) {
    "Baik" -> PakarTokens.SuccessPastel
    "Cukup" -> PakarTokens.WarningPastel
    else -> PakarTokens.ErrorPastel
}

/** Persen berjalan naik dengan spring, menghormati reduced-motion. */
@Composable
private fun AnimatedPercent(percent: Int) {
    val reduced = rememberReducedMotion()
    val shown by animateIntAsState(
        targetValue = percent,
        animationSpec = if (reduced) {
            tween(PakarTokens.DurationFast)
        } else {
            PakarMotion.springGentle()
        },
        label = "progressModulePercent",
    )
    Text(
        "$shown%",
        style = MaterialTheme.typography.titleMedium,
        color = PakarTokens.Primary,
    )
}

/**
 * Progress hidup (Fase U6 plan-ui-ux.md): cincin dan batang spring,
 * persen berjalan, kartu modul dan kuis masuk berurutan dari komponen
 * designsystem saja. Angka selalu dari data server yang dimuat
 * MainShell, bukan tebakan lokal; isi dan alur sama seperti Fase 5.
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
    val fraction = if (total == 0) 0f else done.toFloat() / total
    ScreenColumn {
        PakarTopBar(
            title = stringResource(R.string.tab_progress),
            subtitle = stringResource(R.string.progress_subtitle),
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space5))
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(1),
            containerColor = PakarTokens.PrimaryPastelSoft,
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarProgressRing(fraction = fraction, ringSize = 104.dp)
                    Spacer(Modifier.width(PakarTokens.Space4))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(
                                R.string.home_progress_sections, done, total,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = PakarTokens.TextPrimary,
                        )
                        Spacer(Modifier.height(PakarTokens.Space1))
                        Text(
                            stringResource(
                                R.string.home_progress_modules,
                                modulesDone, PakarContent.modules.size,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                        if (done == 0) {
                            Spacer(Modifier.height(PakarTokens.Space2))
                            Text(
                                stringResource(R.string.progress_empty_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PakarTokens.TextSecondary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarProgressBar(fraction = fraction)
            }
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarContent.modules.forEachIndexed { index, module ->
            val moduleDone = module.sections.count { it.optionId in completed }
            val finishedAt = moduleCompletedAt(module, rows)
            PakarCard(
                modifier = Modifier.pakarStaggerEnter(2 + index),
                onClick = { onOpenModule(module.id) },
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIconBadge(
                            if (finishedAt != null) {
                                PakarIcons.CircleCheck
                            } else {
                                PakarIcons.Materials
                            },
                            tint = if (finishedAt != null) {
                                PakarTokens.Success
                            } else {
                                PakarTokens.Primary
                            },
                            containerColor = if (finishedAt != null) {
                                PakarTokens.SuccessPastel
                            } else {
                                PakarTokens.PrimaryPastel
                            },
                        )
                        Spacer(Modifier.width(PakarTokens.Space3))
                        Text(
                            module.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        AnimatedPercent(
                            percentOf(moduleDone, module.sections.size),
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        PakarIcon(
                            PakarIcons.ChevronRight,
                            contentDescription = null,
                            tint = PakarTokens.Primary,
                            size = PakarTokens.IconSizeSmall,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
                    PakarProgressBar(
                        fraction = moduleDone.toFloat() / module.sections.size,
                        barHeight = 8.dp,
                    )
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(
                                R.string.home_module_sections,
                                moduleDone, module.sections.size,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = PakarTokens.TextSecondary,
                            modifier = Modifier.weight(1f),
                        )
                        if (finishedAt != null) {
                            PillLabel(
                                stringResource(
                                    R.string.progress_module_done_at,
                                    formatAttemptDate(finishedAt),
                                ),
                                containerColor = PakarTokens.SuccessPastel,
                                contentColor = PakarTokens.Success,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space3))
        }
        PakarCard(
            modifier = Modifier.pakarStaggerEnter(2 + PakarContent.modules.size),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIconBadge(PakarIcons.Quiz)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        stringResource(R.string.quiz_progress_title),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (quizAttempts.isNotEmpty()) {
                        PillLabel(
                            quizAttempts.first().category,
                            containerColor = categoryPastel(
                                quizAttempts.first().category,
                            ),
                            contentColor = categoryColor(
                                quizAttempts.first().category,
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space3))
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
                    color = PakarTokens.TextSecondary,
                )
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarPrimaryButton(
                    text = stringResource(
                        if (quizAttempts.isEmpty()) R.string.quiz_start
                        else R.string.quiz_retry,
                    ),
                    onClick = onOpenQuiz,
                    icon = if (quizAttempts.isEmpty()) {
                        PakarIcons.Forward
                    } else {
                        PakarIcons.Retry
                    },
                    iconAtEnd = quizAttempts.isEmpty(),
                )
            }
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarSecondaryButton(
            text = stringResource(R.string.history_open),
            onClick = onOpenHistory,
            icon = PakarIcons.Clock,
            modifier = Modifier.pakarStaggerEnter(
                3 + PakarContent.modules.size,
            ),
        )
    }
}

/**
 * Riwayat hidup (Fase U6): status materi per modul dan bagian, daftar
 * pengerjaan kuis yang membuka lembar jawaban. Kartu masuk berurutan,
 * pill skor analisis dan kategori, keadaan kosong designsystem.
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
        PakarTopBar(
            title = stringResource(R.string.history_title),
            backLabel = stringResource(R.string.back),
            onBack = onBack,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        Text(
            stringResource(R.string.history_materials_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.pakarStaggerEnter(1),
        )
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarContent.modules.forEachIndexed { index, module ->
            val finishedAt = moduleCompletedAt(module, rows)
            PakarCard(
                modifier = Modifier.pakarStaggerEnter(2 + index),
                onClick = { onOpenModule(module.id) },
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            module.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        PillLabel(
                            if (finishedAt != null) {
                                stringResource(
                                    R.string.progress_module_done_at,
                                    formatAttemptDate(finishedAt),
                                )
                            } else {
                                stringResource(R.string.module_not_done)
                            },
                            containerColor = if (finishedAt != null) {
                                PakarTokens.SuccessPastel
                            } else {
                                PakarTokens.PrimaryPastel
                            },
                            contentColor = if (finishedAt != null) {
                                PakarTokens.Success
                            } else {
                                PakarTokens.PrimaryDark
                            },
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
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
                                    PakarTokens.Success
                                } else {
                                    PakarTokens.TextMuted
                                },
                                size = PakarTokens.IconSizeSmall,
                            )
                            Spacer(Modifier.width(PakarTokens.Space2))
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
                                color = if (row?.completed == true) {
                                    PakarTokens.TextPrimary
                                } else {
                                    PakarTokens.TextSecondary
                                },
                            )
                        }
                        Spacer(Modifier.height(PakarTokens.Space1))
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space3))
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        Text(
            stringResource(R.string.quiz_history_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.pakarStaggerEnter(
                2 + PakarContent.modules.size,
            ),
        )
        Spacer(Modifier.height(PakarTokens.Space3))
        if (quizAttempts.isEmpty()) {
            PakarCard(
                modifier = Modifier.pakarStaggerEnter(
                    3 + PakarContent.modules.size,
                ),
            ) {
                PakarEmptyState(
                    icon = PakarIcons.Quiz,
                    title = stringResource(R.string.quiz_history_empty_title),
                    body = stringResource(R.string.quiz_history_empty_body),
                )
            }
        } else {
            quizAttempts.forEachIndexed { index, attempt ->
                PakarCard(
                    modifier = Modifier.pakarStaggerEnter(
                        3 + PakarContent.modules.size + index,
                    ),
                    onClick = { onOpenAttempt(attempt) },
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(
                                    R.string.quiz_history_item, index + 1,
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            if (index == 0) {
                                PillLabel(
                                    stringResource(R.string.quiz_history_first),
                                )
                                Spacer(Modifier.width(PakarTokens.Space2))
                            }
                            PillLabel(
                                attempt.category,
                                containerColor = categoryPastel(attempt.category),
                                contentColor = categoryColor(attempt.category),
                            )
                        }
                        Spacer(Modifier.height(PakarTokens.Space2))
                        Text(
                            stringResource(
                                R.string.quiz_answers_summary,
                                formatScorePercent(attempt.scorePercent),
                                attempt.category,
                                attempt.correctCount,
                                attempt.correctCount + attempt.wrongCount,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                        val date = formatAttemptDate(attempt.completedAt)
                        if (date.isNotEmpty()) {
                            Spacer(Modifier.height(PakarTokens.Space1))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PakarIcon(
                                    PakarIcons.Clock,
                                    contentDescription = null,
                                    tint = PakarTokens.TextMuted,
                                    size = PakarTokens.IconSizeSmall,
                                )
                                Spacer(Modifier.width(PakarTokens.Space2))
                                Text(
                                    date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PakarTokens.TextSecondary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
        }
    }
}
