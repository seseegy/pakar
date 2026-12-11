package id.ac.umpku.pakar.feature.materials

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarColors
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.data.content.MaterialModule
import id.ac.umpku.pakar.data.content.MaterialSection
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.feature.home.ModuleCard
import id.ac.umpku.pakar.feature.home.IconBadge
import id.ac.umpku.pakar.feature.home.NumberBadge

@Composable
fun MaterialsHubScreen(completed: Set<String>, onOpenModule: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Text(
                stringResource(R.string.materials_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.materials_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            PakarContent.modules.forEach { module ->
                ModuleCard(module, completed) { onOpenModule(module.id) }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ModuleOverviewScreen(
    module: MaterialModule,
    completed: Set<String>,
    onBack: () -> Unit,
    onOpenSection: (String) -> Unit,
) {
    val done = module.sections.count { it.optionId in completed }
    val next = module.sections.firstOrNull { it.optionId !in completed }
        ?: module.sections.first()
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            TextButton(onClick = onBack) {
                PakarIcon(
                    PakarIcons.Back,
                    contentDescription = null,
                    size = PakarTokens.IconSizeSmall,
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.home_module_label, module.id),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(module.title, style = MaterialTheme.typography.headlineMedium)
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
                        resId = module.imageRes,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.FillWidth,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(module.intro, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = {
                            if (module.sections.isEmpty()) 0f
                            else done.toFloat() / module.sections.size
                        },
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                            .clip(RoundedCornerShape(99.dp)),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(
                            R.string.home_module_sections, done, module.sections.size,
                        ) + " • " + stringResource(
                            if (done == module.sections.size) R.string.module_done
                            else R.string.module_not_done,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            module.sections.forEachIndexed { index, section ->
                SectionCard(
                    index = index,
                    section = section,
                    isDone = section.optionId in completed,
                ) { onOpenSection(section.optionId) }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onOpenSection(next.optionId) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                Text(
                    stringResource(
                        if (done == module.sections.size) R.string.module_read_again
                        else R.string.module_continue,
                    ),
                )
                Spacer(Modifier.width(10.dp))
                PakarIcon(PakarIcons.Forward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun SectionCard(
    index: Int,
    section: MaterialSection,
    isDone: Boolean,
    onClick: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) PakarColors.SuccessPastel
            else MaterialTheme.colorScheme.surface,
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isDone) IconBadge(PakarIcons.Check)
            else NumberBadge("${index + 1}")
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(section.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    section.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDetailScreen(
    module: MaterialModule,
    section: MaterialSection,
    completed: Set<String>,
    saving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onOpenSection: (String) -> Unit,
    onComplete: () -> Unit,
) {
    val index = module.sections.indexOfFirst { it.optionId == section.optionId }
    val isDone = section.optionId in completed
    val scrollState = rememberScrollState()
    val reachedBottom by remember(scrollState) {
        derivedStateOf { !scrollState.canScrollForward }
    }
    var showGeneInfo by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                TextButton(onClick = onBack) {
                    PakarIcon(
                        PakarIcons.Back,
                        contentDescription = null,
                        size = PakarTokens.IconSizeSmall,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.back))
                }
                Text(
                    stringResource(
                        R.string.section_position, index + 1, module.sections.size,
                    ) + " • " + module.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (index + 1).toFloat() / module.sections.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
                Spacer(Modifier.height(16.dp))
                Text(section.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(16.dp))
                PakarImage(
                    resId = section.imageRes,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.FillWidth,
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
                        section.paragraphs.forEach { paragraph ->
                            Text(paragraph, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(12.dp))
                        }
                        section.bullets.forEach { bullet ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text("•  ", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    bullet,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        section.steps.forEachIndexed { stepIndex, step ->
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "${stepIndex + 1}",
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    step,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                        section.accordion.forEach { (title, body) ->
                            var expanded by remember(title) { mutableStateOf(false) }
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .clickable(role = Role.Button) {
                                            expanded = !expanded
                                        }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        title,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    PakarIcon(
                                        if (expanded) PakarIcons.Close
                                        else PakarIcons.ChevronDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        size = PakarTokens.IconSizeSmall,
                                    )
                                }
                                AnimatedVisibility(visible = expanded) {
                                    Text(
                                        body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 10.dp),
                                    )
                                }
                            }
                        }
                        if (section.showGeneInfo) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showGeneInfo = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(99.dp),
                            ) {
                                PakarIcon(PakarIcons.Info, contentDescription = null)
                                Spacer(Modifier.width(10.dp))
                                Text(stringResource(R.string.section_gene_button))
                            }
                        }
                        if (section.citation != null) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                stringResource(R.string.section_source, section.citation),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (section.note != null) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            PakarIcon(
                                PakarIcons.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                size = PakarTokens.IconSizeSmall,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                section.note,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
                if (isDone) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = PakarColors.SuccessPastel,
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PakarIcon(
                                PakarIcons.CircleCheck,
                                contentDescription = null,
                                tint = PakarColors.Success,
                                size = PakarTokens.IconSizeSmall,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                stringResource(R.string.section_already_read),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PakarColors.Success,
                            )
                        }
                    }
                }
                val others = module.sections.filter { it.optionId != section.optionId }
                if (others.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        stringResource(R.string.section_other_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    others.forEach { other ->
                        SectionCard(
                            index = module.sections.indexOf(other),
                            section = other,
                            isDone = other.optionId in completed,
                        ) { onOpenSection(other.optionId) }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(8.dp))
                } else if (!isDone && !reachedBottom) {
                    Text(
                        stringResource(R.string.section_scroll_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(99.dp),
                    ) { Text(stringResource(R.string.section_back)) }
                    Button(
                        onClick = onComplete,
                        enabled = !saving && (isDone || reachedBottom),
                        modifier = Modifier.weight(1.5f).height(52.dp),
                        shape = RoundedCornerShape(99.dp),
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        if (!saving) {
                            PakarIcon(PakarIcons.Check, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                        }
                        Text(stringResource(R.string.section_complete_next))
                    }
                }
            }
        }
    }
    if (showGeneInfo) {
        ModalBottomSheet(onDismissRequest = { showGeneInfo = false }) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                Text(
                    stringResource(R.string.section_gene_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(16.dp))
                PakarContent.geneInfo.forEach { (gene, description) ->
                    Text(gene, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Button(
                    onClick = { showGeneInfo = false },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(99.dp),
                ) { Text(stringResource(R.string.close)) }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
