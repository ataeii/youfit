package com.hadi.youfit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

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
    
    // Common state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val auth = FirebaseAuth.getInstance()
    val functions = FirebaseFunctions.getInstance()
    val scope = rememberCoroutineScope()

    // Log Firebase initialization status
    LaunchedEffect(Unit) {
        try {
            val firebaseApp = com.google.firebase.FirebaseApp.getInstance()
            android.util.Log.d("YouFit", "Firebase initialized: ${firebaseApp.name}")
            android.util.Log.d("YouFit", "Firebase Auth instance: ${auth != null}")
            android.util.Log.d("YouFit", "Current user: ${auth.currentUser?.email ?: "none"}")
        } catch (e: Exception) {
            android.util.Log.e("YouFit", "Firebase initialization check failed", e)
            errorMessage = "خطا در راه‌اندازی Firebase. لطفاً برنامه را مجدداً باز کنید."
        }
    }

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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Phone Auth UI
        Text(
            text = "ورود با شماره همراه",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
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
                text = "کد تایید ۶ رقمی را وارد کنید",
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
                label = { Text("کد تایید") },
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
                            otpTimer = 60
                            // Resend Logic
                            isLoading = true
                            val data = hashMapOf("phoneNumber" to phoneNumber)
                            functions
                                .getHttpsCallable("sendOtp")
                                .call(data)
                                .addOnSuccessListener {
                                    isLoading = false
                                    // Timer starts automatically via LaunchedEffect
                                }
                                .addOnFailureListener { e ->
                                    isLoading = false
                                    errorMessage = "خطا در ارسال مجدد: ${e.message}"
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
                    
                    // Use coroutine for timeout handling
                    scope.launch {
                        try {
                            val data = hashMapOf("phoneNumber" to phoneNumber)
                            
                            // dedicated timeout of 15 seconds
                            withTimeout(15_000L) {
                                val result = functions
                                    .getHttpsCallable("sendOtp")
                                    .call(data)
                                    .await()
                                    
                                // Success
                                isLoading = false
                                showOtpInput = true
                                otpTimer = 60
                                android.util.Log.d("YouFit", "OTP Sent: ${result.getData()}")
                            }
                        } catch (e: Exception) {
                            isLoading = false
                            android.util.Log.e("YouFit", "Error sending OTP", e)
                            if (e is kotlinx.coroutines.TimeoutCancellationException) {
                                errorMessage = "خطا در اتصال: زمان انتظار تمام شد. لطفاً اینترنت یا VPN را چک کنید."
                            } else {
                                errorMessage = "خطا در ارسال کد: ${e.message}"
                            }
                        }
                    }
                } else {
                    // Verify OTP
                    if (otpCode.length != 6) {
                        errorMessage = "کد تایید باید ۶ رقم باشد"
                        return@Button
                    }
                    
                    isLoading = true
                    val data = hashMapOf(
                        "phoneNumber" to phoneNumber,
                        "code" to otpCode
                    )
                    
                    functions
                        .getHttpsCallable("verifyOtp")
                        .call(data)
                        .addOnSuccessListener { result ->
                            val resultData = result.getData() as? Map<*, *>
                            val token = resultData?.get("token") as? String
                            
                            if (token != null) {
                                auth.signInWithCustomToken(token)
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            android.util.Log.d("YouFit", "Phone auth successful")
                                            onAuthSuccess()
                                        } else {
                                            errorMessage = "خطا در ورود: ${task.exception?.message}"
                                        }
                                    }
                            } else {
                                isLoading = false
                                errorMessage = "خطا در دریافت توکن ورود"
                            }
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            android.util.Log.e("YouFit", "Error verifying OTP", e)
                            errorMessage = "خطا در تایید کد: ${e.message} (${e.javaClass.simpleName})"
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

        // Privacy Policy Link for Phone Auth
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

