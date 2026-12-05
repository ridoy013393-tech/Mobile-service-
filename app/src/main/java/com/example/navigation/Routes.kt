package com.example.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val COURSES = "courses"
    const val COURSE_DETAILS = "course_details/{courseId}"
    const val LESSON_DETAILS = "lesson_details/{lessonId}"
    const val PDF_READER = "pdf_reader?pdfId={pdfId}&page={page}"
    const val SEARCH = "search"
    const val SEARCH_RESULTS = "search_results/{query}"
    const val IC_DATABASE = "ic_database"
    const val ELECTRONICS_TOOLS = "electronics_tools"
    const val CALCULATORS = "calculators"
    const val QUIZ = "quiz?courseId={courseId}"
    const val QUIZ_RESULTS = "quiz_results/{score}/{total}/{durationSec}/{courseTitle}"
    const val BOOKMARKS = "bookmarks"
    const val PERSONAL_NOTES = "personal_notes"
    const val DOWNLOAD_MANAGER = "download_manager"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ADMIN_DASHBOARD = "admin_dashboard"

    fun courseDetails(courseId: String) = "course_details/$courseId"
    fun lessonDetails(lessonId: String) = "lesson_details/$lessonId"
    fun pdfReader(pdfId: String = "bundled_guide", page: Int = 1) =
        "pdf_reader?pdfId=$pdfId&page=$page"
    fun searchResults(query: String): String =
        "search_results/${android.net.Uri.encode(query)}"
    fun quiz(courseId: String = "random") = "quiz?courseId=$courseId"
    fun quizResults(score: Int, total: Int, durationSec: Int, courseTitle: String): String =
        "quiz_results/$score/$total/$durationSec/${android.net.Uri.encode(courseTitle)}"
}
