package com.example.presentation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.AnnouncementEntity
import com.example.database.CourseEntity
import com.example.database.IcEntity
import com.example.database.LessonEntity
import com.example.database.PdfBookmarkEntity
import com.example.database.PdfDocumentEntity
import com.example.database.PersonalNoteEntity
import com.example.database.QuizAttemptEntity
import com.example.database.QuizQuestionEntity
import com.example.database.SeedIcAndQuizzes
import com.example.domain.AppLanguage
import com.example.domain.DailyTip
import com.example.domain.SearchResultsBundle
import com.example.firebase.AdminRepository
import com.example.firebase.FirestoreSyncRepository
import com.example.network.ConnectivityObserver
import com.example.repository.AcademyRepository
import com.example.repository.UserPreferencesRepository
import com.example.repository.UserSettings
import com.example.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuizSessionState(
    val courseId: String = "random",
    val courseTitle: String = "Mixed Practice",
    val questions: List<QuizQuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val startTimeMillis: Long = 0L,
    val isFinished: Boolean = false
)

class AcademyViewModel(
    private val academyRepo: AcademyRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val connectivityObserver: ConnectivityObserver,
    private val syncRepo: FirestoreSyncRepository,
    private val adminRepo: AdminRepository
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = prefsRepo.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserSettings())

    val isOnline: StateFlow<Boolean> = connectivityObserver.observeIsOnline()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), connectivityObserver.isCurrentlyOnline())

    val courses: StateFlow<List<CourseEntity>> = academyRepo.observeCourses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allLessons: StateFlow<List<LessonEntity>> = academyRepo.observeAllLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val featuredLessons: StateFlow<List<LessonEntity>> = academyRepo.observeFeaturedLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarkedLessons: StateFlow<List<LessonEntity>> = academyRepo.observeBookmarkedLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recentLessons: StateFlow<List<LessonEntity>> = academyRepo.observeRecentLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allIcs: StateFlow<List<IcEntity>> = academyRepo.observeAllIcs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allQuizQuestions: StateFlow<List<QuizQuestionEntity>> = academyRepo.observeAllQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = academyRepo.observeQuizAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pdfDocuments: StateFlow<List<PdfDocumentEntity>> = academyRepo.observePdfDocuments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pdfBookmarks: StateFlow<List<PdfBookmarkEntity>> = academyRepo.observeAllPdfBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val personalNotes: StateFlow<List<PersonalNoteEntity>> = academyRepo.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = academyRepo.observeAnnouncements()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _searchResults = MutableStateFlow(SearchResultsBundle(query = ""))
    val searchResults: StateFlow<SearchResultsBundle> = _searchResults.asStateFlow()

    private val _recentSearches = MutableStateFlow(
        listOf("Fake Charging", "Power IC", "UFS", "No Service", "Baseband", "WiFi Problem")
    )
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isAdminVerified = MutableStateFlow(false)
    val isAdminVerified: StateFlow<Boolean> = _isAdminVerified.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val dailyTip: DailyTip = SeedIcAndQuizzes.dailyTips[
        ((System.currentTimeMillis() / 86_400_000L) % SeedIcAndQuizzes.dailyTips.size).toInt()
    ]

    init {
        viewModelScope.launch {
            academyRepo.ensureSeeded()
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun toggleLanguage() {
        viewModelScope.launch { prefsRepo.toggleLanguage() }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setThemePreference(theme) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    fun setHighQualityPdf(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHighQualityPdf(enabled) }
    }

    fun addStudySeconds(seconds: Long) {
        viewModelScope.launch { prefsRepo.addStudySeconds(seconds) }
    }

    fun onLessonOpened(lessonId: String) {
        viewModelScope.launch {
            academyRepo.markLessonViewed(lessonId)
            prefsRepo.setLastReadLesson(lessonId)
        }
    }

    fun toggleLessonBookmark(lessonId: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            academyRepo.toggleLessonBookmark(lessonId, !currentlyBookmarked)
        }
    }

    fun toggleLessonCompleted(lessonId: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            academyRepo.setLessonCompleted(lessonId, !currentlyCompleted)
        }
    }

    fun toggleLessonDownloaded(lessonId: String, currentlyDownloaded: Boolean) {
        viewModelScope.launch {
            academyRepo.setLessonDownloaded(lessonId, !currentlyDownloaded)
        }
    }

    fun updatePdfLastPage(pdfId: String, page: Int) {
        viewModelScope.launch {
            academyRepo.updatePdfLastPage(pdfId, page)
            prefsRepo.setLastReadPdf(pdfId, page)
        }
    }

    fun togglePdfPageBookmark(pdfId: String, pageNumber: Int, existingBookmark: PdfBookmarkEntity?, favoriteOnly: Boolean = false) {
        viewModelScope.launch {
            if (existingBookmark != null && !favoriteOnly) {
                academyRepo.deletePdfBookmark(existingBookmark.id)
            } else if (existingBookmark != null && favoriteOnly) {
                academyRepo.togglePdfBookmark(pdfId, pageNumber, existingBookmark.label, !existingBookmark.isFavorite)
            } else {
                academyRepo.togglePdfBookmark(pdfId, pageNumber, "Page $pageNumber", favoriteOnly)
            }
        }
    }

    fun deletePdfBookmark(bookmarkId: String) {
        viewModelScope.launch { academyRepo.deletePdfBookmark(bookmarkId) }
    }

    fun importPdf(uri: Uri, onImported: (PdfDocumentEntity) -> Unit = {}) {
        viewModelScope.launch {
            val result = academyRepo.importPdfFromUri(uri)
            result.onSuccess { doc ->
                _statusBanner.value = "PDF Imported: ${doc.fileName} (${doc.totalPages} pages)"
                onImported(doc)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "PDF import failed"
            }
        }
    }

    fun deleteImportedPdf(doc: PdfDocumentEntity) {
        viewModelScope.launch {
            academyRepo.deleteImportedPdf(doc)
            _statusBanner.value = "Removed ${doc.fileName}"
        }
    }

    fun runSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            _searchResults.value = SearchResultsBundle(query = "")
            return
        }
        viewModelScope.launch {
            if (clean !in _recentSearches.value) {
                _recentSearches.value = (listOf(clean) + _recentSearches.value).take(10)
            }
            _searchResults.value = academyRepo.globalSearch(clean)
        }
    }

    fun saveNote(id: String?, title: String, content: String, linkedLessonId: String? = null, linkedPage: Int? = null) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            academyRepo.saveNote(id, title, content, linkedLessonId, linkedPage)
            _statusBanner.value = "Note saved offline"
        }
    }

    fun deleteNote(noteId: String, isAuthenticated: Boolean) {
        viewModelScope.launch {
            academyRepo.deleteNote(noteId)
            if (isAuthenticated) {
                syncRepo.deleteNoteFromCloud(noteId)
            }
        }
    }

    fun startQuiz(courseId: String, courseTitle: String) {
        viewModelScope.launch {
            val questions = academyRepo.getQuestionsForQuiz(courseId)
            _quizSession.value = QuizSessionState(
                courseId = courseId,
                courseTitle = courseTitle,
                questions = questions,
                currentIndex = 0,
                selectedAnswers = emptyMap(),
                startTimeMillis = System.currentTimeMillis(),
                isFinished = false
            )
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _quizSession.value
        _quizSession.value = current.copy(
            selectedAnswers = current.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun nextQuizQuestion() {
        val current = _quizSession.value
        if (current.currentIndex < current.questions.lastIndex) {
            _quizSession.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun prevQuizQuestion() {
        val current = _quizSession.value
        if (current.currentIndex > 0) {
            _quizSession.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun finishQuiz(onResultReady: (score: Int, total: Int, durationSec: Int, title: String) -> Unit) {
        val session = _quizSession.value
        if (session.questions.isEmpty()) return
        val score = session.questions.indices.count { idx ->
            session.selectedAnswers[idx] == session.questions[idx].correctIndex
        }
        val durationSec = ((System.currentTimeMillis() - session.startTimeMillis) / 1000L).toInt().coerceAtLeast(1)
        _quizSession.value = session.copy(isFinished = true)
        viewModelScope.launch {
            academyRepo.saveQuizAttempt(
                courseId = session.courseId,
                courseTitle = session.courseTitle,
                score = score,
                total = session.questions.size,
                durationSec = durationSec
            )
            onResultReady(score, session.questions.size, durationSec, session.courseTitle)
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = syncRepo.syncAllUserAndPublicContent()
            _isSyncing.value = false
            _syncMessage.value = res.fold(
                onSuccess = { "Cloud sync & backup complete" },
                onFailure = { it.localizedMessage ?: "Cloud sync failed" }
            )
        }
    }

    fun checkAdminAccess() {
        viewModelScope.launch {
            _isAdminVerified.value = adminRepo.verifyIsAdmin()
        }
    }

    fun adminSaveLesson(lesson: LessonEntity, published: Boolean) {
        viewModelScope.launch {
            val res = adminRepo.saveAdminLesson(lesson, published)
            _statusBanner.value = res.fold(
                onSuccess = { "Lesson saved & published to cloud" },
                onFailure = { it.localizedMessage ?: "Permission denied or error saving lesson" }
            )
        }
    }

    fun adminDeleteLesson(lessonId: String) {
        viewModelScope.launch {
            val res = adminRepo.deleteAdminLesson(lessonId)
            _statusBanner.value = res.fold(
                onSuccess = { "Lesson deleted" },
                onFailure = { it.localizedMessage ?: "Error deleting lesson" }
            )
        }
    }

    fun adminSaveCourse(course: CourseEntity, published: Boolean) {
        viewModelScope.launch {
            val res = adminRepo.saveAdminCourse(course, published)
            _statusBanner.value = res.fold(
                onSuccess = { "Category saved & synced" },
                onFailure = { it.localizedMessage ?: "Error saving category" }
            )
        }
    }

    fun adminSaveQuiz(question: QuizQuestionEntity, published: Boolean) {
        viewModelScope.launch {
            val res = adminRepo.saveAdminQuiz(question, published)
            _statusBanner.value = res.fold(
                onSuccess = { "Quiz question saved" },
                onFailure = { it.localizedMessage ?: "Error saving quiz" }
            )
        }
    }

    fun adminDeleteQuiz(quizId: String) {
        viewModelScope.launch {
            val res = adminRepo.deleteAdminQuiz(quizId)
            _statusBanner.value = res.fold(
                onSuccess = { "Quiz deleted" },
                onFailure = { it.localizedMessage ?: "Error deleting quiz" }
            )
        }
    }

    fun adminSaveAnnouncement(titleBn: String, titleEn: String, bodyBn: String, bodyEn: String, appVersion: String?, pdfTitle: String?) {
        viewModelScope.launch {
            val res = adminRepo.saveAdminAnnouncement(null, titleBn, titleEn, bodyBn, bodyEn, appVersion, pdfTitle, true)
            _statusBanner.value = res.fold(
                onSuccess = { "Announcement published" },
                onFailure = { it.localizedMessage ?: "Error publishing announcement" }
            )
        }
    }
}
