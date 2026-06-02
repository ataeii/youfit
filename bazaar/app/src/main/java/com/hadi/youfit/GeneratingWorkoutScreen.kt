package com.hadi.youfit

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GeneratingWorkoutScreen(
    onComplete: () -> Unit
) {
    val quotes = listOf(
        "قدرت در ذهن شروع می‌شود، نه در عضلات.",
        "تغییر سخت است، اما پاداش آن همیشگی است.",
        "هر تکرار، یک قدم به نسخه بهتر خودت نزدیک‌تره.",
        "امروز کاری رو انجام بده که فردا از خودت تشکر کنی.",
        "انضباط یعنی انتخاب بین چیزی که الان می‌خوای و چیزی که بیشتر از همه می‌خوای.",
        "موفقیت مجموع تلاش‌های کوچکی است که هر روز تکرار می‌شوند."
    )

    val backgrounds = listOf(
        R.drawable.bg_welcome,
        R.drawable.bg_workout,
        R.drawable.bg_profile,
        R.drawable.bg_onboarding
    )

    var currentQuoteIndex by remember { mutableStateOf(0) }
    var currentBgIndex by remember { mutableStateOf(0) }
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val totalDuration = 15000L // 15 seconds
        val startTime = System.currentTimeMillis()

        // Background rotation every 4 seconds
        launch {
            while (true) {
                delay(4000)
                currentBgIndex = (currentBgIndex + 1) % backgrounds.size
            }
        }

        // Quote rotation every 3 seconds
        launch {
            while (true) {
                delay(3000)
                currentQuoteIndex = (currentQuoteIndex + 1) % quotes.size
            }
        }

        // Progress update
        while (System.currentTimeMillis() - startTime < totalDuration) {
            val elapsed = System.currentTimeMillis() - startTime
            progress = (elapsed.toFloat() / totalDuration).coerceAtMost(1f)
            delay(50)
        }
        
        progress = 1f
        delay(500) // Small pause at the end
        onComplete()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated Background
        Crossfade(targetState = backgrounds[currentBgIndex], animationSpec = tween(1500)) { bgRes ->
            Image(
                painter = painterResource(id = bgRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Dark Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8F5E9).copy(alpha = 0.92f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "در حال طراحی هوشمند برنامه شما...",
                style = MaterialTheme.typography.headlineSmall,
                color = Color(0xFF1B1B1B),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Animated Quote
            AnimatedContent(
                targetState = quotes[currentQuoteIndex],
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                }
            ) { quote ->
                Text(
                    text = quote,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.heightIn(min = 60.dp)
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Progress Bar
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .padding(horizontal = 24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color(0xFF43A047).copy(alpha = 0.15f),
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF43A047).copy(alpha = 0.7f)
                )
            }
        }
        
        // Bottom Tag
        Text(
            text = "Your Personal AI Coach",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF6B6B6B),
            letterSpacing = 2.sp
        )
    }
}
