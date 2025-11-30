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

@Composable
fun OnboardingScreen(onComplete: (UserStats) -> Unit) {
    var currentStep by remember { mutableStateOf(0) }

    // User data states
    var name by remember { mutableStateOf("علی") }
    var gender by remember { mutableStateOf("مرد") }
    var age by remember { mutableStateOf("26–35") }
    var weight by remember { mutableStateOf("66-80") }
    var height by remember { mutableStateOf("171-180") }
    var primaryGoal by remember { mutableStateOf("افزایش عضله/قدرت") }
    var daysPerWeek by remember { mutableStateOf("4") }
    var sessionDuration by remember { mutableStateOf("45–60 دقیقه") }
    var experience by remember { mutableStateOf("متوسط (قبلاً تمرین کرده‌ام)") }
    var trainingDuration by remember { mutableStateOf("6 ماه تا 1 سال") }
    var selectedEquipment by remember { mutableStateOf(setOf("دمبل/کتل‌بل")) }
    var location by remember { mutableStateOf("باشگاه محلی") }
    var injuries by remember { mutableStateOf("") }
    var selectedFocusAreas by remember { mutableStateOf(setOf("سینه", "پشت")) }
    var timeOfDay by remember { mutableStateOf("عصر (بعد از کار)") }
    var sleepHours by remember { mutableStateOf("7–8 ساعت") }
    var exercisePreference by remember { mutableStateOf("بدنسازی/تمرین قدرتی") }
    var additionalInfo by remember { mutableStateOf("") }

    val totalSteps = 17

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
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { (currentStep + 1).toFloat() / totalSteps },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(16.dp)),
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
                0 -> NameStep(name) { name = it }
                1 -> GenderAgeStep(gender, age, { gender = it }, { age = it })
                2 -> WeightStep(weight) { weight = it }
                3 -> HeightStep(height) { height = it }
                4 -> PrimaryGoalStep(primaryGoal) { primaryGoal = it }
                5 -> DaysPerWeekStep(daysPerWeek) { daysPerWeek = it }
                6 -> SessionDurationStep(sessionDuration) { sessionDuration = it }
                7 -> ExperienceStep(experience) { experience = it }
                8 -> TrainingDurationStep(trainingDuration) { trainingDuration = it }
                9 -> EquipmentStep(selectedEquipment) { selectedEquipment = it }
                10 -> LocationStep(location) { location = it }
                11 -> InjuriesStep(injuries) { injuries = it }
                12 -> FocusAreasStep(selectedFocusAreas) { selectedFocusAreas = it }
                13 -> TimeOfDayStep(timeOfDay) { timeOfDay = it }
                14 -> SleepHoursStep(sleepHours) { sleepHours = it }
                15 -> ExercisePreferenceStep(exercisePreference) { exercisePreference = it }
                16 -> AdditionalInfoStep(additionalInfo) { additionalInfo = it }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // RTL: Next button on the LEFT
            Button(
                onClick = {
                    if (currentStep < totalSteps - 1) {
                        currentStep++
                    } else {
                        // Complete onboarding
                        val stats = UserStats(
                            name = name,
                            gender = gender,
                            age = age.split("–").firstOrNull()?.toIntOrNull() ?: 30,
                            weightKg = when(weight) {
                                "<50" -> 45.0
                                "50-65" -> 57.5
                                "66-80" -> 73.0
                                "81-95" -> 88.0
                                else -> 100.0
                            },
                            heightCm = when(height) {
                                "<160" -> 155.0
                                "161-170" -> 165.5
                                "171-180" -> 175.5
                                "181-190" -> 185.5
                                else -> 195.0
                            },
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
                enabled = isStepValid(currentStep, name, gender, age, weight, height, primaryGoal,
                    daysPerWeek, sessionDuration, experience, trainingDuration, selectedEquipment,
                    location, injuries, selectedFocusAreas, timeOfDay, sleepHours, exercisePreference,
                    additionalInfo)
            ) {
                Text(
                    if (currentStep < totalSteps - 1) "بعدی" else "شروع",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }

            // RTL: Previous button on the RIGHT
            if (currentStep > 0) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "قبلی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun NameStep(value: String, onValueChange: (String) -> Unit) {
    QuestionLayout(
        title = "نام شما چیست؟",
        subtitle = "لطفاً نام خود را وارد کنید"
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text("نام", style = MaterialTheme.typography.bodyLarge) },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun GenderAgeStep(
    gender: String,
    age: String,
    onGenderChange: (String) -> Unit,
    onAgeChange: (String) -> Unit
) {
    val genderOptions = listOf("مرد", "زن", "ترجیح می‌دهم نگویم")
    val ageOptions = listOf("18–25", "26–35", "36–45", "46+")

    QuestionLayout(
        title = "جنسیت و محدوده سنی شما؟",
        subtitle = "این اطلاعات به شخصی‌سازی برنامه کمک می‌کند"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                "جنسیت:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            OptionsGrid(options = genderOptions, selected = gender, onSelect = onGenderChange)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "محدوده سنی:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            OptionsGrid(options = ageOptions, selected = age, onSelect = onAgeChange)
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
fun HeightStep(selected: String, onSelect: (String) -> Unit) {
    val options = listOf("<160", "161-170", "171-180", "181-190", "191+")

    QuestionLayout(
        title = "قد شما چقدر است؟",
        subtitle = "محدوده قدی خود را انتخاب کنید (سانتی‌متر)"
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
                            MaterialTheme.colorScheme.surface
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
    QuestionLayout(
        title = "آیا مصدومیت یا محدودیت جسمانی دارید؟",
        subtitle = "در صورت نداشتن مصدومیت این قسمت را خالی بگذارید"
    ) {
        OutlinedTextField(
            value = injuries,
            onValueChange = onInjuriesChange,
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
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            shape = RoundedCornerShape(12.dp),
            maxLines = 5,
            singleLine = false,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            )
        )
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
                            MaterialTheme.colorScheme.surface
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
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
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
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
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
                        MaterialTheme.colorScheme.surface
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
    name: String,
    gender: String,
    age: String,
    weight: String,
    height: String,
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
        0 -> name.isNotBlank()
        1 -> gender.isNotBlank() && age.isNotBlank()
        2 -> weight.isNotBlank()
        3 -> height.isNotBlank()
        4 -> primaryGoal.isNotBlank()
        5 -> daysPerWeek.isNotBlank()
        6 -> sessionDuration.isNotBlank()
        7 -> experience.isNotBlank()
        8 -> trainingDuration.isNotBlank()
        9 -> selectedEquipment.isNotEmpty()
        10 -> location.isNotBlank()
        11 -> true  // Injuries field is optional (can be empty)
        12 -> selectedFocusAreas.size in 1..3
        13 -> timeOfDay.isNotBlank()
        14 -> sleepHours.isNotBlank()
        15 -> exercisePreference.isNotBlank()
        16 -> true  // Additional info is optional
        else -> false
    }
}
