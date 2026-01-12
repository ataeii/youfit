package com.hadi.youfit.network

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class SmsRepository {

    private val client = OkHttpClient()
    private val apiKey = "souicJlCd8GwqHcUSdgVWQ34OGCtdy8XrIOwFpePEJ3JV1dn" // TODO: Move to secure storage if possible
    private val templateId = 164284

    suspend fun sendOtp(phoneNumber: String, code: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.sms.ir/v1/send/verify"
                
                val parameters = JSONArray().apply {
                    put(JSONObject().apply {
                        put("name", "Code")
                        put("value", code)
                    })
                }

                val jsonBody = JSONObject().apply {
                    put("mobile", phoneNumber)
                    put("templateId", templateId)
                    put("parameters", parameters)
                }

                val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

                val request = Request.Builder()
                    .url(url)
                    .addHeader("X-API-KEY", apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                
                if (response.isSuccessful) {
                    Log.d("SmsRepository", "SMS sent successfully to $phoneNumber")
                    response.close()
                    true
                } else {
                    val errorBody = response.body?.string()
                    Log.e("SmsRepository", "Failed to send SMS: Code ${response.code}, Body: $errorBody")
                    response.close()
                    false
                }
            } catch (e: Exception) {
                Log.e("SmsRepository", "Error sending SMS", e)
                false
            }
        }
    }
}
