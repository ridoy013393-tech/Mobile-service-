package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val level: String, // BASIC, HARDWARE, BOARD_LEVEL
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val iconKey: String,
    val pdfStartPage: Int,
    val pdfEndPage: Int,
    val hasSafetyWarning: Boolean = false,
    val safetyNoticeBn: String = "",
    val safetyNoticeEn: String = "",
    val sourceType: String = "ADDITIONAL_KNOWLEDGE" // PDF_CORE or ADDITIONAL_KNOWLEDGE or CLOUD_PUBLISHED
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val orderIndex: Int,
    val chapterNumber: String,
    val titleBn: String,
    val titleEn: String,
    val summaryBn: String,
    val summaryEn: String,
    val explanationBn: String,
    val explanationEn: String,
    val technicalTerms: String, // Comma-separated terms
    val importantNotesBn: String,
    val importantNotesEn: String,
    val diagramType: String, // CHARGING, POWER, AUDIO, WIFI, CAMERA, NETWORK, BOARD, REBALLING, JUMPER, MULTIMETER
    val pdfPageNumber: Int,
    val hasSafetyWarning: Boolean = false,
    val safetyWarningBn: String = "",
    val safetyWarningEn: String = "",
    val sourceType: String = "ADDITIONAL_KNOWLEDGE",
    val isFeatured: Boolean = false,
    val isBookmarked: Boolean = false,
    val isCompleted: Boolean = false,
    val isDownloaded: Boolean = true,
    val lastViewedAt: Long = 0L
)

@Entity(tableName = "ics")
data class IcEntity(
    @PrimaryKey val id: String,
    val icName: String,
    val category: String,
    val mainFunctionBn: String,
    val mainFunctionEn: String,
    val relatedSectionBn: String,
    val relatedSectionEn: String,
    val explanationBn: String,
    val explanationEn: String,
    val relatedLessonId: String,
    val referencePage: Int,
    val sourceType: String = "ADDITIONAL_KNOWLEDGE"
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val questionBn: String,
    val questionEn: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,
    val explanationBn: String,
    val explanationEn: String,
    val sourceType: String = "ADDITIONAL_KNOWLEDGE",
    val referencePage: Int = 1
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey val id: String,
    val courseId: String,
    val courseTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val durationSeconds: Int,
    val completedAt: Long
)

@Entity(tableName = "pdf_bookmarks")
data class PdfBookmarkEntity(
    @PrimaryKey val id: String,
    val pdfId: String,
    val pageNumber: Int,
    val label: String,
    val isFavorite: Boolean = false,
    val createdAt: Long
)

@Entity(tableName = "pdf_documents")
data class PdfDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val fileName: String,
    val localPath: String,
    val isAsset: Boolean,
    val totalPages: Int,
    val lastOpenedPage: Int = 1,
    val fileSizeBytes: Long = 0L,
    val addedAt: Long
)

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val linkedLessonId: String? = null,
    val linkedPageNumber: Int? = null,
    val updatedAt: Long
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val publishedAt: Long
)
