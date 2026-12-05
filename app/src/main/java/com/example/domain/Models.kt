package com.example.domain

enum class AppLanguage(val code: String, val displayName: String) {
    BENGALI("bn", "বাংলা"),
    ENGLISH("en", "English")
}

enum class CourseLevel(val bnLabel: String, val enLabel: String) {
    BASIC("বেসিক ও ফাউন্ডেশন", "Basic & Foundation"),
    HARDWARE("হার্ডওয়্যার সেকশন", "Hardware Sections"),
    BOARD_LEVEL("বোর্ড-লেভেল রিপেয়ার", "Board-Level Repair")
}

enum class ContentSource(val bnBadge: String, val enBadge: String) {
    PDF_CORE("PDF রেফারেন্স", "PDF Reference"),
    ADDITIONAL_KNOWLEDGE("Additional Knowledge", "Additional Knowledge"),
    CLOUD_PUBLISHED("ক্লাউড আপডেট", "Cloud Update")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyTip(
    val id: Int,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val relatedSection: String
)

data class SearchResultsBundle(
    val query: String,
    val lessons: List<com.example.database.LessonEntity> = emptyList(),
    val ics: List<com.example.database.IcEntity> = emptyList(),
    val notes: List<com.example.database.PersonalNoteEntity> = emptyList(),
    val matchedPdfPage: Int? = null,
    val pdfPageHits: List<Pair<Int, String>> = emptyList()
)
