package id.ac.umpku.pakar.feature.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarColors
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.QuizAttempt
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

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
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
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

/**
 * Layar pengerjaan kuis (Fase 4): indikator nomor yang bisa diketuk, kartu
 * pernyataan, Benar/Salah, sebelum/selanjutnya, peringatan soal kosong,
 * konfirmasi selesai, konfirmasi keluar di tengah pengerjaan.
 */
@Composable
fun QuizScreen(
    submitting: Boolean,
    errorMessage: String?,
    onExit: () -> Unit,
    onSubmit: (List<Boolean>) -> Unit,
) {
    val questions = PakarContent.quizQuestions
    val answers = remember {
        mutableStateListOf<Boolean?>().apply { repeat(questions.size) { add(null) } }
    }
    var index by remember { mutableStateOf(0) }
    var showUnanswered by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var showExit by remember { mutableStateOf(false) }
    val answeredCount = answers.count { it != null }
    val unanswered = answers.indices.filter { answers[it] == null }

    fun requestExit() {
        if (answeredCount == 0) onExit() else showExit = true
    }
    fun requestFinish() {
        if (unanswered.isNotEmpty()) showUnanswered = true else showConfirm = true
    }

    ScreenColumn {
        QuizHeader(stringResource(R.string.home_quiz_title)) { requestExit() }
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.quiz_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(
                R.string.quiz_position, index + 1, questions.size, answeredCount,
            ),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { answeredCount.toFloat() / questions.size },
            modifier = Modifier.fillMaxWidth().height(10.dp)
                .clip(RoundedCornerShape(99.dp)),
        )
        Spacer(Modifier.height(14.dp))
        // Indikator nomor: saat ini pink penuh, terjawab pastel, kosong putih.
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            questions.indices.chunked(7).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val current = i == index
                        val answered = answers[i] != null
                        val bg = when {
                            current -> MaterialTheme.colorScheme.primary
                            answered -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val fg = when {
                            current -> MaterialTheme.colorScheme.onPrimary
                            answered -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape)
                                .background(bg)
                                .border(
                                    1.dp, MaterialTheme.colorScheme.outline,
                                    CircleShape,
                                )
                                .clickable(role = Role.Button) { index = i }
                                .semantics {
                                    contentDescription = "Pernyataan ${i + 1}" +
                                        if (answered) ", sudah dijawab"
                                        else ", belum dijawab"
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${i + 1}",
                                color = fg,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    stringResource(R.string.quiz_statement_label, index + 1),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    questions[index].statement,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(true to R.string.quiz_true, false to R.string.quiz_false)
                .forEach { (value, labelRes) ->
                    val selected = answers[index] == value
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).height(64.dp)
                            .border(
                                if (selected) 2.dp else 1.dp,
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(16.dp),
                            )
                            .clickable(role = Role.Button) {
                                answers[index] = value
                            }
                            .semantics { this.selected = selected },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PakarIcon(
                                    if (value) PakarIcons.Check else PakarIcons.Close,
                                    contentDescription = null,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    stringResource(labelRes),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                            }
                        }
                    }
                }
        }
        if (errorMessage != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { if (index > 0) index-- },
                enabled = index > 0 && !submitting,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                PakarIcon(PakarIcons.Back, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.quiz_previous), maxLines = 1, softWrap = false)
            }
            if (index < questions.lastIndex) {
                Button(
                    onClick = { index++ },
                    enabled = !submitting,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(99.dp),
                ) {
                    Text(stringResource(R.string.quiz_next), maxLines = 1, softWrap = false)
                    Spacer(Modifier.width(8.dp))
                    PakarIcon(PakarIcons.Forward, contentDescription = null)
                }
            } else {
                Button(
                    onClick = { requestFinish() },
                    enabled = !submitting,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(99.dp),
                ) {
                    Text(
                        stringResource(
                            if (submitting) R.string.quiz_submitting
                            else R.string.quiz_finish,
                        ),
                    )
                }
            }
        }
        if (index < questions.lastIndex) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { requestFinish() },
                enabled = !submitting,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(99.dp),
            ) {
                Text(
                    stringResource(
                        if (submitting) R.string.quiz_submitting
                        else R.string.quiz_finish,
                    ),
                )
            }
        }
    }

    if (showUnanswered) {
        AlertDialog(
            onDismissRequest = { showUnanswered = false },
            title = { Text(stringResource(R.string.quiz_unanswered_title)) },
            text = {
                Column {
                    Text(
                        stringResource(
                            R.string.quiz_unanswered_body, unanswered.size,
                        ),
                    )
                    Spacer(Modifier.height(12.dp))
                    unanswered.chunked(5).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { i ->
                                Box(
                                    modifier = Modifier.size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme
                                                .primaryContainer,
                                        )
                                        .clickable(role = Role.Button) {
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
                                        color = MaterialTheme.colorScheme
                                            .onPrimaryContainer,
                                        style = MaterialTheme.typography
                                            .titleMedium,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUnanswered = false }) {
                    Text(stringResource(R.string.quiz_unanswered_ok))
                }
            },
        )
    }
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(stringResource(R.string.quiz_confirm_title)) },
            text = { Text(stringResource(R.string.quiz_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onSubmit(answers.map { it ?: false })
                }) { Text(stringResource(R.string.quiz_confirm_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text(stringResource(R.string.quiz_confirm_no))
                }
            },
        )
    }
    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text(stringResource(R.string.quiz_exit_title)) },
            text = { Text(stringResource(R.string.quiz_exit_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showExit = false
                    onExit()
                }) { Text(stringResource(R.string.quiz_exit_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showExit = false }) {
                    Text(stringResource(R.string.quiz_exit_no))
                }
            },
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

    OutlinedButton(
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
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(99.dp),
    ) {
        PakarIcon(PakarIcons.Download, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.quiz_pdf_download))
    }
    Spacer(Modifier.height(12.dp))
    OutlinedButton(
        onClick = {
            feedback = runCatching {
                QuizPdf.share(context, attempt, participantName, isFirstAttempt)
                null
            }.getOrElse { failedText }
        },
        enabled = !busy,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(99.dp),
    ) {
        PakarIcon(PakarIcons.Share, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.quiz_pdf_share))
    }
    feedback?.let {
        Spacer(Modifier.height(10.dp))
        Text(
            it,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Hasil satu pengerjaan: kategori, persen, benar/salah, ringkasan peserta. */
@Composable
fun QuizResultScreen(
    attempt: QuizAttempt,
    participantName: String,
    isFirstAttempt: Boolean,
    onShowAnswers: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
) {
    val categoryColor = when (attempt.category) {
        "Baik" -> PakarColors.Success
        "Cukup" -> PakarColors.Warning
        else -> PakarColors.Error
    }
    ScreenColumn {
        Text(
            stringResource(R.string.quiz_result_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(20.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PakarIcon(
                    PakarIcons.Ribbon,
                    contentDescription = null,
                    tint = categoryColor,
                    size = PakarTokens.Space10,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    attempt.category,
                    style = MaterialTheme.typography.headlineMedium,
                    color = categoryColor,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    formatScorePercent(attempt.scorePercent),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(
                        R.string.quiz_result_counts,
                        attempt.correctCount, attempt.wrongCount,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.quiz_result_participant, participantName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                val date = formatAttemptDate(attempt.completedAt)
                if (date.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        date,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                stringResource(
                    if (isFirstAttempt) R.string.quiz_first_note
                    else R.string.quiz_repeat_note,
                ),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onShowAnswers,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.ListChecks, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.quiz_show_answers))
        }
        Spacer(Modifier.height(12.dp))
        QuizPdfActions(attempt, participantName, isFirstAttempt)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.Retry, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.quiz_retry))
        }
        Spacer(Modifier.height(12.dp))
        TextButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            PakarIcon(PakarIcons.Home, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.quiz_back_home))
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
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(
                R.string.quiz_answers_summary,
                formatScorePercent(attempt.scorePercent), attempt.category,
                attempt.correctCount, PakarContent.quizQuestions.size,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        PakarContent.quizQuestions.forEachIndexed { i, question ->
            val mine = attempt.answers.getOrNull(i)
            val correct = mine == question.answerKey
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (correct) {
                        PakarColors.SuccessPastel
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            if (correct) PakarIcons.CircleCheck
                            else PakarIcons.CircleX,
                            contentDescription = null,
                            tint = if (correct) PakarColors.Success
                            else PakarColors.Error,
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.quiz_statement_label, i + 1) +
                                " • " + stringResource(
                                    if (correct) R.string.quiz_answer_correct
                                    else R.string.quiz_answer_wrong,
                                ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (correct) PakarColors.Success
                            else PakarColors.Error,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        question.statement,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(
                            R.string.quiz_your_answer,
                            stringResource(
                                if (mine == true) R.string.quiz_true
                                else R.string.quiz_false,
                            ),
                        ) + " • " + stringResource(
                            R.string.quiz_answer_key,
                            stringResource(
                                if (question.answerKey) R.string.quiz_true
                                else R.string.quiz_false,
                            ),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        question.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        QuizPdfActions(attempt, participantName, isFirstAttempt)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) { Text(stringResource(R.string.back)) }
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
        Spacer(Modifier.height(16.dp))
        if (attempts.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    PakarIcon(
                        PakarIcons.Clock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.quiz_history_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.quiz_history_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            attempts.forEachIndexed { i, attempt ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                        .clickable(role = Role.Button) { onOpen(attempt) },
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    R.string.quiz_history_item, i + 1,
                                ) + if (i == 0) {
                                    " • " + stringResource(
                                        R.string.quiz_history_first,
                                    )
                                } else {
                                    ""
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                formatAttemptDate(attempt.completedAt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(
                                    R.string.quiz_result_counts,
                                    attempt.correctCount, attempt.wrongCount,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                formatScorePercent(attempt.scorePercent),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                attempt.category,
                                style = MaterialTheme.typography.bodyMedium,
                                color = when (attempt.category) {
                                    "Baik" -> PakarColors.Success
                                    "Cukup" -> PakarColors.Warning
                                    else -> PakarColors.Error
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            Text(
                stringResource(
                    if (attempts.isEmpty()) R.string.quiz_start
                    else R.string.quiz_retry,
                ),
            )
        }
    }
}
