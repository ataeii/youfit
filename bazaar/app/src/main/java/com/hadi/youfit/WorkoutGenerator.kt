package com.hadi.youfit

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

object WorkoutGenerator {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .dns(object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                return try {
                    // Use system DNS first
                    val addresses = InetAddress.getAllByName(hostname).toList()
                    // Prefer IPv4 addresses to avoid IPv6 issues in emulator
                    addresses.sortedByDescending { it is Inet4Address }
                } catch (e: Exception) {
                    // Fallback to system default DNS
                    Dns.SYSTEM.lookup(hostname)
                }
            }
        })
        .build()

    // TODO: Replace this URL with your actual Cloudflare Worker URL after deployment
    // Get this from: https://dash.cloudflare.com/workers
    // It will look like: https://youfit-proxy.YOUR-SUBDOMAIN.workers.dev
    private const val CLOUDFLARE_WORKER_URL = "https://youfitproxy.ataeii.workers.dev"

    suspend fun generateWorkout(stats: UserStats, apiKey: String): WeeklyPlan = withContext(Dispatchers.IO) {
        Log.d("YouFit", "=== generateWorkout START ===")

        val prompt = """
You are a Persian fitness trainer. Create a workout plan in Farsi/Persian language.

User Info:
- Name: ${stats.name}
- Gender: ${stats.gender}, Age: ${stats.age}, Weight: ${stats.weightKg}kg, Height: ${stats.heightCm}cm
- Goal: ${stats.primaryGoal}
- Experience: ${stats.experience}
- Equipment: ${stats.equipment.joinToString(", ")}
- Location: ${stats.location}
- Injuries: ${stats.injuries}
- Focus Areas: ${stats.focusAreas.joinToString(", ")}
- Days per week: ${stats.daysPerWeek}
- Session duration: ${stats.sessionDuration}

CRITICAL: Return ONLY valid JSON. NO explanations, NO greetings, NO extra text.
CRITICAL: Use Aparat.com for video links whenever possible (e.g., https://www.aparat.com/search/training_name) to ensure accessibility in Iran.
Return exactly this structure with 1 week, 1 day, 5 exercises in Persian:

{"name":"برنامه تمرینی","description":"توضیحات برنامه","targetAudience":"مخاطب هدف","weeks":[{"weekNumber":1,"days":[{"dayNumber":1,"dayName":"روز ۱","workouts":[{"name":"نام حرکت","nameEn":"Exercise Name","description":"توضیح حرکت","videoUrl":"","sets":3,"reps":"10","restSeconds":60,"commonMistakes":["اشتباه ۱"],"injuryWarnings":["هشدار ۱"]}]}]}]}
        """.trimIndent()

        try {
            Log.d("YouFit", "Building request body...")
            val requestBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("topK", 40)
                    put("topP", 0.95)
                    put("maxOutputTokens", 16384)
                })
            }

            // Using Cloudflare Worker proxy instead of direct Gemini API
            // This works for Iranian users and keeps API key secure
            val url = CLOUDFLARE_WORKER_URL
            Log.d("YouFit", "Request URL: $url")

            val request = Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            Log.d("YouFit", "Executing API request...")
            val response = client.newCall(request).execute()
            Log.d("YouFit", "API response code: ${response.code}")

            val responseBody = response.body?.string() ?: "{}"
            Log.d("YouFit", "Response body length: ${responseBody.length}")

            if (!response.isSuccessful) {
                Log.e("YouFit", "API request failed: ${response.code}")
                Log.e("YouFit", "Response body: $responseBody")
                return@withContext createErrorPlan("API request failed: ${response.code}")
            }

            Log.d("YouFit", "Parsing JSON response...")
            Log.d("YouFit", "Full response body: $responseBody")
            val jsonResponse = JSONObject(responseBody)

            // Check if response has candidates
            if (!jsonResponse.has("candidates")) {
                Log.e("YouFit", "No candidates in response")
                return@withContext createErrorPlan("API returned no candidates")
            }

            val candidates = jsonResponse.getJSONArray("candidates")
            if (candidates.length() == 0) {
                Log.e("YouFit", "Empty candidates array")
                return@withContext createErrorPlan("API returned empty candidates")
            }

            val candidate = candidates.getJSONObject(0)

            // Check if blocked by safety filters
            if (candidate.has("finishReason") && candidate.getString("finishReason") != "STOP") {
                val finishReason = candidate.getString("finishReason")
                Log.e("YouFit", "Content blocked. Finish reason: $finishReason")
                return@withContext createErrorPlan("Content blocked: $finishReason")
            }

            val content = candidate.getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            Log.d("YouFit", "Extracted content: ${content.take(200)}...")
            val jsonString = content.replace("```json", "").replace("```", "").trim()
            Log.d("YouFit", "Parsing workout JSON...")
            val result = parseWeeklyPlan(jsonString)
            Log.d("YouFit", "=== generateWorkout SUCCESS ===")
            return@withContext result
        } catch (e: Exception) {
            Log.e("YouFit", "=== generateWorkout EXCEPTION ===", e)
            Log.e("YouFit", "Exception message: ${e.message}")
            Log.e("YouFit", "Exception type: ${e.javaClass.simpleName}")
            e.printStackTrace()
            return@withContext createErrorPlan("Could not generate workout: ${e.message}")
        }
    }

    private fun createErrorPlan(message: String): WeeklyPlan {
        return WeeklyPlan(
            name = "خطا",
            description = message,
            targetAudience = "",
            weeks = emptyList()
        )
    }

    private fun parseWeeklyPlan(jsonString: String): WeeklyPlan {
        val json = JSONObject(jsonString)
        val weeksJson = json.getJSONArray("weeks")
        val weeks = mutableListOf<Week>()

        for (i in 0 until weeksJson.length()) {
            val weekJson = weeksJson.getJSONObject(i)
            val daysJson = weekJson.getJSONArray("days")
            val days = mutableListOf<Day>()

            for (j in 0 until daysJson.length()) {
                val dayJson = daysJson.getJSONObject(j)
                val workoutsJson = dayJson.getJSONArray("workouts")
                val workouts = mutableListOf<Exercise>()

                for (k in 0 until workoutsJson.length()) {
                    val workoutJson = workoutsJson.getJSONObject(k)
                    workouts.add(
                        Exercise(
                            name = workoutJson.optString("name"),
                            nameEn = workoutJson.optString("nameEn"),
                            description = workoutJson.optString("description"),
                            videoUrl = workoutJson.optString("videoUrl"),
                            sets = workoutJson.optInt("sets"),
                            reps = workoutJson.optString("reps"),
                            restSeconds = workoutJson.optInt("restSeconds"),
                            commonMistakes = jsonArrayToList(workoutJson.optJSONArray("commonMistakes")),
                            injuryWarnings = jsonArrayToList(workoutJson.optJSONArray("injuryWarnings"))
                        )
                    )
                }

                days.add(
                    Day(
                        dayNumber = dayJson.optInt("dayNumber"),
                        dayName = dayJson.optString("dayName"),
                        workouts = workouts
                    )
                )
            }

            weeks.add(
                Week(
                    weekNumber = weekJson.optInt("weekNumber"),
                    days = days
                )
            )
        }

        return WeeklyPlan(
            name = json.optString("name"),
            description = json.optString("description"),
            targetAudience = json.optString("targetAudience"),
            weeks = weeks
        )
    }

    private fun jsonArrayToList(jsonArray: JSONArray?): List<String> {
        val list = mutableListOf<String>()
        if (jsonArray != null) {
            for (i in 0 until jsonArray.length()) {
                list.add(jsonArray.getString(i))
            }
        }
        return list
    }
}
