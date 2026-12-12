package id.ac.umpku.pakar.feature.materials

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarBackButton
import id.ac.umpku.pakar.core.designsystem.PakarBanner
import id.ac.umpku.pakar.core.designsystem.PakarBannerKind
import id.ac.umpku.pakar.core.designsystem.PakarBottomSheet
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIconBadge
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarMotion
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarProgressBar
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.pakarImageEnter
import id.ac.umpku.pakar.core.designsystem.pakarPressable
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.core.designsystem.rememberReducedMotion
import id.ac.umpku.pakar.data.content.MaterialModule
import id.ac.umpku.pakar.data.content.MaterialSection
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.feature.home.NumberBadge

/**
 * Materi hidup (Fase U4 plan-ui-ux.md): hub kartu modul berilustrasi,
 * overview banner, detail, akordeon gejala, lembar info gen, dan bilah
 * aksi bawah, semuanya dari komponen designsystem satu token. Ilustrasi
 * yang sama berlanjut hub ke overview ke detail dengan masuk membesar
 * spring. Isi, urutan, dan alur selesai modul tidak berubah.
 */

@Composable
private fun PakarPillLabel(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(PakarTokens.ShapePill)
            .background(PakarTokens.PrimaryPastel)
            .padding(
                horizontal = PakarTokens.Space3,
                vertical = PakarTokens.Space1,
            ),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = PakarTokens.PrimaryDark,
        )
    }
}

@Composable
fun MaterialsHubScreen(completed: Set<String>, onOpenModule: (Int) -> Unit) {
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
                PakarIconBadge(PakarIcons.Materials, badgeSize = PakarTokens.BadgeLarge)
                Spacer(Modifier.width(PakarTokens.Space3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.materials_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = PakarTokens.PrimaryDark,
                    )
                    Text(
                        stringResource(R.string.materials_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(PakarTokens.Space5))
            PakarContent.modules.forEachIndexed { index, module ->
                HubModuleCard(
                    module = module,
                    completed = completed,
                    modifier = Modifier.pakarStaggerEnter(1 + index),
                ) { onOpenModule(module.id) }
                Spacer(Modifier.height(PakarTokens.Space4))
            }
        }
    }
}

/** Kartu modul hub: ilustrasi modul di atas, kemajuan dan status di bawah. */
@Composable
private fun HubModuleCard(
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
        contentPadding = PaddingValues(PakarTokens.Space3),
        onClick = onClick,
    ) {
        Column {
            PakarImage(
                resId = module.imageRes,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
                    .height(140.dp)
                    .pakarImageEnter()
                    .clip(PakarTokens.ShapeMedium),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.height(PakarTokens.Space3))
            Row(
                modifier = Modifier.padding(horizontal = PakarTokens.Space1),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                    PakarPillLabel(
                        stringResource(R.string.home_module_label, module.id),
                    )
                    Spacer(Modifier.height(PakarTokens.Space1))
                    Text(module.title, style = MaterialTheme.typography.titleMedium)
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
                        stringResource(R.string.home_module_sections, done, total) +
                            " • " + stringResource(
                                if (finished) R.string.module_done
                                else R.string.module_not_done,
                            ),
                        style = MaterialTheme.typography.bodySmall,
                        color = PakarTokens.TextSecondary,
                    )
                }
                Spacer(Modifier.width(PakarTokens.Space2))
                PakarIconBadge(
                    PakarIcons.ChevronRight,
                    badgeSize = PakarTokens.BadgeCompact,
                    containerColor = if (finished) {
                        Color.White
                    } else {
                        PakarTokens.PrimaryPastel
                    },
                )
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
    val finished = done == module.sections.size
    val next = module.sections.firstOrNull { it.optionId !in completed }
        ?: module.sections.first()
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
            PakarBackButton(
                label = stringResource(R.string.back),
                onClick = onBack,
                modifier = Modifier.pakarStaggerEnter(0),
            )
            Spacer(Modifier.height(PakarTokens.Space2))
            PakarPillLabel(
                stringResource(R.string.home_module_label, module.id),
                modifier = Modifier.pakarStaggerEnter(0),
            )
            Spacer(Modifier.height(PakarTokens.Space2))
            Text(
                module.title,
                style = MaterialTheme.typography.headlineMedium,
                color = PakarTokens.PrimaryDark,
                modifier = Modifier.pakarStaggerEnter(1),
            )
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarCard(
                modifier = Modifier.pakarStaggerEnter(2),
                containerColor = PakarTokens.PrimaryPastelSoft,
                contentPadding = PaddingValues(PakarTokens.Space4),
            ) {
                Column {
                    PakarImage(
                        resId = module.imageRes,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth()
                            .pakarImageEnter()
                            .clip(PakarTokens.ShapeMedium),
                        contentScale = ContentScale.FillWidth,
                    )
                    Spacer(Modifier.height(PakarTokens.Space4))
                    Text(module.intro, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(PakarTokens.Space3))
                    PakarProgressBar(
                        fraction = if (module.sections.isEmpty()) {
                            0f
                        } else {
                            done.toFloat() / module.sections.size
                        },
                    )
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            if (finished) {
                                PakarIcons.CircleCheck
                            } else {
                                PakarIcons.Materials
                            },
                            contentDescription = null,
                            tint = if (finished) {
                                PakarTokens.Success
                            } else {
                                PakarTokens.Primary
                            },
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        Text(
                            stringResource(
                                R.string.home_module_sections,
                                done,
                                module.sections.size,
                            ) + " • " + stringResource(
                                if (finished) R.string.module_done
                                else R.string.module_not_done,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(PakarTokens.Space5))
            module.sections.forEachIndexed { index, section ->
                SectionCard(
                    index = index,
                    section = section,
                    isDone = section.optionId in completed,
                    modifier = Modifier.pakarStaggerEnter(3 + index),
                ) { onOpenSection(section.optionId) }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
            Spacer(Modifier.height(PakarTokens.Space2))
            PakarPrimaryButton(
                text = stringResource(
                    if (finished) R.string.module_read_again
                    else R.string.module_continue,
                ),
                onClick = { onOpenSection(next.optionId) },
                icon = if (finished) PakarIcons.Retry else PakarIcons.Forward,
                modifier = Modifier.pakarStaggerEnter(3 + module.sections.size),
            )
        }
    }
}

@Composable
private fun SectionCard(
    index: Int,
    section: MaterialSection,
    isDone: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    PakarCard(
        modifier = modifier,
        containerColor = if (isDone) {
            PakarTokens.SuccessPastel
        } else {
            PakarTokens.Surface
        },
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isDone) {
                PakarIconBadge(
                    PakarIcons.Check,
                    tint = PakarTokens.Success,
                    containerColor = Color.White,
                    badgeSize = PakarTokens.BadgeMedium,
                )
            } else {
                NumberBadge("${index + 1}")
            }
            Spacer(Modifier.width(PakarTokens.Space3))
            Column(modifier = Modifier.weight(1f)) {
                Text(section.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(PakarTokens.Space1))
                Text(
                    section.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(PakarTokens.Space2))
            PakarIconBadge(
                PakarIcons.ChevronRight,
                badgeSize = PakarTokens.BadgeCompact,
                containerColor = if (isDone) {
                    Color.White
                } else {
                    PakarTokens.PrimaryPastel
                },
            )
        }
    }
}

/** Butir akordeon gejala: chevron berputar, isi membuka dengan spring. */
@Composable
private fun AccordionItem(title: String, body: String) {
    var expanded by remember(title) { mutableStateOf(false) }
    val reduced = rememberReducedMotion()
    val rotation by animateFloatAsState(
        targetValue = if (expanded && !reduced) 180f else 0f,
        animationSpec = PakarMotion.springIndicator(),
        label = "pakarAccordionChevron",
    )
    val openLabel = stringResource(R.string.section_accordion_open)
    val closedLabel = stringResource(R.string.section_accordion_closed)
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(PakarTokens.ShapeMedium)
            .background(
                if (expanded) {
                    PakarTokens.PrimaryPastel
                } else {
                    PakarTokens.PrimaryPastelSoft
                },
            )
            .padding(horizontal = PakarTokens.Space4),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .semantics {
                    role = Role.Button
                    stateDescription = if (expanded) openLabel else closedLabel
                }
                .pakarPressable(pressedScale = 0.99f) { expanded = !expanded }
                .padding(vertical = PakarTokens.Space3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(PakarTokens.Space2))
            PakarIcon(
                PakarIcons.ChevronDown,
                contentDescription = null,
                tint = PakarTokens.Primary,
                size = PakarTokens.IconSizeSmall,
                modifier = Modifier.graphicsLayer { rotationZ = rotation },
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(PakarMotion.springGentle()) +
                expandVertically(PakarMotion.springGentle()),
            exit = fadeOut(PakarMotion.springGentle()) +
                shrinkVertically(PakarMotion.springGentle()),
        ) {
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
                modifier = Modifier.padding(bottom = PakarTokens.Space4),
            )
        }
    }
}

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
    // K5: posisi gulir dan tanda mencapai akhir milik bagian ini saja,
    // tidak bocor ke bagian berikutnya, dan tahan rotasi/proses mati.
    // Tombol selesai aktif setelah gulir mencapai akhir (atau isi memang
    // muat satu layar), lalu tetap aktif walau akordeon dibuka sesudahnya.
    // Satu ScrollState untuk semua bagian: pindah bagian lewat kartu
    // "Pilihan Lain" menggulir halus ke atas, bukan melompat tiba-tiba.
    val scrollState = rememberSaveable(
        saver = ScrollState.Saver,
    ) { ScrollState(0) }
    var shownSectionId by rememberSaveable { mutableStateOf(section.optionId) }
    LaunchedEffect(section.optionId) {
        if (shownSectionId != section.optionId) {
            shownSectionId = section.optionId
            if (scrollState.value > 0) scrollState.animateScrollTo(0)
        }
    }
    val atBottom by remember(scrollState) {
        derivedStateOf {
            scrollState.maxValue != Int.MAX_VALUE &&
                !scrollState.canScrollForward
        }
    }
    var reachedBottom by rememberSaveable(section.optionId) {
        mutableStateOf(false)
    }
    LaunchedEffect(atBottom) {
        if (atBottom) reachedBottom = true
    }
    var showGeneInfo by rememberSaveable { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(PakarTokens.Background)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(scrollState)
                .padding(
                    horizontal = PakarTokens.ScreenPadding,
                    vertical = PakarTokens.Space6,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = PakarTokens.ScreenContentMaxWidth).fillMaxWidth()) {
                PakarBackButton(
                    label = stringResource(R.string.back),
                    onClick = onBack,
                    modifier = Modifier.pakarStaggerEnter(0),
                )
                Spacer(Modifier.height(PakarTokens.Space2))
                PakarPillLabel(
                    stringResource(
                        R.string.section_position, index + 1, module.sections.size,
                    ) + " • " + module.title,
                    modifier = Modifier.pakarStaggerEnter(0),
                )
                Spacer(Modifier.height(PakarTokens.Space3))
                PakarProgressBar(
                    fraction = (index + 1).toFloat() / module.sections.size,
                    barHeight = PakarTokens.ProgressBarHeight,
                    modifier = Modifier.pakarStaggerEnter(1),
                )
                Spacer(Modifier.height(PakarTokens.Space4))
                Text(
                    section.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PakarTokens.PrimaryDark,
                    modifier = Modifier.pakarStaggerEnter(1),
                )
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarImage(
                    resId = section.imageRes,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth()
                        .pakarImageEnter()
                        .clip(PakarTokens.ShapeLarge),
                    contentScale = ContentScale.FillWidth,
                )
                Spacer(Modifier.height(PakarTokens.Space5))
                PakarCard(
                    modifier = Modifier.pakarStaggerEnter(2),
                    contentPadding = PaddingValues(PakarTokens.Space5),
                ) {
                    Column {
                        section.paragraphs.forEach { paragraph ->
                            Text(paragraph, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(PakarTokens.Space3))
                        }
                        section.bullets.forEach { bullet ->
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier.padding(top = 9.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(PakarTokens.HeroGradient),
                                )
                                Spacer(Modifier.width(PakarTokens.Space3))
                                Text(
                                    bullet,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(PakarTokens.Space3))
                        }
                        section.steps.forEachIndexed { stepIndex, step ->
                            Row(verticalAlignment = Alignment.Top) {
                                NumberBadge("${stepIndex + 1}")
                                Spacer(Modifier.width(PakarTokens.Space3))
                                Text(
                                    step,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(PakarTokens.Space4))
                        }
                        section.accordion.forEach { (title, body) ->
                            AccordionItem(title = title, body = body)
                            Spacer(Modifier.height(PakarTokens.Space2))
                        }
                        if (section.showGeneInfo) {
                            Spacer(Modifier.height(PakarTokens.Space2))
                            PakarSecondaryButton(
                                text = stringResource(R.string.section_gene_button),
                                onClick = { showGeneInfo = true },
                                icon = PakarIcons.Info,
                            )
                        }
                        if (section.citation != null) {
                            Spacer(Modifier.height(PakarTokens.Space3))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PakarIcon(
                                    PakarIcons.Document,
                                    contentDescription = null,
                                    tint = PakarTokens.TextMuted,
                                    size = PakarTokens.IconSizeSmall,
                                )
                                Spacer(Modifier.width(PakarTokens.Space2))
                                Text(
                                    stringResource(
                                        R.string.section_source, section.citation,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PakarTokens.TextMuted,
                                )
                            }
                        }
                    }
                }
                if (section.note != null) {
                    Spacer(Modifier.height(PakarTokens.Space4))
                    PakarCard(
                        modifier = Modifier.pakarStaggerEnter(3),
                        containerColor = PakarTokens.PrimaryPastelSoft,
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            PakarIconBadge(PakarIcons.Info, badgeSize = PakarTokens.BadgeMedium)
                            Spacer(Modifier.width(PakarTokens.Space3))
                            Text(
                                section.note,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                if (isDone) {
                    Spacer(Modifier.height(PakarTokens.Space4))
                    PakarBanner(
                        message = stringResource(R.string.section_already_read),
                        kind = PakarBannerKind.Success,
                        modifier = Modifier.pakarStaggerEnter(3),
                    )
                }
                val others = module.sections.filter { it.optionId != section.optionId }
                if (others.isNotEmpty()) {
                    Spacer(Modifier.height(PakarTokens.Space6))
                    Text(
                        stringResource(R.string.section_other_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.pakarStaggerEnter(4),
                    )
                    Spacer(Modifier.height(PakarTokens.Space3))
                    others.forEachIndexed { otherIndex, other ->
                        SectionCard(
                            index = module.sections.indexOf(other),
                            section = other,
                            isDone = other.optionId in completed,
                            modifier = Modifier.pakarStaggerEnter(5 + otherIndex),
                        ) { onOpenSection(other.optionId) }
                        Spacer(Modifier.height(PakarTokens.Space3))
                    }
                }
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(PakarTokens.Surface)
                .padding(
                    horizontal = PakarTokens.ScreenPadding,
                    vertical = PakarTokens.Space3,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = PakarTokens.ScreenContentMaxWidth).fillMaxWidth()) {
                if (errorMessage != null) {
                    PakarBanner(message = errorMessage)
                    Spacer(Modifier.height(PakarTokens.Space3))
                } else if (!isDone && !reachedBottom) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIconBadge(
                            PakarIcons.ChevronDown,
                            badgeSize = PakarTokens.BadgeSmall,
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        Text(
                            stringResource(R.string.section_scroll_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = PakarTokens.TextSecondary,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space3),
                ) {
                    PakarSecondaryButton(
                        text = stringResource(R.string.section_back),
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                    )
                    PakarPrimaryButton(
                        text = stringResource(R.string.section_complete_next),
                        onClick = onComplete,
                        loading = saving,
                        enabled = isDone || reachedBottom,
                        icon = PakarIcons.Check,
                        modifier = Modifier.weight(1.5f),
                    )
                }
            }
        }
    }
    if (showGeneInfo) {
        PakarBottomSheet(onDismiss = { showGeneInfo = false }) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = PakarTokens.Space6,
                        vertical = PakarTokens.Space2,
                    ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIconBadge(PakarIcons.Info, badgeSize = PakarTokens.BadgeLarge)
                    Spacer(Modifier.width(PakarTokens.Space3))
                    Text(
                        stringResource(R.string.section_gene_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarContent.geneInfo.forEachIndexed { geneIndex, (gene, description) ->
                    PakarCard(
                        modifier = Modifier.pakarStaggerEnter(geneIndex),
                        containerColor = PakarTokens.PrimaryPastelSoft,
                    ) {
                        Column {
                            PakarPillLabel(gene)
                            Spacer(Modifier.height(PakarTokens.Space2))
                            Text(
                                description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PakarTokens.TextSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
                }
                PakarPrimaryButton(
                    text = stringResource(R.string.close),
                    onClick = { showGeneInfo = false },
                )
                Spacer(Modifier.height(PakarTokens.Space6))
            }
        }
    }
}
