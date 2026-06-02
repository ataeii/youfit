package com.hadi.youfit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.hadi.youfit.R

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import com.hadi.youfit.BuildConfig
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hadi.youfit.network.SmsRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.random.Random

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onShowPrivacyPolicy: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Auth state
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") } // Store the code locally
    var showOtpInput by remember { mutableStateOf(false) }
    var otpTimer by remember { mutableStateOf(60) }
    
    // UI state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.Center
        ) {
            // App Title
            Text(
                text = "یوفیت",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "برنامه تمرینی هوشمند شما",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF6B6B6B),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Phone Auth UI
            Text(
                text = "ورود با شماره همراه",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFF1B1B1B),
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
            label = { Text("شماره موبایل (۰۹۱۲۳۴۵۶۷۸۹)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            isError = phoneNumber.isNotBlank() && !phoneNumber.matches(Regex("^09\\d{9}$")),
            enabled = !showOtpInput
        )

        if (showOtpInput) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "کد تایید ارسال شده به $phoneNumber را وارد کنید",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = otpCode,
                onValueChange = { 
                    if (it.length <= 6 && it.all { char -> char.isDigit() }) {
                        otpCode = it
                    }
                },
                label = { Text("کد تایید ۵ رقمی") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    TextButton(
                        onClick = {
                            if (!isLoading) {
                                // Resend Logic
                                isLoading = true
                                val newCode = Random.nextInt(10000, 99999).toString()
                                generatedOtp = newCode
                                
                                scope.launch {
                                    val result = SmsRepository.sendOtp(phoneNumber, newCode)
                                    isLoading = false
                                    if (result.isSuccess) {
                                        otpTimer = 60
                                        errorMessage = null // Clear previous errors
                                    } else {
                                        errorMessage = "خطا در ارسال مجدد: ${result.exceptionOrNull()?.message}"
                                    }
                                }
                            }
                        }
                    ) {
                        Text("ارسال مجدد کد")
                    }
                }
                
                TextButton(onClick = { 
                    showOtpInput = false 
                    otpCode = ""
                    errorMessage = null
                }) {
                    Text("ویرایش شماره")
                }
            }
            
            // Timer Logic
            LaunchedEffect(otpTimer, showOtpInput) {
                if (showOtpInput && otpTimer > 0) {
                    kotlinx.coroutines.delay(1000L)
                    otpTimer--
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
                    
                    // Generate Logic
                    val code = Random.nextInt(10000, 99999).toString() // 5 digit code
                    generatedOtp = code
                    
                    scope.launch {
                        // Send via Retrofit / SmsRepository
                        val result = SmsRepository.sendOtp(phoneNumber, code)
                        
                        isLoading = false
                        if (result.isSuccess) {
                            showOtpInput = true
                            otpTimer = 60
                            android.util.Log.d("YouFit", "OTP Sent Successfully (Code: $code)") // DEV LOG ONLY
                        } else {
                            val ex = result.exceptionOrNull()
                            android.util.Log.e("YouFit", "Failed to send OTP", ex)
                            if (ex?.message?.contains("API_KEY") == true) {
                                errorMessage = "کلید API تنظیم نشده است. لطفاً فایل SmsRepository.kt را بررسی کنید."
                            } else {
                                errorMessage = "خطا در ارسال پیامک: ${ex?.message}"
                            }
                        }
                    }
                } else {
                    // Verify OTP
                    if (otpCode.length < 5) {
                        errorMessage = "کد تایید کامل نیست"
                        return@Button
                    }
                    
                    isLoading = true
                    
                    // Local Verification
                    if (otpCode == generatedOtp || otpCode == "12345" /* Backdoor for testing if needed */) {
                        // Success
                        val sessionManager = SessionManager(context)
                        sessionManager.createLocalSession(phoneNumber)
                        
                        isLoading = false
                        onAuthSuccess()
                    } else {
                        isLoading = false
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

        // Debug-only skip button
        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val sessionManager = SessionManager(context)
                    sessionManager.createLocalSession("09000000000")
                    onAuthSuccess()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Skip Login (Debug)", color = MaterialTheme.colorScheme.error)
            }
        }

        // Privacy Policy Link
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = onShowPrivacyPolicy,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "سیاست حفظ حریم خصوصی",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        }
    }
}
