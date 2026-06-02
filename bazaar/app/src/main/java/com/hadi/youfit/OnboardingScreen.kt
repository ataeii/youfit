package com.hadi.youfit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import com.hadi.youfit.R

@Composable
fun OnboardingScreen(
    initialProfile: InitialProfile,
    existingProfile: UserProfile? = null,
    initialStats: UserStats? = null,
    onComplete: (UserStats) -> Unit
) {
    var currentStep by remember { mutableStateOf(0) }

    // Helper to map weight back to range
    val initialWeight = initialStats?.let { stats ->
        when {
            stats.weightKg < 50 -> "<50"
            stats.weightKg <= 65 -> "50-65"
            stats.weightKg <= 80 -> "66-80"
            stats.weightKg <= 95 -> "81-95"
            else -> "96+"
        }
    } ?: existingProfile?.let { prof ->
        when {
            prof.weightKg < 50 -> "<50"
            prof.weightKg <= 65 -> "50-65"
            prof.weightKg <= 80 -> "66-80"
            prof.weightKg <= 95 -> "81-95"
            else -> "96+"
        }
    } ?: ""

    // User data states (Fitness only)
    var weight by remember { mutableStateOf(initialWeight) }
    var primaryGoal by remember { mutableStateOf(initialStats?.primaryGoal ?: existingProfile?.primaryGoal ?: "") }
    var daysPerWeek by remember { mutableStateOf(initialStats?.daysPerWeek?.toString() ?: existingProfile?.daysPerWeek?.toString() ?: "") }
    var sessionDuration by remember { mutableStateOf(initialStats?.sessionDuration ?: existingProfile?.sessionDuration ?: "") }
    var experience by remember { mutableStateOf(initialStats?.experience ?: existingProfile?.experience ?: "") }
    var trainingDuration by remember { mutableStateOf(initialStats?.trainingDuration ?: existingProfile?.trainingDuration ?: "") }
    var selectedEquipment by remember { mutableStateOf(initialStats?.equipment?.toSet() ?: existingProfile?.equipment?.toSet() ?: setOf<String>()) }
    var location by remember { mutableStateOf(initialStats?.location ?: existingProfile?.location ?: "") }
    var injuries by remember { mutableStateOf(initialStats?.injuries ?: existingProfile?.injuries ?: "") }
    var selectedFocusAreas by remember { mutableStateOf(initialStats?.focusAreas?.toSet() ?: existingProfile?.focusAreas?.toSet() ?: setOf<String>()) }
    var timeOfDay by remember { mutableStateOf(initialStats?.timeOfDay ?: existingProfile?.timeOfDay ?: "") }
    var sleepHours by remember { mutableStateOf(initialStats?.sleepHours ?: existingProfile?.sleepHours ?: "") }
    var exercisePreference by remember { mutableStateOf(initialStats?.exercisePreference ?: existingProfile?.exercisePreference ?: "") }
    var additionalInfo by remember { mutableStateOf(initialStats?.additionalInfo ?: existingProfile?.additionalInfo ?: "") }

    val totalSteps = 14

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_onboarding),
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Progress indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "مرحله ${currentStep + 1} از $totalSteps",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1B1B1B),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { (currentStep + 1).toFloat() / totalSteps },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Question content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (currentStep) {
                    0 -> WeightStep(weight) { weight = it }
                    1 -> PrimaryGoalStep(primaryGoal) { primaryGoal = it }
                    2 -> DaysPerWeekStep(daysPerWeek) { daysPerWeek = it }
                    3 -> SessionDurationStep(sessionDuration) { sessionDuration = it }
                    4 -> ExperienceStep(experience) { experience = it }
                    5 -> TrainingDurationStep(trainingDuration) { trainingDuration = it }
                    6 -> EquipmentStep(selectedEquipment) { selectedEquipment = it }
                    7 -> LocationStep(location) { location = it }
                    8 -> InjuriesStep(injuries) { injuries = it }
                    9 -> FocusAreasStep(selectedFocusAreas) { selectedFocusAreas = it }
                    10 -> TimeOfDayStep(timeOfDay) { timeOfDay = it }
                    11 -> SleepHoursStep(sleepHours) { sleepHours = it }
                    12 -> ExercisePreferenceStep(exercisePreference) { exercisePreference = it }
                    13 -> AdditionalInfoStep(additionalInfo) { additionalInfo = it }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Next/Finish Button (Left)
                Button(
                    onClick = {
                        if (currentStep < totalSteps - 1) {
                            currentStep++
                        } else {
                            // Complete onboarding
                            val stats = UserStats(
                                name = initialProfile.name,
                                gender = initialProfile.gender,
                                age = initialProfile.age,
                                weightKg = when(weight) {
                                    "<50" -> 45.0
                                    "50-65" -> 57.5
                                    "66-80" -> 73.0
                                    "81-95" -> 88.0
                                    else -> 100.0
                                },
                                heightCm = initialProfile.height,
                                country = initialProfile.country,
                                primaryGoal = primaryGoal,
                                daysPerWeek = daysPerWeek.toIntOrNull() ?: 4,
                                sessionDuration = sessionDuration,
                                experience = experience,
                                trainingDuration = trainingDuration,
                                equipment = selectedEquipment.toList(),
                                location = location,
                                injuries = injuries,
                                focusAreas = selectedFocusAreas.toList(),
                                timeOfDay = timeOfDay,
                                sleepHours = sleepHours,
                                exercisePreference = exercisePreference,
                                additionalInfo = additionalInfo
                            )
                            onComplete(stats)
                        }
                    },
                    modifier = Modifier
                        .weight(if (currentStep > 0) 1f else 2f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = isStepValid(currentStep, weight, primaryGoal,
                        daysPerWeek, sessionDuration, experience, trainingDuration, selectedEquipment,
                        location, injuries, selectedFocusAreas, timeOfDay, sleepHours, exercisePreference,
                        additionalInfo)
                ) {
                    Text(
                        if (currentStep < totalSteps - 1) "بعدی" else "پایان",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Previous Button (Right)
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF43A047))
                    ) {
                        Text(
                            "قبلی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeightStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf("<50", "50-65", "66-80", "81-95", "96+")

    QuestionLayout(
        title = "وزن فعلی شما چقدر است؟",
        subtitle = "محدوده وزنی خود را انتخاب کنید (کیلوگرم)"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun PrimaryGoalStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "کاهش وزن/چربی",
        "افزایش عضله/قدرت",
        "بهبود استقامت/قدرت هوازی",
        "حفظ سلامتی/تناسب اندام"
    )

    QuestionLayout(
        title = "هدف اصلی شما از ورزش چیست؟",
        subtitle = "یک هدف اصلی انتخاب کنید"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun DaysPerWeekStep(value: String, onValueChange: (String) -> Unit) {
    val options = listOf("2", "3", "4", "5", "6+")

    QuestionLayout(
        title = "چند روز در هفته می‌توانید ورزش کنید؟",
        subtitle = "تعداد روزی که می‌توانید متعهد باشید"
    ) {
        OptionsGrid(options = options, selected = value, onSelect = onValueChange)
    }
}

@Composable
fun SessionDurationStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "20–30 دقیقه",
        "30–45 دقیقه",
        "45–60 دقیقه",
        "60–90 دقیقه"
    )

    QuestionLayout(
        title = "هر جلسه تمرین چقدر طول می‌کشد؟",
        subtitle = "مدت زمانی که می‌توانید برای هر تمرین اختصاص دهید"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun ExperienceStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "مبتدی (تازه شروع می‌کنم)",
        "متوسط (قبلاً تمرین کرده‌ام)",
        "پیشرفته (منظم تمرین می‌کنم)"
    )

    QuestionLayout(
        title = "سطح آمادگی جسمانی شما چگونه است؟",
        subtitle = "تجربه و آمادگی فعلی خود را ارزیابی کنید"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun TrainingDurationStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "کمتر از 6 ماه",
        "6 ماه تا 1 سال",
        "1 تا 2 سال",
        "2 تا 5 سال",
        "بیشتر از 5 سال"
    )

    QuestionLayout(
        title = "چند وقت است که به طور منظم ورزش می‌کنید؟",
        subtitle = "این کمک می‌کند تا شدت تمرینات را تنظیم کنیم"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun EquipmentStep(selectedEquipment: Set<String>, onEquipmentChange: (Set<String>) -> Unit) {
    val equipment = listOf(
        "فقط وزن بدن",
        "دمبل/کتل‌بل",
        "کش‌های مقاومتی",
        "تردمیل/دوچرخه",
        "دستگاه‌های کامل باشگاه"
    )

    QuestionLayout(
        title = "به چه تجهیزاتی دسترسی دارید؟",
        subtitle = "همه موارد مرتبط را انتخاب کنید"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            equipment.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .selectable(
                            selected = selectedEquipment.contains(item),
                            onClick = {
                                onEquipmentChange(
                                    if (selectedEquipment.contains(item)) {
                                        selectedEquipment - item
                                    } else {
                                        selectedEquipment + item
                                    }
                                )
                            },
                            role = Role.Checkbox
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedEquipment.contains(item))
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (selectedEquipment.contains(item)) 6.dp else 2.dp
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Checkbox(
                            checked = selectedEquipment.contains(item),
                            onCheckedChange = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LocationStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "خانه",
        "باشگاه محلی",
        "فضای باز/پارک"
    )

    QuestionLayout(
        title = "بیشتر کجا تمرین می‌کنید؟",
        subtitle = "محل اصلی تمرینات خود را انتخاب کنید"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun InjuriesStep(injuries: String, onInjuriesChange: (String) -> Unit) {
    val maxLength = 140

    QuestionLayout(
        title = "آیا مصدومیت یا محدودیت جسمانی دارید؟",
        subtitle = "در صورت نداشتن مصدومیت این قسمت را خالی بگذارید"
    ) {
        Column {
            OutlinedTextField(
                value = injuries,
                onValueChange = { newValue ->
                    if (newValue.length <= maxLength) {
                        onInjuriesChange(newValue)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 120.dp),
                placeholder = {
                    Text(
                        text = "مثال: دردِ مزمن زانوی راست، آسیب شانه چپ، مشکل کمر",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = TextAlign.Right
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                singleLine = false,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            // Character counter
            Text(
                text = "${injuries.length}\u200F / ${maxLength}\u200F کاراکتر",
                style = MaterialTheme.typography.bodySmall,
                color = if (injuries.length >= maxLength)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Left,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 12.dp)
            )
        }
    }
}

@Composable
fun FocusAreasStep(selectedAreas: Set<String>, onAreasChange: (Set<String>) -> Unit) {
    val areas = listOf(
        "شکم/کور",
        "باسن/پاها",
        "سینه",
        "پشت",
        "بازوها/شانه‌ها",
        "انعطاف‌پذیری"
    )

    QuestionLayout(
        title = "کدام قسمت‌های بدن را می‌خواهید تقویت کنید؟",
        subtitle = "حداکثر سه مورد انتخاب کنید"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            areas.forEach { area ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .selectable(
                            selected = selectedAreas.contains(area),
                            onClick = {
                                onAreasChange(
                                    if (selectedAreas.contains(area)) {
                                        selectedAreas - area
                                    } else if (selectedAreas.size < 3) {
                                        selectedAreas + area
                                    } else {
                                        selectedAreas
                                    }
                                )
                            },
                            role = Role.Checkbox
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedAreas.contains(area))
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (selectedAreas.contains(area)) 6.dp else 2.dp
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = area,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Checkbox(
                            checked = selectedAreas.contains(area),
                            onCheckedChange = null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimeOfDayStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "صبح زود (قبل از کار)",
        "ظهر (بین روز)",
        "عصر (بعد از کار)",
        "هر زمانی مناسب است"
    )

    QuestionLayout(
        title = "چه زمانی ترجیح می‌دهید ورزش کنید؟",
        subtitle = "بهترین زمان روز برای تمرین شما"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun SleepHoursStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "کمتر از 6 ساعت",
        "6–7 ساعت",
        "7–8 ساعت",
        "8+ ساعت"
    )

    QuestionLayout(
        title = "معمولاً چند ساعت می‌خوابید؟",
        subtitle = "میانگین ساعات خواب شبانه شما"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun ExercisePreferenceStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        "بدنسازی/تمرین قدرتی",
        "کاردیو شدید (HIIT)",
        "کاردیو ملایم (دویدن/پیاده‌روی)",
        "حرکات با وزن بدن",
        "یوگا/پیلاتس/کشش"
    )

    QuestionLayout(
        title = "کدام نوع تمرین برای شما انگیزه‌بخش‌تر است؟",
        subtitle = "تمرینی که بیشتر از آن لذت می‌برید"
    ) {
        OptionsGrid(options = options, selected = selected, onSelect = onSelect)
    }
}

@Composable
fun AdditionalInfoStep(value: String, onValueChange: (String) -> Unit) {
    val maxCharacters = 140

    QuestionLayout(
        title = "اطلاعات تکمیلی (اختیاری)",
        subtitle = "هر اطلاعات دیگری که فکر می‌کنید مهم است"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = value,
                onValueChange = {
                    if (it.length <= maxCharacters) {
                        onValueChange(it)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 120.dp),
                placeholder = {
                    Text(
                        text = "مثل: رژیم غذایی خاص، محدودیت زمانی، اهداف خاص...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = TextAlign.Right
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5,
                singleLine = false,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                )
            )

            // Character counter
            Text(
                text = "${value.length}/$maxCharacters کاراکتر",
                style = MaterialTheme.typography.bodySmall,
                color = if (value.length > maxCharacters * 0.9)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun QuestionLayout(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
        )
        if (subtitle.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        content()
    }
}

@Composable
fun OptionsGrid(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        options.forEach { option ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .selectable(
                        selected = (selected == option),
                        onClick = { onSelect(option) },
                        role = Role.RadioButton
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected == option)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (selected == option) 6.dp else 2.dp
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        RadioButton(
                            selected = (selected == option),
                            onClick = null
                        )
                    }
                }
            }
        }
}

fun isStepValid(
    step: Int,
    weight: String,
    primaryGoal: String,
    daysPerWeek: String,
    sessionDuration: String,
    experience: String,
    trainingDuration: String,
    selectedEquipment: Set<String>,
    location: String,
    injuries: String,
    selectedFocusAreas: Set<String>,
    timeOfDay: String,
    sleepHours: String,
    exercisePreference: String,
    additionalInfo: String
): Boolean {
    return when (step) {
        0 -> weight.isNotBlank()
        1 -> primaryGoal.isNotBlank()
        2 -> daysPerWeek.isNotBlank()
        3 -> sessionDuration.isNotBlank()
        4 -> experience.isNotBlank()
        5 -> trainingDuration.isNotBlank()
        6 -> selectedEquipment.isNotEmpty()
        7 -> location.isNotBlank()
        8 -> true // Injuries is optional
        9 -> selectedFocusAreas.isNotEmpty()
        10 -> timeOfDay.isNotBlank()
        11 -> sleepHours.isNotBlank()
        12 -> exercisePreference.isNotBlank()
        13 -> true // Additional info is optional
        else -> false
    }
}
