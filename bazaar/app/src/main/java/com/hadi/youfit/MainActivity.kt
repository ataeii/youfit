package com.hadi.youfit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.ui.text.style.TextAlign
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
        } catch (e: Exception) {
            Log.e("YouFit", "Firebase initialization error", e)
        }

        setContent {
            com.hadi.youfit.ui.theme.YouFitTheme {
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
    object Welcome : Screen()
    object InitialProfile : Screen()
    object Onboarding : Screen()
    object LoginRecommendation : Screen()
    object Auth : Screen()
    object PrivacyPolicy : Screen()
    object WorkoutDisplay : Screen()
    object Profile : Screen()
    object Feedback : Screen()
    object Metrics : Screen()
}

@Composable
fun YouFitApp() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var isAuthenticated by remember { mutableStateOf(currentUser != null) }
    
    // Initial screen logic: If logged in -> WorkoutDisplay, else -> InitialProfile
    var currentScreen by remember {
        mutableStateOf<Screen>(
            if (auth.currentUser != null) Screen.WorkoutDisplay else Screen.Welcome
        )
    }
    
    var initialProfile by remember { mutableStateOf<InitialProfile?>(null) }
    var userStats by remember { mutableStateOf<UserStats?>(null) }
    var weeklyPlan by remember { mutableStateOf<WeeklyPlan?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showLimitReachedDialog by remember { mutableStateOf(false) }
    var showRegenerateDialog by remember { mutableStateOf(false) }
    var hoursUntilNext by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()

    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // ... (existing code) ...

    // Function to generate workout
    fun generateWorkout(stats: UserStats, saveToFirestore: Boolean) {
        isLoading = true
        scope.launch {
            try {
                // Check freemium limit if saving to Firestore (logged in user)
                var canGenerate = true
                if (saveToFirestore && currentUser != null) {
                    val checkResult = FirestoreRepository.checkCanGenerateWorkout(currentUser!!.uid)
                    checkResult.getOrNull()?.let { result ->
                        if (!result.canGenerate) {
                            canGenerate = false
                            hoursUntilNext = result.hoursUntilNext
                            isLoading = false
                            showLimitReachedDialog = true
                            // Go to WorkoutDisplay so the dialog shows over the main screen, not Auth
                            currentScreen = Screen.WorkoutDisplay
                        }
                    }
                }

                if (!canGenerate) return@launch

                // Save profile if requested
                if (saveToFirestore && currentUser != null) {
                    launch {
                        try {
                            val profile = UserProfile(
                                userId = currentUser!!.uid,
                                name = stats.name,
                                email = currentUser!!.email ?: "",
                                yearOfBirth = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - stats.age,
                                gender = stats.gender,
                                weightKg = stats.weightKg,
                                heightCm = stats.heightCm,
                                country = stats.country
                            )
                            FirestoreRepository.saveUserProfile(profile)
                        } catch (e: Exception) {
                            Log.e("YouFit", "Error saving profile", e)
                        }
                    }
                }

                // Generate workout
                val plan = WorkoutGenerator.generateWorkout(stats, BuildConfig.GEMINI_API_KEY)
                weeklyPlan = plan

                // Save workout history if requested
                if (saveToFirestore && currentUser != null) {
                    launch {
                        try {
                            FirestoreRepository.recordWorkoutGeneration(currentUser!!.uid)
                            FirestoreRepository.saveWorkoutPlan(currentUser!!.uid, plan, stats)
                        } catch (e: Exception) {
                            Log.e("YouFit", "Error saving workout", e)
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
    }



    if (showRegenerateDialog) {
        AlertDialog(
            onDismissRequest = { showRegenerateDialog = false },
            title = { Text("ساخت برنامه جدید", textAlign = TextAlign.Right) },
            text = {
                Text(
                    "آیا می‌خواهید پرسشنامه را مجدداً پر کنید و برنامه جدیدی بسازید؟",
                    textAlign = TextAlign.Right
                )
            },
            confirmButton = {
                Button(onClick = {
                    showRegenerateDialog = false
                    // Restart questionnaire (Skip Bio if profile exists)
                    scope.launch {
                        currentUser?.let { user ->
                            val profileResult = FirestoreRepository.getUserProfile(user.uid)
                            val profile = profileResult.getOrNull()
                            if (profile != null) {
                                initialProfile = InitialProfile(
                                    name = profile.name,
                                    gender = profile.gender,
                                    age = profile.getAge(),
                                    height = profile.heightCm,
                                    country = profile.country.ifEmpty { "ایران" }
                                )
                                currentScreen = Screen.Onboarding
                            } else {
                                currentScreen = Screen.InitialProfile
                            }
                        } ?: run {
                            currentScreen = Screen.InitialProfile
                        }
                    }
                }) { Text("بله، شروع مجدد") }
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateDialog = false }) { Text("خیر، بعداً") }
            }
        )
    }

    // React to auth state changes for navigation
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            if (currentScreen == Screen.Welcome || currentScreen == Screen.Auth) {
                // Only auto-navigate if we're on a "starting" screen
                // This prevents interrupting the onboarding-to-auth success flow
                if (userStats == null) {
                    currentScreen = Screen.WorkoutDisplay
                }
            }
        } else {
            // If user disappears (sign out), go back to Welcome
            if (currentScreen != Screen.Welcome && currentScreen != Screen.InitialProfile) {
                currentScreen = Screen.Welcome
            }
        }
    }

    // Authentication state listener
    androidx.compose.runtime.DisposableEffect(Unit) {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val newUser = firebaseAuth.currentUser
            if (newUser?.uid != currentUser?.uid) {
                currentUser = newUser
                isAuthenticated = newUser != null
                Log.d("YouFit", "Auth state changed: ${if (isAuthenticated) "signed in as ${newUser?.uid}" else "signed out"}")
            }
        }
        auth.addAuthStateListener(authStateListener)
        onDispose {
            auth.removeAuthStateListener(authStateListener)
        }
    }




    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                    Text(text = "در حال ساخت برنامه شخصی‌سازی شده شما...", modifier = Modifier.padding(top = 64.dp))
                }
            } else {
                when (currentScreen) {
                    Screen.Welcome -> {
                        WelcomeScreen(
                            onLoginClick = {
                                currentScreen = Screen.Auth
                            },
                            onStartClick = {
                                currentScreen = Screen.InitialProfile
                            }
                        )
                    }

                    Screen.InitialProfile -> {
                        InitialProfileScreen(
                            onContinue = { profile ->
                                initialProfile = profile
                                currentScreen = Screen.Onboarding
                            },
                            onBack = {
                                if (currentUser != null) {
                                    auth.signOut()
                                }
                                currentScreen = Screen.Welcome
                            }
                        )
                    }


                    Screen.Onboarding -> {
                        initialProfile?.let { profile ->
                            OnboardingScreen(
                                initialProfile = profile,
                                onComplete = { stats ->
                                    userStats = stats
                                    if (currentUser != null) {
                                        // Already logged in (e.g. regenerating), generate and save directly
                                        generateWorkout(stats, saveToFirestore = true)
                                    } else {
                                        // New user, go to login recommendation
                                        currentScreen = Screen.LoginRecommendation
                                    }
                                }
                            )
                        } ?: run {
                            // Should not happen, but if it does, go back
                            currentScreen = Screen.InitialProfile
                        }
                    }

                    Screen.LoginRecommendation -> {
                        LoginRecommendationScreen(
                            onSignIn = {
                                currentScreen = Screen.Auth
                            },
                            onSkip = {
                                userStats?.let { stats ->
                                    generateWorkout(stats, saveToFirestore = false)
                                }
                            }
                        )
                    }

                    Screen.Auth -> {
                        AuthScreen(
                            onAuthSuccess = {
                                // If we have userStats, it means we came from onboarding -> Save & Generate
                                if (userStats != null) {
                                    generateWorkout(userStats!!, saveToFirestore = true)
                                } else {
                                    // Otherwise just go to workout display (normal login)
                                    currentScreen = Screen.WorkoutDisplay
                                }
                            },
                            onShowPrivacyPolicy = {
                                currentScreen = Screen.PrivacyPolicy
                            }
                        )
                    }

                    Screen.PrivacyPolicy -> {
                        PrivacyPolicyScreen(
                            onBack = {
                                currentScreen = Screen.Auth
                            }
                        )
                    }

                    Screen.WorkoutDisplay -> {
                        weeklyPlan?.let { plan ->
                            WeeklyPlanDisplayScreen(
                                plan = plan,
                                onNewWorkoutClick = {
                                    // Start over (Skip Bio if profile exists)
                                    scope.launch {
                                        currentUser?.let { user ->
                                            val profileResult = FirestoreRepository.getUserProfile(user.uid)
                                            val profile = profileResult.getOrNull()
                                            if (profile != null) {
                                                initialProfile = InitialProfile(
                                                    name = profile.name,
                                                    gender = profile.gender,
                                                    age = profile.getAge(),
                                                    height = profile.heightCm,
                                                    country = profile.country.ifEmpty { "ایران" }
                                                )
                                                currentScreen = Screen.Onboarding
                                            } else {
                                                currentScreen = Screen.InitialProfile
                                            }
                                        } ?: run {
                                            currentScreen = Screen.InitialProfile
                                        }
                                    }
                                },
                                onRegenerateClick = {
                                    // Check limit logic handled in generateWorkout? No, we need to check BEFORE navigating
                                    // But since we want to restart questionnaire, we should check limit here?
                                    // Actually, the user said: "if < 24h ask for code... if > 24h confirm... then restart questionnaire"
                                    
                                    // We need to check the limit first.
                                    scope.launch {
                                        isLoading = true
                                        currentUser?.let { user ->
                                            val checkResult = FirestoreRepository.checkCanGenerateWorkout(user.uid)
                                            checkResult.getOrNull()?.let { result ->
                                                isLoading = false
                                                if (!result.canGenerate) {
                                                    hoursUntilNext = result.hoursUntilNext
                                                    showLimitReachedDialog = true
                                                } else {
                                                    // Can generate -> Show confirm dialog to restart
                                                    // We can reuse showRegenerateDialog but change text? 
                                                    // Or just assume showRegenerateDialog is the "Confirm" dialog
                                                    // Let's use a new state or repurpose
                                                    showRegenerateDialog = true 
                                                }
                                            }
                                        } ?: run {
                                            isLoading = false
                                            // Not logged in? Should not happen in WorkoutDisplay
                                        }
                                    }
                                },
                                onProfileClick = {
                                    currentScreen = Screen.Profile
                                },
                                onFeedbackClick = {
                                    currentScreen = Screen.Feedback
                                },
                                onMetricsClick = {
                                    currentScreen = Screen.Metrics
                                }
                            )
                        } ?: run {
                            // If no plan loaded yet
                            if (isAuthenticated) {
                                // Show local loader while fetching
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }

                                // Try to load latest plan from Firestore
                                LaunchedEffect(Unit) {
                                    Log.d("YouFit", "Attempting to fetch latest workout for user: ${currentUser!!.uid}")
                                    try {
                                        val result = FirestoreRepository.getLatestWorkoutPlan(currentUser!!.uid)

                                        val plan = result.getOrNull()
                                        if (plan != null) {
                                            Log.d("YouFit", "Plan retrieved successfully: ${plan.name}")
                                            weeklyPlan = plan
                                        } else {
                                            val exception = result.exceptionOrNull()
                                            if (exception != null) {
                                                // Error fetching plan (timeout, network, permissions, etc.)
                                                Log.e("YouFit", "Error retrieving plan", exception)
                                                val isTimeout = exception is kotlinx.coroutines.TimeoutCancellationException
                                                errorMessage = if (isTimeout) {
                                                    "خطا در اتصال به سرور. لطفاً دوباره تلاش کنید."
                                                } else {
                                                    "خطا در دریافت برنامه: ${exception.message}"
                                                }
                                                showErrorDialog = true
                                            } else {
                                                // Successfully checked, but no plan exists
                                                Log.d("YouFit", "No plan found. Starting questionnaire automatically.")
                                                // Check if profile exists to skip bio questions
                                                val profileResult = FirestoreRepository.getUserProfile(currentUser!!.uid)
                                                val profile = profileResult.getOrNull()
                                                if (profile != null) {
                                                    Log.d("YouFit", "Profile found, skipping to Onboarding")
                                                    initialProfile = InitialProfile(
                                                        name = profile.name,
                                                        gender = profile.gender,
                                                        age = profile.getAge(),
                                                        height = profile.heightCm,
                                                        country = profile.country.ifEmpty { "ایران" }
                                                    )
                                                    currentScreen = Screen.Onboarding
                                                } else {
                                                    Log.d("YouFit", "No profile found, starting from InitialProfile")
                                                    currentScreen = Screen.InitialProfile
                                                }
                                            }
                                        }
                                    } catch (e: Exception) {
                                        Log.e("YouFit", "Unexpected error loading workout", e)
                                        errorMessage = "خطا در بارگذاری: ${e.message}"
                                        showErrorDialog = true
                                    }
                                }
                            } else {
                                currentScreen = Screen.InitialProfile
                            }
                        }
                    }

                    Screen.Profile -> {
                        ProfileScreen(
                            onBackClick = {
                                currentScreen = Screen.WorkoutDisplay
                            },
                            onSignOut = {
                                auth.signOut()
                                currentScreen = Screen.InitialProfile
                                userStats = null
                                weeklyPlan = null
                                initialProfile = null
                            }
                        )
                    }
                    
                    Screen.Metrics -> {
                        MetricsScreen(
                            onBackClick = {
                                currentScreen = Screen.WorkoutDisplay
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
            // Dialogs (Limit Reached & Promo Code)
            if (showLimitReachedDialog) {
        AlertDialog(
            onDismissRequest = {
                showLimitReachedDialog = false
                // If we have a plan, stay on WorkoutDisplay. Otherwise go to Profile to avoid reload loop
                if (weeklyPlan == null) {
                    currentScreen = Screen.Profile
                }
            },
            title = { Text("محدودیت زمانی", textAlign = TextAlign.Right) },
            text = {
                Text(
                    "کاربران رایگان هر 4 ساعت یک برنامه می‌توانند دریافت کنند.\nزمان باقی‌مانده: $hoursUntilNext ساعت",
                    textAlign = TextAlign.Right
                )
            },
            confirmButton = {
                Button(onClick = {
                    showLimitReachedDialog = false
                    // If we have a plan, stay on WorkoutDisplay. Otherwise go to Profile to avoid reload loop
                    if (weeklyPlan == null) {
                        currentScreen = Screen.Profile
                    }
                }) { Text("باشه") }
            },
            dismissButton = {
                // No dismiss button needed if confirm is "OK"
            }
        )
    }



    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("وضعیت برنامه", textAlign = TextAlign.Right) },
            text = { Text(errorMessage, textAlign = TextAlign.Right) },
            confirmButton = {
                Button(onClick = {
                    showErrorDialog = false
                    // Skip Bio if profile exists
                    scope.launch {
                        currentUser?.let { user ->
                            val profileResult = FirestoreRepository.getUserProfile(user.uid)
                            val profile = profileResult.getOrNull()
                            if (profile != null) {
                                initialProfile = InitialProfile(
                                    name = profile.name,
                                    gender = profile.gender,
                                    age = profile.getAge(),
                                    height = profile.heightCm,
                                    country = profile.country.ifEmpty { "ایران" }
                                )
                                currentScreen = Screen.Onboarding
                            } else {
                                currentScreen = Screen.InitialProfile
                            }
                        } ?: run {
                            currentScreen = Screen.InitialProfile
                        }
                    }
                }) {
                    Text("ساخت برنامه جدید")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showErrorDialog = false
                    // Retry logic could go here, but for now just close
                }) {
                    Text("بستن")
                }
            }
        )
    }
    }
    }
    }


