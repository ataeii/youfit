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
    object InitialProfile : Screen()
    object Onboarding : Screen()
    object LoginRecommendation : Screen()
    object Auth : Screen()
    object WorkoutDisplay : Screen()
    object Profile : Screen()
    object Feedback : Screen()
}

@Composable
fun YouFitApp() {
    val auth = FirebaseAuth.getInstance()
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var isAuthenticated by remember { mutableStateOf(currentUser != null) }
    
    // Initial screen logic: If logged in -> WorkoutDisplay, else -> InitialProfile
    var currentScreen by remember {
        mutableStateOf<Screen>(
            if (auth.currentUser != null) Screen.WorkoutDisplay else Screen.InitialProfile
        )
    }
    
    var initialProfile by remember { mutableStateOf<InitialProfile?>(null) }
    var userStats by remember { mutableStateOf<UserStats?>(null) }
    var weeklyPlan by remember { mutableStateOf<WeeklyPlan?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showLimitReachedDialog by remember { mutableStateOf(false) }
    var showPromoCodeDialog by remember { mutableStateOf(false) }
    var hoursUntilNext by remember { mutableStateOf(0) }
    var promoCode by remember { mutableStateOf("") }
    var promoCodeMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Authentication state listener
    androidx.compose.runtime.DisposableEffect(Unit) {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
            isAuthenticated = currentUser != null
            Log.d("YouFit", "Auth state changed: ${if (isAuthenticated) "signed in as ${currentUser?.email}" else "signed out"}")
        }
        auth.addAuthStateListener(authStateListener)
        onDispose {
            auth.removeAuthStateListener(authStateListener)
        }
    }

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
                                heightCm = stats.heightCm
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

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
            Text(text = "در حال ساخت برنامه شخصی‌سازی شده شما...", modifier = Modifier.padding(top = 64.dp))
        }
    } else {
        when (currentScreen) {
            Screen.InitialProfile -> {
                InitialProfileScreen(
                    onContinue = { profile ->
                        initialProfile = profile
                        currentScreen = Screen.Onboarding
                    }
                )
            }

            Screen.Onboarding -> {
                initialProfile?.let { profile ->
                    OnboardingScreen(
                        initialProfile = profile,
                        onComplete = { stats ->
                            userStats = stats
                            currentScreen = Screen.LoginRecommendation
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
                AuthScreen(onAuthSuccess = {
                    // If we have userStats, it means we came from onboarding -> Save & Generate
                    if (userStats != null) {
                        generateWorkout(userStats!!, saveToFirestore = true)
                    } else {
                        // Otherwise just go to workout display (normal login)
                        currentScreen = Screen.WorkoutDisplay
                    }
                })
            }

            Screen.WorkoutDisplay -> {
                weeklyPlan?.let { plan ->
                    WeeklyPlanDisplayScreen(
                        plan = plan,
                        onNewWorkoutClick = {
                            // Start over
                            currentScreen = Screen.InitialProfile
                        },
                        onProfileClick = {
                            currentScreen = Screen.Profile
                        },
                        onFeedbackClick = {
                            currentScreen = Screen.Feedback
                        }
                    )
                } ?: run {
                    // If no plan loaded yet
                    if (isAuthenticated) {
                        // Try to load latest plan from Firestore
                        LaunchedEffect(Unit) {
                            isLoading = true
                            val result = FirestoreRepository.getLatestWorkoutPlan(currentUser!!.uid)
                            result.getOrNull()?.let { plan ->
                                weeklyPlan = plan
                                isLoading = false
                            } ?: run {
                                // No history, go to InitialProfile
                                isLoading = false
                                currentScreen = Screen.InitialProfile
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
            onDismissRequest = { showLimitReachedDialog = false },
            title = { Text("محدودیت زمانی", textAlign = TextAlign.Right) },
            text = {
                Text(
                    "کاربران رایگان هر 24 ساعت یک برنامه می‌توانند دریافت کنند.\nزمان باقی‌مانده: $hoursUntilNext ساعت",
                    textAlign = TextAlign.Right
                )
            },
            confirmButton = {
                Button(onClick = {
                    showLimitReachedDialog = false
                    showPromoCodeDialog = true
                }) { Text("کد تخفیف") }
            },
            dismissButton = {
                TextButton(onClick = { showLimitReachedDialog = false }) { Text("بستن") }
            }
        )
    }

    if (showPromoCodeDialog) {
        AlertDialog(
            onDismissRequest = { showPromoCodeDialog = false },
            title = { Text("کد تخفیف", textAlign = TextAlign.Right) },
            text = {
                Column {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it.uppercase() },
                        placeholder = { Text("کد را وارد کنید") }
                    )
                    if (promoCodeMessage.isNotEmpty()) {
                        Text(promoCodeMessage, color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        currentUser?.let { user ->
                            val result = FirestoreRepository.redeemPromoCode(user.uid, promoCode)
                            promoCodeMessage = result.getOrNull()?.message ?: "خطا"
                            if (result.getOrNull()?.success == true) {
                                kotlinx.coroutines.delay(1000)
                                showPromoCodeDialog = false
                            }
                        }
                    }
                }) { Text("تایید") }
            },
            dismissButton = {
                TextButton(onClick = { showPromoCodeDialog = false }) { Text("بستن") }
            }
        )
    }
}
