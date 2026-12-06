package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.database.AppDatabase
import com.example.firebase.AdminRepository
import com.example.firebase.FirestoreSyncRepository
import com.example.firebase.authStateFlow
import com.example.navigation.AcademyNavGraph
import com.example.network.ConnectivityObserver
import com.example.presentation.AcademyViewModel
import com.example.repository.AcademyRepository
import com.example.repository.UserPreferencesRepository
import com.example.theme.MobileRepairAcademyTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.flowOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContext = applicationContext
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val db = AppDatabase.getInstance(appContext)
                val academyRepo = AcademyRepository(appContext, db)
                val prefsRepo = UserPreferencesRepository(appContext)
                val connectivity = ConnectivityObserver(appContext)
                val syncRepo = FirestoreSyncRepository(appContext, db, academyRepo, prefsRepo)
                val adminRepo = AdminRepository(appContext, academyRepo)
                return AcademyViewModel(academyRepo, prefsRepo, connectivity, syncRepo, adminRepo) as T
            }
        }

        setContent {
            val viewModel: AcademyViewModel = viewModel(factory = factory)
            val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
            val isFirebaseReady = remember {
                runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
            }
            val authFlow = remember(isFirebaseReady) {
                if (isFirebaseReady) Firebase.auth.authStateFlow() else flowOf(null)
            }
            val initialUser = remember(isFirebaseReady) {
                if (isFirebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
            }
            val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = initialUser)

            MobileRepairAcademyTheme(themePreference = userSettings.themePreference) {
                AcademyNavGraph(
                    viewModel = viewModel,
                    currentUser = currentUser
                )
            }
        }
    }
}
