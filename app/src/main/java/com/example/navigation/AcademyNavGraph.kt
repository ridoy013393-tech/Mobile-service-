package com.example.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.presentation.AcademyViewModel
import com.example.presentation.AdminDashboardScreen
import com.example.presentation.BookmarksScreen
import com.example.presentation.CalculatorsScreen
import com.example.presentation.CourseDetailsScreen
import com.example.presentation.CoursesScreen
import com.example.presentation.DownloadManagerScreen
import com.example.presentation.ElectronicsToolsScreen
import com.example.presentation.HomeDashboardScreen
import com.example.presentation.IcDatabaseScreen
import com.example.presentation.LessonDetailsScreen
import com.example.presentation.LoginScreen
import com.example.presentation.OnboardingScreen
import com.example.presentation.PdfReaderScreen
import com.example.presentation.PersonalNotesScreen
import com.example.presentation.ProfileScreen
import com.example.presentation.QuizResultsScreen
import com.example.presentation.QuizScreen
import com.example.presentation.SearchResultsScreen
import com.example.presentation.SearchScreen
import com.example.presentation.SettingsScreen
import com.example.presentation.SplashScreen
import com.example.utils.AppStrings
import com.google.firebase.auth.FirebaseUser

private val bottomTabRoutes = setOf(
    Routes.HOME,
    Routes.COURSES,
    Routes.SEARCH,
    Routes.BOOKMARKS,
    Routes.PROFILE
)

@Composable
fun AcademyNavGraph(
    viewModel: AcademyViewModel,
    currentUser: FirebaseUser?
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val allLessons by viewModel.allLessons.collectAsStateWithLifecycle()
    val featuredLessons by viewModel.featuredLessons.collectAsStateWithLifecycle()
    val recentLessons by viewModel.recentLessons.collectAsStateWithLifecycle()
    val bookmarkedLessons by viewModel.bookmarkedLessons.collectAsStateWithLifecycle()
    val allIcs by viewModel.allIcs.collectAsStateWithLifecycle()
    val allQuizQuestions by viewModel.allQuizQuestions.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val pdfDocuments by viewModel.pdfDocuments.collectAsStateWithLifecycle()
    val pdfBookmarks by viewModel.pdfBookmarks.collectAsStateWithLifecycle()
    val personalNotes by viewModel.personalNotes.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val isAdminVerified by viewModel.isAdminVerified.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val language = userSettings.language

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(currentUser?.uid) {
        if (currentUser != null) {
            viewModel.checkAdminAccess()
        }
    }

    val showBottomBar = currentRoute in bottomTabRoutes

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val items = listOf(
                        Triple(Routes.HOME, AppStrings.home(language), Icons.Default.Home),
                        Triple(Routes.COURSES, AppStrings.courses(language), Icons.AutoMirrored.Filled.MenuBook),
                        Triple(Routes.SEARCH, AppStrings.search(language), Icons.Default.Search),
                        Triple(Routes.BOOKMARKS, AppStrings.bookmarks(language), Icons.Default.Bookmark),
                        Triple(Routes.PROFILE, AppStrings.profile(language), Icons.Default.Person)
                    )
                    items.forEach { (route, label, icon) ->
                        val selected = currentRoute == route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1) },
                            modifier = Modifier.testTag("bottom_tab_$route")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onboardingCompleted = userSettings.onboardingCompleted,
                        language = language,
                        onNavigateNext = { goHome ->
                            val target = if (goHome) Routes.HOME else Routes.ONBOARDING
                            navController.navigate(target) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        language = language,
                        onSelectLanguage = { viewModel.setLanguage(it) },
                        onFinishOnboarding = {
                            viewModel.completeOnboarding()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                        onGoToLogin = {
                            viewModel.completeOnboarding()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.LOGIN) {
                    LoginScreen(
                        language = language,
                        onAuthSuccess = {
                            viewModel.syncCloudNow()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onContinueOffline = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.HOME) {
                    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                        HomeDashboardScreen(
                            language = language,
                            isOnline = isOnline,
                            courses = courses,
                            allLessons = allLessons,
                            featuredLessons = featuredLessons,
                            recentLessons = recentLessons,
                            bookmarkedLessons = bookmarkedLessons,
                            announcements = announcements,
                            dailyTip = viewModel.dailyTip,
                            lastReadLessonId = userSettings.lastReadLessonId,
                            onToggleLanguage = { viewModel.toggleLanguage() },
                            onOpenSearch = { navController.navigate(Routes.SEARCH) },
                            onOpenCourse = { id -> navController.navigate(Routes.courseDetails(id)) },
                            onOpenAllCourses = {
                                navController.navigate(Routes.COURSES) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                            onOpenPdfReader = {
                                navController.navigate(
                                    Routes.pdfReader(userSettings.lastReadPdfId, userSettings.lastReadPdfPage)
                                )
                            },
                            onOpenIcDatabase = { navController.navigate(Routes.IC_DATABASE) },
                            onOpenCalculators = { navController.navigate(Routes.CALCULATORS) },
                            onOpenTools = { navController.navigate(Routes.ELECTRONICS_TOOLS) },
                            onOpenQuiz = { navController.navigate(Routes.quiz("random")) },
                            onOpenNotes = { navController.navigate(Routes.PERSONAL_NOTES) },
                            onOpenDownloads = { navController.navigate(Routes.DOWNLOAD_MANAGER) },
                            onToggleBookmark = { lesson ->
                                viewModel.toggleLessonBookmark(lesson.id, lesson.isBookmarked)
                            }
                        )
                    }
                }

                composable(Routes.COURSES) {
                    CoursesScreen(
                        language = language,
                        isOnline = isOnline,
                        courses = courses,
                        allLessons = allLessons,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenCourse = { courseId -> navController.navigate(Routes.courseDetails(courseId)) }
                    )
                }

                composable(
                    route = Routes.COURSE_DETAILS,
                    arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                ) { entry ->
                    val courseId = entry.arguments?.getString("courseId") ?: ""
                    val course = courses.firstOrNull { it.id == courseId }
                    val courseLessons = allLessons.filter { it.courseId == courseId }
                    CourseDetailsScreen(
                        course = course,
                        lessons = courseLessons,
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenLesson = { lessonId -> navController.navigate(Routes.lessonDetails(lessonId)) },
                        onToggleBookmark = { lesson ->
                            viewModel.toggleLessonBookmark(lesson.id, lesson.isBookmarked)
                        },
                        onOpenPdfPage = { page ->
                            navController.navigate(Routes.pdfReader(userSettings.lastReadPdfId, page))
                        },
                        onStartCourseQuiz = { cid, _ ->
                            navController.navigate(Routes.quiz(cid))
                        }
                    )
                }

                composable(
                    route = Routes.LESSON_DETAILS,
                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                ) { entry ->
                    val lessonId = entry.arguments?.getString("lessonId") ?: ""
                    val lesson = allLessons.firstOrNull { it.id == lessonId }
                    LessonDetailsScreen(
                        lesson = lesson,
                        allLessons = allLessons,
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onLessonOpened = { viewModel.onLessonOpened(it) },
                        onTrackStudySeconds = { viewModel.addStudySeconds(it) },
                        onToggleBookmark = { l -> viewModel.toggleLessonBookmark(l.id, l.isBookmarked) },
                        onToggleCompleted = { l -> viewModel.toggleLessonCompleted(l.id, l.isCompleted) },
                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                        onOpenPdfPage = { page ->
                            navController.navigate(Routes.pdfReader(userSettings.lastReadPdfId, page))
                        },
                        onSaveNote = { title, content, lId, page ->
                            viewModel.saveNote(null, title, content, lId, page)
                        }
                    )
                }

                composable(
                    route = Routes.PDF_READER,
                    arguments = listOf(
                        navArgument("pdfId") {
                            type = NavType.StringType
                            defaultValue = "bundled_guide"
                        },
                        navArgument("page") {
                            type = NavType.IntType
                            defaultValue = 1
                        }
                    )
                ) { entry ->
                    val pdfId = entry.arguments?.getString("pdfId") ?: "bundled_guide"
                    val page = entry.arguments?.getInt("page") ?: 1
                    PdfReaderScreen(
                        initialPdfId = pdfId,
                        initialPage = page,
                        language = language,
                        highQualityPdf = userSettings.highQualityPdf,
                        pdfDocuments = pdfDocuments,
                        pdfBookmarks = pdfBookmarks,
                        allLessons = allLessons,
                        onBack = { navController.popBackStack() },
                        onPageChanged = { id, pg -> viewModel.updatePdfLastPage(id, pg) },
                        onTrackStudySeconds = { viewModel.addStudySeconds(it) },
                        onToggleBookmark = { id, pg, existing, favOnly ->
                            viewModel.togglePdfPageBookmark(id, pg, existing, favOnly)
                        },
                        onImportPdf = { uri, onImported ->
                            viewModel.importPdf(uri, onImported)
                        }
                    )
                }

                composable(Routes.SEARCH) {
                    SearchScreen(
                        language = language,
                        isOnline = isOnline,
                        recentSearches = recentSearches,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onExecuteSearch = { q ->
                            navController.navigate(Routes.searchResults(q))
                        }
                    )
                }

                composable(
                    route = Routes.SEARCH_RESULTS,
                    arguments = listOf(navArgument("query") { type = NavType.StringType })
                ) { entry ->
                    val query = Uri.decode(entry.arguments?.getString("query") ?: "")
                    SearchResultsScreen(
                        query = query,
                        results = searchResults,
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onRunSearch = { viewModel.runSearch(it) },
                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                        onOpenPdfPage = { pg ->
                            navController.navigate(Routes.pdfReader(userSettings.lastReadPdfId, pg))
                        },
                        onOpenNotes = { navController.navigate(Routes.PERSONAL_NOTES) }
                    )
                }

                composable(Routes.IC_DATABASE) {
                    IcDatabaseScreen(
                        ics = allIcs,
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                        onOpenPdfPage = { pg ->
                            navController.navigate(Routes.pdfReader(userSettings.lastReadPdfId, pg))
                        }
                    )
                }

                composable(Routes.ELECTRONICS_TOOLS) {
                    ElectronicsToolsScreen(
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenCalculators = { navController.navigate(Routes.CALCULATORS) },
                        onOpenIcDatabase = { navController.navigate(Routes.IC_DATABASE) },
                        onOpenNotes = { navController.navigate(Routes.PERSONAL_NOTES) }
                    )
                }

                composable(Routes.CALCULATORS) {
                    CalculatorsScreen(
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() }
                    )
                }

                composable(
                    route = Routes.QUIZ,
                    arguments = listOf(
                        navArgument("courseId") {
                            type = NavType.StringType
                            defaultValue = "random"
                        }
                    )
                ) { entry ->
                    val courseId = entry.arguments?.getString("courseId") ?: "random"
                    QuizScreen(
                        initialCourseId = courseId,
                        language = language,
                        isOnline = isOnline,
                        courses = courses,
                        session = quizSession,
                        attempts = quizAttempts,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onStartQuiz = { cid, title -> viewModel.startQuiz(cid, title) },
                        onSelectAnswer = { qIdx, optIdx -> viewModel.selectQuizAnswer(qIdx, optIdx) },
                        onPrevQuestion = { viewModel.prevQuizQuestion() },
                        onNextQuestion = { viewModel.nextQuizQuestion() },
                        onFinishQuiz = { cb -> viewModel.finishQuiz(cb) },
                        onNavigateToResults = { score, total, duration, title ->
                            navController.navigate(Routes.quizResults(score, total, duration, title)) {
                                popUpTo(Routes.QUIZ) { inclusive = false }
                            }
                        }
                    )
                }

                composable(
                    route = Routes.QUIZ_RESULTS,
                    arguments = listOf(
                        navArgument("score") { type = NavType.IntType },
                        navArgument("total") { type = NavType.IntType },
                        navArgument("durationSec") { type = NavType.IntType },
                        navArgument("courseTitle") { type = NavType.StringType }
                    )
                ) { entry ->
                    val score = entry.arguments?.getInt("score") ?: 0
                    val total = entry.arguments?.getInt("total") ?: 1
                    val durationSec = entry.arguments?.getInt("durationSec") ?: 0
                    val courseTitle = Uri.decode(entry.arguments?.getString("courseTitle") ?: "Quiz")
                    QuizResultsScreen(
                        score = score,
                        total = total,
                        durationSec = durationSec,
                        courseTitle = courseTitle,
                        session = quizSession,
                        language = language,
                        isOnline = isOnline,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onRetryQuiz = {
                            viewModel.startQuiz(quizSession.courseId, quizSession.courseTitle)
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.BOOKMARKS) {
                    BookmarksScreen(
                        language = language,
                        isOnline = isOnline,
                        bookmarkedLessons = bookmarkedLessons,
                        pdfBookmarks = pdfBookmarks,
                        recentLessons = recentLessons,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                        onToggleLessonBookmark = { l -> viewModel.toggleLessonBookmark(l.id, l.isBookmarked) },
                        onOpenPdfPage = { pdfId, page -> navController.navigate(Routes.pdfReader(pdfId, page)) },
                        onTogglePdfFavorite = { bm -> viewModel.togglePdfPageBookmark(bm.pdfId, bm.pageNumber, bm, true) },
                        onDeletePdfBookmark = { viewModel.deletePdfBookmark(it) }
                    )
                }

                composable(Routes.PERSONAL_NOTES) {
                    PersonalNotesScreen(
                        language = language,
                        isOnline = isOnline,
                        notes = personalNotes,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSaveNote = { id, title, content, lessonId, page ->
                            viewModel.saveNote(id, title, content, lessonId, page)
                        },
                        onDeleteNote = { noteId ->
                            viewModel.deleteNote(noteId, currentUser != null)
                        },
                        onOpenLesson = { id -> navController.navigate(Routes.lessonDetails(id)) },
                        onOpenPdfPage = { pg ->
                            navController.navigate(Routes.pdfReader(userSettings.lastReadPdfId, pg))
                        }
                    )
                }

                composable(Routes.DOWNLOAD_MANAGER) {
                    DownloadManagerScreen(
                        language = language,
                        isOnline = isOnline,
                        pdfDocuments = pdfDocuments,
                        allLessons = allLessons,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onImportPdf = { uri, cb -> viewModel.importPdf(uri, cb) },
                        onDeletePdf = { doc -> viewModel.deleteImportedPdf(doc) },
                        onOpenPdf = { pdfId, pg -> navController.navigate(Routes.pdfReader(pdfId, pg)) },
                        onToggleLessonDownloaded = { l -> viewModel.toggleLessonDownloaded(l.id, l.isDownloaded) }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        language = language,
                        isOnline = isOnline,
                        currentUser = currentUser,
                        userSettings = userSettings,
                        allLessons = allLessons,
                        quizAttempts = quizAttempts,
                        isSyncing = isSyncing,
                        syncMessage = syncMessage,
                        isAdminVerified = isAdminVerified,
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onSyncNow = { viewModel.syncCloudNow() },
                        onOpenBookmarks = { navController.navigate(Routes.BOOKMARKS) },
                        onOpenNotes = { navController.navigate(Routes.PERSONAL_NOTES) },
                        onOpenDownloads = { navController.navigate(Routes.DOWNLOAD_MANAGER) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onOpenAdminDashboard = { navController.navigate(Routes.ADMIN_DASHBOARD) },
                        onSignedIn = {
                            viewModel.checkAdminAccess()
                            viewModel.syncCloudNow()
                        },
                        onSignedOut = {
                            viewModel.clearSyncMessage()
                            viewModel.checkAdminAccess()
                        }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        language = language,
                        isOnline = isOnline,
                        userSettings = userSettings,
                        onBack = { navController.popBackStack() },
                        onSetLanguage = { viewModel.setLanguage(it) },
                        onSetTheme = { viewModel.setThemePreference(it) },
                        onSetHighQualityPdf = { viewModel.setHighQualityPdf(it) }
                    )
                }

                composable(Routes.ADMIN_DASHBOARD) {
                    AdminDashboardScreen(
                        language = language,
                        isOnline = isOnline,
                        currentUser = currentUser,
                        isAdminVerified = isAdminVerified,
                        courses = courses,
                        lessons = allLessons,
                        quizzes = allQuizQuestions,
                        announcements = announcements,
                        onBack = { navController.popBackStack() },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onCheckAdmin = { viewModel.checkAdminAccess() },
                        onSaveCourse = { c, pub -> viewModel.adminSaveCourse(c, pub) },
                        onSaveLesson = { l, pub -> viewModel.adminSaveLesson(l, pub) },
                        onDeleteLesson = { id -> viewModel.adminDeleteLesson(id) },
                        onSaveQuiz = { q, pub -> viewModel.adminSaveQuiz(q, pub) },
                        onDeleteQuiz = { id -> viewModel.adminDeleteQuiz(id) },
                        onSaveAnnouncement = { tBn, tEn, bBn, bEn, ver, pdfT ->
                            viewModel.adminSaveAnnouncement(tBn, tEn, bBn, bEn, ver, pdfT)
                        },
                        onImportPdf = { uri -> viewModel.importPdf(uri) }
                    )
                }
            }
        }
    }
}
