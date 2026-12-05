package com.example.firebase

import android.content.Context
import com.example.R
import com.example.database.AnnouncementEntity
import com.example.database.AppDatabase
import com.example.database.CourseEntity
import com.example.database.LessonEntity
import com.example.database.PdfBookmarkEntity
import com.example.database.PersonalNoteEntity
import com.example.database.QuizAttemptEntity
import com.example.database.QuizQuestionEntity
import com.example.repository.AcademyRepository
import com.example.repository.UserPreferencesRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val localDb: AppDatabase,
    private val academyRepository: AcademyRepository,
    private val prefsRepository: UserPreferencesRepository,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(
        context: Context,
        localDb: AppDatabase,
        academyRepository: AcademyRepository,
        prefsRepository: UserPreferencesRepository
    ) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        localDb = localDb,
        academyRepository = academyRepository,
        prefsRepository = prefsRepository
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing.")
    }

    suspend fun syncAllUserAndPublicContent(): Result<String> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in with Google to sync cloud data."))

        return try {
            // 1. Push & pull user progress (duplicate-free deterministic IDs)
            syncUserProgress(uid)
            syncNotes(uid)
            syncPdfBookmarks(uid)
            syncQuizAttempts(uid)

            // 2. Pull published cloud updates (strictly filtered by published == true to match rules)
            pullPublishedContent()

            prefsRepository.setLastSyncTimestamp(System.currentTimeMillis())
            Result.success("Sync completed")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    private suspend fun syncUserProgress(uid: String) {
        val path = "users/$uid"
        val docRef = db.collection("users").document(uid)
        val settings = prefsRepository.userSettings.first()
        val allLessons = localDb.lessonDao().getAllLessonsOnce()
        val localCompleted = allLessons.filter { it.isCompleted }.map { it.id }.take(500)
        val localBookmarked = allLessons.filter { it.isBookmarked }.map { it.id }.take(500)

        val snapshot = try {
            docRef.get().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            throw e
        }

        val remote = snapshot.toObject(UserProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val mergedCompleted = (localCompleted + (remote?.completedLessonIds ?: emptyList())).distinct().take(500)
        val mergedBookmarked = (localBookmarked + (remote?.bookmarkedLessonIds ?: emptyList())).distinct().take(500)
        val mergedStudySeconds = maxOf(settings.totalStudySeconds, remote?.totalStudySeconds ?: 0L)

        // Apply remote completions/bookmarks locally without duplicating rows
        mergedCompleted.forEach { lessonId ->
            localDb.lessonDao().setCompleted(lessonId, true)
        }
        mergedBookmarked.forEach { lessonId ->
            localDb.lessonDao().setBookmarked(lessonId, true)
        }
        if (mergedStudySeconds > settings.totalStudySeconds) {
            prefsRepository.addStudySeconds(mergedStudySeconds - settings.totalStudySeconds)
        }

        val displayName = (auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Learner").take(100)

        if (!snapshot.exists()) {
            val createMap = mapOf(
                "userId" to uid,
                "displayName" to displayName,
                "language" to settings.language.code,
                "totalStudySeconds" to mergedStudySeconds,
                "completedLessonIds" to mergedCompleted,
                "bookmarkedLessonIds" to mergedBookmarked,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(createMap).await()
        } else {
            val updateMap = mapOf(
                "displayName" to displayName,
                "language" to settings.language.code,
                "totalStudySeconds" to mergedStudySeconds,
                "completedLessonIds" to mergedCompleted,
                "bookmarkedLessonIds" to mergedBookmarked,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updateMap).await()
        }
    }

    private suspend fun syncNotes(uid: String) {
        val colRef = db.collection("users").document(uid).collection("notes")
        val remoteSnap = colRef.get().await()
        val remoteNotes = remoteSnap.toObjects(CloudNoteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val localNotes = localDb.notesDao().observeAllNotes().first()

        val remoteMap = remoteNotes.associateBy { it.id }
        val localMap = localNotes.associateBy { it.id }

        // Pull remote notes missing locally
        remoteNotes.forEach { remote ->
            val local = localMap[remote.id]
            val remoteTs = remote.updatedAt?.toDate()?.time ?: 0L
            if (local == null || remoteTs > local.updatedAt) {
                localDb.notesDao().upsertNote(
                    PersonalNoteEntity(
                        id = remote.id,
                        title = remote.title,
                        content = remote.content,
                        linkedLessonId = remote.linkedLessonId,
                        linkedPageNumber = remote.linkedPageNumber?.toInt(),
                        updatedAt = if (remoteTs > 0L) remoteTs else System.currentTimeMillis()
                    )
                )
            }
        }

        // Push local notes missing or newer remotely
        localNotes.forEach { note ->
            if (note.title.isBlank() || note.content.isBlank()) return@forEach
            val existingRemote = remoteMap[note.id]
            val docRef = colRef.document(note.id)
            if (existingRemote == null) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "title" to note.title.take(200),
                    "content" to note.content.take(10000),
                    "linkedLessonId" to note.linkedLessonId?.take(128),
                    "linkedPageNumber" to note.linkedPageNumber?.takeIf { it in 1..1000 },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val remoteTs = existingRemote.updatedAt?.toDate()?.time ?: 0L
                if (note.updatedAt > remoteTs) {
                    val updateMap = mapOf<String, Any?>(
                        "title" to note.title.take(200),
                        "content" to note.content.take(10000),
                        "linkedLessonId" to note.linkedLessonId?.take(128),
                        "linkedPageNumber" to note.linkedPageNumber?.takeIf { it in 1..1000 },
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    docRef.update(updateMap).await()
                }
            }
        }
    }

    private suspend fun syncPdfBookmarks(uid: String) {
        val colRef = db.collection("users").document(uid).collection("pdf_bookmarks")
        val remoteSnap = colRef.get().await()
        val remoteList = remoteSnap.toObjects(CloudPdfBookmarkDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val localList = localDb.pdfDao().observeAllPdfBookmarks().first()
        val remoteMap = remoteList.associateBy { it.id }

        remoteList.forEach { r ->
            if (localList.none { it.id == r.id }) {
                localDb.pdfDao().upsertPdfBookmark(
                    PdfBookmarkEntity(
                        id = r.id,
                        pdfId = r.pdfId,
                        pageNumber = r.pageNumber.toInt(),
                        label = r.label,
                        isFavorite = r.favorite,
                        createdAt = r.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                )
            }
        }

        localList.forEach { b ->
            val docRef = colRef.document(b.id)
            if (!remoteMap.containsKey(b.id)) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "pdfId" to b.pdfId.take(128),
                        "pageNumber" to b.pageNumber.coerceIn(1, 2000),
                        "label" to b.label.ifBlank { "Page ${b.pageNumber}" }.take(200),
                        "favorite" to b.isFavorite,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    private suspend fun syncQuizAttempts(uid: String) {
        val colRef = db.collection("users").document(uid).collection("quiz_attempts")
        val remoteSnap = colRef.get().await()
        val remoteList = remoteSnap.toObjects(CloudQuizAttemptDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val localList = localDb.quizDao().observeQuizAttempts().first()
        val remoteIds = remoteList.map { it.id }.toSet()

        remoteList.forEach { r ->
            if (localList.none { it.id == r.id }) {
                localDb.quizDao().insertAttempt(
                    QuizAttemptEntity(
                        id = r.id,
                        courseId = r.courseId,
                        courseTitle = r.courseTitle,
                        score = r.score.toInt(),
                        totalQuestions = r.totalQuestions.toInt(),
                        durationSeconds = r.durationSeconds.toInt(),
                        completedAt = r.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                )
            }
        }

        localList.forEach { attempt ->
            if (attempt.id !in remoteIds) {
                colRef.document(attempt.id).set(
                    mapOf(
                        "userId" to uid,
                        "courseId" to attempt.courseId.take(128),
                        "courseTitle" to attempt.courseTitle.ifBlank { "Quiz" }.take(200),
                        "score" to attempt.score.coerceAtLeast(0),
                        "totalQuestions" to attempt.totalQuestions.coerceAtLeast(1),
                        "durationSeconds" to attempt.durationSeconds.coerceAtLeast(0),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun deleteNoteFromCloud(noteId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "users/$uid/notes/$noteId"
        return try {
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun pullPublishedContent(): Result<Unit> {
        requireUserId()
        return try {
            val coursesSnap = db.collection("courses").whereEqualTo("published", true).get().await()
            val cloudCourses = coursesSnap.toObjects(CloudCourseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map {
                    CourseEntity(
                        id = it.id,
                        orderIndex = it.orderIndex.toInt(),
                        level = it.level,
                        titleBn = it.titleBn,
                        titleEn = it.titleEn,
                        descriptionBn = it.descriptionBn,
                        descriptionEn = it.descriptionEn,
                        iconKey = it.iconKey,
                        pdfStartPage = it.pdfStartPage.toInt(),
                        pdfEndPage = it.pdfEndPage.toInt(),
                        hasSafetyWarning = it.hasSafetyWarning,
                        safetyNoticeBn = it.safetyNoticeBn,
                        safetyNoticeEn = it.safetyNoticeEn,
                        sourceType = it.sourceType
                    )
                }
            academyRepository.mergeCloudCourses(cloudCourses)

            val lessonsSnap = db.collection("lessons").whereEqualTo("published", true).get().await()
            val cloudLessons = lessonsSnap.toObjects(CloudLessonDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map {
                    LessonEntity(
                        id = it.id,
                        courseId = it.courseId,
                        orderIndex = it.orderIndex.toInt(),
                        chapterNumber = it.chapterNumber,
                        titleBn = it.titleBn,
                        titleEn = it.titleEn,
                        summaryBn = it.summaryBn,
                        summaryEn = it.summaryEn,
                        explanationBn = it.explanationBn,
                        explanationEn = it.explanationEn,
                        technicalTerms = it.technicalTerms,
                        importantNotesBn = it.importantNotesBn,
                        importantNotesEn = it.importantNotesEn,
                        diagramType = it.diagramType,
                        pdfPageNumber = it.pdfPageNumber.toInt(),
                        hasSafetyWarning = it.hasSafetyWarning,
                        safetyWarningBn = it.safetyWarningBn,
                        safetyWarningEn = it.safetyWarningEn,
                        sourceType = it.sourceType,
                        isFeatured = it.featured,
                        isDownloaded = true
                    )
                }
            academyRepository.mergeCloudLessons(cloudLessons)

            val quizSnap = db.collection("quizzes").whereEqualTo("published", true).get().await()
            val cloudQuizzes = quizSnap.toObjects(CloudQuizQuestionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map {
                    QuizQuestionEntity(
                        id = it.id,
                        courseId = it.courseId,
                        questionBn = it.questionBn,
                        questionEn = it.questionEn,
                        optionA = it.optionA,
                        optionB = it.optionB,
                        optionC = it.optionC,
                        optionD = it.optionD,
                        correctIndex = it.correctIndex.toInt(),
                        explanationBn = it.explanationBn,
                        explanationEn = it.explanationEn,
                        sourceType = it.sourceType,
                        referencePage = it.referencePage.toInt()
                    )
                }
            academyRepository.mergeCloudQuizzes(cloudQuizzes)

            val annSnap = db.collection("announcements").whereEqualTo("published", true).get().await()
            val cloudAnns = annSnap.toObjects(CloudAnnouncementDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .map {
                    AnnouncementEntity(
                        id = it.id,
                        titleBn = it.titleBn,
                        titleEn = it.titleEn,
                        bodyBn = it.bodyBn,
                        bodyEn = it.bodyEn,
                        publishedAt = it.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                }
            academyRepository.mergeCloudAnnouncements(cloudAnns)

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "courses|lessons|quizzes|announcements")
            Result.failure(e)
        }
    }
}
