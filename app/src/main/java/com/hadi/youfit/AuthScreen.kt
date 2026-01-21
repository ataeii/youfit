package com.hadi.youfit

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onShowPrivacyPolicy: () -> Unit
) {
    // Auth method: "email" or "phone"
    var authMethod by remember { mutableStateOf("phone") }
    
    // Email auth state
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var privacyPolicyAccepted by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }
    var forgotPasswordMessage by remember { mutableStateOf<String?>(null) }
    
    // Phone auth state
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var showOtpInput by remember { mutableStateOf(false) }
    var otpTimer by remember { mutableStateOf(60) }
    var canResend by remember { mutableStateOf(false) }
    
    // Common state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val auth = FirebaseAuth.getInstance()
    val functions = FirebaseFunctions.getInstance()
    val context = LocalContext.current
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

    // Google Sign-In launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        android.util.Log.d("YouFit", "Google Sign-In result code: ${result.resultCode}")
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                android.util.Log.d("YouFit", "Google Sign-In successful: ${account.email}")
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                isLoading = true
                auth.signInWithCredential(credential)
                    .addOnCompleteListener { authTask ->
                        isLoading = false
                        if (authTask.isSuccessful) {
                            android.util.Log.d("YouFit", "Firebase auth successful")
                            onAuthSuccess()
                        } else {
                            android.util.Log.e("YouFit", "Firebase auth failed", authTask.exception)
                            errorMessage = "خطا در ورود با گوگل: ${authTask.exception?.message}"
                        }
                    }
            } catch (e: ApiException) {
                isLoading = false
                android.util.Log.e("YouFit", "Google Sign-In API exception", e)
                errorMessage = "خطا در ورود با گوگل: ${e.message}"
            }
        } else {
            android.util.Log.e("YouFit", "Google Sign-In failed or cancelled")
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

        // Auth Method Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            FilterChip(
                selected = authMethod == "email",
                onClick = { authMethod = "email" },
                label = { Text("ایمیل") },
                modifier = Modifier.padding(end = 8.dp)
            )
            FilterChip(
                selected = authMethod == "phone",
                onClick = { authMethod = "phone" },
                label = { Text("شماره همراه") },
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (authMethod == "email") {
            // Email Auth Mode Title
            Text(
                text = if (isSignUp) "ثبت‌نام" else "ورود",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Name field (only for sign-up)
            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = isSignUp && name.isBlank()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("ایمیل") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            isError = email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("رمز عبور") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            isError = password.isNotBlank() && password.length < 6
        )

        // Confirm password field (only for sign-up)
        if (isSignUp) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("تکرار رمز عبور") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                isError = confirmPassword.isNotBlank() && confirmPassword != password
            )
        }

        // Privacy Policy Acceptance (only for sign-up)
        if (isSignUp) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = privacyPolicyAccepted,
                    onCheckedChange = { privacyPolicyAccepted = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "سیاست حفظ حریم خصوصی را مطالعه کرده و می‌پذیرم",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = onShowPrivacyPolicy,
                        modifier = Modifier.padding(0.dp)
                    ) {
                        Text(
                            text = "مطالعه سیاست حفظ حریم خصوصی",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Error message
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Sign in/up button
        Button(
            onClick = {
                errorMessage = null

                // Validation
                if (email.isBlank() || password.isBlank()) {
                    errorMessage = "لطفاً تمام فیلدها را پر کنید"
                    return@Button
                }

                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    errorMessage = "ایمیل نامعتبر است"
                    return@Button
                }

                if (password.length < 6) {
                    errorMessage = "رمز عبور باید حداقل ۶ کاراکتر باشد"
                    return@Button
                }

                if (isSignUp) {
                    if (name.isBlank()) {
                        errorMessage = "لطفاً نام خود را وارد کنید"
                        return@Button
                    }
                    if (password != confirmPassword) {
                        errorMessage = "رمز عبور و تکرار آن یکسان نیستند"
                        return@Button
                    }
                    if (!privacyPolicyAccepted) {
                        errorMessage = "لطفاً سیاست حفظ حریم خصوصی را بپذیرید"
                        return@Button
                    }

                    // Sign up
                    isLoading = true
                    android.util.Log.d("YouFit", "Starting sign-up process for email: $email")
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            android.util.Log.d("YouFit", "Sign-up task completed. Success: ${task.isSuccessful}")
                            if (task.isSuccessful) {
                                android.util.Log.d("YouFit", "Sign-up successful for: $email")
                                // Update user profile with name
                                val user = auth.currentUser
                                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build()
                                user?.updateProfile(profileUpdates)
                                    ?.addOnCompleteListener { profileTask ->
                                        if (profileTask.isSuccessful) {
                                            android.util.Log.d("YouFit", "Profile updated successfully")
                                        } else {
                                            android.util.Log.e("YouFit", "Profile update failed", profileTask.exception)
                                        }
                                    }
                                onAuthSuccess()
                            } else {
                                val exception = task.exception
                                android.util.Log.e("YouFit", "Sign-up failed", exception)
                                
                                errorMessage = if (exception is com.google.firebase.auth.FirebaseAuthException) {
                                    when (exception.errorCode) {
                                        "ERROR_EMAIL_ALREADY_IN_USE" -> "این ایمیل قبلاً ثبت شده است"
                                        "ERROR_WEAK_PASSWORD" -> "رمز عبور بسیار ضعیف است"
                                        "ERROR_INVALID_EMAIL" -> "فرمت ایمیل نامعتبر است"
                                        "ERROR_OPERATION_NOT_ALLOWED" -> "ثبت‌نام با ایمیل غیرفعال است"
                                        else -> "خطا در ثبت‌نام: ${exception.message}"
                                    }
                                } else {
                                    when {
                                        exception?.message?.contains("network", ignoreCase = true) == true ->
                                            "خطا در اتصال به اینترنت. لطفاً اتصال خود را بررسی کنید."
                                        else -> "خطا در ثبت‌نام: ${exception?.message ?: "خطای نامشخص"}"
                                    }
                                }
                            }
                        }
                        .addOnFailureListener { exception ->
                            if (!isLoading) return@addOnFailureListener // Prevent double error setting if onComplete handled it
                            isLoading = false
                            android.util.Log.e("YouFit", "Sign-up failed with exception", exception)
                            if (errorMessage == null) { // Only set if not already set by onComplete
                                errorMessage = "خطا در ثبت‌نام: ${exception.message}"
                            }
                        }
                } else {
                    // Sign in
                    isLoading = true
                    android.util.Log.d("YouFit", "Starting sign-in process for email: $email")
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            android.util.Log.d("YouFit", "Sign-in task completed. Success: ${task.isSuccessful}")
                            if (task.isSuccessful) {
                                android.util.Log.d("YouFit", "Sign-in successful for: $email")
                                onAuthSuccess()
                            } else {
                                val exception = task.exception
                                android.util.Log.e("YouFit", "Sign-in failed", exception)
                                android.util.Log.e("YouFit", "Error code: ${exception?.javaClass?.simpleName}")
                                android.util.Log.e("YouFit", "Error message: ${exception?.message}")
                                
                                errorMessage = when {
                                    exception?.message?.contains("no user record", ignoreCase = true) == true ||
                                    exception?.message?.contains("wrong-password", ignoreCase = true) == true ||
                                    exception?.message?.contains("invalid-credential", ignoreCase = true) == true ||
                                    exception?.message?.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) == true ->
                                        "ایمیل یا رمز عبور اشتباه است"
                                    exception?.message?.contains("network", ignoreCase = true) == true ->
                                        "خطا در اتصال به اینترنت. لطفاً اتصال خود را بررسی کنید."
                                    else -> "خطا در ورود: ${exception?.message ?: "خطای نامشخص"}"
                                }
                            }
                        }
                        .addOnFailureListener { exception ->
                            isLoading = false
                            android.util.Log.e("YouFit", "Sign-in failed with exception", exception)
                            errorMessage = "خطا در ورود: ${exception.message}"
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
                    text = if (isSignUp) "ثبت‌نام" else "ورود",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Forgot Password Button (only show in sign-in mode)
        if (!isSignUp) {
            TextButton(
                onClick = { 
                    forgotPasswordEmail = email
                    showForgotPasswordDialog = true 
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    "فراموشی رمز عبور؟",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Divider with "or"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = "یا",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Google Sign-In button
        OutlinedButton(
            onClick = {
                android.util.Log.d("YouFit", "Google Sign-In button clicked")
                errorMessage = null
                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken("864759214678-b9q91pqo2ks7k6u7edk6cfsb87chb2bo.apps.googleusercontent.com")
                    .requestEmail()
                    .build()
                val googleSignInClient = GoogleSignIn.getClient(context, gso)
                
                // Sign out first to force account selection
                googleSignInClient.signOut().addOnCompleteListener {
                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !isLoading
        ) {
            Text(
                text = "ورود با گوگل",
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        } else {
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
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { 
                showForgotPasswordDialog = false
                forgotPasswordMessage = null
            },
            title = {
                Text(
                    text = "بازیابی رمز عبور",
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "لطفاً ایمیل خود را وارد کنید. لینک بازیابی رمز عبور برای شما ارسال خواهد شد.",
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = forgotPasswordEmail,
                        onValueChange = { forgotPasswordEmail = it },
                        label = { Text("ایمیل") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        )
                    )
                    
                    if (forgotPasswordMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = forgotPasswordMessage!!,
                            color = if (forgotPasswordMessage!!.contains("ارسال شد")) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (forgotPasswordEmail.isBlank()) {
                            forgotPasswordMessage = "لطفاً ایمیل خود را وارد کنید"
                            return@Button
                        }
                        
                        auth.sendPasswordResetEmail(forgotPasswordEmail)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    android.util.Log.d("YouFit", "Password reset email sent to: $forgotPasswordEmail")
                                    forgotPasswordMessage = "✅ لینک بازیابی به ایمیل شما ارسال شد"
                                } else {
                                    val exception = task.exception
                                    android.util.Log.e("YouFit", "Password reset failed", exception)
                                    forgotPasswordMessage = when {
                                        exception?.message?.contains("no user record", ignoreCase = true) == true ||
                                        exception?.message?.contains("USER_NOT_FOUND", ignoreCase = true) == true ->
                                            "این ایمیل ثبت نشده است"
                                        exception?.message?.contains("INVALID_EMAIL", ignoreCase = true) == true ->
                                            "فرمت ایمیل نامعتبر است"
                                        exception?.message?.contains("network", ignoreCase = true) == true ->
                                            "خطا در اتصال به اینترنت"
                                        else -> "خطا در ارسال ایمیل: ${exception?.message}"
                                    }
                                }
                            }
                    }
                ) {
                    Text("ارسال")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showForgotPasswordDialog = false
                        forgotPasswordMessage = null
                    }
                ) {
                    Text("بستن")
                }
            }
        )
    }
}
