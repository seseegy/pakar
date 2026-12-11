package id.ac.umpku.pakar.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarColors
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.data.content.MaterialModule
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.quiz.formatScorePercent

/** Beranda Fase 3: sapaan, hero, kemajuan jujur, modul+kuis, tata cara, sumber. */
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

    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Text(
                stringResource(R.string.home_greeting, profile.fullName),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.home_welcome),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    PakarImage(
                        resId = R.drawable.img_guide_support,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.home_hero),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onStartLearning,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(99.dp),
                    ) {
                        Text(
                            stringResource(
                                if (doneCount == 0) R.string.home_start_learning
                                else R.string.home_continue_learning,
                            ),
                        )
                        Spacer(Modifier.width(10.dp))
                        PakarIcon(PakarIcons.Forward, contentDescription = null)
                    }
                    if (allDone) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            stringResource(R.string.home_all_done),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarColors.Success,
                        )
                    }
                }
            }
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
                        stringResource(R.string.home_progress_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { if (total == 0) 0f else doneCount.toFloat() / total },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(
                            R.string.home_progress_sections, doneCount, total,
                        ) + " • " + stringResource(
                            R.string.home_progress_modules, doneModules,
                            PakarContent.modules.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.home_modules_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(12.dp))
            PakarContent.modules.forEach { module ->
                ModuleCard(module, completed) { onOpenModule(module.id) }
                Spacer(Modifier.height(12.dp))
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
                    .clickable(role = Role.Button) { onOpenQuiz() },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconBadge(PakarIcons.Quiz)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.home_quiz_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(4.dp))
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.home_guide_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.guide_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            val steps = listOf(
                R.string.guide_step1_title to R.string.guide_step1_body,
                R.string.guide_step2_title to R.string.guide_step2_body,
                R.string.guide_step3_title to R.string.guide_step3_body,
                R.string.guide_step4_title to R.string.guide_step4_body,
            )
            steps.forEachIndexed { index, (titleRes, bodyRes) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    NumberBadge("${index + 1}")
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            stringResource(titleRes),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            stringResource(bodyRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onStartLearning,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                Text(stringResource(R.string.home_start_learning))
                Spacer(Modifier.width(10.dp))
                PakarIcon(PakarIcons.Forward, contentDescription = null)
            }
            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            PakarIcons.Document,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.home_sources_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        PakarContent.SOURCES_AND_NOTES,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            PakarImage(
                resId = R.drawable.logo_umpku_official,
                contentDescription = stringResource(R.string.institution),
                modifier = Modifier.widthIn(max = 220.dp).fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.FillWidth,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.institution),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

}

@Composable
internal fun IconBadge(icon: Int) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        PakarIcon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            size = PakarTokens.IconSizeSmall,
        )
    }
}

@Composable
internal fun NumberBadge(text: String) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
internal fun ModuleCard(
    module: MaterialModule,
    completed: Set<String>,
    onClick: () -> Unit,
) {
    val done = module.sections.count { it.optionId in completed }
    val total = module.sections.size
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (done == total) PakarColors.SuccessPastel
            else MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (done == total) IconBadge(PakarIcons.Check)
            else NumberBadge("${module.id}")
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.home_module_label, module.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(module.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    module.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done.toFloat() / total },
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.home_module_sections, done, total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            PakarIcon(
                PakarIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
