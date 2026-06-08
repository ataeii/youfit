package com.hadi.youfit

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) NotificationHelper.scheduleDailyReminder(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createNotificationChannel(this)
        val session = SessionManager(this)
        val scheduleReminder = {
            NotificationHelper.scheduleDailyReminder(this, session.getNotificationHour(), session.getNotificationMinute())
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                scheduleReminder()
            } else {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleReminder()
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
    object Generating : Screen()
}

@Composable
fun YouFitApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    // Authenticated if Local Session exists
    var isAuthenticated by remember { mutableStateOf(sessionManager.isLoggedIn()) }
    
    // Initial screen logic
    var currentScreen by remember {
        mutableStateOf<Screen>(
            if (isAuthenticated) Screen.WorkoutDisplay else Screen.Welcome
        )
    }
    
    var initialProfile by remember { mutableStateOf<InitialProfile?>(null) }
    var userStats by remember { mutableStateOf<UserStats?>(sessionManager.getUserStats()) }
    var weeklyPlan by remember { mutableStateOf<WeeklyPlan?>(sessionManager.getWorkoutPlan()) }
    var isLoading by remember { mutableStateOf(false) }
    var showRegenerateDialog by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()

    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    // Effect to pre-fill initialProfile if userStats exists
    LaunchedEffect(userStats) {
        if (userStats != null && initialProfile == null) {
            initialProfile = InitialProfile(
                name = userStats!!.name,
                gender = userStats!!.gender,
                age = userStats!!.age,
                height = userStats!!.heightCm,
                country = userStats!!.country
            )
        }
    }

    // Function to generate workout
    fun generateWorkout(stats: UserStats, saveLocally: Boolean) {
        isLoading = true
        scope.launch {
            try {
                // Save user stats locally for persistent questionnaire choice
                if (saveLocally) {
                    sessionManager.saveUserStats(stats)
                    
                    // Update/Save profile
                    val existingProfile = sessionManager.getProfile()
                    val newProfile = UserProfile(
                        userId = existingProfile?.userId ?: java.util.UUID.randomUUID().toString(),
                        name = stats.name,
                        email = existingProfile?.email ?: "",
                        yearOfBirth = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - stats.age,
                        gender = stats.gender,
                        weightKg = stats.weightKg,
                        heightCm = stats.heightCm,
                        country = stats.country,
                        createdAt = existingProfile?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                    sessionManager.saveProfile(newProfile)
                }

                // Generate workout via Offline Generator
                val plan = OfflineWorkoutGenerator.generateOfflinePlan(stats)
                weeklyPlan = plan

                // Save workout plan locally
                if (saveLocally) {
                    sessionManager.saveWorkoutPlan(plan)
                }

                isLoading = false
                currentScreen = Screen.Generating
            } catch (e: Exception) {
                Log.e("YouFit", "Error generating workout", e)
                errorMessage = "خطا در تولید برنامه: ${e.message}"
                isLoading = false
                showErrorDialog = true
            }
        }
    }

    if (showRegenerateDialog) {
        AlertDialog(
            onDismissRequest = { showRegenerateDialog = false },
            title = { Text("ساخت برنامه جدید", textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
            text = {
                Text(
                    "آیا می‌خواهید پرسشنامه را مجدداً پر کنید و برنامه جدیدی بسازید؟",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    showRegenerateDialog = false
                    val profile = sessionManager.getProfile()
                    val stats = sessionManager.getUserStats()
                    
                    if (stats != null) {
                        userStats = stats
                        initialProfile = InitialProfile(
                            name = stats.name,
                            gender = stats.gender,
                            age = stats.age,
                            height = stats.heightCm,
                            country = stats.country
                        )
                        currentScreen = Screen.Onboarding
                    } else if (profile != null) {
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
                }) { Text("بله، شروع مجدد") }
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateDialog = false }) { Text("خیر، بعداً") }
            }
        )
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
                                val stats = sessionManager.getUserStats()
                                if (stats != null) {
                                    userStats = stats
                                    currentScreen = Screen.Onboarding
                                } else {
                                    currentScreen = Screen.InitialProfile
                                }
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
                                currentScreen = Screen.Welcome
                            },
                            initialValues = initialProfile
                        )
                    }

                    Screen.Onboarding -> {
                        initialProfile?.let { profile ->
                            OnboardingScreen(
                                initialProfile = profile,
                                initialStats = userStats,
                                onComplete = { stats ->
                                    userStats = stats
                                    if (isAuthenticated) {
                                        generateWorkout(stats, saveLocally = true)
                                    } else {
                                        currentScreen = Screen.LoginRecommendation
                                    }
                                }
                            )
                        } ?: run {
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
                                    generateWorkout(stats, saveLocally = false)
                                }
                            }
                        )
                    }

                    Screen.Auth -> {
                        AuthScreen(
                            onAuthSuccess = {
                                isAuthenticated = true
                                
                                // Refresh memory state from storage
                                if (userStats == null) userStats = sessionManager.getUserStats()
                                if (weeklyPlan == null) weeklyPlan = sessionManager.getWorkoutPlan()
                                
                                if (userStats != null) {
                                    generateWorkout(userStats!!, saveLocally = true)
                                } else {
                                    if (weeklyPlan != null) {
                                        currentScreen = Screen.WorkoutDisplay
                                    } else {
                                        currentScreen = Screen.InitialProfile
                                    }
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
                                    val stats = sessionManager.getUserStats()
                                    if (stats != null) {
                                        userStats = stats
                                        currentScreen = Screen.Onboarding
                                    } else {
                                        currentScreen = Screen.InitialProfile
                                    }
                                },
                                onRegenerateClick = {
                                    showRegenerateDialog = true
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
                            val localPlan = sessionManager.getWorkoutPlan()
                            if (localPlan != null) {
                                weeklyPlan = localPlan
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
                                sessionManager.logout()
                                isAuthenticated = false
                                currentScreen = Screen.InitialProfile
                                // We keep userStats and weeklyPlan in memory so they can see them if তারা login again
                                // But navigation to InitialProfile resets the flow UI-wise.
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

                    Screen.Generating -> {
                        GeneratingWorkoutScreen(
                            onComplete = {
                                currentScreen = Screen.WorkoutDisplay
                            }
                        )
                    }
                }
            }

            if (showErrorDialog) {
                AlertDialog(
                    onDismissRequest = { showErrorDialog = false },
                    title = { Text("خطا", textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
                    text = { Text(errorMessage, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
                    confirmButton = {
                        Button(onClick = { showErrorDialog = false }) { Text("بستن") }
                    }
                )
            }
        }
    }
}
