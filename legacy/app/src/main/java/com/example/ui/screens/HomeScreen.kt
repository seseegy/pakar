package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.PakarContent
import com.example.data.repository.OptionProgress
import com.example.data.repository.QuizAttemptRecord
import com.example.data.repository.UserProfile
import com.example.ui.components.InstitutionFooter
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
fun HomeScreen(
    user: UserProfile,
    progressMap: Map<String, OptionProgress>,
    quizAttempts: List<QuizAttemptRecord>,
    onStartLearningClick: () -> Unit,
    onModuleClick: (Int) -> Unit,
    onQuizClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedOptionIds = progressMap.filterValues { it.completed }.keys
    val completedModulesCount = PakarContent.modules.count { module ->
        module.options.all { it.id in completedOptionIds }
    }
    val quizCompleted = quizAttempts.isNotEmpty()
    val completedPartsCount = completedModulesCount + if (quizCompleted) 1 else 0
    val overallPercent = ((completedPartsCount * 100f) / PakarContent.TOTAL_SECTIONS).toInt()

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
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 20.dp,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Halo, ${user.fullName}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Selamat datang di PAKAR",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PinkPrimaryDark
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = PinkPastel,
                    border = BorderStroke(1.dp, PinkOutline),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(PinkPastel, PinkPastelLight, Color.White)
                                )
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_splash_welcome),
                            contentDescription = "Ilustrasi 3D perempuan Indonesia mendukung proses belajar PAKAR",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Text(
                            text = "Jangan takut, kamu tidak sendiri",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PinkPrimaryDark
                        )
                        Text(
                            text = "PAKAR menyediakan edukasi dan dukungan selama proses belajar agar kamu dapat memahami kesehatan payudara dengan tenang dan terarah.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Button(
                            onClick = onStartLearningClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("home_start_learning_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PinkPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Mulai Belajar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null
                            )
                        }
                    }
                }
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Kemajuan Belajar",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "$completedPartsCount dari ${PakarContent.TOTAL_SECTIONS} bagian selesai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PinkPastel
                            ) {
                                Text(
                                    text = "$overallPercent%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PinkPrimaryDark,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { overallPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = PinkPrimary,
                            trackColor = PinkPastel,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Pilihan Materi & Kuis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            items(PakarContent.modules.size) { index ->
                val module = PakarContent.modules[index]
                val doneCount = module.options.count { it.id in completedOptionIds }
                val totalCount = module.options.size
                val isDone = doneCount == totalCount && totalCount > 0
                val icon = when (module.id) {
                    1 -> Icons.Rounded.Favorite
                    2 -> Icons.Rounded.HealthAndSafety
                    3 -> Icons.Rounded.MedicalServices
                    else -> Icons.Rounded.SelfImprovement
                }
                HomeSectionCard(
                    title = module.title,
                    subtitle = "$doneCount/$totalCount bagian selesai",
                    icon = icon,
                    isCompleted = isDone,
                    testTag = "home_module_card_${module.id}",
                    onClick = { onModuleClick(module.id) }
                )
            }

            item {
                val latestQuiz = quizAttempts.firstOrNull()
                val quizSubtitle = if (latestQuiz != null) {
                    "Selesai • Skor terakhir ${latestQuiz.scorePercent}% (${latestQuiz.category})"
                } else {
                    "14 pernyataan Benar/Salah"
                }
                HomeSectionCard(
                    title = "Kuis Kanker Payudara",
                    subtitle = quizSubtitle,
                    icon = Icons.Rounded.Quiz,
                    isCompleted = quizCompleted,
                    testTag = "home_quiz_card",
                    onClick = onQuizClick
                )
            }

            item {
                InstitutionFooter()
            }
        }
    }
}

@Composable
private fun HomeSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isCompleted: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (isCompleted) SuccessGreen.copy(alpha = 0.4f) else PinkOutline),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isCompleted) SuccessPastel else PinkPastel,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isCompleted) SuccessGreen else PinkPrimary
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCompleted) SuccessGreen else TextSecondary
                )
            }

            Icon(
                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = if (isCompleted) "Selesai" else "Buka",
                tint = if (isCompleted) SuccessGreen else PinkPrimary
            )
        }
    }
}
