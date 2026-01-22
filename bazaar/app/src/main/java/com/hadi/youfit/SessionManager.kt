package com.hadi.youfit

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("YouFitSession", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_YEAR_OF_BIRTH = "year_of_birth"
        private const val KEY_GENDER = "gender"
        private const val KEY_WEIGHT = "weight"
        private const val KEY_HEIGHT = "height"
        private const val KEY_COUNTRY = "country"
        private const val KEY_CREATED_AT = "created_at"
        private const val KEY_UPDATED_AT = "updated_at"
        private const val KEY_PHONE_NUMBER = "phone_number"
        private const val KEY_WORKOUT_PLAN = "workout_plan_json"
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit().apply {
            putString(KEY_USER_ID, profile.userId)
            putString(KEY_NAME, profile.name)
            putString(KEY_EMAIL, profile.email)
            putInt(KEY_YEAR_OF_BIRTH, profile.yearOfBirth)
            putString(KEY_GENDER, profile.gender)
            putFloat(KEY_WEIGHT, profile.weightKg.toFloat())
            putFloat(KEY_HEIGHT, profile.heightCm.toFloat())
            putString(KEY_COUNTRY, profile.country)
            putLong(KEY_CREATED_AT, profile.createdAt)
            putLong(KEY_UPDATED_AT, profile.updatedAt)
            apply()
        }
        
        // Also ensure phone number is saved if available from Auth
        val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        if (currentUser?.phoneNumber != null) {
            prefs.edit().putString(KEY_PHONE_NUMBER, currentUser.phoneNumber).apply()
        }
    }

    fun getProfile(): UserProfile? {
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        
        return UserProfile(
            userId = userId,
            name = prefs.getString(KEY_NAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            yearOfBirth = prefs.getInt(KEY_YEAR_OF_BIRTH, 2000),
            gender = prefs.getString(KEY_GENDER, "") ?: "",
            weightKg = prefs.getFloat(KEY_WEIGHT, 0f).toDouble(),
            heightCm = prefs.getFloat(KEY_HEIGHT, 0f).toDouble(),
            country = prefs.getString(KEY_COUNTRY, "") ?: "",
            createdAt = prefs.getLong(KEY_CREATED_AT, 0),
            updatedAt = prefs.getLong(KEY_UPDATED_AT, 0)
        )
    }

    fun getPhoneNumber(): String? {
        // Try getting from Firebase first, then local storage
        return com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.phoneNumber 
            ?: prefs.getString(KEY_PHONE_NUMBER, null)
    }
    
    // --- Workout Plan Persistence (Manual JSON) ---


    fun saveWorkoutPlan(plan: WeeklyPlan) {
        try {
            val json = weeklyPlanToJson(plan)
            prefs.edit().putString(KEY_WORKOUT_PLAN, json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getWorkoutPlan(): WeeklyPlan? {
        val json = prefs.getString(KEY_WORKOUT_PLAN, null) ?: return null
        return try {
            jsonToWeeklyPlan(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Manual JSON serialization helper
    private fun weeklyPlanToJson(plan: WeeklyPlan): String {
        val json = org.json.JSONObject()
        json.put("name", plan.name)
        json.put("description", plan.description)
        json.put("targetAudience", plan.targetAudience)
        
        val weeksArray = org.json.JSONArray()
        plan.weeks.forEach { week ->
            val weekJson = org.json.JSONObject()
            weekJson.put("weekNumber", week.weekNumber)
            
            val daysArray = org.json.JSONArray()
            week.days.forEach { day ->
                val dayJson = org.json.JSONObject()
                dayJson.put("dayNumber", day.dayNumber)
                dayJson.put("dayName", day.dayName)
                
                val workoutsArray = org.json.JSONArray()
                day.workouts.forEach { exercise ->
                    val exJson = org.json.JSONObject()
                    exJson.put("name", exercise.name)
                    exJson.put("nameEn", exercise.nameEn)
                    exJson.put("description", exercise.description)
                    exJson.put("videoUrl", exercise.videoUrl)
                    exJson.put("sets", exercise.sets)
                    exJson.put("reps", exercise.reps)
                    exJson.put("restSeconds", exercise.restSeconds)
                    
                    val commonMistakesArray = org.json.JSONArray()
                    exercise.commonMistakes.forEach { commonMistakesArray.put(it) }
                    exJson.put("commonMistakes", commonMistakesArray)
                    
                    val injuryWarningsArray = org.json.JSONArray()
                    exercise.injuryWarnings.forEach { injuryWarningsArray.put(it) }
                    exJson.put("injuryWarnings", injuryWarningsArray)
                    
                    workoutsArray.put(exJson)
                }
                dayJson.put("workouts", workoutsArray)
                daysArray.put(dayJson)
            }
            weekJson.put("days", daysArray)
            weeksArray.put(weekJson)
        }
        json.put("weeks", weeksArray)
        return json.toString()
    }

    // Manual JSON deserialization helper
    private fun jsonToWeeklyPlan(jsonStr: String): WeeklyPlan {
        val json = org.json.JSONObject(jsonStr)
        val name = json.optString("name")
        val description = json.optString("description")
        val targetAudience = json.optString("targetAudience")
        
        val weeks = ArrayList<Week>()
        val weeksArray = json.optJSONArray("weeks")
        if (weeksArray != null) {
            for (i in 0 until weeksArray.length()) {
                val weekJson = weeksArray.getJSONObject(i)
                val weekNumber = weekJson.optInt("weekNumber")
                
                val days = ArrayList<Day>()
                val daysArray = weekJson.optJSONArray("days")
                if (daysArray != null) {
                    for (j in 0 until daysArray.length()) {
                        val dayJson = daysArray.getJSONObject(j)
                        val dayNumber = dayJson.optInt("dayNumber")
                        val dayName = dayJson.optString("dayName")
                        
                        val workouts = ArrayList<Exercise>()
                        val workoutsArray = dayJson.optJSONArray("workouts")
                        if (workoutsArray != null) {
                            for (k in 0 until workoutsArray.length()) {
                                val exJson = workoutsArray.getJSONObject(k)
                                val commonMistakes = ArrayList<String>()
                                val cmArray = exJson.optJSONArray("commonMistakes")
                                if (cmArray != null) {
                                    for (l in 0 until cmArray.length()) commonMistakes.add(cmArray.getString(l))
                                }
                                
                                val injuryWarnings = ArrayList<String>()
                                val iwArray = exJson.optJSONArray("injuryWarnings")
                                if (iwArray != null) {
                                    for (l in 0 until iwArray.length()) injuryWarnings.add(iwArray.getString(l))
                                }

                                workouts.add(Exercise(
                                    name = exJson.optString("name"),
                                    nameEn = exJson.optString("nameEn"),
                                    description = exJson.optString("description"),
                                    videoUrl = exJson.optString("videoUrl"),
                                    sets = exJson.optInt("sets"),
                                    reps = exJson.optString("reps"),
                                    restSeconds = exJson.optInt("restSeconds"),
                                    commonMistakes = commonMistakes,
                                    injuryWarnings = injuryWarnings
                                ))
                            }
                        }
                        days.add(Day(dayNumber, dayName, workouts))
                    }
                }
                weeks.add(Week(weekNumber, days))
            }
        }
        
        return WeeklyPlan(name, description, targetAudience, weeks)
    }

    fun logout() {
        prefs.edit().clear().apply()
        com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
    }
}
