package com.hadi.youfit

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDisplayScreen(
    onNavigateToProfile: () -> Unit,
    onRegenerate: () -> Unit
) {
    val context = LocalContext.current
    
    val userProfile = remember { SessionManager(context).getProfile() }
    val weeklyPlan = remember { SessionManager(context).getWorkoutPlan() }
    
    var selectedDayIndex by remember { mutableStateOf(0) }

    val displayWeeks = weeklyPlan?.weeks ?: emptyList()
    val allDays = displayWeeks.flatMap { it.days }

    fun shareWorkoutPlan() {
        if (allDays.isEmpty()) return
        val currentDay = allDays[selectedDayIndex]
        val builder = StringBuilder()
        builder.append("🏋️ برنامه تمرینی یوفیت برای شما\n\n")
        builder.append("📅 ${currentDay.dayName}\n\n")
        
        currentDay.workouts.forEach { ex ->
            builder.append("🔹 ${ex.name} (${ex.nameEn})\n")
            builder.append("   ${ex.sets} ست | ${ex.reps} تکرار\n")
            if (ex.description.isNotEmpty()) builder.append("   📝 ${ex.description}\n")
            builder.append("\n")
        }
        
        builder.append("📲 با یوفیت هوشمندتر تمرین کن!")
        
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, builder.toString())
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "اشتراک‌گذاری تمرین")
        context.startActivity(shareIntent)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_workout),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8F5E9).copy(alpha = 0.92f))
        )

        Scaffold(
            containerColor = Color.Transparent, // Make scaffold transparent
            topBar = {
                TopAppBar(
                    title = { Text("برنامه تمرینی", color = Color(0xFF1B1B1B), fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = onRegenerate) {
                            Icon(Icons.Default.Refresh, contentDescription = "بازسازی برنامه", tint = Color(0xFF43A047))
                        }
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.Person, contentDescription = "پروفایل", tint = Color(0xFF43A047))
                        }
                        IconButton(onClick = { shareWorkoutPlan() }) {
                            Icon(Icons.Default.Share, contentDescription = "اشتراک‌گذاری", tint = Color(0xFF43A047))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF43A047).copy(alpha = 0.12f),
                        titleContentColor = Color(0xFF1B1B1B)
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (allDays.isNotEmpty()) {
                    // Day Tabs
                    ScrollableTabRow(
                        selectedTabIndex = selectedDayIndex,
                        edgePadding = 16.dp,
                        containerColor = Color(0xFF43A047).copy(alpha = 0.08f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {}
                    ) {
                        allDays.forEachIndexed { index, day ->
                            Tab(
                                selected = selectedDayIndex == index,
                                onClick = { selectedDayIndex = index },
                                text = { 
                                    Text(
                                        text = day.dayName.ifEmpty { "روز ${index + 1}" },
                                        color = if (selectedDayIndex == index) MaterialTheme.colorScheme.primary else Color.Gray,
                                        fontWeight = if (selectedDayIndex == index) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }

                    val currentDay = allDays[selectedDayIndex]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Text(
                            text = weeklyPlan?.name ?: "برنامه تمرینی",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color(0xFF1B1B1B),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = weeklyPlan?.description ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(currentDay.workouts) { exercise ->
                                ExerciseCard(exercise)
                            }
                        }
                    }
                } else {
                    // Empty state
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("هنوز برنامه‌ای ساخته نشده است", color = Color(0xFF1B1B1B))
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF43A047).copy(alpha = 0.08f) // Glassmorphism!
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1B1B1B),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = exercise.nameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                if (exercise.videoUrl.isNotEmpty()) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(exercise.videoUrl))
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("ویدیو")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = exercise.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.LightGray
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoTag("ست: ${exercise.sets}")
                InfoTag("تکرار: ${exercise.reps}")
                InfoTag("استراحت: ${exercise.restSeconds} ثانیه")
            }
            
            if (exercise.injuryWarnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "⚠️ هشدار: ${exercise.injuryWarnings}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Yellow.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun InfoTag(text: String) {
    Surface(
        color = Color(0xFF43A047).copy(alpha = 0.08f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}
