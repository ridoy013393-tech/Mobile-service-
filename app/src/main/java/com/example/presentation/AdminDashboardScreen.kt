package com.example.presentation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.components.AcademyTopBar
import com.example.components.EmptyStateCard
import com.example.database.AnnouncementEntity
import com.example.database.CourseEntity
import com.example.database.LessonEntity
import com.example.database.QuizQuestionEntity
import com.example.domain.AppLanguage
import com.example.firebase.onGoogleSignInClicked
import com.example.theme.RoyalBlue
import com.example.utils.AppStrings
import com.example.utils.biText
import com.google.firebase.auth.FirebaseUser

@Composable
fun AdminDashboardScreen(
    language: AppLanguage,
    isOnline: Boolean,
    currentUser: FirebaseUser?,
    isAdminVerified: Boolean,
    courses: List<CourseEntity>,
    lessons: List<LessonEntity>,
    quizzes: List<QuizQuestionEntity>,
    announcements: List<AnnouncementEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCheckAdmin: () -> Unit,
    onSaveCourse: (CourseEntity, Boolean) -> Unit,
    onSaveLesson: (LessonEntity, Boolean) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onSaveQuiz: (QuizQuestionEntity, Boolean) -> Unit,
    onDeleteQuiz: (String) -> Unit,
    onSaveAnnouncement: (titleBn: String, titleEn: String, bodyBn: String, bodyEn: String, appVersion: String?, pdfTitle: String?) -> Unit,
    onImportPdf: (Uri) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            onCheckAdmin()
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportPdf(uri)
    }

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "অ্যাডমিন ড্যাশবোর্ড", "Admin Dashboard"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        if (currentUser == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EmptyStateCard(
                    icon = Icons.Default.Lock,
                    title = biText(language, "অ্যাডমিন সাইন-ইন প্রয়োজন", "Admin Sign-In Required"),
                    subtitle = biText(
                        language,
                        "ক্লাউডে পাঠ, কুইজ বা নোটিশ প্রকাশ করতে অনুমোদিত Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন।",
                        "Sign in with your authorized Google Admin account to manage cloud courses, lessons, and quizzes."
                    )
                )
                Spacer(Modifier.height(14.dp))
                if (authError != null) {
                    Text(authError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = {
                        authError = null
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { onCheckAdmin() },
                            onAuthError = { authError = it },
                            scope = scope
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_sign_in_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(AppStrings.signInWithGoogle(language))
                }
            }
            return@Scaffold
        }

        if (!isAdminVerified) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EmptyStateCard(
                    icon = Icons.Default.AdminPanelSettings,
                    title = biText(language, "সীমাবদ্ধ অ্যাডমিন অ্যাক্সেস", "Restricted Admin Access"),
                    subtitle = biText(
                        language,
                        "বর্তমান অ্যাকাউন্ট (${currentUser.email ?: "Unknown"}) অ্যাডমিন হিসেবে অনুমোদিত নয়। Firestore রুলস শুধুমাত্র অনুমোদিত অ্যাডমিনকে ক্লাউড কনটেন্ট সম্পাদনার অনুমতি দেয়।",
                        "Signed-in account (${currentUser.email ?: "Unknown"}) does not have admin privileges. Server security rules allow only verified administrators to publish cloud updates."
                    )
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Admin: ${currentUser.email ?: currentUser.uid}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) }) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(biText(language, "PDF ইমপোর্ট", "Import PDF"))
                    }
                }
            }

            item {
                val tabs = listOf(
                    biText(language, "ক্যাটাগরি", "Categories"),
                    biText(language, "পাঠসমূহ", "Lessons"),
                    biText(language, "কুইজ", "Quizzes"),
                    biText(language, "নোটিশ", "Notices")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tabs.indices.toList()) { idx ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(tabs[idx]) },
                            modifier = Modifier.testTag("admin_tab_$idx")
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        AdminCategoryForm(
                            language = language,
                            nextOrder = courses.size + 1,
                            onSave = onSaveCourse
                        )
                    }
                    items(courses, key = { it.id }) { c ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text("${c.orderIndex}. ${biText(language, c.titleBn, c.titleEn)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${c.level} • PDF p.${c.pdfStartPage}–${c.pdfEndPage}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        AdminLessonForm(
                            language = language,
                            courses = courses,
                            onSave = onSaveLesson
                        )
                    }
                    items(lessons, key = { it.id }) { lesson ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${lesson.chapterNumber} • ${biText(language, lesson.titleBn, lesson.titleEn)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${lesson.sourceType} • p.${lesson.pdfPageNumber}", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDeleteLesson(lesson.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Lesson", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        AdminQuizForm(
                            language = language,
                            courses = courses,
                            onSave = onSaveQuiz
                        )
                    }
                    items(quizzes, key = { it.id }) { q ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(biText(language, q.questionBn, q.questionEn), style = MaterialTheme.typography.titleSmall)
                                    Text("${q.courseId} • p.${q.referencePage}", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDeleteQuiz(q.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Quiz", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                else -> {
                    item {
                        AdminAnnouncementForm(language = language, onSave = onSaveAnnouncement)
                    }
                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(biText(language, ann.titleBn, ann.titleEn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(biText(language, ann.bodyBn, ann.bodyEn), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoryForm(
    language: AppLanguage,
    nextOrder: Int,
    onSave: (CourseEntity, Boolean) -> Unit
) {
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var descBn by remember { mutableStateOf("") }
    var descEn by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("HARDWARE") }
    var startPage by remember { mutableStateOf("1") }
    var published by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(biText(language, "নতুন ক্যাটাগরি প্রকাশ করুন", "Publish New Category"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("BASIC", "HARDWARE", "BOARD_LEVEL").forEach { lv ->
                    FilterChip(selected = level == lv, onClick = { level = lv }, label = { Text(lv) })
                }
            }
            OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (Bengali)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descBn, onValueChange = { descBn = it }, label = { Text("Description (Bengali)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = descEn, onValueChange = { descEn = it }, label = { Text("Description (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = startPage,
                onValueChange = { startPage = it },
                label = { Text("PDF Start Page") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Published", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = published, onCheckedChange = { published = it })
            }
            Button(
                onClick = {
                    if (titleBn.isNotBlank() && titleEn.isNotBlank()) {
                        val page = startPage.toIntOrNull()?.coerceIn(1, 2000) ?: 1
                        onSave(
                            CourseEntity(
                                id = "",
                                orderIndex = nextOrder,
                                level = level,
                                titleBn = titleBn.trim(),
                                titleEn = titleEn.trim(),
                                descriptionBn = descBn.trim(),
                                descriptionEn = descEn.trim(),
                                iconKey = "memory",
                                pdfStartPage = page,
                                pdfEndPage = page + 4,
                                sourceType = "CLOUD_PUBLISHED"
                            ),
                            published
                        )
                        titleBn = ""
                        titleEn = ""
                        descBn = ""
                        descEn = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "ক্যাটাগরি সেভ করুন", "Save & Publish Category"))
            }
        }
    }
}

@Composable
private fun AdminLessonForm(
    language: AppLanguage,
    courses: List<CourseEntity>,
    onSave: (LessonEntity, Boolean) -> Unit
) {
    var selectedCourseId by remember(courses) { mutableStateOf(courses.firstOrNull()?.id ?: "course_01_foundation") }
    var chapterNum by remember { mutableStateOf("19.1") }
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var explanationBn by remember { mutableStateOf("") }
    var explanationEn by remember { mutableStateOf("") }
    var terms by remember { mutableStateOf("PMIC, VPH_PWR, Diode Mode") }
    var pdfPage by remember { mutableStateOf("1") }
    var hasSafety by remember { mutableStateOf(false) }
    var featured by remember { mutableStateOf(false) }
    var published by remember { mutableStateOf(true) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedImageUri = uri }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(biText(language, "নতুন পাঠ প্রকাশ করুন", "Publish New Lesson"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(courses, key = { it.id }) { c ->
                    FilterChip(
                        selected = selectedCourseId == c.id,
                        onClick = { selectedCourseId = c.id },
                        label = { Text(c.titleEn) }
                    )
                }
            }
            OutlinedTextField(value = chapterNum, onValueChange = { chapterNum = it }, label = { Text("Chapter #") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (Bengali)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = explanationBn, onValueChange = { explanationBn = it }, label = { Text("Explanation (Bengali)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = explanationEn, onValueChange = { explanationEn = it }, label = { Text("Explanation (English)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = terms, onValueChange = { terms = it }, label = { Text("Technical Terms (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                value = pdfPage,
                onValueChange = { pdfPage = it },
                label = { Text("PDF Page Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(biText(language, "ছবি প্রিভিউ নির্বাচন (Photo Picker)", "Attach Diagram Image (Photo Picker)"))
            }

            if (pickedImageUri != null) {
                AsyncImage(
                    model = pickedImageUri,
                    contentDescription = "Selected Reference Image",
                    modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Safety Warning", style = MaterialTheme.typography.bodySmall)
                Switch(checked = hasSafety, onCheckedChange = { hasSafety = it })
                Text("Featured", style = MaterialTheme.typography.bodySmall)
                Switch(checked = featured, onCheckedChange = { featured = it })
                Text("Published", style = MaterialTheme.typography.bodySmall)
                Switch(checked = published, onCheckedChange = { published = it })
            }

            Button(
                onClick = {
                    if (titleBn.isNotBlank() && titleEn.isNotBlank() && explanationBn.isNotBlank() && explanationEn.isNotBlank()) {
                        onSave(
                            LessonEntity(
                                id = "",
                                courseId = selectedCourseId,
                                orderIndex = 99,
                                chapterNumber = chapterNum.ifBlank { "New" },
                                titleBn = titleBn.trim(),
                                titleEn = titleEn.trim(),
                                summaryBn = explanationBn.trim().take(120),
                                summaryEn = explanationEn.trim().take(120),
                                explanationBn = explanationBn.trim(),
                                explanationEn = explanationEn.trim(),
                                technicalTerms = terms.trim(),
                                importantNotesBn = "অ্যাডমিন ক্লাউড আপডেট পাঠ।",
                                importantNotesEn = "Admin published cloud lesson.",
                                diagramType = "BOARD",
                                pdfPageNumber = pdfPage.toIntOrNull()?.coerceIn(1, 2000) ?: 1,
                                hasSafetyWarning = hasSafety,
                                sourceType = "CLOUD_PUBLISHED",
                                isFeatured = featured
                            ),
                            published
                        )
                        titleBn = ""
                        titleEn = ""
                        explanationBn = ""
                        explanationEn = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "পাঠ প্রকাশ করুন", "Publish Lesson"))
            }
        }
    }
}

@Composable
private fun AdminQuizForm(
    language: AppLanguage,
    courses: List<CourseEntity>,
    onSave: (QuizQuestionEntity, Boolean) -> Unit
) {
    var selectedCourseId by remember(courses) { mutableStateOf(courses.firstOrNull()?.id ?: "course_01_foundation") }
    var qBn by remember { mutableStateOf("") }
    var qEn by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var expBn by remember { mutableStateOf("") }
    var expEn by remember { mutableStateOf("") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(biText(language, "নতুন কুইজ প্রশ্ন যোগ", "Publish Quiz Question"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(courses, key = { it.id }) { c ->
                    FilterChip(selected = selectedCourseId == c.id, onClick = { selectedCourseId = c.id }, label = { Text(c.titleEn) })
                }
            }
            OutlinedTextField(value = qBn, onValueChange = { qBn = it }, label = { Text("Question (Bengali)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (English)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $label") })
                }
            }
            OutlinedTextField(value = expBn, onValueChange = { expBn = it }, label = { Text("Explanation (Bengali)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = expEn, onValueChange = { expEn = it }, label = { Text("Explanation (English)") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (qBn.isNotBlank() && qEn.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()) {
                        onSave(
                            QuizQuestionEntity(
                                id = "",
                                courseId = selectedCourseId,
                                questionBn = qBn.trim(),
                                questionEn = qEn.trim(),
                                optionA = optA.trim(),
                                optionB = optB.trim(),
                                optionC = optC.trim(),
                                optionD = optD.trim(),
                                correctIndex = correctIdx,
                                explanationBn = expBn.trim(),
                                explanationEn = expEn.trim(),
                                sourceType = "CLOUD_PUBLISHED"
                            ),
                            true
                        )
                        qBn = ""
                        qEn = ""
                        optA = ""
                        optB = ""
                        optC = ""
                        optD = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "প্রশ্ন প্রকাশ করুন", "Publish Quiz Question"))
            }
        }
    }
}

@Composable
private fun AdminAnnouncementForm(
    language: AppLanguage,
    onSave: (String, String, String, String, String?, String?) -> Unit
) {
    var titleBn by remember { mutableStateOf("") }
    var titleEn by remember { mutableStateOf("") }
    var bodyBn by remember { mutableStateOf("") }
    var bodyEn by remember { mutableStateOf("") }
    var version by remember { mutableStateOf("1.1") }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(biText(language, "নতুন নোটিশ / আপডেট", "Publish Announcement"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = titleBn, onValueChange = { titleBn = it }, label = { Text("Title (Bengali)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = titleEn, onValueChange = { titleEn = it }, label = { Text("Title (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bodyBn, onValueChange = { bodyBn = it }, label = { Text("Message (Bengali)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bodyEn, onValueChange = { bodyEn = it }, label = { Text("Message (English)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("App Update Tag (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (titleBn.isNotBlank() && titleEn.isNotBlank() && bodyBn.isNotBlank() && bodyEn.isNotBlank()) {
                        onSave(titleBn.trim(), titleEn.trim(), bodyBn.trim(), bodyEn.trim(), version.trim().takeIf { it.isNotEmpty() }, null)
                        titleBn = ""
                        titleEn = ""
                        bodyBn = ""
                        bodyEn = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(biText(language, "নোটিশ পাঠান", "Publish Notice"))
            }
        }
    }
}
