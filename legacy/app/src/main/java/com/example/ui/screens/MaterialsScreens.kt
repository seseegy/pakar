package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.MaterialOption
import com.example.data.content.PakarContent
import com.example.data.repository.OptionProgress
import com.example.ui.components.MaterialIllustrationCard
import com.example.ui.theme.PinkBackground
import com.example.ui.theme.PinkOutline
import com.example.ui.theme.PinkPastel
import com.example.ui.theme.PinkPastelLight
import com.example.ui.theme.PinkPrimary
import com.example.ui.theme.PinkPrimaryDark
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessPastel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MaterialsHubScreen(
    progressMap: Map<String, OptionProgress>,
    onModuleClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedIds = progressMap.filterValues { it.completed }.keys

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Materi Edukasi",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Pilih materi untuk mulai belajar atau membaca ulang.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            items(PakarContent.modules) { module ->
                val doneCount = module.options.count { it.id in completedIds }
                val totalCount = module.options.size
                val isDone = doneCount == totalCount && totalCount > 0
                val icon = when (module.id) {
                    1 -> Icons.Rounded.Favorite
                    2 -> Icons.Rounded.HealthAndSafety
                    3 -> Icons.Rounded.MedicalServices
                    else -> Icons.Rounded.SelfImprovement
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onModuleClick(module.id) }
                        .testTag("materials_hub_card_${module.id}"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, if (isDone) SuccessGreen.copy(alpha = 0.45f) else PinkOutline),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isDone) SuccessPastel else PinkPastel,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isDone) SuccessGreen else PinkPrimary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Materi ${module.id}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PinkPrimaryDark
                                )
                                Text(
                                    text = module.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = if (isDone) SuccessGreen else PinkPrimary
                            )
                        }

                        Text(
                            text = module.bannerIntro,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$doneCount/$totalCount bagian",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDone) SuccessGreen else PinkPrimaryDark
                                )
                                Text(
                                    text = if (isDone) "Selesai" else "Belum selesai",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isDone) SuccessGreen else TextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (totalCount == 0) 0f else doneCount.toFloat() / totalCount },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = if (isDone) SuccessGreen else PinkPrimary,
                                trackColor = PinkPastel,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleOverviewScreen(
    moduleId: Int,
    progressMap: Map<String, OptionProgress>,
    onBackClick: () -> Unit,
    onOpenOption: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val module = PakarContent.modules.firstOrNull { it.id == moduleId } ?: return
    val completedIds = progressMap.filterValues { it.completed }.keys
    val doneCount = module.options.count { it.id in completedIds }
    val totalCount = module.options.size
    val nextUnreadOption = module.options.firstOrNull { it.id !in completedIds } ?: module.options.first()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Top bar safe from status bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("module_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = TextPrimary
                    )
                }
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = PinkPastelLight,
                        border = BorderStroke(1.dp, PinkOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MaterialIllustrationCard(illustrationType = module.bannerIllustration)
                            Text(
                                text = module.bannerIntro,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$doneCount/$totalCount bagian",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PinkPrimaryDark
                                )
                                Text(
                                    text = if (doneCount == totalCount) "Semua selesai" else "Pilih bagian di bawah",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (doneCount == totalCount) SuccessGreen else TextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (totalCount == 0) 0f else doneCount.toFloat() / totalCount },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(99.dp)),
                                color = if (doneCount == totalCount) SuccessGreen else PinkPrimary,
                                trackColor = PinkPastel,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                items(module.options) { option ->
                    val isRead = option.id in completedIds
                    OptionListCard(
                        option = option,
                        isRead = isRead,
                        onClick = { onOpenOption(option.id) }
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                Button(
                    onClick = { onOpenOption(nextUnreadOption.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(54.dp)
                        .testTag("continue_reading_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PinkPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Lanjut Membaca",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialDetailScreen(
    moduleId: Int,
    optionId: String,
    progressMap: Map<String, OptionProgress>,
    completedDialogTitle: String?,
    onDismissCompletedDialog: () -> Unit,
    onBackClick: () -> Unit,
    onSelectOtherOption: (String) -> Unit,
    onCompleteAndContinue: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val module = PakarContent.modules.firstOrNull { it.id == moduleId } ?: return
    val option = module.options.firstOrNull { it.id == optionId } ?: module.options.first()
    val completedIds = progressMap.filterValues { it.completed }.keys
    val isAlreadyRead = option.id in completedIds
    val totalParts = module.options.size

    var showGeneSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PinkBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Safe Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bagian ${option.orderIndex} dari $totalParts",
                            style = MaterialTheme.typography.labelLarge,
                            color = PinkPrimary
                        )
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { option.orderIndex.toFloat() / totalParts.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = PinkPrimary,
                    trackColor = PinkPastel,
                    strokeCap = StrokeCap.Round
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                item {
                    MaterialIllustrationCard(illustrationType = option.illustrationType)
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, PinkOutline),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (option.introParagraph != null) {
                                Text(
                                    text = option.introParagraph,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                            }

                            option.points.forEach { point ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PinkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = point,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                            }

                            option.numberedSteps.forEachIndexed { idx, step ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PinkPastel,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = PinkPrimaryDark
                                            )
                                        }
                                    }
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (option.note != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = PinkPastelLight,
                                    border = BorderStroke(1.dp, PinkOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = PinkPrimaryDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = option.note,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = PinkPrimaryDark
                                        )
                                    }
                                }
                            }

                            if (option.citations.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = PinkPastel
                                ) {
                                    Text(
                                        text = "Sitasi: ${option.citations.joinToString("; ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = PinkPrimaryDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (option.hasGeneModal) {
                    item {
                        OutlinedButton(
                            onClick = { showGeneSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("gene_info_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, PinkPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkPrimary)
                        ) {
                            Icon(Icons.Rounded.Biotech, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = PakarContent.geneInfo.buttonLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (option.expandableSymptoms.isNotEmpty()) {
                    items(option.expandableSymptoms) { symptom ->
                        var expanded by remember(symptom.id) { mutableStateOf(false) }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { expanded = !expanded }
                                .testTag("symptom_card_${symptom.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, if (expanded) PinkPrimary else PinkOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = PinkPastel,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "${symptom.number}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = PinkPrimaryDark
                                                )
                                            }
                                        }
                                        Text(
                                            text = symptom.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimary
                                        )
                                    }
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (expanded) "Tutup penjelasan" else "Buka penjelasan",
                                        tint = PinkPrimary
                                    )
                                }
                                AnimatedVisibility(visible = expanded) {
                                    Text(
                                        text = symptom.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pilihan Lain dalam Materi Ini",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                items(module.options.filter { it.id != option.id }) { other ->
                    OptionListCard(
                        option = other,
                        isRead = other.id in completedIds,
                        onClick = { onSelectOtherOption(other.id) }
                    )
                }

                if (isAlreadyRead) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = SuccessPastel,
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Text(
                                    text = "Bagian ini sudah kamu baca",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PinkOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Text("Kembali")
                    }
                    Button(
                        onClick = { onCompleteAndContinue(null) },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp)
                            .testTag("complete_and_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PinkPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Selesai & Lanjut",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showGeneSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGeneSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = PakarContent.geneInfo.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PinkPrimaryDark
                )
                PakarContent.geneInfo.points.forEach { pt ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("•", color = PinkPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = pt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PinkPastelLight,
                    border = BorderStroke(1.dp, PinkOutline)
                ) {
                    Text(
                        text = PakarContent.geneInfo.note,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = PinkPrimaryDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text(
                    text = "Sitasi: ${PakarContent.geneInfo.citations.joinToString("; ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(
                    onClick = { showGeneSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Tutup")
                }
            }
        }
    }

    if (completedDialogTitle != null) {
        AlertDialog(
            onDismissRequest = onDismissCompletedDialog,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Materi sudah selesai dibaca.",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Seluruh bagian pada materi \"$completedDialogTitle\" telah selesai kamu baca. Kamu bisa membacanya kembali kapan saja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissCompletedDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Baik")
                }
            }
        )
    }
}

@Composable
private fun OptionListCard(
    option: MaterialOption,
    isRead: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("option_card_${option.id}"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (isRead) SuccessGreen.copy(alpha = 0.45f) else PinkOutline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isRead) SuccessPastel else PinkPastel,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = if (isRead) SuccessGreen else PinkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = option.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = option.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2
                )
            }

            Icon(
                imageVector = if (isRead) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = if (isRead) "Sudah dibaca" else "Buka bagian",
                tint = if (isRead) SuccessGreen else PinkPrimary
            )
        }
    }
}
