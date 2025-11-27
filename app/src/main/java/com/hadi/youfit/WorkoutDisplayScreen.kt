package com.hadi.youfit

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WorkoutDisplayScreen(workoutPlan: WorkoutPlan) {
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = workoutPlan.name, style = MaterialTheme.typography.headlineLarge)
        Text(text = workoutPlan.description, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(workoutPlan.exercises) { exercise ->
                ExerciseCard(exercise = exercise, onVideoClick = { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                })
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, onVideoClick: (String) -> Unit) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = exercise.name, style = MaterialTheme.typography.titleLarge)
            Text(text = "${exercise.sets} ست × ${exercise.reps} تکرار", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = exercise.description)

            if (exercise.injuryWarnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "⚠️ هشدارها: ${exercise.injuryWarnings.joinToString()}", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { onVideoClick(exercise.videoUrl) }) {
                Text("تماشای ویدیو")
            }
        }
    }
}
