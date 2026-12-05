package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY orderIndex ASC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    fun observeCourse(courseId: String): Flow<CourseEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourse(course: CourseEntity)

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun observeLessonsByCourse(courseId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    fun observeLesson(lessonId: String): Flow<LessonEntity?>

    @Query("SELECT * FROM lessons WHERE isFeatured = 1 ORDER BY orderIndex ASC")
    fun observeFeaturedLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE isBookmarked = 1 ORDER BY orderIndex ASC")
    fun observeBookmarkedLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE lastViewedAt > 0 ORDER BY lastViewedAt DESC LIMIT 10")
    fun observeRecentLessons(): Flow<List<LessonEntity>>

    @Query("""
        SELECT * FROM lessons WHERE 
        titleBn LIKE '%' || :query || '%' OR 
        titleEn LIKE '%' || :query || '%' OR 
        explanationBn LIKE '%' || :query || '%' OR 
        explanationEn LIKE '%' || :query || '%' OR 
        technicalTerms LIKE '%' || :query || '%' OR 
        chapterNumber LIKE '%' || :query || '%'
        ORDER BY orderIndex ASC
    """)
    suspend fun searchLessons(query: String): List<LessonEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(lesson: LessonEntity)

    @Query("DELETE FROM lessons WHERE id = :lessonId")
    suspend fun deleteLesson(lessonId: String)

    @Query("UPDATE lessons SET isBookmarked = :bookmarked WHERE id = :lessonId")
    suspend fun setBookmarked(lessonId: String, bookmarked: Boolean)

    @Query("UPDATE lessons SET isCompleted = :completed WHERE id = :lessonId")
    suspend fun setCompleted(lessonId: String, completed: Boolean)

    @Query("UPDATE lessons SET isDownloaded = :downloaded WHERE id = :lessonId")
    suspend fun setDownloaded(lessonId: String, downloaded: Boolean)

    @Query("UPDATE lessons SET lastViewedAt = :timestamp WHERE id = :lessonId")
    suspend fun markViewed(lessonId: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun count(): Int

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    suspend fun getLessonOnce(lessonId: String): LessonEntity?

    @Query("SELECT * FROM lessons")
    suspend fun getAllLessonsOnce(): List<LessonEntity>
}

@Dao
interface IcDao {
    @Query("SELECT * FROM ics ORDER BY icName ASC")
    fun observeAllIcs(): Flow<List<IcEntity>>

    @Query("""
        SELECT * FROM ics WHERE 
        icName LIKE '%' || :query || '%' OR 
        category LIKE '%' || :query || '%' OR 
        mainFunctionBn LIKE '%' || :query || '%' OR 
        mainFunctionEn LIKE '%' || :query || '%' OR 
        relatedSectionBn LIKE '%' || :query || '%' OR 
        relatedSectionEn LIKE '%' || :query || '%'
        ORDER BY icName ASC
    """)
    suspend fun searchIcs(query: String): List<IcEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIcs(ics: List<IcEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIc(ic: IcEntity)

    @Query("SELECT COUNT(*) FROM ics")
    suspend fun count(): Int
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions")
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE courseId = :courseId")
    suspend fun getQuestionsByCourse(courseId: String): List<QuizQuestionEntity>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestionsOnce(): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestion(question: QuizQuestionEntity)

    @Query("DELETE FROM quiz_questions WHERE id = :questionId")
    suspend fun deleteQuestion(questionId: String)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun countQuestions(): Int
}

@Dao
interface PdfDao {
    @Query("SELECT * FROM pdf_documents ORDER BY addedAt ASC")
    fun observePdfDocuments(): Flow<List<PdfDocumentEntity>>

    @Query("SELECT * FROM pdf_documents WHERE id = :pdfId")
    suspend fun getPdfDocument(pdfId: String): PdfDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPdfDocument(doc: PdfDocumentEntity)

    @Query("DELETE FROM pdf_documents WHERE id = :pdfId AND isAsset = 0")
    suspend fun deleteImportedPdf(pdfId: String)

    @Query("UPDATE pdf_documents SET lastOpenedPage = :page WHERE id = :pdfId")
    suspend fun updateLastOpenedPage(pdfId: String, page: Int)

    @Query("SELECT * FROM pdf_bookmarks ORDER BY createdAt DESC")
    fun observeAllPdfBookmarks(): Flow<List<PdfBookmarkEntity>>

    @Query("SELECT * FROM pdf_bookmarks WHERE pdfId = :pdfId ORDER BY pageNumber ASC")
    fun observeBookmarksForPdf(pdfId: String): Flow<List<PdfBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPdfBookmark(bookmark: PdfBookmarkEntity)

    @Query("DELETE FROM pdf_bookmarks WHERE id = :bookmarkId")
    suspend fun deletePdfBookmark(bookmarkId: String)

    @Query("SELECT COUNT(*) FROM pdf_documents")
    suspend fun countDocs(): Int
}

@Dao
interface NotesDao {
    @Query("SELECT * FROM personal_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<PersonalNoteEntity>>

    @Query("SELECT * FROM personal_notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    suspend fun searchNotes(query: String): List<PersonalNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: String)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY publishedAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(items: List<AnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncement(item: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun count(): Int
}
