package com.example.presentation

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.components.AcademyTopBar
import com.example.components.EmptyStateCard
import com.example.components.SourceBadgeChip
import com.example.database.CourseEntity
import com.example.database.QuizAttemptEntity
import com.example.domain.AppLanguage
import com.example.theme.DangerCrimson
import com.example.theme.RoyalBlue
import com.example.theme.SuccessEmerald
import com.example.utils.biText

@Composable
fun QuizScreen(
    initialCourseId: String,
    language: AppLanguage,
    isOnline: Boolean,
    courses: List<CourseEntity>,
    session: QuizSessionState,
    attempts: List<QuizAttemptEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onStartQuiz: (courseId: String, courseTitle: String) -> Unit,
    onSelectAnswer: (questionIndex: Int, optionIndex: Int) -> Unit,
    onPrevQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onFinishQuiz: (onFinished: (score: Int, total: Int, durationSec: Int, title: String) -> Unit) -> Unit,
    onNavigateToResults: (score: Int, total: Int, durationSec: Int, title: String) -> Unit
) {
    var modeTab by remember { mutableIntStateOf(if (initialCourseId != "random") 1 else 0) }

    LaunchedEffect(initialCourseId) {
        if (initialCourseId != "random" && (session.questions.isEmpty() || session.courseId != initialCourseId)) {
            val title = courses.firstOrNull { it.id == initialCourseId }?.let {
                biText(language, it.titleBn, it.titleEn)
            } ?: "Chapter Quiz"
            onStartQuiz(initialCourseId, title)
            modeTab = 1
        }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "কুইজ ও অনুশীলন", "Quiz & Practice"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = modeTab == 0,
                    onClick = { modeTab = 0 },
                    label = { Text(biText(language, "কুইজ নির্বাচন", "Select Quiz")) },
                    modifier = Modifier.testTag("quiz_tab_select")
                )
                FilterChip(
                    selected = modeTab == 1,
                    onClick = { modeTab = 1 },
                    label = { Text(biText(language, "চলমান কুইজ", "Active Quiz")) },
                    modifier = Modifier.testTag("quiz_tab_active")
                )
                FilterChip(
                    selected = modeTab == 2,
                    onClick = { modeTab = 2 },
                    label = { Text(biText(language, "ইতিহাস (${attempts.size})", "History (${attempts.size})")) },
                    modifier = Modifier.testTag("quiz_tab_history")
                )
            }

            when (modeTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onStartQuiz("random", biText(language, "র‍্যান্ডম মিক্সড কুইজ", "Random Mixed Quiz"))
                                        modeTab = 1
                                    }
                                    .testTag("start_random_quiz_btn"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = RoyalBlue)
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = biText(language, "র‍্যান্ডম মিক্সড কুইজ শুরু করুন", "Start Random Mixed Quiz"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = biText(language, "সব অধ্যায় মিলিয়ে ১০টি প্রশ্ন • Additional Practice চিহ্নিত", "10 mixed questions across chapters"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = biText(language, "অধ্যায়ভিত্তিক কুইজ", "Chapter-wise Quiz"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(courses, key = { it.id }) { course ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onStartQuiz(course.id, biText(language, course.titleBn, course.titleEn))
                                        modeTab = 1
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = biText(language, course.titleBn, course.titleEn),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "PDF p.${course.pdfStartPage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Start", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val questions = session.questions
                    if (questions.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                EmptyStateCard(
                                    icon = Icons.Default.Quiz,
                                    title = biText(language, "কোনো কুইজ চালু নেই", "No Active Quiz"),
                                    subtitle = biText(language, "নিচের বাটন থেকে র‍্যান্ডম কুইজ শুরু করুন।", "Start a random or chapter quiz to practice.")
                                )
                                Button(
                                    onClick = {
                                        onStartQuiz("random", biText(language, "র‍্যান্ডম মিক্সড কুইজ", "Random Mixed Quiz"))
                                    }
                                ) {
                                    Text(biText(language, "র‍্যান্ডম কুইজ শুরু", "Start Random Quiz"))
                                }
                            }
                        }
                    } else {
                        val q = questions[session.currentIndex]
                        val selectedOption = session.selectedAnswers[session.currentIndex]
                        val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                        val progress = (session.currentIndex + 1).toFloat() / questions.size.toFloat()

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${biText(language, "প্রশ্ন", "Question")} ${session.currentIndex + 1} / ${questions.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    val practiceLabel = if (q.sourceType == "PDF_CORE") "PDF Reference" else "Additional Practice"
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = practiceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                                )
                            }

                            item {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = biText(language, q.questionBn, q.questionEn),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = if (language == AppLanguage.BENGALI) q.questionEn else q.questionBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            itemsIndexed(options) { optIdx, optText ->
                                val isSelected = selectedOption == optIdx
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectAnswer(session.currentIndex, optIdx) }
                                        .testTag("quiz_option_$optIdx"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectAnswer(session.currentIndex, optIdx) }
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(text = optText, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onPrevQuestion,
                                        enabled = session.currentIndex > 0,
                                        modifier = Modifier.weight(1f).height(50.dp)
                                    ) {
                                        Text(biText(language, "আগেরটি", "Previous"))
                                    }
                                    if (session.currentIndex < questions.lastIndex) {
                                        Button(
                                            onClick = onNextQuestion,
                                            modifier = Modifier.weight(1f).height(50.dp).testTag("quiz_next_btn")
                                        ) {
                                            Text(biText(language, "পরবর্তী", "Next"))
                                        }
                                    } else {
                                        Button(
                                            onClick = { onFinishQuiz(onNavigateToResults) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald),
                                            modifier = Modifier.weight(1f).height(50.dp).testTag("quiz_finish_btn")
                                        ) {
                                            Text(biText(language, "জমা দিন", "Submit Quiz"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (attempts.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                title = biText(language, "কোনো কুইজ ইতিহাস নেই", "No Quiz History"),
                                subtitle = biText(language, "একটি কুইজ সম্পন্ন করলে আপনার স্কোর এখানে সেভ হবে।", "Completed quiz attempts will appear here.")
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(attempts, key = { it.id }) { attempt ->
                                val pct = (attempt.score * 100) / attempt.totalQuestions.coerceAtLeast(1)
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(attempt.courseTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${attempt.score}/${attempt.totalQuestions} • ${attempt.durationSeconds}s",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (pct >= 70) SuccessEmerald.copy(alpha = 0.16f)
                                            else MaterialTheme.colorScheme.tertiaryContainer
                                        ) {
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (pct >= 70) SuccessEmerald else MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
    }
}

@Composable
fun QuizResultsScreen(
    score: Int,
    total: Int,
    durationSec: Int,
    courseTitle: String,
    session: QuizSessionState,
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onRetryQuiz: () -> Unit
) {
    val percent = ((score.toFloat() / total.coerceAtLeast(1).toFloat()) * 100).toInt()
    val passed = percent >= 60

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "কুইজ ফলাফল", "Quiz Results"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = if (passed) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Score",
                            tint = if (passed) Color(0xFFFBBF24) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = courseTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (passed) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$score / $total ($percent%)",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (passed) Color.White else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${biText(language, "সময় লেগেছে", "Time")}: ${durationSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (passed) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(biText(language, "ফিরে যান", "Back"))
                    }
                    Button(
                        onClick = onRetryQuiz,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(biText(language, "আবার দিন", "Retry Quiz"))
                    }
                }
            }

            if (session.questions.isNotEmpty()) {
                item {
                    Text(
                        text = biText(language, "সঠিক উত্তর ও ব্যাখ্যা", "Correct Answer Explanations"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                itemsIndexed(session.questions) { idx, q ->
                    val chosen = session.selectedAnswers[idx]
                    val isRight = chosen == q.correctIndex
                    val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isRight) SuccessEmerald else DangerCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. ${biText(language, q.questionBn, q.questionEn)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isRight) SuccessEmerald else DangerCrimson
                                )
                            }
                            Text(
                                text = "${biText(language, "সঠিক উত্তর:", "Correct Answer:")} ${options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(language, q.explanationBn, q.explanationEn),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
