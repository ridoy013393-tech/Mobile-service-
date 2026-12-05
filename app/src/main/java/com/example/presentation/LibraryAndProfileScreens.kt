package com.example.presentation

import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.components.AcademyTopBar
import com.example.components.EmptyStateCard
import com.example.components.LessonListCard
import com.example.components.SafetyNoticeBanner
import com.example.database.LessonEntity
import com.example.database.PdfBookmarkEntity
import com.example.database.PdfDocumentEntity
import com.example.database.PersonalNoteEntity
import com.example.database.QuizAttemptEntity
import com.example.domain.AppLanguage
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOut
import com.example.repository.UserSettings
import com.example.theme.RoyalBlue
import com.example.theme.SafetyAmber
import com.example.theme.SuccessEmerald
import com.example.theme.ThemePreference
import com.example.utils.AppStrings
import com.example.utils.biText
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookmarksScreen(
    language: AppLanguage,
    isOnline: Boolean,
    bookmarkedLessons: List<LessonEntity>,
    pdfBookmarks: List<PdfBookmarkEntity>,
    recentLessons: List<LessonEntity>,
    onToggleLanguage: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onToggleLessonBookmark: (LessonEntity) -> Unit,
    onOpenPdfPage: (pdfId: String, page: Int) -> Unit,
    onTogglePdfFavorite: (PdfBookmarkEntity) -> Unit,
    onDeletePdfBookmark: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = AppStrings.bookmarks(language),
                language = language,
                isOnline = isOnline,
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
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("${biText(language, "পাঠ", "Lessons")} (${bookmarkedLessons.size})") },
                    modifier = Modifier.testTag("bookmarks_tab_lessons")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("${biText(language, "PDF পেজ", "PDF Pages")} (${pdfBookmarks.size})") },
                    modifier = Modifier.testTag("bookmarks_tab_pdf")
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("${biText(language, "সাম্প্রতিক", "Recent")} (${recentLessons.size})") },
                    modifier = Modifier.testTag("bookmarks_tab_recent")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (bookmarkedLessons.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.Bookmark,
                                    title = biText(language, "কোনো পাঠ বুকমার্ক করা নেই", "No Bookmarked Lessons"),
                                    subtitle = biText(
                                        language,
                                        "যেকোনো পাঠ খুলে বুকমার্ক আইকনে ট্যাপ করলে এখানে সেভ থাকবে।",
                                        "Tap the bookmark icon inside any lesson to save it here for quick revision."
                                    )
                                )
                            }
                        } else {
                            items(bookmarkedLessons, key = { it.id }) { lesson ->
                                LessonListCard(
                                    lesson = lesson,
                                    language = language,
                                    onClick = { onOpenLesson(lesson.id) },
                                    onToggleBookmark = { onToggleLessonBookmark(lesson) }
                                )
                            }
                        }
                    }

                    1 -> {
                        if (pdfBookmarks.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.PictureAsPdf,
                                    title = biText(language, "কোনো PDF পেজ বুকমার্ক নেই", "No Saved PDF Pages"),
                                    subtitle = biText(
                                        language,
                                        "PDF রিডারে পড়ার সময় বুকমার্ক বা স্টার চাপুন।",
                                        "Tap Bookmark or Star in the PDF Reader to save important schematic pages."
                                    )
                                )
                            }
                        } else {
                            items(pdfBookmarks, key = { it.id }) { bm ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenPdfPage(bm.pdfId, bm.pageNumber) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bm.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${biText(language, "পৃষ্ঠা", "Page")} ${bm.pageNumber}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onTogglePdfFavorite(bm) }) {
                                            Icon(
                                                imageVector = if (bm.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = "Favorite",
                                                tint = if (bm.isFavorite) SafetyAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeletePdfBookmark(bm.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Remove Bookmark",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (recentLessons.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Default.History,
                                    title = biText(language, "সাম্প্রতিক পাঠ নেই", "No Recently Viewed Lessons"),
                                    subtitle = biText(
                                        language,
                                        "আপনি যেসব পাঠ পড়বেন সেগুলো এখানে দেখা যাবে।",
                                        "Lessons you read will appear here automatically."
                                    )
                                )
                            }
                        } else {
                            items(recentLessons, key = { it.id }) { lesson ->
                                LessonListCard(
                                    lesson = lesson,
                                    language = language,
                                    onClick = { onOpenLesson(lesson.id) },
                                    onToggleBookmark = { onToggleLessonBookmark(lesson) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalNotesScreen(
    language: AppLanguage,
    isOnline: Boolean,
    notes: List<PersonalNoteEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSaveNote: (id: String?, title: String, content: String, linkedLessonId: String?, linkedPage: Int?) -> Unit,
    onDeleteNote: (noteId: String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onOpenPdfPage: (Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<PersonalNoteEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(notes, search) {
        val q = search.trim()
        if (q.isEmpty()) notes
        else notes.filter { it.title.contains(q, true) || it.content.contains(q, true) }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "ব্যক্তিগত নোটস", "Personal Notes"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack,
                onToggleLanguage = onToggleLanguage
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    showCreateDialog = true
                },
                containerColor = RoyalBlue,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_note_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = biText(language, "নতুন নোট", "Add Note"))
            }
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
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text(biText(language, "নোট খুঁজুন", "Search notes")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.EditNote,
                        title = biText(language, "কোনো নোট পাওয়া যায়নি", "No Personal Notes Yet"),
                        subtitle = biText(
                            language,
                            "রিপেয়ার প্র্যাকটিসের ডায়োড রিডিং বা গুরুত্বপূর্ণ টিপস এখানে লিখে রাখুন।",
                            "Save diode readings, jumper pinouts, and bench tips for offline & cloud sync."
                        )
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    val dateLabel = remember(note.updatedAt) {
                        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(note.updatedAt))
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Row {
                                    IconButton(onClick = {
                                        editingNote = note
                                        showCreateDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Note")
                                    }
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Note", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (!note.linkedLessonId.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.clickable { onOpenLesson(note.linkedLessonId) }
                                        ) {
                                            Text(
                                                text = biText(language, "পাঠ খুলুন", "Open Lesson"),
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (note.linkedPageNumber != null) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.clickable { onOpenPdfPage(note.linkedPageNumber) }
                                        ) {
                                            Text(
                                                text = "PDF p.${note.linkedPageNumber}",
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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

    if (showCreateDialog) {
        var title by remember(editingNote) { mutableStateOf(editingNote?.title ?: "") }
        var body by remember(editingNote) { mutableStateOf(editingNote?.content ?: "") }
        var pageInput by remember(editingNote) { mutableStateOf(editingNote?.linkedPageNumber?.toString() ?: "") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = {
                Text(
                    if (editingNote == null) biText(language, "নতুন নোট যোগ করুন", "New Note")
                    else biText(language, "নোট সম্পাদনা", "Edit Note")
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(biText(language, "শিরোনাম", "Title")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(biText(language, "বিস্তারিত নোট", "Note details")) },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("note_body_input")
                    )
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { pageInput = it },
                        label = { Text(biText(language, "PDF পৃষ্ঠা নম্বর (ঐচ্ছিক)", "PDF Page # (Optional)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && body.isNotBlank()) {
                            onSaveNote(
                                editingNote?.id,
                                title,
                                body,
                                editingNote?.linkedLessonId,
                                pageInput.trim().toIntOrNull()
                            )
                            showCreateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("note_save_button")
                ) {
                    Text(biText(language, "সংরক্ষণ", "Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text(biText(language, "বাতিল", "Cancel"))
                }
            }
        )
    }
}

@Composable
fun DownloadManagerScreen(
    language: AppLanguage,
    isOnline: Boolean,
    pdfDocuments: List<PdfDocumentEntity>,
    allLessons: List<LessonEntity>,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onImportPdf: (android.net.Uri, (PdfDocumentEntity) -> Unit) -> Unit,
    onDeletePdf: (PdfDocumentEntity) -> Unit,
    onOpenPdf: (String, Int) -> Unit,
    onToggleLessonDownloaded: (LessonEntity) -> Unit
) {
    val context = LocalContext.current
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportPdf(uri) { doc ->
                onOpenPdf(doc.id, 1)
            }
        }
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "অফলাইন ও ডাউনলোড ম্যানেজার", "Offline & Download Manager"),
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
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = biText(language, "অতিরিক্ত স্কিম্যাটিক PDF ইমপোর্ট করুন", "Import Extra Schematics & PDFs"),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = biText(
                                language,
                                "মূল ১০৩ পৃষ্ঠার 'PDF UPdate.pdf' গাইড ইতোমধ্যে অফলাইনে সংযুক্ত রয়েছে। পাশাপাশি আপনার ডিভাইস থেকে যেকোনো অতিরিক্ত স্কিম্যাটিক বা ডায়াগ্রাম PDF এখানে যোগ করতে পারবেন।",
                                "The 103-page 'PDF UPdate.pdf' manual is already bundled offline. You can also import additional schematics or service manuals from device storage."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Button(
                            onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = RoyalBlue
                            ),
                            modifier = Modifier.testTag("download_import_pdf_btn")
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(biText(language, "অতিরিক্ত PDF যোগ করুন", "Import Extra PDF"))
                        }
                    }
                }
            }

            item {
                Text(
                    text = biText(language, "অফলাইন PDF লাইব্রেরি (${pdfDocuments.size})", "Offline PDF Library (${pdfDocuments.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(pdfDocuments, key = { it.id }) { doc ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPdf(doc.id, doc.lastOpenedPage) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${doc.totalPages} ${biText(language, "পৃষ্ঠা", "pages")} • ${Formatter.formatShortFileSize(context, doc.fileSizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (doc.isAsset) biText(language, "অ্যাপের সাথে সংযুক্ত (Bundled)", "Bundled Offline Reference")
                                else biText(language, "ইমপোর্ট করা হয়েছে", "User Imported PDF"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessEmerald
                            )
                        }
                        if (!doc.isAsset) {
                            IconButton(onClick = { onDeletePdf(doc) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete PDF", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item {
                val offlineLessonsCount = allLessons.count { it.isDownloaded }
                Text(
                    text = biText(
                        language,
                        "অফলাইন পাঠ ক্যাশ ($offlineLessonsCount/${allLessons.size})",
                        "Offline Lesson Cache ($offlineLessonsCount/${allLessons.size})"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(allLessons, key = { it.id }) { lesson ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lesson.chapterNumber} • ${biText(language, lesson.titleBn, lesson.titleEn)}",
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (lesson.isDownloaded) biText(language, "অফলাইনে উপলব্ধ", "Available Offline")
                                else biText(language, "অফলাইন টগল করুন", "Mark for Offline"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lesson.isDownloaded) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = lesson.isDownloaded,
                            onCheckedChange = { onToggleLessonDownloaded(lesson) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    language: AppLanguage,
    isOnline: Boolean,
    currentUser: FirebaseUser?,
    userSettings: UserSettings,
    allLessons: List<LessonEntity>,
    quizAttempts: List<QuizAttemptEntity>,
    isSyncing: Boolean,
    syncMessage: String?,
    isAdminVerified: Boolean,
    onToggleLanguage: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignedIn: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var authError by remember { mutableStateOf<String?>(null) }

    val completedCount = allLessons.count { it.isCompleted }
    val totalCount = allLessons.size.coerceAtLeast(1)
    val progress = completedCount.toFloat() / totalCount.toFloat()

    val hours = userSettings.totalStudySeconds / 3600L
    val mins = (userSettings.totalStudySeconds % 3600L) / 60L
    val studyLabel = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

    val avgScore = if (quizAttempts.isEmpty()) 0 else {
        quizAttempts.map { (it.score * 100) / it.totalQuestions.coerceAtLeast(1) }.average().toInt()
    }

    Scaffold(
        topBar = {
            AcademyTopBar(
                title = AppStrings.profile(language),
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // User Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (currentUser?.photoUrl != null) {
                                AsyncImage(
                                    model = currentUser.photoUrl,
                                    contentDescription = "User Avatar",
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser?.displayName?.takeIf { it.isNotBlank() }
                                        ?: biText(language, "অফলাইন শিক্ষার্থী", "Offline Learner"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentUser?.email
                                        ?: biText(language, "ক্লাউড সিঙ্কের জন্য সাইন-ইন ঐচ্ছিক", "Sign in optionally for cloud backup"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isAdminVerified) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SuccessEmerald.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "Verified Admin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessEmerald,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (authError != null) {
                            Text(
                                text = authError ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (currentUser == null) {
                            Button(
                                onClick = {
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = onSignedIn,
                                        onAuthError = { authError = it },
                                        scope = scope
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_sign_in_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                            ) {
                                Text(AppStrings.signInWithGoogle(language))
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onSyncNow,
                                    enabled = !isSyncing,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("profile_sync_now_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(biText(language, "সিঙ্ক করুন", "Sync Now"))
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        signOut(credentialManager, scope, onSignOutComplete = onSignedOut)
                                    },
                                    modifier = Modifier.height(48.dp).testTag("profile_sign_out_btn")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(biText(language, "লগআউট", "Sign Out"))
                                }
                            }
                        }

                        if (syncMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(syncMessage, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            // Learning Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = biText(language, "কোর্স অগ্রগতি", "Curriculum Progress"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileStatChip(
                                label = biText(language, "সম্পন্ন পাঠ", "Completed"),
                                value = "$completedCount / $totalCount",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatChip(
                                label = biText(language, "পড়ার সময়", "Study Time"),
                                value = studyLabel,
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatChip(
                                label = biText(language, "গড় কুইজ", "Avg Quiz"),
                                value = if (quizAttempts.isEmpty()) "--" else "$avgScore%",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Menu Navigation Rows
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Default.Bookmark,
                            title = biText(language, "সংরক্ষিত বুকমার্ক", "Saved Bookmarks"),
                            onClick = onOpenBookmarks
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Default.EditNote,
                            title = biText(language, "ব্যক্তিগত নোটস", "Personal Notes"),
                            onClick = onOpenNotes
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Default.CloudDownload,
                            title = biText(language, "অফলাইন PDF ও ডাউনলোড", "Offline PDF & Downloads"),
                            onClick = onOpenDownloads
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Default.Settings,
                            title = biText(language, "সেটিংস ও নিরাপত্তা নির্দেশিকা", "Settings & Safety Notice"),
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_row")
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Default.AdminPanelSettings,
                            title = biText(language, "অ্যাডমিন কন্টেন্ট ম্যানেজমেন্ট", "Admin Content Management"),
                            onClick = onOpenAdminDashboard,
                            modifier = Modifier.testTag("profile_admin_row")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
}

@Composable
fun SettingsScreen(
    language: AppLanguage,
    isOnline: Boolean,
    userSettings: UserSettings,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetHighQualityPdf: (Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            AcademyTopBar(
                title = biText(language, "সেটিংস", "Settings"),
                language = language,
                isOnline = isOnline,
                onBackClick = onBack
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
            // Language Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = biText(language, "অ্যাপের ভাষা", "App Language"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = language == AppLanguage.BENGALI,
                                onClick = { onSetLanguage(AppLanguage.BENGALI) },
                                label = { Text("বাংলা (Default)") },
                                modifier = Modifier.testTag("settings_lang_bn")
                            )
                            FilterChip(
                                selected = language == AppLanguage.ENGLISH,
                                onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                label = { Text("English") },
                                modifier = Modifier.testTag("settings_lang_en")
                            )
                        }
                    }
                }
            }

            // Theme Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = biText(language, "থিম মোড", "Appearance Theme"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = userSettings.themePreference == ThemePreference.SYSTEM,
                                onClick = { onSetTheme(ThemePreference.SYSTEM) },
                                label = { Text(biText(language, "সিস্টেম", "System")) }
                            )
                            FilterChip(
                                selected = userSettings.themePreference == ThemePreference.LIGHT,
                                onClick = { onSetTheme(ThemePreference.LIGHT) },
                                label = { Text(biText(language, "লাইট", "Light")) }
                            )
                            FilterChip(
                                selected = userSettings.themePreference == ThemePreference.DARK,
                                onClick = { onSetTheme(ThemePreference.DARK) },
                                label = { Text(biText(language, "ডার্ক নেভি", "Dark Navy")) }
                            )
                        }
                    }
                }
            }

            // High-DPI PDF Toggle
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = biText(language, "হাই-রেজোলিউশন PDF রেন্ডারিং", "High-DPI PDF Rendering"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = biText(
                                    language,
                                    "সার্কিট ডায়াগ্রাম পরিষ্কার দেখার জন্য ২.২x শার্প রেন্ডারিং চালু রাখুন।",
                                    "Uses 2.2x crisp bitmap scaling so schematic traces stay sharp on zoom."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = userSettings.highQualityPdf,
                            onCheckedChange = onSetHighQualityPdf
                        )
                    }
                }
            }

            // Safety Notice
            item {
                SafetyNoticeBanner(language = language)
            }

            // About Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Mobile Repair Academy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Version 1.0 • com.mhridoy.mobilerepairacademy", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = biText(
                                    language,
                                    "বইয়ের বাইরে যোগ করা পাঠসমূহ 'Additional Knowledge' হিসেবে চিহ্নিত।",
                                    "Supplemental curriculum items are labeled 'Additional Knowledge'."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
