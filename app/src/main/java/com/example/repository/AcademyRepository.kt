package com.example.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.database.AnnouncementEntity
import com.example.database.AppDatabase
import com.example.database.CourseEntity
import com.example.database.IcEntity
import com.example.database.LessonEntity
import com.example.database.PdfBookmarkEntity
import com.example.database.PdfDocumentEntity
import com.example.database.PersonalNoteEntity
import com.example.database.QuizAttemptEntity
import com.example.database.QuizQuestionEntity
import com.example.database.SeedBoardLessons
import com.example.database.SeedCoursesAndLessons
import com.example.database.SeedIcAndQuizzes
import com.example.domain.SearchResultsBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class AcademyRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val courseDao = db.courseDao()
    private val lessonDao = db.lessonDao()
    private val icDao = db.icDao()
    private val quizDao = db.quizDao()
    private val pdfDao = db.pdfDao()
    private val notesDao = db.notesDao()
    private val announcementDao = db.announcementDao()

    fun observeCourses(): Flow<List<CourseEntity>> = courseDao.observeAllCourses()
    fun observeCourse(courseId: String): Flow<CourseEntity?> = courseDao.observeCourse(courseId)
    fun observeAllLessons(): Flow<List<LessonEntity>> = lessonDao.observeAllLessons()
    fun observeLessonsByCourse(courseId: String): Flow<List<LessonEntity>> = lessonDao.observeLessonsByCourse(courseId)
    fun observeLesson(lessonId: String): Flow<LessonEntity?> = lessonDao.observeLesson(lessonId)
    fun observeFeaturedLessons(): Flow<List<LessonEntity>> = lessonDao.observeFeaturedLessons()
    fun observeBookmarkedLessons(): Flow<List<LessonEntity>> = lessonDao.observeBookmarkedLessons()
    fun observeRecentLessons(): Flow<List<LessonEntity>> = lessonDao.observeRecentLessons()
    fun observeAllIcs(): Flow<List<IcEntity>> = icDao.observeAllIcs()
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>> = quizDao.observeAllQuestions()
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>> = quizDao.observeQuizAttempts()
    fun observePdfDocuments(): Flow<List<PdfDocumentEntity>> = pdfDao.observePdfDocuments()
    fun observeAllPdfBookmarks(): Flow<List<PdfBookmarkEntity>> = pdfDao.observeAllPdfBookmarks()
    fun observeBookmarksForPdf(pdfId: String): Flow<List<PdfBookmarkEntity>> = pdfDao.observeBookmarksForPdf(pdfId)
    fun observeAllNotes(): Flow<List<PersonalNoteEntity>> = notesDao.observeAllNotes()
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>> = announcementDao.observeAnnouncements()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (courseDao.count() == 0) {
            courseDao.insertCourses(SeedCoursesAndLessons.courses)
        }
        if (lessonDao.count() == 0) {
            lessonDao.insertLessons(
                SeedCoursesAndLessons.basicAndHardwareLessons + SeedBoardLessons.boardAndNetworkLessons
            )
        }
        if (icDao.count() == 0) {
            icDao.insertIcs(SeedIcAndQuizzes.ics)
        }
        if (quizDao.countQuestions() == 0) {
            quizDao.insertQuestions(SeedIcAndQuizzes.quizQuestions)
        }
        if (announcementDao.count() == 0) {
            announcementDao.insertAnnouncements(SeedIcAndQuizzes.announcements)
        }
        val existingBundled = pdfDao.getPdfDocument("bundled_guide")
        if (existingBundled == null || existingBundled.fileName != "PDF_UPdate.pdf") {
            val bundledFile = ensureBundledPdfCopied()
            val pageCount = countPdfPages(bundledFile)
            pdfDao.upsertPdfDocument(
                PdfDocumentEntity(
                    id = "bundled_guide",
                    title = "PDF UPdate — Mobile Repair A to Z Solution",
                    fileName = "PDF_UPdate.pdf",
                    localPath = bundledFile.absolutePath,
                    isAsset = true,
                    totalPages = pageCount,
                    lastOpenedPage = existingBundled?.lastOpenedPage?.coerceIn(1, pageCount) ?: 1,
                    fileSizeBytes = bundledFile.length(),
                    addedAt = existingBundled?.addedAt ?: System.currentTimeMillis()
                )
            )
            // Refresh seeded courses/lessons/ICs to match the 103-page PDF_UPdate.pdf references
            courseDao.insertCourses(SeedCoursesAndLessons.courses)
            lessonDao.insertLessons(
                SeedCoursesAndLessons.basicAndHardwareLessons + SeedBoardLessons.boardAndNetworkLessons
            )
            icDao.insertIcs(SeedIcAndQuizzes.ics)
            quizDao.insertQuestions(SeedIcAndQuizzes.quizQuestions)
        }
    }

    private fun ensureBundledPdfCopied(): File {
        val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val target = File(dir, "PDF_UPdate.pdf")
        val legacy = File(dir, "mobile_repair_guide.pdf")
        if (legacy.exists()) legacy.delete()
        if (!target.exists() || target.length() < 100_000L) {
            context.assets.open("PDF_UPdate.pdf").use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
        }
        return target
    }

    private fun countPdfPages(file: File): Int {
        return try {
            android.os.ParcelFileDescriptor.open(file, android.os.ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                android.graphics.pdf.PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        } catch (_: Exception) {
            103
        }
    }

    suspend fun importPdfFromUri(uri: Uri): Result<PdfDocumentEntity> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "pdfs").apply { mkdirs() }
            val displayName = resolveDisplayName(uri) ?: "imported_manual_${System.currentTimeMillis()}.pdf"
            val sanitizedName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(dir, "${System.currentTimeMillis()}_$sanitizedName")

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not open selected PDF file."))

            val pageCount = countPdfPages(destFile)
            if (pageCount <= 0) {
                destFile.delete()
                return@withContext Result.failure(IllegalArgumentException("Invalid or empty PDF file."))
            }

            val doc = PdfDocumentEntity(
                id = "pdf_${UUID.randomUUID().toString().take(8)}",
                title = displayName.removeSuffix(".pdf"),
                fileName = displayName,
                localPath = destFile.absolutePath,
                isAsset = false,
                totalPages = pageCount,
                lastOpenedPage = 1,
                fileSizeBytes = destFile.length(),
                addedAt = System.currentTimeMillis()
            )
            pdfDao.upsertPdfDocument(doc)
            Result.success(doc)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) cursor.getString(nameIndex) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteImportedPdf(doc: PdfDocumentEntity) = withContext(Dispatchers.IO) {
        if (!doc.isAsset) {
            File(doc.localPath).delete()
            pdfDao.deleteImportedPdf(doc.id)
        }
    }

    suspend fun getPdfDocument(pdfId: String): PdfDocumentEntity? = pdfDao.getPdfDocument(pdfId)

    suspend fun updatePdfLastPage(pdfId: String, page: Int) {
        pdfDao.updateLastOpenedPage(pdfId, page)
    }

    suspend fun togglePdfBookmark(pdfId: String, pageNumber: Int, label: String, favorite: Boolean = false) {
        val id = "${pdfId}_p$pageNumber"
        pdfDao.upsertPdfBookmark(
            PdfBookmarkEntity(
                id = id,
                pdfId = pdfId,
                pageNumber = pageNumber,
                label = label,
                isFavorite = favorite,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deletePdfBookmark(bookmarkId: String) {
        pdfDao.deletePdfBookmark(bookmarkId)
    }

    suspend fun toggleLessonBookmark(lessonId: String, bookmarked: Boolean) {
        lessonDao.setBookmarked(lessonId, bookmarked)
    }

    suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
        lessonDao.setCompleted(lessonId, completed)
    }

    suspend fun setLessonDownloaded(lessonId: String, downloaded: Boolean) {
        lessonDao.setDownloaded(lessonId, downloaded)
    }

    suspend fun markLessonViewed(lessonId: String) {
        lessonDao.markViewed(lessonId, System.currentTimeMillis())
    }

    suspend fun saveNote(id: String?, title: String, content: String, linkedLessonId: String? = null, linkedPage: Int? = null): PersonalNoteEntity {
        val note = PersonalNoteEntity(
            id = id ?: "note_${UUID.randomUUID().toString().take(10)}",
            title = title.trim(),
            content = content.trim(),
            linkedLessonId = linkedLessonId,
            linkedPageNumber = linkedPage,
            updatedAt = System.currentTimeMillis()
        )
        notesDao.upsertNote(note)
        return note
    }

    suspend fun deleteNote(noteId: String) {
        notesDao.deleteNote(noteId)
    }

    suspend fun getQuestionsForQuiz(courseId: String?): List<QuizQuestionEntity> {
        return if (courseId.isNullOrBlank() || courseId == "random") {
            quizDao.getAllQuestionsOnce().shuffled().take(10)
        } else {
            val list = quizDao.getQuestionsByCourse(courseId)
            if (list.isNotEmpty()) list else quizDao.getAllQuestionsOnce().shuffled().take(8)
        }
    }

    suspend fun saveQuizAttempt(courseId: String, courseTitle: String, score: Int, total: Int, durationSec: Int): QuizAttemptEntity {
        val attempt = QuizAttemptEntity(
            id = "quiz_${UUID.randomUUID().toString().take(10)}",
            courseId = courseId,
            courseTitle = courseTitle,
            score = score,
            totalQuestions = total,
            durationSeconds = durationSec,
            completedAt = System.currentTimeMillis()
        )
        quizDao.insertAttempt(attempt)
        return attempt
    }

    suspend fun globalSearch(rawQuery: String): SearchResultsBundle = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return@withContext SearchResultsBundle(query = "")

        val pageNum = q.toIntOrNull()?.takeIf { it in 1..200 }
        val lessons = lessonDao.searchLessons(q)
        val ics = icDao.searchIcs(q)
        val notes = notesDao.searchNotes(q)
        val pageHits = lessons.map { it.pdfPageNumber to it.titleEn }
            .distinctBy { it.first }

        SearchResultsBundle(
            query = q,
            lessons = lessons,
            ics = ics,
            notes = notes,
            matchedPdfPage = pageNum,
            pdfPageHits = pageHits
        )
    }

    // Used when syncing cloud content into local Room without duplicates
    suspend fun mergeCloudCourses(courses: List<CourseEntity>) {
        if (courses.isNotEmpty()) courseDao.insertCourses(courses)
    }

    suspend fun mergeCloudLessons(cloudLessons: List<LessonEntity>) {
        if (cloudLessons.isEmpty()) return
        val localMap = lessonDao.getAllLessonsOnce().associateBy { it.id }
        val merged = cloudLessons.map { remote ->
            val existing = localMap[remote.id]
            if (existing != null) {
                remote.copy(
                    isBookmarked = existing.isBookmarked,
                    isCompleted = existing.isCompleted,
                    isDownloaded = existing.isDownloaded,
                    lastViewedAt = existing.lastViewedAt
                )
            } else {
                remote
            }
        }
        lessonDao.insertLessons(merged)
    }

    suspend fun mergeCloudIcs(ics: List<IcEntity>) {
        if (ics.isNotEmpty()) icDao.insertIcs(ics)
    }

    suspend fun mergeCloudQuizzes(questions: List<QuizQuestionEntity>) {
        if (questions.isNotEmpty()) quizDao.insertQuestions(questions)
    }

    suspend fun mergeCloudAnnouncements(items: List<AnnouncementEntity>) {
        if (items.isNotEmpty()) announcementDao.insertAnnouncements(items)
    }

    suspend fun upsertLocalLesson(lesson: LessonEntity) = lessonDao.upsertLesson(lesson)
    suspend fun deleteLocalLesson(lessonId: String) = lessonDao.deleteLesson(lessonId)
    suspend fun upsertLocalCourse(course: CourseEntity) = courseDao.upsertCourse(course)
    suspend fun upsertLocalQuiz(question: QuizQuestionEntity) = quizDao.upsertQuestion(question)
    suspend fun deleteLocalQuiz(questionId: String) = quizDao.deleteQuestion(questionId)
    suspend fun upsertLocalAnnouncement(announcement: AnnouncementEntity) = announcementDao.upsertAnnouncement(announcement)
    suspend fun deleteLocalAnnouncement(id: String) = announcementDao.deleteAnnouncement(id)
}
