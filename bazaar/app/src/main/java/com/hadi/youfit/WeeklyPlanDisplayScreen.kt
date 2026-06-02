package com.hadi.youfit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.hadi.youfit.R

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import kotlin.math.abs

@Composable
fun WeeklyPlanDisplayScreen(
    plan: WeeklyPlan,
    onNewWorkoutClick: () -> Unit = {},
    onRegenerateClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onMetricsClick: () -> Unit = {},
    onFeedbackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedDay by remember { mutableStateOf<Pair<Week, Day>?>(null) }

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
                .background(Color(0xFFE8F5E9).copy(alpha = 0.94f))
        )

        if (selectedDay != null) {
            // Full-screen day view
            DayDetailScreen(
                plan = plan,
                week = selectedDay!!.first,
                day = selectedDay!!.second,
                allDays = selectedDay!!.first.days,
                onBackToWeek = { selectedDay = null },
                onDayChange = { newDay -> 
                    selectedDay = Pair(selectedDay!!.first, newDay)
                },
                onVideoClick = { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            )
        } else {
            // Week overview
            WeekOverviewScreen(
                plan = plan,
                onDayClick = { week, day ->
                    selectedDay = Pair(week, day)
                },
                onNewWorkoutClick = onNewWorkoutClick,
                onRegenerateClick = onRegenerateClick,
                onProfileClick = onProfileClick,
                onMetricsClick = onMetricsClick,
                onFeedbackClick = onFeedbackClick
            )
        }
    }
}

@Composable
fun WeekOverviewScreen(
    plan: WeeklyPlan,
    onDayClick: (Week, Day) -> Unit,
    onNewWorkoutClick: () -> Unit,
    onRegenerateClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMetricsClick: () -> Unit,
    onFeedbackClick: () -> Unit
) {
    val context = LocalContext.current
    var showNewWorkoutDialog by remember { mutableStateOf(false) }
    var showRegenerateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Header with menu buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "برنامه تمرینی",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Support button (Telegram)
                IconButton(onClick = {
                    val telegramIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/youfitapp"))
                    context.startActivity(telegramIntent)
                }) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "پشتیبانی",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Share button
                IconButton(onClick = { shareWorkoutPlan(context, plan) }) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "اشتراک‌گذاری",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Profile button
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "پروفایل",
                        modifier = Modifier.size(24.dp)
                    )

                }

                // Metrics button
                IconButton(onClick = onMetricsClick) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "شاخص‌های بدن",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Feedback button
                IconButton(onClick = onFeedbackClick) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "بازخورد",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Regenerate button
                IconButton(onClick = { showRegenerateDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "بازسازی برنامه",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // New workout button (Start Over)
                IconButton(onClick = { showNewWorkoutDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "برنامه جدید",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Plan header with outline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = plan.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = plan.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Weeks list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(plan.weeks) { week ->
                WeekCard(
                    plan = plan,
                    week = week,
                    onDayClick = { day -> onDayClick(week, day) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Share Button - Wide and prominent
                Button(
                    onClick = { shareWorkoutPlan(context, plan) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "اشتراک‌گذاری برنامه تمرینی",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Regenerate Button
                OutlinedButton(
                    onClick = { showRegenerateDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("بازسازی برنامه (Regenerate)")
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // New Workout Confirmation Dialog (Start Over)
    if (showNewWorkoutDialog) {
        AlertDialog(
            onDismissRequest = { showNewWorkoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "شروع دوباره؟",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "آیا می‌خواهید اطلاعات خود را دوباره وارد کنید؟",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewWorkoutDialog = false
                        onNewWorkoutClick()
                    }
                ) {
                    Text("بله، شروع دوباره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewWorkoutDialog = false }) {
                    Text("لغو")
                }
            }
        )
    }

    // Regenerate Confirmation Dialog
    if (showRegenerateDialog) {
        AlertDialog(
            onDismissRequest = { showRegenerateDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "بازسازی برنامه؟",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "آیا می‌خواهید با همین اطلاعات، برنامه جدیدی ساخته شود؟",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRegenerateDialog = false
                        onRegenerateClick()
                    }
                ) {
                    Text("بله، بازسازی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateDialog = false }) {
                    Text("لغو")
                }
            }
        )
    }
}

@Composable
fun WeekCard(plan: WeeklyPlan, week: Week, onDayClick: (Day) -> Unit) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val weekIndex = plan.weeks.indexOf(week)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Week header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "برنامه هفته؛",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Days list
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                week.days.forEachIndexed { dayIndex, day ->
                    val isCompleted = sessionManager.isDayCompleted(weekIndex, dayIndex)
                    DayPreviewCard(
                        day = day,
                        isCompleted = isCompleted,
                        onClick = { onDayClick(day) }
                    )
                }
            }
        }
    }
}

@Composable
fun DayPreviewCard(day: Day, isCompleted: Boolean, onClick: () -> Unit) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        border = BorderStroke(1.dp, if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isCompleted) Color(0xFFE8F5E9).copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Arrow icon (on left for RTL)
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = null,
                tint = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Day info (on right for RTL)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = day.dayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${day.workouts.size} تمرین",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCompleted) Color(0xFF4CAF50).copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (isCompleted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "تکمیل شده",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Day number icon
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${day.dayNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayDetailScreen(
    plan: WeeklyPlan,
    week: Week,
    day: Day,
    allDays: List<Day>,
    onBackToWeek: () -> Unit,
    onDayChange: (Day) -> Unit,
    onVideoClick: (String) -> Unit
) {
    val currentDayIndex = allDays.indexOf(day)
    val hasPrevious = currentDayIndex > 0
    val hasNext = currentDayIndex < allDays.size - 1
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    // RTL: Swipe right = Next, Swipe left = Previous
                    if (abs(dragAmount) > 10) {
                        when {
                            dragAmount > 0 && hasNext -> {
                                // Swipe right = Next day
                                onDayChange(allDays[currentDayIndex + 1])
                            }
                            dragAmount < 0 && hasPrevious -> {
                                // Swipe left = Previous day
                                onDayChange(allDays[currentDayIndex - 1])
                            }
                        }
                    }
                }
            }
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBackToWeek,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "بازگشت",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "بازگشت به هفته",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Day header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Badge on left for RTL
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = "${day.workouts.size}\u200F تمرین",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Day info on right for RTL
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = day.dayName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = "روز ${currentDayIndex + 1}\u200F از ${allDays.size}\u200F",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Workouts list
        val sessionManager = remember { SessionManager(context) }
        val weekIndex = plan.weeks.indexOf(week)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Warm-up section
            item {
                WarmUpSection()
            }

            items(day.workouts.size) { index ->
                val workout = day.workouts[index]
                var isCompleted by remember(day, index) { 
                    mutableStateOf(sessionManager.isExerciseCompleted(weekIndex, currentDayIndex, index))
                }

                WorkoutItem(
                    exercise = workout,
                    isCompleted = isCompleted,
                    onCheckedChange = { completed ->
                        isCompleted = completed
                        sessionManager.setExerciseCompleted(weekIndex, currentDayIndex, index, completed)
                    },
                    onVideoClick = onVideoClick
                )
            }

            // Day completion button
            item {
                var isDayCompleted by remember(day) {
                    mutableStateOf(sessionManager.isDayCompleted(weekIndex, currentDayIndex))
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val newState = !isDayCompleted
                        isDayCompleted = newState
                        sessionManager.setDayCompleted(weekIndex, currentDayIndex, newState)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDayCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isDayCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isDayCompleted) "روز تکمیل شده است" else "علامت‌گذاری روز به عنوان تمام شده",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation buttons (RTL: Next on left, Previous on right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Next button (on left for RTL)
            Button(
                onClick = {
                    if (hasNext) {
                        onDayChange(allDays[currentDayIndex + 1])
                    }
                },
                enabled = hasNext,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "روز بعد",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "روز بعد",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            // Previous button (on right for RTL)
            OutlinedButton(
                onClick = {
                    if (hasPrevious) {
                        onDayChange(allDays[currentDayIndex - 1])
                    }
                },
                enabled = hasPrevious,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "روز قبل",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "روز قبل",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun WorkoutItem(
    exercise: Exercise,
    isCompleted: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onVideoClick: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Workout header (collapsed view)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox for completion
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.padding(end = 8.dp)
                )

                // Exercise info - clickable to expand
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isExpanded = !isExpanded },
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = if (exercise.nameEn.isNotEmpty()) 
                            Utils.formatMixedText("${exercise.name} (${exercise.nameEn})") 
                        else 
                            Utils.formatMixedText(exercise.name),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        color = if (isCompleted)
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        else
                            MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = Utils.formatMixedText("${Utils.toPersianDigits(exercise.sets.toString())} ست × ${Utils.toPersianDigits(exercise.reps)} تکرار"),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Right,
                        color = if (isCompleted)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        else
                            MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Expand/collapse icon
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "بستن" else "باز کردن",
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { isExpanded = !isExpanded },
                    tint = if (isCompleted)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }

            // Workout details (expanded view)
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()

                    // Description
                    Text(
                        text = "نحوه انجام:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = Utils.formatMixedText(exercise.description),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = MaterialTheme.typography.bodyMedium.fontSize.value.times(1.5).sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Rest time
                    Text(
                        text = Utils.formatMixedText("استراحت: ${Utils.toPersianDigits(exercise.restSeconds.toString())} ثانیه"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Common mistakes
                    if (exercise.commonMistakes.isNotEmpty()) {
                        Text(
                            text = "اشتباهات رایج:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            exercise.commonMistakes.forEach { mistake ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = Utils.formatMixedText(mistake),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "•", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    // Injury warnings
                    if (exercise.injuryWarnings.isNotEmpty()) {
                        Text(
                            text = "⚠️ هشدارها:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            exercise.injuryWarnings.forEach { warning ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = Utils.formatMixedText(warning),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // Video button
                    if (exercise.videoUrl.isNotEmpty()) {
                        Button(
                            onClick = { onVideoClick(exercise.videoUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "تماشای ویدیو",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تماشای ویدیو آموزشی",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WarmUpSection() {
    var isExpanded by remember { mutableStateOf(false) }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Warm-up header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .defaultMinSize(minHeight = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "بستن" else "باز کردن",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "چگونه گرم کنیم؟",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Warm-up details
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()

                    Text(
                        text = "گرم کردن مناسب قبل از تمرین بسیار مهم است:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Warm-up steps
                    val warmUpSteps = listOf(
                        "۵-۱۰ دقیقه حرکات کاردیو سبک (دویدن آرام، پرش طناب، یا پیاده‌روی سریع)",
                        "حرکات دورانی مفاصل: گردن، شانه، کمر، مچ دست و پا",
                        "کشش پویا (Dynamic Stretching): بالا بردن زانو، لگد به عقب، چرخش بازو",
                        "فعال‌سازی عضلات هدف: چند تکرار سبک از تمرینات اصلی بدون وزن یا با وزن کم"
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        warmUpSteps.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⚠️ توجه: هرگز کشش ایستا (Static Stretching) قبل از تمرین انجام ندهید. کشش ایستا برای بعد از تمرین مناسب است.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

fun shareWorkoutPlan(context: android.content.Context, plan: WeeklyPlan) {
    val shareText = buildString {
        appendLine("📋 ${plan.name}")
        appendLine()
        appendLine("📝 ${plan.description}")
        appendLine()

        plan.weeks.forEach { week ->
            appendLine("🗓️ برنامه هفته:")
            appendLine()

            week.days.forEach { day ->
                appendLine("   ${day.dayName} - ${day.workouts.size} تمرین:")
                day.workouts.forEachIndexed { index, workout ->
                    appendLine("      ${index + 1}. ${workout.name}")
                    appendLine("         ${workout.sets} ست × ${workout.reps} تکرار")
                }
                appendLine()
            }
        }

        appendLine()
        appendLine("💪 ساخته شده با یوفیت")
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, shareText)
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, "اشتراک‌گذاری برنامه تمرینی")
    context.startActivity(shareIntent)
}
