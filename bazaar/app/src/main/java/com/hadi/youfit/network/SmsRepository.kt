package com.hadi.youfit.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

object SmsRepository {
    // TODO: USER MUST REPLACE THESE WITH REAL VALUES
    private const val API_KEY = "souicJlCd8GwqHcUSdgVWQ34OGCtdy8XrIOwFpePEJ3JV1dn" 
    private const val TEMPLATE_ID = 164284 // Replace with your actual Template ID from sms.ir

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("X-API-KEY", API_KEY)
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }
        .build()

    private val api: SmsIrApi = Retrofit.Builder()
        .baseUrl("https://api.sms.ir/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(SmsIrApi::class.java)

    suspend fun sendOtp(phoneNumber: String, code: String): Result<String> {
        return try {
            if (API_KEY.startsWith("REPLACE")) {
                return Result.failure(Exception("Please Access Code -> SmsRepository.kt and set your API_KEY"))
            }

            Log.d("SmsRepository", "Sending OTP $code to $phoneNumber")
            
            val params = listOf(
                VerifyParameter(name = "Code", value = code) // "Code" is the default variable for many templates
            )
            
            val request = VerifyRequest(
                mobile = phoneNumber,
                templateId = TEMPLATE_ID,
                parameters = params
            )

            val response = api.sendVerifyCode(request)
            
            if (response.isSuccessful && response.body()?.status == 1) {
                Result.success("SMS Sent Successfully")
            } else {
                val errorMsg = response.errorBody()?.string() ?: response.message()
                Log.e("SmsRepository", "Failed: ${response.code()} - $errorMsg")
                // Pass the actual server error message to the UI
                Result.failure(Exception("Error sending SMS ${response.code()}: $errorMsg"))
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Network Error", e)
            Result.failure(e)
        }
    }
}
