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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

@Composable
fun YouFitApp() {
    var showWorkout by remember { mutableStateOf(false) }
    var userStats by remember { mutableStateOf<UserStats?>(null) }
    var weeklyPlan by remember { mutableStateOf<WeeklyPlan?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
            Text(text = "در حال ساخت برنامه شخصی‌سازی شده شما...", modifier = Modifier.padding(top = 64.dp))
        }
    } else if (showWorkout && weeklyPlan != null) {
        WeeklyPlanDisplayScreen(weeklyPlan!!)
    } else {
        OnboardingScreen(onComplete = { stats ->
            Log.d("YouFit", "=== ONBOARDING COMPLETED ===")
            Log.d("YouFit", "User: ${stats.name}, Age: ${stats.age}, Goal: ${stats.primaryGoal}")
            userStats = stats
            isLoading = true
            scope.launch {
                try {
                    Log.d("YouFit", "Calling WorkoutGenerator.generateWorkout...")
                    val plan = WorkoutGenerator.generateWorkout(stats, BuildConfig.GEMINI_API_KEY)
                    Log.d("YouFit", "Workout generated: ${plan.name}")
                    weeklyPlan = plan
                    isLoading = false
                    showWorkout = true
                } catch (e: Exception) {
                    Log.e("YouFit", "Error generating workout", e)
                    isLoading = false
                }
            }
        })
    }
}
