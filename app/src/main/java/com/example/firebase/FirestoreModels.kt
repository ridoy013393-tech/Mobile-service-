package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProgressDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val language: String = "bn",
    val totalStudySeconds: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    val bookmarkedLessonIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNoteDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val linkedLessonId: String? = null,
    val linkedPageNumber: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPdfBookmarkDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pdfId: String = "",
    val pageNumber: Long = 1L,
    val label: String = "",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudQuizAttemptDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCourseDoc(
    @DocumentId val id: String = "",
    val orderIndex: Long = 0L,
    val level: String = "BASIC",
    val titleBn: String = "",
    val titleEn: String = "",
    val descriptionBn: String = "",
    val descriptionEn: String = "",
    val iconKey: String = "memory",
    val pdfStartPage: Long = 1L,
    val pdfEndPage: Long = 1L,
    val hasSafetyWarning: Boolean = false,
    val safetyNoticeBn: String = "",
    val safetyNoticeEn: String = "",
    val sourceType: String = "CLOUD_PUBLISHED",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudLessonDoc(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val orderIndex: Long = 0L,
    val chapterNumber: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val summaryBn: String = "",
    val summaryEn: String = "",
    val explanationBn: String = "",
    val explanationEn: String = "",
    val technicalTerms: String = "",
    val importantNotesBn: String = "",
    val importantNotesEn: String = "",
    val diagramType: String = "BOARD",
    val pdfPageNumber: Long = 1L,
    val hasSafetyWarning: Boolean = false,
    val safetyWarningBn: String = "",
    val safetyWarningEn: String = "",
    val sourceType: String = "CLOUD_PUBLISHED",
    val featured: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudQuizQuestionDoc(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val questionBn: String = "",
    val questionEn: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctIndex: Long = 0L,
    val explanationBn: String = "",
    val explanationEn: String = "",
    val sourceType: String = "CLOUD_PUBLISHED",
    val referencePage: Long = 1L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAnnouncementDoc(
    @DocumentId val id: String = "",
    val titleBn: String = "",
    val titleEn: String = "",
    val bodyBn: String = "",
    val bodyEn: String = "",
    val appVersion: String? = null,
    val pdfTitle: String? = null,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
