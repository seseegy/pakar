package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.content.PakarContent
import com.example.data.repository.QuizAttemptRecord
import com.example.ui.components.InstitutionFooter
import com.example.ui.theme.ErrorPastel
import com.example.ui.theme.ErrorRed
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningPastel
import com.example.ui.viewmodel.PdfUiState
import com.example.ui.viewmodel.QuizSessionState
import com.example.util.PdfQuizExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuizScreen(
    quizState: QuizSessionState,
    onSelectAnswer: (questionNumber: Int, answer: Boolean) -> Unit,
    onJumpToQuestion: (index: Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = PakarContent.quizQuestions
    val currentIndex = quizState.currentQuestionIndex.coerceIn(0, questions.lastIndex)
    val currentQuestion = questions[currentIndex]
    val selectedAnswer = quizState.selectedAnswers[currentQuestion.number]
    val answeredCount = quizState.selectedAnswers.size
    val allAnswered = answeredCount == questions.size

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showIncompleteNotice by remember { mutableStateOf(false) }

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
            // Safe top header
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
                            .testTag("quiz_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kuis Kanker Payudara",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Soal ${currentQuestion.number} dari ${questions.size} • $answeredCount terjawab",
                            style = MaterialTheme.typography.bodySmall,
                            color = PinkPrimaryDark
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { answeredCount.toFloat() / questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = PinkPrimary,
                    trackColor = PinkPastel,
                    strokeCap = StrokeCap.Round
                )
            }

            // Question indicator strip
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(questions.indices.toList()) { idx ->
                    val qNum = questions[idx].number
                    val isCurrent = idx == currentIndex
                    val isAnswered = quizState.selectedAnswers.containsKey(qNum)
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { onJumpToQuestion(idx) }
                            .testTag("quiz_indicator_$qNum"),
                        shape = CircleShape,
                        color = when {
                            isCurrent -> PinkPrimary
                            isAnswered -> PinkPastel
                            else -> Color.White
                        },
                        border = BorderStroke(
                            width = if (isCurrent) 0.dp else 1.dp,
                            color = if (isAnswered) PinkPrimary else PinkOutline
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$qNum",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isCurrent -> Color.White
                                    isAnswered -> PinkPrimaryDark
                                    else -> TextSecondary
                                }
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, PinkOutline),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = PinkPastel
                        ) {
                            Text(
                                text = "Pernyataan ${currentQuestion.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PinkPrimaryDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Text(
                            text = currentQuestion.statement,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }

                QuizAnswerOptionCard(
                    label = "Benar",
                    selected = selectedAnswer == true,
                    testTag = "quiz_answer_true",
                    onClick = { onSelectAnswer(currentQuestion.number, true) }
                )

                QuizAnswerOptionCard(
                    label = "Salah",
                    selected = selectedAnswer == false,
                    testTag = "quiz_answer_false",
                    onClick = { onSelectAnswer(currentQuestion.number, false) }
                )

                if (showIncompleteNotice && !allAnswered) {
                    val firstUnansweredIdx = questions.indexOfFirst {
                        !quizState.selectedAnswers.containsKey(it.number)
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (firstUnansweredIdx >= 0) onJumpToQuestion(firstUnansweredIdx)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = WarningPastel,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Semua 14 pernyataan wajib dijawab sebelum menyelesaikan kuis. Ketuk di sini untuk menuju soal yang belum dijawab.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber,
                            modifier = Modifier.padding(12.dp)
                        )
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
                        onClick = { onJumpToQuestion(currentIndex - 1) },
                        enabled = currentIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("quiz_prev_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PinkOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Text("Sebelumnya")
                    }

                    if (currentIndex < questions.lastIndex) {
                        Button(
                            onClick = { onJumpToQuestion(currentIndex + 1) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("quiz_next_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PinkPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Selanjutnya", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (allAnswered) {
                                    showConfirmDialog = true
                                } else {
                                    showIncompleteNotice = true
                                }
                            },
                            enabled = !quizState.isSubmitting,
                            modifier = Modifier
                                .weight(1.3f)
                                .height(50.dp)
                                .testTag("quiz_finish_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (allAnswered) PinkPrimary else PinkSoftButtonFallback,
                                contentColor = Color.White
                            )
                        ) {
                            if (quizState.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Selesai Kuis", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = {
                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = PinkPrimary)
            },
            title = {
                Text(
                    text = "Selesaikan Kuis?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Kamu telah menjawab semua 14 pernyataan. Setelah diselesaikan, skor dan kunci jawaban akan ditampilkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        onSubmitQuiz()
                    },
                    modifier = Modifier.testTag("quiz_confirm_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text("Ya, Selesaikan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Periksa Lagi", color = PinkPrimaryDark)
                }
            }
        )
    }
}

private val PinkSoftButtonFallback = Color(0xFFD87A9E)

@Composable
private fun QuizAnswerOptionCard(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) PinkPastel else Color.White,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) PinkPrimary else PinkOutline),
        shadowElevation = if (selected) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) PinkPrimaryDark else TextPrimary
            )
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (selected) PinkPrimary else PinkOutline
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizResultScreen(
    attempt: QuizAttemptRecord,
    pdfState: PdfUiState,
    onDownloadPdfClick: () -> Unit,
    onClearPdfState: () -> Unit,
    onRetakeQuizClick: () -> Unit,
    onBackToHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showReviewSheet by remember { mutableStateOf(false) }

    val formattedTime = remember(attempt.completedAtMillis) {
        SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
            .format(Date(attempt.completedAtMillis))
    }

    val (catBg, catFg) = when (attempt.category) {
        "Baik" -> SuccessPastel to SuccessGreen
        "Cukup" -> WarningPastel to WarningAmber
        else -> ErrorPastel to ErrorRed
    }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Hasil Kuis",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, PinkOutline),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(PinkPastelLight, Color.White)
                            )
                        )
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = catBg
                    ) {
                        Text(
                            text = "Kategori: ${attempt.category}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = catFg,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = "${attempt.scorePercent}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimary
                    )

                    Text(
                        text = "Kamu menjawab benar ${attempt.correctCount} dari 14 pernyataan.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScorePill(label = "Benar", value = "${attempt.correctCount}", bg = SuccessPastel, fg = SuccessGreen)
                        ScorePill(label = "Salah", value = "${attempt.wrongCount}", bg = ErrorPastel, fg = ErrorRed)
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, PinkOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ringkasan Pengerjaan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimaryDark
                    )
                    Text(
                        text = "Nama Lengkap: ${attempt.fullName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Username: @${attempt.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tanggal & Waktu: $formattedTime",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PinkPastelLight,
                border = BorderStroke(1.dp, PinkOutline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = PakarContent.QUIZ_RESEARCH_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = PinkPrimaryDark
                    )
                    Text(
                        text = PakarContent.QUIZ_SOURCE,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            if (pdfState.errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorPastel
                ) {
                    Text(
                        text = pdfState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (pdfState.generatedPdf != null) {
                val pdf = pdfState.generatedPdf
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SuccessPastel,
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (pdf.savedToDownloads) {
                                "PDF berhasil dibuat dan disimpan ke folder Downloads/PAKAR (${pdf.fileName})."
                            } else {
                                "PDF berhasil dibuat: ${pdf.fileName}."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val openIntent = PdfQuizExporter.openPdfIntent(context, pdf.uri)
                                    val shareIntent = Intent.createChooser(
                                        PdfQuizExporter.sharePdfIntent(pdf.uri, pdf.fileName),
                                        "Buka atau Bagikan PDF"
                                    )
                                    try {
                                        context.startActivity(openIntent)
                                    } catch (_: Exception) {
                                        context.startActivity(shareIntent)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Buka PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(
                                        Intent.createChooser(
                                            PdfQuizExporter.sharePdfIntent(pdf.uri, pdf.fileName),
                                            "Bagikan Hasil Kuis PDF"
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Bagikan")
                            }
                        }
                    }
                }
            }

            // 4 mandatory action buttons
            Button(
                onClick = onDownloadPdfClick,
                enabled = !pdfState.isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("download_pdf_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
            ) {
                if (pdfState.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unduh Hasil Kuis PDF", fontWeight = FontWeight.SemiBold)
                }
            }

            OutlinedButton(
                onClick = { showReviewSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("view_answers_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, PinkPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkPrimary)
            ) {
                Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lihat Jawaban Saya", fontWeight = FontWeight.SemiBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onClearPdfState()
                        onRetakeQuizClick()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("retake_quiz_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PinkOutline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ulangi Kuis")
                }

                Button(
                    onClick = {
                        onClearPdfState()
                        onBackToHomeClick()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("result_back_home_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PinkPastel,
                        contentColor = PinkPrimaryDark
                    )
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kembali ke Beranda", fontWeight = FontWeight.SemiBold)
                }
            }

            InstitutionFooter()
        }
    }

    if (showReviewSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReviewSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jawaban Saya & Kunci",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    IconButton(onClick = { showReviewSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                    }
                }
                Text(
                    text = PakarContent.QUIZ_SOURCE,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                LazyColumn(
                    modifier = Modifier.height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(PakarContent.quizQuestions) { question ->
                        val userAnswer = attempt.answers.getOrNull(question.number - 1) ?: false
                        val isCorrect = userAnswer == question.correctAnswer
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCorrect) SuccessPastel.copy(alpha = 0.55f) else ErrorPastel.copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (isCorrect) SuccessGreen.copy(alpha = 0.35f) else ErrorRed.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "No. ${question.number}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            tint = if (isCorrect) SuccessGreen else ErrorRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isCorrect) "Nilai: 1" else "Nilai: 0",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCorrect) SuccessGreen else ErrorRed
                                        )
                                    }
                                }
                                Text(
                                    text = question.statement,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text(
                                        text = "Jawabanmu: ${if (userAnswer) "Benar" else "Salah"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCorrect) SuccessGreen else ErrorRed
                                    )
                                    Text(
                                        text = "Kunci: ${if (question.correctAnswer) "Benar" else "Salah"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorePill(
    label: String,
    value: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = fg)
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}
