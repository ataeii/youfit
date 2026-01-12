package com.hadi.youfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.background
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import com.hadi.youfit.ui.theme.YouFitTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign

enum class Screen {
    Welcome,
    WorkoutDisplay,
    Profile,
    InitialProfile,
    Questionnaire,
    PrivacyPolicy
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // No Firebase init here anymore
        
        setContent {
            YouFitTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    YouFitApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun YouFitApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    // Check initial state synchronously
    val profile = remember { sessionManager.getProfile() }
    val isInitiallyLoggedIn = remember { sessionManager.isLoggedIn() }
    // Profile is truly complete only if questionnaire (goal) is filled
    val hasFullProfile = remember { profile != null && profile.primaryGoal.isNotEmpty() }
    
    var isAuthenticated by remember { mutableStateOf(isInitiallyLoggedIn) }
    var isProfileCompleted by remember { mutableStateOf(hasFullProfile) }
    var isGenerating by remember { mutableStateOf(false) }

    var currentScreen: Screen by remember {
        mutableStateOf<Screen>(
            if (isAuthenticated) {
                if (isProfileCompleted) Screen.WorkoutDisplay else Screen.InitialProfile
            } else {
                Screen.Welcome
            }
        )
    }
    
    // React to auth state changes
    LaunchedEffect(isAuthenticated, isProfileCompleted) {
        if (isAuthenticated) {
            currentScreen = if (isProfileCompleted) Screen.WorkoutDisplay else Screen.InitialProfile
        } else {
            currentScreen = Screen.Welcome
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (currentScreen) {
        Screen.Welcome -> {
            AuthScreen(
                onAuthSuccess = {
                    val profile = sessionManager.getProfile()
                    isProfileCompleted = profile != null && profile.primaryGoal.isNotEmpty()
                    isAuthenticated = true
                },
                onShowPrivacyPolicy = {
                    currentScreen = Screen.PrivacyPolicy
                }
            )
        }
        Screen.PrivacyPolicy -> {
            PrivacyPolicyScreen(
                onBack = {
                    currentScreen = Screen.Welcome
                }
            )
        }
        Screen.InitialProfile -> {
            InitialProfileScreen(
                onContinue = { initialProfile ->
                    // 1. Save Initial Profile Locally
                    val userProfile = UserProfile(
                        name = initialProfile.name,
                        gender = initialProfile.gender,
                        yearOfBirth = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - initialProfile.age,
                        heightCm = initialProfile.height,
                        country = initialProfile.country
                    )
                    sessionManager.saveProfile(userProfile)
                    // 2. Navigate to Questionnaire
                    currentScreen = Screen.Questionnaire
                }
            )
        }
        Screen.Questionnaire -> {
            val profile = sessionManager.getProfile()
            if (profile != null) {
                // Construct InitialProfile object from saved data to pass to OnboardingScreen
                // (OnboardingScreen needs it for display or logic)
                val initialProfile = InitialProfile(
                    name = profile.name,
                    gender = profile.gender,
                    age = profile.getAge(),
                    height = profile.heightCm,
                    country = profile.country
                )
                
                if (isGenerating) {
                     Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        CircularProgressIndicator()
                        androidx.compose.material3.Text(
                            text = "در حال ساخت برنامه تمرینی اختصاصی...",
                            modifier = Modifier.padding(top = 64.dp)
                        )
                    }
                } else {
                    val scope = rememberCoroutineScope()
                    OnboardingScreen(
                        initialProfile = initialProfile,
                        existingProfile = profile,
                        onComplete = { stats ->
                                scope.launch {
                                    val startTime = System.currentTimeMillis()
                                    isGenerating = true
                                    
                                    try {
                                        // 1. Update Profile with Questionnaire Data
                                        val updatedProfile = profile.copy(
                                            weightKg = stats.weightKg,
                                            primaryGoal = stats.primaryGoal,
                                            daysPerWeek = stats.daysPerWeek,
                                            sessionDuration = stats.sessionDuration,
                                            experience = stats.experience,
                                            trainingDuration = stats.trainingDuration,
                                            equipment = stats.equipment,
                                            location = stats.location,
                                            injuries = stats.injuries,
                                            focusAreas = stats.focusAreas,
                                            timeOfDay = stats.timeOfDay,
                                            sleepHours = stats.sleepHours,
                                            exercisePreference = stats.exercisePreference,
                                            additionalInfo = stats.additionalInfo,
                                            updatedAt = System.currentTimeMillis()
                                        )
                                        sessionManager.saveProfile(updatedProfile)

                                        // 2. Generate Workout (Prefer AI, but ALWAYS Fallback to Smart Offline)
                                        try {
                                            // Generate Offline Plan immediately as a safety net
                                            val offlinePlan = OfflineWorkoutGenerator.generateOfflinePlan(stats)
                                            sessionManager.saveWorkoutPlan(offlinePlan)
                                            
                                            // Try to get "Premium" AI Plan via Proxy
                                            val aiPlan = withContext(Dispatchers.IO) {
                                                WorkoutGenerator.generateWorkout(stats, BuildConfig.GEMINI_API_KEY)
                                            }
                                            
                                            if (aiPlan.name != "خطا" && aiPlan.weeks.isNotEmpty()) {
                                                // If AI succeeds, overwrite the offline plan with the "smarter" one
                                                sessionManager.saveWorkoutPlan(aiPlan)
                                            }
                                        } catch (e: Exception) {
                                            // If AI fails, we already saved the offlinePlan above
                                        }

                                        // 3. Motivational Pause (Wait for remaining part of 15 seconds)
                                        val elapsed = System.currentTimeMillis() - startTime
                                        val remaining = 15000L - elapsed
                                        if (remaining > 0) {
                                            delay(remaining)
                                        }
                                        
                                        isProfileCompleted = true
                                        currentScreen = Screen.WorkoutDisplay
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    } finally {
                                        isGenerating = false
                                    }
                                }
                        }
                    )
                }
            } else {
                // Error case: No profile found, go back to initial
                currentScreen = Screen.InitialProfile
            }
        }
        Screen.WorkoutDisplay -> {
            WorkoutDisplayScreen(
                onNavigateToProfile = {
                    currentScreen = Screen.Profile
                },
                onRegenerate = {
                    currentScreen = Screen.Questionnaire
                }
            )
        }
        Screen.Profile -> {
            ProfileScreen(
                onBackClick = {
                    currentScreen = Screen.WorkoutDisplay
                },
                onSignOut = {
                    sessionManager.logout()
                    isAuthenticated = false
                    isProfileCompleted = false
                    currentScreen = Screen.Welcome
                }
            )
        }
        else -> {
             // Fallback
             AuthScreen(onAuthSuccess = { isAuthenticated = true }, onShowPrivacyPolicy = {})
        }
    }

    if (isGenerating) {
        val sentences = listOf(
            "هر قدم کوچک، شما را به هدفتان نزدیک‌تر می‌کند.",
            "قدرت در ذهن شماست، بدن فقط اطاعت می‌کند.",
            "امروز سخت تمرین کن، فردا راحت‌تر زندگی کن.",
            "انضباط، تفاوت بین رویا و واقیت است.",
            "بهترین زمان برای شروع، همین الان است.",
            "شما قوی‌تر از آن چیزی هستید که فکر می‌کنید.",
            "قهرمانان ساخته می‌شوند، نه متولد."
        )
        
        var currentSentenceIndex by remember { mutableStateOf(0) }
        var progress by remember { mutableStateOf(0.0f) }
        
        LaunchedEffect(Unit) {
            val startTime = System.currentTimeMillis()
            val duration = 15000L
            while (progress < 1f) {
                val elapsed = System.currentTimeMillis() - startTime
                progress = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
                currentSentenceIndex = ((elapsed / 2500) % sentences.size).toInt()
                delay(50)
            }
        }

        Box(
            modifier = Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.8f)),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            // Background Image (Rotating)
            val bgImages = listOf(
                R.drawable.loading_1,
                R.drawable.loading_2,
                R.drawable.loading_3
            )
            val currentBg = bgImages[currentSentenceIndex % bgImages.size]
            
            Image(
                painter = painterResource(id = currentBg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.4f // Make it subtle so text is readable
            )

            Column(
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.height(32.dp))
                androidx.compose.material3.Text(
                    text = sentences[currentSentenceIndex],
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                androidx.compose.material3.Text(
                    text = "در حال آماده‌سازی تمرینات شما...",
                    color = androidx.compose.ui.graphics.Color.LightGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
    }
}
