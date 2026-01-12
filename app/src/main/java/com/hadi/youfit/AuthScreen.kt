package com.hadi.youfit

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.hadi.youfit.network.SmsRepository
import kotlinx.coroutines.launch
import java.util.Random

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onShowPrivacyPolicy: () -> Unit
) {
    // Phone auth state
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var showOtpInput by remember { mutableStateOf(false) }
    var otpTimer by remember { mutableStateOf(60) }
    
    // Local OTP logic
    var generatedOtp by remember { mutableStateOf("") }

    // Common state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val smsRepository = remember { SmsRepository() }
    val scope = rememberCoroutineScope()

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
                .background(Color.Black.copy(alpha = 0.6f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Title
            Text(
                text = "یوفیت",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "برنامه تمرینی هوشمند شما",
                style = MaterialTheme.typography.titleMedium,
                color = Color.LightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Phone Auth UI
            Text(
                text = "ورود با شماره همراه",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Phone Number Field
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { 
                    if (it.length <= 11 && it.all { char -> char.isDigit() }) {
                        phoneNumber = it 
                    }
                },
                label = { Text("شماره موبایل (۰۹۱۲۳۴۵۶۷۸۹)", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = phoneNumber.isNotBlank() && !phoneNumber.matches(Regex("^09\\d{9}$")),
                enabled = !showOtpInput,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Gray,
                    unfocusedLabelColor = Color.LightGray
                )
            )

            if (showOtpInput) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "کد تایید ۶ رقمی را وارد کنید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { 
                        if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                            otpCode = it
                        }
                    },
                    label = { Text("کد تایید", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray,
                        unfocusedLabelColor = Color.LightGray
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Timer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (otpTimer > 0) {
                        Text(
                            text = "ارسال مجدد تا $otpTimer ثانیه دیگر",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    } else {
                        TextButton(
                            onClick = {
                                // Resend Logic
                                if (phoneNumber.matches(Regex("^09\\d{9}$"))) {
                                    isLoading = true
                                    val newOtp = String.format("%06d", Random().nextInt(999999))
                                    generatedOtp = newOtp
                                    scope.launch {
                                        val success = smsRepository.sendOtp(phoneNumber, newOtp)
                                        isLoading = false
                                        if (success) {
                                            otpTimer = 60
                                            Toast.makeText(context, "کد جدید ارسال شد", Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMessage = "خطا در ارسال پیامک. لطفاً اتصال اینترنت خود را چک کنید."
                                        }
                                    }
                                }
                            }
                        ) {
                            Text("ارسال مجدد کد", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    
                    TextButton(onClick = { 
                        showOtpInput = false 
                        otpCode = ""
                        errorMessage = null
                        isLoading = false
                    }) {
                        Text("ویرایش شماره", color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            // Error Message
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Action Button
            Button(
                onClick = {
                    errorMessage = null
                    if (!showOtpInput) {
                        // Send OTP
                        if (!phoneNumber.matches(Regex("^09\\d{9}$"))) {
                            errorMessage = "شماره موبایل نامعتبر است"
                            return@Button
                        }
                        
                        isLoading = true
                        
                        // Generate 6 digit OTP
                        val newOtp = String.format("%06d", Random().nextInt(999999))
                        generatedOtp = newOtp
                        
                        scope.launch {
                            val success = smsRepository.sendOtp(phoneNumber, newOtp)
                            isLoading = false
                            if (success) {
                                showOtpInput = true
                                otpTimer = 60
                            } else {
                                errorMessage = "خطا در ارسال پیامک. لطفا اتصال اینترنت را بررسی کنید."
                            }
                        }
                    } else {
                        // Verify OTP
                        if (otpCode.length != 6) {
                            errorMessage = "کد تایید باید ۶ رقم باشد"
                            return@Button
                        }

                        if (otpCode == generatedOtp) {
                            sessionManager.saveLogin(phoneNumber)
                            onAuthSuccess()
                        } else {
                            errorMessage = "کد وارد شده صحیح نیست"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (showOtpInput) "تایید و ورود" else "ارسال کد تایید",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
