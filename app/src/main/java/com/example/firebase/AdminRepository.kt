package com.example.firebase

import android.content.Context
import com.example.database.AnnouncementEntity
import com.example.database.CourseEntity
import com.example.database.LessonEntity
import com.example.database.QuizQuestionEntity
import com.example.repository.AcademyRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.UUID

class AdminRepository(
    private val db: FirebaseFirestore?,
    private val academyRepository: AcademyRepository,
    private val auth: FirebaseAuth?
) {
    constructor(context: Context, academyRepository: AcademyRepository) : this(
        db = if (isFirebaseReady(context)) {
            resolveGoogleServicesString(context, "firestore_database_id")?.let { dbId ->
                runCatching { FirebaseFirestore.getInstance(dbId) }.getOrNull()
            }
        } else null,
        academyRepository = academyRepository,
        auth = if (isFirebaseReady(context)) runCatching { Firebase.auth }.getOrNull() else null
    )

    private fun requireFirestore(): FirebaseFirestore {
        return db ?: throw IllegalStateException("Cloud admin unavailable: google-services.json is missing in this build.")
    }

    private fun requireUid(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required for admin operations.")
    }

    suspend fun verifyIsAdmin(): Boolean {
        val user = auth?.currentUser ?: return false
        if (user.email == "mehedi0169019@gmail.com" && user.isEmailVerified) {
            return true
        }
        val firestore = db ?: return false
        return try {
            val snap = firestore.collection("admins").document(user.uid).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/${user.uid}")
            false
        }
    }

    suspend fun saveAdminCourse(course: CourseEntity, published: Boolean): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = course.id.ifBlank { "course_${UUID.randomUUID().toString().take(8)}" }
        val path = "courses/$docId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            val docRef = firestore.collection("courses").document(docId)
            val exists = docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "orderIndex" to course.orderIndex,
                        "level" to course.level,
                        "titleBn" to course.titleBn.take(200),
                        "titleEn" to course.titleEn.take(200),
                        "descriptionBn" to course.descriptionBn.take(2000),
                        "descriptionEn" to course.descriptionEn.take(2000),
                        "iconKey" to course.iconKey.take(64),
                        "pdfStartPage" to course.pdfStartPage.coerceIn(1, 2000),
                        "pdfEndPage" to course.pdfEndPage.coerceIn(1, 2000),
                        "hasSafetyWarning" to course.hasSafetyWarning,
                        "safetyNoticeBn" to course.safetyNoticeBn.take(1000),
                        "safetyNoticeEn" to course.safetyNoticeEn.take(1000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "published" to published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "orderIndex" to course.orderIndex,
                        "level" to course.level,
                        "titleBn" to course.titleBn.take(200),
                        "titleEn" to course.titleEn.take(200),
                        "descriptionBn" to course.descriptionBn.take(2000),
                        "descriptionEn" to course.descriptionEn.take(2000),
                        "iconKey" to course.iconKey.take(64),
                        "pdfStartPage" to course.pdfStartPage.coerceIn(1, 2000),
                        "pdfEndPage" to course.pdfEndPage.coerceIn(1, 2000),
                        "hasSafetyWarning" to course.hasSafetyWarning,
                        "safetyNoticeBn" to course.safetyNoticeBn.take(1000),
                        "safetyNoticeEn" to course.safetyNoticeEn.take(1000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            academyRepository.upsertLocalCourse(course.copy(id = docId, sourceType = "CLOUD_PUBLISHED"))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminLesson(lesson: LessonEntity, published: Boolean): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = lesson.id.ifBlank { "lesson_${UUID.randomUUID().toString().take(8)}" }
        val path = "lessons/$docId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            val docRef = firestore.collection("lessons").document(docId)
            val exists = docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "courseId" to lesson.courseId.take(128),
                        "orderIndex" to lesson.orderIndex.coerceIn(0, 5000),
                        "chapterNumber" to lesson.chapterNumber.ifBlank { "New" }.take(40),
                        "titleBn" to lesson.titleBn.take(250),
                        "titleEn" to lesson.titleEn.take(250),
                        "summaryBn" to lesson.summaryBn.take(1000),
                        "summaryEn" to lesson.summaryEn.take(1000),
                        "explanationBn" to lesson.explanationBn.take(20000),
                        "explanationEn" to lesson.explanationEn.take(20000),
                        "technicalTerms" to lesson.technicalTerms.take(1000),
                        "importantNotesBn" to lesson.importantNotesBn.take(3000),
                        "importantNotesEn" to lesson.importantNotesEn.take(3000),
                        "diagramType" to lesson.diagramType.take(64),
                        "pdfPageNumber" to lesson.pdfPageNumber.coerceIn(1, 2000),
                        "hasSafetyWarning" to lesson.hasSafetyWarning,
                        "safetyWarningBn" to lesson.safetyWarningBn.take(1000),
                        "safetyWarningEn" to lesson.safetyWarningEn.take(1000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "featured" to lesson.isFeatured,
                        "published" to published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "courseId" to lesson.courseId.take(128),
                        "orderIndex" to lesson.orderIndex.coerceIn(0, 5000),
                        "chapterNumber" to lesson.chapterNumber.ifBlank { "New" }.take(40),
                        "titleBn" to lesson.titleBn.take(250),
                        "titleEn" to lesson.titleEn.take(250),
                        "summaryBn" to lesson.summaryBn.take(1000),
                        "summaryEn" to lesson.summaryEn.take(1000),
                        "explanationBn" to lesson.explanationBn.take(20000),
                        "explanationEn" to lesson.explanationEn.take(20000),
                        "technicalTerms" to lesson.technicalTerms.take(1000),
                        "importantNotesBn" to lesson.importantNotesBn.take(3000),
                        "importantNotesEn" to lesson.importantNotesEn.take(3000),
                        "diagramType" to lesson.diagramType.take(64),
                        "pdfPageNumber" to lesson.pdfPageNumber.coerceIn(1, 2000),
                        "hasSafetyWarning" to lesson.hasSafetyWarning,
                        "safetyWarningBn" to lesson.safetyWarningBn.take(1000),
                        "safetyWarningEn" to lesson.safetyWarningEn.take(1000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "featured" to lesson.isFeatured,
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            academyRepository.upsertLocalLesson(lesson.copy(id = docId, sourceType = "CLOUD_PUBLISHED"))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminLesson(lessonId: String): Result<Unit> {
        val path = "lessons/$lessonId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            firestore.collection("lessons").document(lessonId).delete().await()
            academyRepository.deleteLocalLesson(lessonId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminQuiz(question: QuizQuestionEntity, published: Boolean): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = question.id.ifBlank { "q_${UUID.randomUUID().toString().take(8)}" }
        val path = "quizzes/$docId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            val docRef = firestore.collection("quizzes").document(docId)
            val exists = docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "courseId" to question.courseId.take(128),
                        "questionBn" to question.questionBn.take(1000),
                        "questionEn" to question.questionEn.take(1000),
                        "optionA" to question.optionA.take(500),
                        "optionB" to question.optionB.take(500),
                        "optionC" to question.optionC.take(500),
                        "optionD" to question.optionD.take(500),
                        "correctIndex" to question.correctIndex.coerceIn(0, 3),
                        "explanationBn" to question.explanationBn.take(2000),
                        "explanationEn" to question.explanationEn.take(2000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "referencePage" to question.referencePage.coerceIn(1, 2000),
                        "published" to published,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "courseId" to question.courseId.take(128),
                        "questionBn" to question.questionBn.take(1000),
                        "questionEn" to question.questionEn.take(1000),
                        "optionA" to question.optionA.take(500),
                        "optionB" to question.optionB.take(500),
                        "optionC" to question.optionC.take(500),
                        "optionD" to question.optionD.take(500),
                        "correctIndex" to question.correctIndex.coerceIn(0, 3),
                        "explanationBn" to question.explanationBn.take(2000),
                        "explanationEn" to question.explanationEn.take(2000),
                        "sourceType" to "CLOUD_PUBLISHED",
                        "referencePage" to question.referencePage.coerceIn(1, 2000),
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            academyRepository.upsertLocalQuiz(question.copy(id = docId, sourceType = "CLOUD_PUBLISHED"))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminQuiz(quizId: String): Result<Unit> {
        val path = "quizzes/$quizId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            firestore.collection("quizzes").document(quizId).delete().await()
            academyRepository.deleteLocalQuiz(quizId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAdminAnnouncement(
        id: String?,
        titleBn: String,
        titleEn: String,
        bodyBn: String,
        bodyEn: String,
        appVersion: String?,
        pdfTitle: String?,
        published: Boolean
    ): Result<Unit> {
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docId = id?.takeIf { it.isNotBlank() } ?: "ann_${UUID.randomUUID().toString().take(8)}"
        val path = "announcements/$docId"
        return try {
            val firestore = requireFirestore()
            requireUid()
            val docRef = firestore.collection("announcements").document(docId)
            val exists = docRef.get().await().exists()
            if (!exists) {
                val createMap = mapOf<String, Any?>(
                    "titleBn" to titleBn.take(200),
                    "titleEn" to titleEn.take(200),
                    "bodyBn" to bodyBn.take(5000),
                    "bodyEn" to bodyEn.take(5000),
                    "appVersion" to appVersion?.takeIf { it.isNotBlank() }?.take(50),
                    "pdfTitle" to pdfTitle?.takeIf { it.isNotBlank() }?.take(200),
                    "published" to published,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf<String, Any?>(
                    "titleBn" to titleBn.take(200),
                    "titleEn" to titleEn.take(200),
                    "bodyBn" to bodyBn.take(5000),
                    "bodyEn" to bodyEn.take(5000),
                    "appVersion" to appVersion?.takeIf { it.isNotBlank() }?.take(50),
                    "pdfTitle" to pdfTitle?.takeIf { it.isNotBlank() }?.take(200),
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updateMap).await()
            }
            academyRepository.upsertLocalAnnouncement(
                AnnouncementEntity(
                    id = docId,
                    titleBn = titleBn,
                    titleEn = titleEn,
                    bodyBn = bodyBn,
                    bodyEn = bodyEn,
                    publishedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
