package id.ac.umpku.pakar.feature.quiz

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarBackButton
import id.ac.umpku.pakar.core.designsystem.PakarBanner
import id.ac.umpku.pakar.core.designsystem.PakarBannerKind
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarChoiceCard
import id.ac.umpku.pakar.core.designsystem.PakarDialog
import id.ac.umpku.pakar.core.designsystem.PakarEmptyState
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIconBadge
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarLottie
import id.ac.umpku.pakar.core.designsystem.PakarMotion
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarProgressBar
import id.ac.umpku.pakar.core.designsystem.PakarProgressRing
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTextButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.pakarPressable
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.core.designsystem.rememberReducedMotion
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Kuis hidup (Fase U5 plan-ui-ux.md): kartu Benar/Salah membesar dan
 * berwarna saat dipilih, soal bergeser searah navigasi, indikator nomor
 * bergerak spring, konfirmasi PakarDialog, hasil dirayakan Lottie buatan
 * sendiri, lembar jawaban dan riwayat stagger. Isi soal, kunci, alur
 * kirim, dan skor resmi server tidak berubah.
 */

/** Format persen skor tanpa nol berlebih: 78,57 / 100 / 50. */
fun formatScorePercent(percent: Double): String {
    val text = String.format(Locale("id", "ID"), "%.2f", percent)
        .trimEnd('0').trimEnd(',')
    return "$text%"
}

/** Waktu server ISO (UTC) ditampilkan dalam zona perangkat, Bahasa Indonesia. */
fun formatAttemptDate(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
    val date = runCatching { parser.parse(iso.take(19)) }.getOrNull()
        ?: return iso.take(10)
    return SimpleDateFormat("d MMMM yyyy, HH.mm", Locale("id", "ID")).format(date)
}

@Composable
private fun QuizHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PakarBackButton(label = stringResource(R.string.back), onClick = onBack)
        Spacer(Modifier.width(PakarTokens.Space2))
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = PakarTokens.PrimaryDark,
            modifier = Modifier.weight(1f),
        )
    }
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
        Column(modifier = Modifier.widthIn(max = PakarTokens.ScreenContentMaxWidth).fillMaxWidth()) {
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

/** Chip nomor pernyataan: saat ini membesar spring, terjawab pastel. */
@Composable
private fun NumberChip(
    number: Int,
    current: Boolean,
    answered: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (current && !reduced) 1.12f else 1f,
        animationSpec = PakarMotion.springIndicator(),
        label = "quizNumberScale",
    )
    val container by animateColorAsState(
        targetValue = when {
            current -> PakarTokens.Primary
            answered -> PakarTokens.PrimaryPastel
            else -> PakarTokens.Surface
        },
        animationSpec = PakarMotion.springGentle(),
        label = "quizNumberColor",
    )
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(container)
            .border(
                width = if (current) PakarTokens.BorderThick else PakarTokens.BorderThin,
                color = if (current) PakarTokens.PrimaryDark
                else PakarTokens.Outline,
                shape = CircleShape,
            )
            .pakarPressable(onClick = onClick)
            .semantics {
                contentDescription = "Pernyataan $number" +
                    if (answered) ", sudah dijawab" else ", belum dijawab"
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$number",
            color = when {
                current -> Color.White
                answered -> PakarTokens.PrimaryDark
                else -> PakarTokens.TextSecondary
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (current) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}

/**
 * Layar pengerjaan kuis: indikator nomor yang bisa diketuk, kartu
 * pernyataan bergeser, Benar/Salah hidup, sebelum/selanjutnya,
 * peringatan soal kosong, konfirmasi selesai, konfirmasi keluar.
 */
@Composable
fun QuizScreen(
    submitting: Boolean,
    errorMessage: String?,
    onExit: () -> Unit,
    onSubmit: (List<Boolean>) -> Unit,
) {
    val questions = PakarContent.quizQuestions
    // K3: jawaban dan posisi soal tahan rotasi/proses mati. Jawaban
    // disimpan sebagai kode Int (-1 kosong, 0 Salah, 1 Benar).
    val answers = rememberSaveable(
        saver = listSaver<SnapshotStateList<Boolean?>, Int>(
            save = { list -> list.map { if (it == null) -1 else if (it) 1 else 0 } },
            restore = { codes ->
                mutableStateListOf<Boolean?>().apply {
                    repeat(questions.size) { i ->
                        add(when (codes.getOrNull(i)) {
                            1 -> true
                            0 -> false
                            else -> null
                        })
                    }
                }
            },
        ),
    ) {
        mutableStateListOf<Boolean?>().apply { repeat(questions.size) { add(null) } }
    }
    var index by rememberSaveable { mutableStateOf(0) }
    var showUnanswered by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    var showExit by rememberSaveable { mutableStateOf(false) }
    val answeredCount = answers.count { it != null }
    val unanswered = answers.indices.filter { answers[it] == null }
    val reduced = rememberReducedMotion()

    fun requestExit() {
        if (answeredCount == 0) onExit() else showExit = true
    }
    fun requestFinish() {
        if (unanswered.isNotEmpty()) showUnanswered = true else showConfirm = true
    }

    ScreenColumn {
        QuizHeader(stringResource(R.string.home_quiz_title)) { requestExit() }
        Spacer(Modifier.height(PakarTokens.Space2))
        Text(
            stringResource(R.string.quiz_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = PakarTokens.TextSecondary,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        Row(
            modifier = Modifier.fillMaxWidth().pakarStaggerEnter(1),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(
                    R.string.quiz_position, index + 1, questions.size,
                    answeredCount,
                ),
                style = MaterialTheme.typography.titleMedium,
                color = PakarTokens.PrimaryDark,
                modifier = Modifier.weight(1f),
            )
            PillLabel("$answeredCount/${questions.size}")
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        PakarProgressBar(
            fraction = answeredCount.toFloat() / questions.size,
            modifier = Modifier.pakarStaggerEnter(1),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        Column(
            verticalArrangement = Arrangement.spacedBy(PakarTokens.Space2),
            modifier = Modifier.pakarStaggerEnter(2),
        ) {
            questions.indices.chunked(7).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space2)) {
                    row.forEach { i ->
                        NumberChip(
                            number = i + 1,
                            current = i == index,
                            answered = answers[i] != null,
                            modifier = Modifier.weight(1f),
                        ) { index = i }
                    }
                }
            }
        }
        Spacer(Modifier.height(PakarTokens.Space5))
        AnimatedContent(
            targetState = index,
            transitionSpec = {
                val forward = targetState >= initialState
                val direction = if (forward) 1 else -1
                if (reduced) {
                    fadeIn(tween(PakarTokens.DurationFast)) togetherWith
                        fadeOut(tween(PakarTokens.DurationFast))
                } else {
                    (slideInHorizontally(
                        animationSpec = tween(
                            PakarTokens.DurationNormal,
                            easing = PakarMotion.EaseOut,
                        ),
                        initialOffsetX = { direction * it / 6 },
                    ) + fadeIn(
                        tween(PakarTokens.DurationNormal),
                    )) togetherWith (slideOutHorizontally(
                        animationSpec = tween(
                            PakarTokens.DurationFast,
                            easing = PakarMotion.EaseIn,
                        ),
                        targetOffsetX = { -direction * it / 8 },
                    ) + fadeOut(tween(PakarTokens.DurationFast)))
                }
            },
            label = "quizQuestion",
        ) { current ->
            Column {
                PakarCard(containerColor = PakarTokens.PrimaryPastelSoft) {
                    Column {
                        PillLabel(
                            stringResource(
                                R.string.quiz_statement_label, current + 1,
                            ),
                        )
                        Spacer(Modifier.height(PakarTokens.Space3))
                        Text(
                            questions[current].statement,
                            style = MaterialTheme.typography.titleLarge,
                            color = PakarTokens.TextPrimary,
                        )
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space4))
                Row(horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space3)) {
                    listOf(true to R.string.quiz_true, false to R.string.quiz_false)
                        .forEach { (value, labelRes) ->
                            val selected = answers[current] == value
                            PakarChoiceCard(
                                selected = selected,
                                onClick = { answers[current] = value },
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                        .height(72.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Box(
                                        modifier = Modifier.size(PakarTokens.BadgeMedium)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) {
                                                    PakarTokens.Primary
                                                } else {
                                                    PakarTokens.PrimaryPastel
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        PakarIcon(
                                            if (value) PakarIcons.Check
                                            else PakarIcons.Close,
                                            contentDescription = null,
                                            tint = if (selected) Color.White
                                            else PakarTokens.Primary,
                                            size = PakarTokens.IconSizeSmall,
                                        )
                                    }
                                    Spacer(Modifier.height(PakarTokens.Space2))
                                    Text(
                                        stringResource(labelRes),
                                        style = MaterialTheme.typography
                                            .titleMedium,
                                        color = if (selected) {
                                            PakarTokens.PrimaryDark
                                        } else {
                                            PakarTokens.TextPrimary
                                        },
                                        fontWeight = if (selected) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.SemiBold
                                        },
                                    )
                                }
                            }
                        }
                }
            }
        }
        if (errorMessage != null) {
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarBanner(message = errorMessage, kind = PakarBannerKind.Error)
        }
        Spacer(Modifier.height(PakarTokens.Space6))
        Row(horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space3)) {
            PakarSecondaryButton(
                text = stringResource(R.string.quiz_previous),
                onClick = { if (index > 0) index-- },
                enabled = index > 0 && !submitting,
                icon = PakarIcons.Back,
                modifier = Modifier.weight(1f),
            )
            if (index < questions.lastIndex) {
                PakarPrimaryButton(
                    text = stringResource(R.string.quiz_next),
                    onClick = { index++ },
                    enabled = !submitting,
                    icon = PakarIcons.Forward,
                    iconAtEnd = true,
                    modifier = Modifier.weight(1f),
                )
            } else {
                PakarPrimaryButton(
                    text = stringResource(
                        if (submitting) R.string.quiz_submitting
                        else R.string.quiz_finish,
                    ),
                    onClick = { requestFinish() },
                    loading = submitting,
                    icon = PakarIcons.Check,
                    iconAtEnd = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (index < questions.lastIndex) {
            Spacer(Modifier.height(PakarTokens.Space3))
            PakarSecondaryButton(
                text = stringResource(
                    if (submitting) R.string.quiz_submitting
                    else R.string.quiz_finish,
                ),
                onClick = { requestFinish() },
                enabled = !submitting,
                icon = PakarIcons.Check,
            )
        }
    }

    if (showUnanswered) {
        PakarDialog(
            title = stringResource(R.string.quiz_unanswered_title),
            body = stringResource(
                R.string.quiz_unanswered_body, unanswered.size,
            ),
            confirmText = stringResource(R.string.quiz_unanswered_ok),
            onConfirm = { showUnanswered = false },
            onDismiss = { showUnanswered = false },
            icon = PakarIcons.Info,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(PakarTokens.Space2)) {
                unanswered.chunked(5).forEach { row ->
                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(PakarTokens.Space2),
                    ) {
                        row.forEach { i ->
                            Box(
                                modifier = Modifier.size(PakarTokens.TouchTarget)
                                    .clip(CircleShape)
                                    .background(PakarTokens.PrimaryPastel)
                                    .border(
                                        PakarTokens.BorderThin, PakarTokens.Outline, CircleShape,
                                    )
                                    .pakarPressable {
                                        index = i
                                        showUnanswered = false
                                    }
                                    .semantics {
                                        contentDescription =
                                            "Ke pernyataan ${i + 1}"
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${i + 1}",
                                    color = PakarTokens.PrimaryDark,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showConfirm) {
        PakarDialog(
            title = stringResource(R.string.quiz_confirm_title),
            body = stringResource(R.string.quiz_confirm_body),
            confirmText = stringResource(R.string.quiz_confirm_yes),
            onConfirm = {
                showConfirm = false
                onSubmit(answers.map { it ?: false })
            },
            onDismiss = { showConfirm = false },
            dismissText = stringResource(R.string.quiz_confirm_no),
            icon = PakarIcons.ListChecks,
        )
    }
    if (showExit) {
        PakarDialog(
            title = stringResource(R.string.quiz_exit_title),
            body = stringResource(R.string.quiz_exit_body),
            confirmText = stringResource(R.string.quiz_exit_yes),
            onConfirm = {
                showExit = false
                onExit()
            },
            onDismiss = { showExit = false },
            dismissText = stringResource(R.string.quiz_exit_no),
            icon = PakarIcons.Logout,
        )
    }
}

/**
 * Unduh/bagikan PDF hasil kuis (Fase 6). Simpan ke Downloads; Android 9 ke
 * bawah meminta izin penyimpanan dulu, Android 10+ MediaStore tanpa izin.
 */
@Composable
fun QuizPdfActions(attempt: QuizAttempt, participantName: String, isFirstAttempt: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var feedback by remember(attempt.id) { mutableStateOf<String?>(null) }
    var busy by remember(attempt.id) { mutableStateOf(false) }
    val savedText = stringResource(R.string.quiz_pdf_saved, QuizPdf.fileName(attempt))
    val failedText = stringResource(R.string.quiz_pdf_failed)
    val permissionText = stringResource(R.string.quiz_pdf_permission)

    fun download() {
        if (busy) return
        busy = true
        feedback = null
        scope.launch {
            feedback = runCatching {
                withContext(Dispatchers.IO) {
                    QuizPdf.saveToDownloads(context, attempt, participantName, isFirstAttempt)
                }
                savedText
            }.getOrElse { failedText }
            busy = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) download() else feedback = permissionText
    }

    PakarSecondaryButton(
        text = stringResource(R.string.quiz_pdf_download),
        onClick = {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                download()
            }
        },
        enabled = !busy,
        icon = PakarIcons.Download,
    )
    Spacer(Modifier.height(PakarTokens.Space3))
    PakarSecondaryButton(
        text = stringResource(R.string.quiz_pdf_share),
        onClick = {
            feedback = runCatching {
                QuizPdf.share(context, attempt, participantName, isFirstAttempt)
                null
            }.getOrElse { failedText }
        },
        enabled = !busy,
        icon = PakarIcons.Share,
    )
    if (feedback != null) {
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarBanner(message = feedback, kind = PakarBannerKind.Info)
    }
}

/** Hasil satu pengerjaan: Lottie perayaan, kategori, cincin persen, ringkasan. */
@Composable
fun QuizResultScreen(
    attempt: QuizAttempt,
    participantName: String,
    isFirstAttempt: Boolean,
    onShowAnswers: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
) {
    val color = categoryColor(attempt.category)
    ScreenColumn {
        Row(
            modifier = Modifier.fillMaxWidth().pakarStaggerEnter(0),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PakarIconBadge(PakarIcons.Ribbon, badgeSize = PakarTokens.BadgeLarge)
            Spacer(Modifier.width(PakarTokens.Space3))
            Text(
                stringResource(R.string.quiz_result_title),
                style = MaterialTheme.typography.headlineMedium,
                color = PakarTokens.PrimaryDark,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space5))
        PakarCard(
            containerColor = PakarTokens.PrimaryPastelSoft,
            modifier = Modifier.pakarStaggerEnter(1),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(vertical = PakarTokens.Space2),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // P10: perayaan menyesuaikan kategori. Skor rendah
                // tanpa Lottie perayaan, diganti ikon hati penyemangat.
                Box(contentAlignment = Alignment.Center) {
                    if (attempt.category != "Kurang") {
                        PakarLottie(
                            animationRes = R.raw.lottie_celebration,
                            animationSize = if (attempt.category == "Baik") {
                                150.dp
                            } else {
                                110.dp
                            },
                        )
                    }
                    PakarIcon(
                        if (attempt.category == "Kurang") {
                            PakarIcons.Heart
                        } else {
                            PakarIcons.Ribbon
                        },
                        contentDescription = null,
                        tint = color,
                        size = PakarTokens.Space10,
                    )
                }
                PillLabel(
                    attempt.category,
                    containerColor = categoryPastel(attempt.category),
                    contentColor = color,
                )
                Spacer(Modifier.height(PakarTokens.Space3))
                Text(
                    stringResource(
                        when (attempt.category) {
                            "Baik" -> R.string.quiz_celebration_baik
                            "Cukup" -> R.string.quiz_celebration_cukup
                            else -> R.string.quiz_celebration_kurang
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(PakarTokens.Space4))
                PakarProgressRing(
                    fraction = (attempt.scorePercent / 100.0).toFloat(),
                    ringSize = 128.dp,
                    strokeWidth = 12.dp,
                )
                Spacer(Modifier.height(PakarTokens.Space3))
                Text(
                    formatScorePercent(attempt.scorePercent),
                    style = MaterialTheme.typography.displaySmall,
                    color = PakarTokens.Primary,
                )
                Spacer(Modifier.height(PakarTokens.Space3))
                Text(
                    stringResource(
                        R.string.quiz_result_counts,
                        attempt.correctCount, attempt.wrongCount,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = PakarTokens.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(PakarTokens.Space2))
                Text(
                    stringResource(R.string.quiz_result_participant, participantName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                val date = formatAttemptDate(attempt.completedAt)
                if (date.isNotEmpty()) {
                    Spacer(Modifier.height(PakarTokens.Space1))
                    Text(
                        date,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
                // K4: fase pengerjaan dicatat apa adanya dari server.
                val materialsDone = attempt.materialsCompletedBefore
                if (materialsDone != null) {
                    Spacer(Modifier.height(PakarTokens.Space1))
                    Text(
                        if (materialsDone) {
                            stringResource(R.string.quiz_phase_after_materials)
                        } else {
                            stringResource(
                                R.string.quiz_phase_before_materials,
                                attempt.sectionsCompletedBefore ?: 0,
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarCard(modifier = Modifier.pakarStaggerEnter(2)) {
            Row(verticalAlignment = Alignment.Top) {
                PakarIconBadge(
                    if (isFirstAttempt) PakarIcons.ShieldCheck
                    else PakarIcons.Refresh,
                )
                Spacer(Modifier.width(PakarTokens.Space3))
                Text(
                    stringResource(
                        if (isFirstAttempt) R.string.quiz_first_note
                        else R.string.quiz_repeat_note,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Spacer(Modifier.height(PakarTokens.Space6))
        Column(modifier = Modifier.pakarStaggerEnter(3)) {
            PakarPrimaryButton(
                text = stringResource(R.string.quiz_show_answers),
                onClick = onShowAnswers,
                icon = PakarIcons.ListChecks,
            )
            Spacer(Modifier.height(PakarTokens.Space3))
            QuizPdfActions(attempt, participantName, isFirstAttempt)
            Spacer(Modifier.height(PakarTokens.Space3))
            PakarSecondaryButton(
                text = stringResource(R.string.quiz_retry),
                onClick = onRetry,
                icon = PakarIcons.Retry,
            )
            Spacer(Modifier.height(PakarTokens.Space2))
            PakarTextButton(
                text = stringResource(R.string.quiz_back_home),
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Lembar jawaban: pernyataan, jawabanmu, kunci, nilai, dan pembahasan. */
@Composable
fun QuizAnswerSheetScreen(
    attempt: QuizAttempt,
    onBack: () -> Unit,
    participantName: String = "",
    isFirstAttempt: Boolean = false,
) {
    ScreenColumn {
        QuizHeader(stringResource(R.string.quiz_answers_title), onBack)
        Spacer(Modifier.height(PakarTokens.Space2))
        Text(
            stringResource(
                R.string.quiz_answers_summary,
                formatScorePercent(attempt.scorePercent), attempt.category,
                attempt.correctCount, PakarContent.quizQuestions.size,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = PakarTokens.TextSecondary,
            modifier = Modifier.pakarStaggerEnter(0),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarContent.quizQuestions.forEachIndexed { i, question ->
            val mine = attempt.answers.getOrNull(i)
            val correct = mine == question.answerKey
            PakarCard(
                containerColor = if (correct) {
                    PakarTokens.SuccessPastel
                } else {
                    PakarTokens.ErrorPastel
                },
                modifier = Modifier.pakarStaggerEnter(i + 1),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            if (correct) PakarIcons.CircleCheck
                            else PakarIcons.CircleX,
                            contentDescription = null,
                            tint = if (correct) PakarTokens.Success
                            else PakarTokens.Error,
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        PillLabel(
                            stringResource(R.string.quiz_statement_label, i + 1) +
                                " • " + stringResource(
                                    if (correct) R.string.quiz_answer_correct
                                    else R.string.quiz_answer_wrong,
                                ),
                            containerColor = PakarTokens.Surface,
                            contentColor = if (correct) PakarTokens.Success
                            else PakarTokens.Error,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
                    Text(
                        question.statement,
                        style = MaterialTheme.typography.titleMedium,
                        color = PakarTokens.TextPrimary,
                    )
                    Spacer(Modifier.height(PakarTokens.Space3))
                    Row(horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space2)) {
                        PillLabel(
                            stringResource(
                                R.string.quiz_your_answer,
                                stringResource(
                                    if (mine == true) R.string.quiz_true
                                    else R.string.quiz_false,
                                ),
                            ),
                            containerColor = PakarTokens.Surface,
                            contentColor = PakarTokens.PrimaryDark,
                        )
                        PillLabel(
                            stringResource(
                                R.string.quiz_answer_key,
                                stringResource(
                                    if (question.answerKey) R.string.quiz_true
                                    else R.string.quiz_false,
                                ),
                            ),
                            containerColor = PakarTokens.Surface,
                            contentColor = PakarTokens.TextSecondary,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space3))
                    Text(
                        question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(PakarTokens.Space3))
        }
        QuizPdfActions(attempt, participantName, isFirstAttempt)
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarSecondaryButton(
            text = stringResource(R.string.back),
            onClick = onBack,
            icon = PakarIcons.Back,
        )
    }
}

/** Riwayat pengerjaan kuis; pengerjaan pertama ditandai skor analisis. */
@Composable
fun QuizHistoryScreen(
    attempts: List<QuizAttempt>,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onOpen: (QuizAttempt) -> Unit,
) {
    ScreenColumn {
        QuizHeader(stringResource(R.string.quiz_history_title), onBack)
        Spacer(Modifier.height(PakarTokens.Space4))
        if (attempts.isEmpty()) {
            PakarEmptyState(
                icon = PakarIcons.Clock,
                title = stringResource(R.string.quiz_history_empty_title),
                body = stringResource(R.string.quiz_history_empty_body),
                actionText = stringResource(R.string.quiz_start),
                actionIcon = PakarIcons.Quiz,
                onAction = onStart,
            )
        } else {
            attempts.forEachIndexed { i, attempt ->
                PakarCard(
                    onClick = { onOpen(attempt) },
                    modifier = Modifier.pakarStaggerEnter(i),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIconBadge(
                            if (i == 0) PakarIcons.ShieldCheck
                            else PakarIcons.Clock,
                        )
                        Spacer(Modifier.width(PakarTokens.Space3))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.quiz_history_item, i + 1),
                                style = MaterialTheme.typography.titleMedium,
                                color = PakarTokens.TextPrimary,
                            )
                            if (i == 0) {
                                Spacer(Modifier.height(PakarTokens.Space1))
                                PillLabel(
                                    stringResource(R.string.quiz_history_first),
                                )
                            }
                            Spacer(Modifier.height(PakarTokens.Space1))
                            Text(
                                formatAttemptDate(attempt.completedAt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PakarTokens.TextSecondary,
                            )
                            Text(
                                stringResource(
                                    R.string.quiz_result_counts,
                                    attempt.correctCount, attempt.wrongCount,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = PakarTokens.TextSecondary,
                            )
                        }
                        Spacer(Modifier.width(PakarTokens.Space2))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatScorePercent(attempt.scorePercent),
                                style = MaterialTheme.typography.titleLarge,
                                color = PakarTokens.Primary,
                            )
                            Spacer(Modifier.height(PakarTokens.Space1))
                            PillLabel(
                                attempt.category,
                                containerColor = categoryPastel(attempt.category),
                                contentColor = categoryColor(attempt.category),
                            )
                        }
                        Spacer(Modifier.width(PakarTokens.Space1))
                        PakarIcon(
                            PakarIcons.ChevronRight,
                            contentDescription = null,
                            tint = PakarTokens.TextMuted,
                            size = PakarTokens.IconSizeSmall,
                        )
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
            Spacer(Modifier.height(PakarTokens.Space3))
            PakarPrimaryButton(
                text = stringResource(R.string.quiz_retry),
                onClick = onStart,
                icon = PakarIcons.Retry,
            )
        }
    }
}
