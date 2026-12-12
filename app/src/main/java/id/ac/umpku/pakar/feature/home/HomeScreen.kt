package id.ac.umpku.pakar.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIconBadge
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarProgressBar
import id.ac.umpku.pakar.core.designsystem.PakarProgressRing
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.data.content.MaterialModule
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.quiz.formatScorePercent

/**
 * Beranda hidup (Fase U3 plan-ui-ux.md): sapaan, hero gradasi, kemajuan
 * beranimasi, kartu modul dan kuis masuk berurutan, tata cara, sumber.
 * Isi dan alur sama seperti Fase 3, hanya lapisan tampilan yang berubah.
 */
@Composable
fun HomeScreen(
    profile: UserProfile,
    completed: Set<String>,
    quizAttempts: List<QuizAttempt>,
    onStartLearning: () -> Unit,
    onOpenModule: (Int) -> Unit,
    onOpenQuiz: () -> Unit,
) {
    val total = PakarContent.totalSections
    val doneCount = PakarContent.modules.sumOf { module ->
        module.sections.count { it.optionId in completed }
    }
    val doneModules = PakarContent.modules.count { module ->
        module.sections.all { it.optionId in completed }
    }
    val allDone = doneCount == total
    val fraction = if (total == 0) 0f else doneCount.toFloat() / total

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
        Column(modifier = Modifier.widthIn(max = PakarTokens.ScreenContentMaxWidth).fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().pakarStaggerEnter(0),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PakarIconBadge(PakarIcons.Ribbon, badgeSize = PakarTokens.BadgeLarge)
                Spacer(Modifier.width(PakarTokens.Space3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_greeting, profile.fullName),
                        style = MaterialTheme.typography.headlineMedium,
                        color = PakarTokens.PrimaryDark,
                    )
                    Text(
                        stringResource(R.string.home_welcome),
                        style = MaterialTheme.typography.titleMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(PakarTokens.Space4))

            // Hero gradasi: ilustrasi, ajakan, tombol putih menonjol.
            Box(
                modifier = Modifier.fillMaxWidth()
                    .pakarStaggerEnter(1)
                    .clip(PakarTokens.ShapeLarge)
                    .background(PakarTokens.HeroGradient),
            ) {
                Column(modifier = Modifier.padding(PakarTokens.Space5)) {
                    PakarImage(
                        resId = R.drawable.img_guide_support,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth()
                            .clip(PakarTokens.ShapeMedium),
                        contentScale = ContentScale.FillWidth,
                    )
                    Spacer(Modifier.height(PakarTokens.Space4))
                    Text(
                        stringResource(R.string.home_hero),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(PakarTokens.Space4))
                    PakarSecondaryButton(
                        text = stringResource(
                            if (doneCount == 0) R.string.home_start_learning
                            else R.string.home_continue_learning,
                        ),
                        onClick = onStartLearning,
                        icon = PakarIcons.Forward,
                    )
                    if (allDone) {
                        Spacer(Modifier.height(PakarTokens.Space3))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PakarIcon(
                                PakarIcons.CircleCheck,
                                contentDescription = null,
                                tint = Color.White,
                                size = PakarTokens.IconSizeSmall,
                            )
                            Spacer(Modifier.width(PakarTokens.Space2))
                            Text(
                                stringResource(R.string.home_all_done),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space5))

            // Kemajuan jujur: cincin persen berjalan + batang spring.
            PakarCard(modifier = Modifier.pakarStaggerEnter(2)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarProgressRing(fraction = fraction)
                    Spacer(Modifier.width(PakarTokens.Space4))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.home_progress_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(PakarTokens.Space2))
                        PakarProgressBar(fraction = fraction)
                        Spacer(Modifier.height(PakarTokens.Space2))
                        Text(
                            stringResource(
                                R.string.home_progress_sections, doneCount, total,
                            ) + " • " + stringResource(
                                R.string.home_progress_modules, doneModules,
                                PakarContent.modules.size,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space6))

            Text(
                stringResource(R.string.home_modules_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.pakarStaggerEnter(3),
            )
            Spacer(Modifier.height(PakarTokens.Space3))
            PakarContent.modules.forEachIndexed { index, module ->
                ModuleCard(
                    module = module,
                    completed = completed,
                    modifier = Modifier.pakarStaggerEnter(4 + index),
                ) { onOpenModule(module.id) }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
            PakarCard(
                modifier = Modifier.pakarStaggerEnter(8),
                onClick = onOpenQuiz,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIconBadge(PakarIcons.Quiz)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.home_quiz_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(PakarTokens.Space1))
                        Text(
                            if (quizAttempts.isEmpty()) {
                                stringResource(R.string.quiz_status_not_done)
                            } else {
                                stringResource(
                                    R.string.quiz_status_done,
                                    formatScorePercent(
                                        quizAttempts.first().scorePercent,
                                    ),
                                    quizAttempts.first().category,
                                    quizAttempts.size,
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                    Spacer(Modifier.width(PakarTokens.Space2))
                    PakarIcon(
                        PakarIcons.ChevronRight,
                        contentDescription = null,
                        tint = PakarTokens.Primary,
                    )
                }
            }
            Spacer(Modifier.height(PakarTokens.Space6))

            Text(
                stringResource(R.string.home_guide_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.pakarStaggerEnter(9),
            )
            Spacer(Modifier.height(PakarTokens.Space1))
            Text(
                stringResource(R.string.guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
                modifier = Modifier.pakarStaggerEnter(9),
            )
            Spacer(Modifier.height(PakarTokens.Space3))
            PakarCard(modifier = Modifier.pakarStaggerEnter(10)) {
                val steps = listOf(
                    R.string.guide_step1_title to R.string.guide_step1_body,
                    R.string.guide_step2_title to R.string.guide_step2_body,
                    R.string.guide_step3_title to R.string.guide_step3_body,
                    R.string.guide_step4_title to R.string.guide_step4_body,
                )
                Column(verticalArrangement = Arrangement.spacedBy(PakarTokens.Space4)) {
                    steps.forEachIndexed { index, (titleRes, bodyRes) ->
                        Row(verticalAlignment = Alignment.Top) {
                            NumberBadge("${index + 1}")
                            Spacer(Modifier.width(PakarTokens.Space3))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    stringResource(bodyRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PakarTokens.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarPrimaryButton(
                text = stringResource(R.string.home_start_learning),
                onClick = onStartLearning,
                icon = PakarIcons.Forward,
                modifier = Modifier.pakarStaggerEnter(10),
            )
            Spacer(Modifier.height(PakarTokens.Space6))

            PakarCard(
                modifier = Modifier.pakarStaggerEnter(10),
                containerColor = PakarTokens.PrimaryPastelSoft,
                contentPadding = PaddingValues(PakarTokens.Space5),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            PakarIcons.Document,
                            contentDescription = null,
                            tint = PakarTokens.Primary,
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        Text(
                            stringResource(R.string.home_sources_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Text(
                        PakarContent.SOURCES_AND_NOTES,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(PakarTokens.Space6))
            PakarImage(
                resId = R.drawable.logo_umpku_official,
                contentDescription = stringResource(R.string.institution),
                modifier = Modifier.widthIn(max = PakarTokens.LogoMaxWidth).fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.FillWidth,
            )
            Spacer(Modifier.height(PakarTokens.Space2))
            Text(
                stringResource(R.string.institution),
                style = MaterialTheme.typography.bodySmall,
                color = PakarTokens.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Lencana ikon pastel; nama lama dipertahankan untuk layar materi. */
@Composable
internal fun IconBadge(icon: Int) {
    PakarIconBadge(icon, badgeSize = PakarTokens.BadgeMedium)
}

/** Lencana nomor gradasi pink, angka putih di tengah. */
@Composable
internal fun NumberBadge(text: String) {
    Box(
        modifier = Modifier.size(PakarTokens.BadgeMedium).clip(CircleShape)
            .background(PakarTokens.HeroGradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
internal fun ModuleCard(
    module: MaterialModule,
    completed: Set<String>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val done = module.sections.count { it.optionId in completed }
    val total = module.sections.size
    val finished = done == total
    PakarCard(
        modifier = modifier,
        containerColor = if (finished) {
            PakarTokens.SuccessPastel
        } else {
            PakarTokens.Surface
        },
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (finished) {
                PakarIconBadge(
                    PakarIcons.Check,
                    tint = PakarTokens.Success,
                    containerColor = Color.White,
                    badgeSize = PakarTokens.BadgeMedium,
                )
            } else {
                NumberBadge("${module.id}")
            }
            Spacer(Modifier.width(PakarTokens.Space3))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.home_module_label, module.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = PakarTokens.Primary,
                )
                Text(module.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(PakarTokens.Space1))
                Text(
                    module.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                )
                Spacer(Modifier.height(PakarTokens.Space2))
                PakarProgressBar(
                    fraction = if (total == 0) 0f else done.toFloat() / total,
                    barHeight = PakarTokens.ProgressBarHeight,
                    trackColor = if (finished) {
                        Color.White
                    } else {
                        PakarTokens.PrimaryPastel
                    },
                )
                Spacer(Modifier.height(PakarTokens.Space1))
                Text(
                    stringResource(R.string.home_module_sections, done, total),
                    style = MaterialTheme.typography.bodySmall,
                    color = PakarTokens.TextSecondary,
                )
            }
            Spacer(Modifier.width(PakarTokens.Space2))
            PakarIcon(
                PakarIcons.ChevronRight,
                contentDescription = null,
                tint = PakarTokens.Primary,
            )
        }
    }
}
