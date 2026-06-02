package com.hadi.youfit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import com.hadi.youfit.R

data class InitialProfile(
    val name: String,
    val gender: String,
    val age: Int,
    val height: Double,
    val country: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InitialProfileScreen(
    onContinue: (InitialProfile) -> Unit,
    onBack: (() -> Unit)? = null,
    initialValues: InitialProfile? = null
) {
    var name by remember { mutableStateOf(initialValues?.name ?: "") }
    var gender by remember { mutableStateOf(initialValues?.gender ?: "") }
    var age by remember { mutableStateOf(initialValues?.age?.toString() ?: "") }
    var height by remember { mutableStateOf(initialValues?.height?.toString() ?: "") }
    var country by remember { mutableStateOf(initialValues?.country ?: "ایران") }

    val isValid = name.isNotBlank() && 
                  gender.isNotBlank() && 
                  age.toIntOrNull() != null && 
                  height.toDoubleOrNull() != null &&
                  country.isNotBlank()

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_welcome),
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                
                Text(
                    text = "به یوفیت خوش آمدید!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF1B1B1B),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "برای شروع، لطفاً اطلاعات پایه خود را وارد کنید",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF6B6B6B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Form Fields
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام", textAlign = TextAlign.Right) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right, color = Color(0xFF1B1B1B)),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1B),
                        unfocusedTextColor = Color(0xFF1B1B1B),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = Color(0xFF6B6B6B)
                    )
                )

                // Gender
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "جنسیت",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("مرد", "زن").forEach { option ->
                            FilterChip(
                                selected = gender == option,
                                onClick = { gender = option },
                                label = { Text(option) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color(0xFF1B1B1B),
                                    labelColor = Color.Gray
                                )
                            )
                        }
                    }
                }

                // Age
                OutlinedTextField(
                    value = age,
                    onValueChange = { if (it.all { char -> char.isDigit() }) age = it },
                    label = { Text("سن", textAlign = TextAlign.Right) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right, color = Color(0xFF1B1B1B)),
                    shape = RoundedCornerShape(8.dp),
                    suffix = { Text("سال", color = Color(0xFF6B6B6B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1B),
                        unfocusedTextColor = Color(0xFF1B1B1B),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = Color(0xFF6B6B6B)
                    )
                )

                // Height
                OutlinedTextField(
                    value = height,
                    onValueChange = { 
                        if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) {
                            height = it
                        }
                    },
                    label = { Text("قد", textAlign = TextAlign.Right) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right, color = Color(0xFF1B1B1B)),
                    shape = RoundedCornerShape(8.dp),
                    suffix = { Text("سانتی‌متر", color = Color(0xFF6B6B6B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF1B1B1B),
                        unfocusedTextColor = Color(0xFF1B1B1B),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = Color(0xFF6B6B6B)
                    )
                )

                // Country Dropdown
                var expanded by remember { mutableStateOf(false) }
                val countries = listOf(
                    "ایران", "افغانستان", "آذربایجان", "ترکیه", "عراق",
                    "آلمان", "انگلستان", "فرانسه", "ایتالیا", "اسپانیا",
                    "کانادا", "آمریکا", "استرالیا", "امارات", "قطر",
                    "عربستان", "کویت", "بحرین", "عمان", "سوئد",
                    "نروژ", "دانمارک", "هلند", "بلژیک", "سوئیس",
                    "اتریش", "ژاپن", "چین", "کره جنوبی", "سایر"
                )
                
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "کشور",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = country,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("انتخاب کنید", textAlign = TextAlign.Right) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Right, color = Color(0xFF1B1B1B)),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color(0xFF1B1B1B),
                                unfocusedTextColor = Color(0xFF1B1B1B),
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = Color(0xFF6B6B6B)
                            )
                        )
                        
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.fillMaxWidth().background(Color.DarkGray)
                        ) {
                            countries.forEach { countryOption ->
                                DropdownMenuItem(
                                    text = { 
                                        Text(
                                            text = countryOption,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth(),
                                            color = Color.White
                                        ) 
                                    },
                                    onClick = {
                                        country = countryOption
                                        expanded = false
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Continue Button
            Button(
                onClick = {
                    val profile = InitialProfile(
                        name = name,
                        gender = gender,
                        age = age.toInt(),
                        height = height.toDouble(),
                        country = country
                    )
                    onContinue(profile)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isValid,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "ادامه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (onBack != null) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ورود به حساب", color = Color(0xFF6B6B6B))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
