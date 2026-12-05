package com.example.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.components.AcademyTopBar
import com.example.components.CourseListCard
import com.example.components.EmptyStateCard
import com.example.components.LessonListCard
import com.example.components.SafetyNoticeBanner
import com.example.components.SchematicBlockDiagram
import com.example.components.SourceBadgeChip
import com.example.database.CourseEntity
import com.example.database.LessonEntity
import com.example.domain.AppLanguage
import com.example.theme.RoyalBlue
import com.example.theme.SuccessEmerald
import com.example.utils.biText
import kotlinx.coroutines.delay

@Composable
fun CoursesScreen(
    language: AppLanguage,
    isOnline: Boolean,
    courses: List<CourseEntity>,
    allLessons: List<LessonEntity>,
    onToggleLanguage: () -> Unit,
    onOpenCourse: (String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("ALL") }
    val filteredCourses = remember(courses, selectedLevel) {
        if (selectedLevel == "ALL") courses else courses.filter { it.level == selectedLevel }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "সকল কোর্স (১৮টি অধ্যায়)", "All Courses (18 Modules)"),
                language = language,
                isOnline = isOnline,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val levels = listOf(
                        "ALL" to biText(language, "সবগুলো", "All"),
                        "BASIC" to biText(language, "বেসিক", "Basic"),
                        "HARDWARE" to biText(language, "হার্ডওয়্যার", "Hardware"),
                        "BOARD_LEVEL" to biText(language, "বোর্ড-লেভেল", "Board-Level")
                    )
                    items(levels) { (key, label) ->
                        FilterChip(
                            selected = selectedLevel == key,
                            onClick = { selectedLevel = key },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (filteredCourses.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Info,
                        title = biText(language, "কোনো কোর্স পাওয়া যায়নি", "No Courses Found"),
                        subtitle = biText(language, "অন্য ফিল্টার নির্বাচন করুন।", "Try selecting another level filter.")
                    )
                }
            } else {
                items(filteredCourses, key = { it.id }) { course ->
                    val courseLessons = allLessons.filter { it.courseId == course.id }
                    val done = courseLessons.count { it.isCompleted }
                    CourseListCard(
                        course = course,
                        completedCount = done,
                        totalCount = courseLessons.size,
                        language = language,
                        onClick = { onOpenCourse(course.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CourseDetailsScreen(
    course: CourseEntity?,
    lessons: List<LessonEntity>,
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleBookmark: (LessonEntity) -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    onStartCourseQuiz: (String, String) -> Unit
) {
    Scaffold(
        topBar = {
            AcademyTopBar(
                title = if (course != null) biText(language, course.titleBn, course.titleEn)
                else biText(language, "কোর্স বিস্তারিত", "Course Details"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        }
    ) { padding ->
        if (course == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Default.Info,
                    title = biText(language, "কোর্স পাওয়া যায়নি", "Course Not Found"),
                    subtitle = biText(language, "হোম বা কোর্স তালিকায় ফিরে যান।", "Please go back and select a module.")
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlue)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        SourceBadgeChip(sourceType = course.sourceType, language = language)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = biText(language, course.titleBn, course.titleEn),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = biText(language, course.descriptionBn, course.descriptionEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenPdfPage(course.pdfStartPage) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onPrimary,
                                    contentColor = RoyalBlue
                                ),
                                modifier = Modifier.testTag("course_open_pdf_button")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PDF p.${course.pdfStartPage}")
                            }
                            OutlinedButton(
                                onClick = {
                                    onStartCourseQuiz(
                                        course.id,
                                        biText(language, course.titleBn, course.titleEn)
                                    )
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("course_quiz_button")
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(biText(language, "অধ্যায় কুইজ", "Chapter Quiz"))
                            }
                        }
                    }
                }
            }

            if (course.hasSafetyWarning) {
                item {
                    SafetyNoticeBanner(
                        language = language,
                        customMessage = biText(language, course.safetyNoticeBn, course.safetyNoticeEn)
                    )
                }
            }

            item {
                Text(
                    text = biText(language, "পাঠ তালিকা (${lessons.size})", "Lessons (${lessons.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(lessons, key = { it.id }) { lesson ->
                LessonListCard(
                    lesson = lesson,
                    language = language,
                    onClick = { onOpenLesson(lesson.id) },
                    onToggleBookmark = { onToggleBookmark(lesson) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonDetailsScreen(
    lesson: LessonEntity?,
    allLessons: List<LessonEntity>,
    language: AppLanguage,
    isOnline: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLessonOpened: (String) -> Unit,
    onTrackStudySeconds: (Long) -> Unit,
    onToggleBookmark: (LessonEntity) -> Unit,
    onToggleCompleted: (LessonEntity) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    onSaveNote: (title: String, content: String, lessonId: String, page: Int) -> Unit
) {
    var showNoteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(lesson?.id) {
        if (lesson != null) {
            onLessonOpened(lesson.id)
            while (true) {
                delay(15_000L)
                onTrackStudySeconds(15L)
            }
        }
    }

    val currentIndex = remember(lesson, allLessons) {
        allLessons.indexOfFirst { it.id == lesson?.id }
    }
    val prevLesson = if (currentIndex > 0) allLessons[currentIndex - 1] else null
    val nextLesson = if (currentIndex in 0 until allLessons.lastIndex) allLessons[currentIndex + 1] else null
    val relatedLessons = remember(lesson, allLessons) {
        if (lesson == null) emptyList()
        else allLessons.filter { it.courseId == lesson.courseId && it.id != lesson.id }.take(3)
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = if (lesson != null) "${biText(language, "অধ্যায়", "Ch.")} ${lesson.chapterNumber}"
                else biText(language, "পাঠ", "Lesson"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage,
                actions = {
                    if (lesson != null) {
                        IconButton(
                            onClick = { onToggleBookmark(lesson) },
                            modifier = Modifier.testTag("lesson_detail_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (lesson.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark Lesson",
                                tint = if (lesson.isBookmarked) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (lesson == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Default.Info,
                    title = biText(language, "পাঠ পাওয়া যায়নি", "Lesson Not Found"),
                    subtitle = biText(language, "অন্য একটি পাঠ নির্বাচন করুন।", "Please choose another lesson.")
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Badges row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SourceBadgeChip(sourceType = lesson.sourceType, language = language)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable { onOpenPdfPage(lesson.pdfPageNumber) }
                ) {
                    Text(
                        text = "PDF Page ${lesson.pdfPageNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Title
            Text(
                text = biText(language, lesson.titleBn, lesson.titleEn),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Dual language subtitle for quick English/Bengali alignment
            Text(
                text = if (language == AppLanguage.BENGALI) lesson.titleEn else lesson.titleBn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            // Safety Warning Banner when applicable
            if (lesson.hasSafetyWarning) {
                SafetyNoticeBanner(
                    language = language,
                    customMessage = biText(language, lesson.safetyWarningBn, lesson.safetyWarningEn)
                )
            }

            // Visual Diagram + Reference Illustration
            SchematicBlockDiagram(diagramType = lesson.diagramType, language = language)

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(170.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_motherboard_zones),
                    contentDescription = "Motherboard Hardware Zones Reference",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bengali Explanation Card (always visible or primary)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = biText(language, "বিস্তারিত ব্যাখ্যা (বাংলা)", "Bengali Explanation"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = lesson.explanationBn,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // English Technical Explanation Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = biText(language, "ইংরেজি কারিগরি ব্যাখ্যা", "English Technical Explanation"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = lesson.explanationEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Technical Terms Chips
            val terms = remember(lesson.technicalTerms) {
                lesson.technicalTerms.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            }
            if (terms.isNotEmpty()) {
                Column {
                    Text(
                        text = biText(language, "ইংরেজি টেকনিক্যাল টার্মস", "English Technical Terms"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        terms.forEach { term ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = term,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Important Notes Callout
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = biText(language, "গুরুত্বপূর্ণ নোট", "Important Notes"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = biText(language, lesson.importantNotesBn, lesson.importantNotesEn),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Action Buttons: Open PDF, Add Personal Note, Mark Completed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenPdfPage(lesson.pdfPageNumber) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("lesson_open_pdf_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF p.${lesson.pdfPageNumber}")
                }
                OutlinedButton(
                    onClick = { showNoteDialog = true },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("lesson_add_note_btn")
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(biText(language, "নোট লিখুন", "Add Note"))
                }
            }

            Button(
                onClick = { onToggleCompleted(lesson) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("lesson_complete_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (lesson.isCompleted) SuccessEmerald else RoyalBlue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (lesson.isCompleted) biText(language, "সম্পন্ন হয়েছে (বাতিল করতে ট্যাপ)", "Completed (Tap to Undo)")
                    else biText(language, "পাঠ সম্পন্ন হিসেবে চিহ্নিত করুন", "Mark as Completed")
                )
            }

            // Related Lessons
            if (relatedLessons.isNotEmpty()) {
                Text(
                    text = biText(language, "সম্পর্কিত পাঠ", "Related Lessons"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                relatedLessons.forEach { rel ->
                    LessonListCard(
                        lesson = rel,
                        language = language,
                        onClick = { onOpenLesson(rel.id) }
                    )
                }
            }

            // Prev / Next Lesson
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { prevLesson?.let { onOpenLesson(it.id) } },
                    enabled = prevLesson != null,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("prev_lesson_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(biText(language, "আগের পাঠ", "Previous"))
                }
                Button(
                    onClick = { nextLesson?.let { onOpenLesson(it.id) } },
                    enabled = nextLesson != null,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("next_lesson_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(biText(language, "পরবর্তী পাঠ", "Next"))
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (showNoteDialog && lesson != null) {
        var noteTitle by remember { mutableStateOf(biText(language, lesson.titleBn, lesson.titleEn)) }
        var noteBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(biText(language, "ব্যক্তিগত নোট যোগ করুন", "Add Personal Note")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text(biText(language, "শিরোনাম", "Title")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = { Text(biText(language, "নোটের বিষয়বস্তু", "Note content")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTitle.isNotBlank() && noteBody.isNotBlank()) {
                            onSaveNote(noteTitle, noteBody, lesson.id, lesson.pdfPageNumber)
                            showNoteDialog = false
                        }
                    }
                ) {
                    Text(biText(language, "সংরক্ষণ", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text(biText(language, "বাতিল", "Cancel"))
                }
            }
        )
    }
}
