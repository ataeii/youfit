package com.hadi.youfit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            Log.d("YouFit", "Firebase initialized successfully")

            // Log Firebase service status
            val auth = FirebaseAuth.getInstance()
            val firestore = FirebaseFirestore.getInstance()
            Log.d("YouFit", "Firebase Auth initialized: ${auth != null}")
            Log.d("YouFit", "Firestore initialized: ${firestore != null}")

            // Log current auth state
            val currentUser = auth.currentUser
            if (currentUser != null) {
                Log.d("YouFit", "User already signed in: ${currentUser.uid}")
            } else {
                Log.d("YouFit", "No user currently signed in")
            }
        } catch (e: Exception) {
            Log.e("YouFit", "Firebase initialization error", e)
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    YouFitApp()
                }
            }
        }
    }
}

// Navigation screens
sealed class Screen {
    object Auth : Screen()
    object Onboarding : Screen()
    object WorkoutDisplay : Screen()
    object Profile : Screen()
    object Feedback : Screen()
}

@Composable
fun YouFitApp() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var isAuthenticated by remember { mutableStateOf(currentUser != null) }
    var currentScreen by remember {
        mutableStateOf<Screen>(
            if (auth.currentUser != null) Screen.Onboarding else Screen.Auth
        )
    }
    var userStats by remember { mutableStateOf<UserStats?>(null) }
    var weeklyPlan by remember { mutableStateOf<WeeklyPlan?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Authentication state listener
    androidx.compose.runtime.DisposableEffect(Unit) {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            isAuthenticated = currentUser != null
            
            if (!isAuthenticated) {
                currentScreen = Screen.Auth
            }
            
            Log.d("YouFit", "Auth state changed: ${if (isAuthenticated) "signed in as ${currentUser?.email}" else "signed out"}")
        }
        auth.addAuthStateListener(authStateListener)
        onDispose {
            auth.removeAuthStateListener(authStateListener)
        }
    }

    when {
        // Show loading screen while generating workout
        isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
                Text(text = "در حال ساخت برنامه شخصی‌سازی شده شما...", modifier = Modifier.padding(top = 64.dp))
            }
        }

        // Show authentication screen if not signed in
        !isAuthenticated -> {
            AuthScreen(onAuthSuccess = {
                Log.d("YouFit", "User authenticated successfully")
                currentUser = auth.currentUser
                isAuthenticated = true
                currentScreen = Screen.Onboarding
            })
        }

        // Navigation based on current screen
        else -> {
            when (currentScreen) {
                Screen.Auth -> {
                    // Should not reach here if authenticated, redirect to onboarding
                    LaunchedEffect(Unit) {
                        currentScreen = Screen.Onboarding
                    }
                    // Show blank screen briefly while redirecting
                    Box(modifier = Modifier.fillMaxSize())
                }
                
                Screen.Onboarding -> {
                    OnboardingScreen(onComplete = { stats ->
                        Log.d("YouFit", "=== ONBOARDING COMPLETED ===")
                        Log.d("YouFit", "User: ${stats.name}, Age: ${stats.age}, Goal: ${stats.primaryGoal}")
                        userStats = stats
                        isLoading = true
                        
                        scope.launch {
                            try {
                                // Save user profile to Firestore (non-blocking - don't wait for it)
                                currentUser?.let { user ->
                                    launch {
                                        try {
                                            val profile = UserProfile(
                                                userId = user.uid,
                                                name = stats.name,
                                                email = user.email ?: "",
                                                yearOfBirth = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - stats.age,
                                                gender = stats.gender,
                                                weightKg = stats.weightKg,
                                                heightCm = stats.heightCm
                                            )
                                            FirestoreRepository.saveUserProfile(profile)
                                            Log.d("YouFit", "Profile saved successfully")
                                        } catch (e: Exception) {
                                            Log.e("YouFit", "Error saving profile (non-blocking)", e)
                                        }
                                    }
                                }

                                // Generate workout (this is the important part)
                                Log.d("YouFit", "Calling WorkoutGenerator.generateWorkout...")
                                val plan = WorkoutGenerator.generateWorkout(stats, BuildConfig.GEMINI_API_KEY)
                                Log.d("YouFit", "Workout generated: ${plan.name}")
                                weeklyPlan = plan

                                // Save workout to history (non-blocking - don't wait for it)
                                currentUser?.let { user ->
                                    launch {
                                        try {
                                            FirestoreRepository.saveWorkoutPlan(user.uid, plan, stats)
                                            Log.d("YouFit", "Workout saved to history successfully")
                                        } catch (e: Exception) {
                                            Log.e("YouFit", "Error saving workout to history (non-blocking)", e)
                                        }
                                    }
                                }

                                isLoading = false
                                currentScreen = Screen.WorkoutDisplay
                            } catch (e: Exception) {
                                Log.e("YouFit", "Error generating workout", e)
                                isLoading = false
                            }
                        }
                    })
                }
                
                Screen.WorkoutDisplay -> {
                    weeklyPlan?.let { plan ->
                        WeeklyPlanDisplayScreen(
                            plan = plan,
                            onNewWorkoutClick = {
                                // Save current plan and go to onboarding
                                currentScreen = Screen.Onboarding
                            },
                            onProfileClick = {
                                currentScreen = Screen.Profile
                            },
                            onFeedbackClick = {
                                currentScreen = Screen.Feedback
                            }
                        )
                    } ?: run {
                        // No plan, go to onboarding
                        currentScreen = Screen.Onboarding
                    }
                }
                
                Screen.Profile -> {
                    ProfileScreen(
                        onBackClick = {
                            currentScreen = Screen.WorkoutDisplay
                        },
                        onSignOut = {
                            currentScreen = Screen.Auth
                        }
                    )
                }
                
                Screen.Feedback -> {
                    FeedbackScreen(
                        onBackClick = {
                            currentScreen = Screen.WorkoutDisplay
                        }
                    )
                }
            }
        }
    }
}
