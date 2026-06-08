package com.hadi.youfit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scope = rememberCoroutineScope()

    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Notification time
    var notifHour by remember { mutableStateOf(sessionManager.getNotificationHour()) }
    var notifMinute by remember { mutableStateOf(sessionManager.getNotificationMinute()) }
    var showTimePicker by remember { mutableStateOf(false) }

    // Editable fields
    var name by remember { mutableStateOf("") }
    var yearOfBirth by remember { mutableStateOf(2000) }
    var gender by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }

    // Load profile from SessionManager
    LaunchedEffect(Unit) {
        isLoading = true
        val localProfile = sessionManager.getProfile()
        if (localProfile != null) {
            profile = localProfile
            name = localProfile.name
            yearOfBirth = localProfile.yearOfBirth
            gender = localProfile.gender
            weight = if (localProfile.weightKg > 0) localProfile.weightKg.toString() else ""
            height = if (localProfile.heightCm > 0) localProfile.heightCm.toString() else ""
            country = localProfile.country
        } else {
            // Should not happen if flow works, but handle gracefully
            errorMessage = "پروفایلی یافت نشد. لطفا پرسشنامه را تکمیل کنید."
        }
        isLoading = false
    }

    Box(modifier = Modifier.fillMaxSize()) {


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "بازگشت",
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF43A047)
                    )
                }
                Text(
                    text = "پروفایل کاربری",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF1B1B1B),
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { isEditing = !isEditing }
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit,
                        contentDescription = if (isEditing) "لغو" else "ویرایش",
                        modifier = Modifier.size(24.dp),
                        tint = Color(0xFF43A047)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Error/Success messages
                    errorMessage?.let { msg ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = msg,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    successMessage?.let { msg ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = msg,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // Profile Information Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF43A047).copy(alpha = 0.08f) // Glassmorphism
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "اطلاعات شخصی",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFF1B1B1B),
                                fontWeight = FontWeight.Bold
                            )

                            HorizontalDivider(color = Color(0xFF43A047).copy(alpha = 0.15f))

                            // Name
                            ProfileField(
                                label = "نام",
                                value = name,
                                onValueChange = { name = it },
                                isEditing = isEditing,
                                icon = Icons.Default.Person
                            )

                            // Phone (read-only)
                            ProfileField(
                                label = "شماره تماس",
                                value = sessionManager.getPhoneNumber() ?: "-",
                                onValueChange = {},
                                isEditing = false,
                                icon = Icons.Default.Phone
                            )
                            
                            // Country
                             ProfileField(
                                label = "کشور",
                                value = country,
                                onValueChange = { country = it },
                                isEditing = isEditing,
                                icon = Icons.Default.LocationOn
                            )

                            // Year of Birth
                            if (isEditing) {
                                Column {
                                    Text(
                                        text = "سال تولد",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF6B6B6B),
                                        fontWeight = FontWeight.Medium
                                    )
                                    OutlinedTextField(
                                        value = yearOfBirth.toString(),
                                        onValueChange = { 
                                            it.toIntOrNull()?.let { year -> yearOfBirth = year }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color(0xFF1B1B1B),
                                            unfocusedTextColor = Color(0xFF1B1B1B),
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = Color.Gray
                                        )
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "سال تولد:",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF6B6B6B),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = yearOfBirth.toString(),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            // Age (calculated, read-only)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "سن:",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF6B6B6B),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - yearOfBirth} سال",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Gender
                            if (isEditing) {
                                Column {
                                    Text(
                                        text = "جنسیت",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF6B6B6B),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("مرد", "زن", "ترجیح می‌دهم نگویم").forEach { option ->
                                            FilterChip(
                                                selected = gender == option,
                                                onClick = { gender = option },
                                                label = { Text(option) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = Color(0xFF1B1B1B),
                                                    labelColor = Color.Gray
                                                )
                                            )
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "جنسیت:",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF6B6B6B),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = gender.ifEmpty { "-" },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            // Weight
                            ProfileField(
                                label = "وزن (کیلوگرم)",
                                value = weight,
                                onValueChange = { weight = it },
                                isEditing = isEditing,
                                icon = Icons.Default.Info,
                                keyboardType = KeyboardType.Decimal
                            )

                            // Height
                            ProfileField(
                                label = "قد (سانتی‌متر)",
                                value = height,
                                onValueChange = { height = it },
                                isEditing = isEditing,
                                icon = Icons.Default.Info,
                                keyboardType = KeyboardType.Decimal
                            )
                        }
                    }

                    // Save Button (shown when editing)
                    if (isEditing) {
                        Button(
                            onClick = {
                                isSaving = true
                                errorMessage = null
                                successMessage = null
                                
                                val currentProfile = profile
                                if (currentProfile == null) {
                                    isSaving = false
                                    return@Button
                                }

                                val updatedProfile = currentProfile.copy(
                                    name = name,
                                    yearOfBirth = yearOfBirth,
                                    gender = gender,
                                    weightKg = weight.toDoubleOrNull() ?: 0.0,
                                    heightCm = height.toDoubleOrNull() ?: 0.0,
                                    country = country,
                                    updatedAt = System.currentTimeMillis()
                                )
                                
                                sessionManager.saveProfile(updatedProfile)
                                profile = updatedProfile
                                successMessage = "پروفایل با موفقیت ذخیره شد (آفلاین)"
                                isEditing = false
                                isSaving = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            enabled = !isSaving && name.isNotBlank(),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "ذخیره تغییرات",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Notification Settings Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF43A047).copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "یادآوری روزانه",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF1B1B1B),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ساعت %02d:%02d".format(notifHour, notifMinute),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            TextButton(onClick = { showTimePicker = true }) {
                                Text("تغییر", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Sign Out Button
                    OutlinedButton(
                        onClick = { showSignOutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                            containerColor = Color.Transparent
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "خروج",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "خروج از حساب کاربری",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Notification Time Picker Dialog
    if (showTimePicker) {
        @OptIn(ExperimentalMaterial3Api::class)
        val timeState = rememberTimePickerState(
            initialHour = notifHour,
            initialMinute = notifMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            title = {
                Text(
                    text = "ساعت یادآوری",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                @OptIn(ExperimentalMaterial3Api::class)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(state = timeState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    @OptIn(ExperimentalMaterial3Api::class)
                    run {
                        notifHour = timeState.hour
                        notifMinute = timeState.minute
                    }
                    sessionManager.saveNotificationTime(notifHour, notifMinute)
                    NotificationHelper.scheduleDailyReminder(context, notifHour, notifMinute)
                    showTimePicker = false
                    successMessage = "ساعت یادآوری به %02d:%02d تغییر یافت".format(notifHour, notifMinute)
                }) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("لغو") }
            }
        )
    }

    // Sign Out Confirmation Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = {
                Text(
                    text = "خروج از حساب",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "آیا مطمئن هستید که می‌خواهید از حساب کاربری خود خارج شوید؟ (اطلاعات شما در این دستگاه محفوظ می‌ماند)",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        sessionManager.logout() // Use session manager logout
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("خروج")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("لغو")
                }
            }
        )
    }
}

@Composable
fun ProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isEditing: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    if (isEditing) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF6B6B6B),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF1B1B1B),
                    unfocusedTextColor = Color(0xFF1B1B1B),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = Color.Gray
                )
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$label:",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF6B6B6B),
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = value.ifEmpty { "-" },
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
        }
    }
}
