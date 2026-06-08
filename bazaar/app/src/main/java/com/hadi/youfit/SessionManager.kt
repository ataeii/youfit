package com.hadi.youfit

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("YouFitSession", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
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
        private const val KEY_METRICS_LIST = "metrics_list_json"
        
        // Questionnaire choices
        private const val KEY_USER_STATS = "user_stats_json"

        // Notification time
        private const val KEY_NOTIFICATION_HOUR = "notification_hour"
        private const val KEY_NOTIFICATION_MINUTE = "notification_minute"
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

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun createLocalSession(phoneNumber: String) {
        val userId = prefs.getString(KEY_USER_ID, null) ?: java.util.UUID.randomUUID().toString()
        val currentTime = System.currentTimeMillis()
        
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_ID, userId)
            putString(KEY_PHONE_NUMBER, phoneNumber)
            if (!prefs.contains(KEY_CREATED_AT)) {
                putLong(KEY_CREATED_AT, currentTime)
            }
            putLong(KEY_UPDATED_AT, currentTime)
            apply()
        }
    }

    fun getPhoneNumber(): String? {
        return prefs.getString(KEY_PHONE_NUMBER, null)
    }
    
    // --- User Stats (Questionnaire Choices) ---
    
    fun saveUserStats(stats: UserStats) {
        try {
            val json = userStatsToJson(stats)
            prefs.edit().putString(KEY_USER_STATS, json).apply()
        } catch (e: Exception) {
            Log.e("SessionManager", "Error saving user stats", e)
        }
    }
    
    fun getUserStats(): UserStats? {
        val json = prefs.getString(KEY_USER_STATS, null) ?: return null
        return try {
            jsonToUserStats(json)
        } catch (e: Exception) {
            Log.e("SessionManager", "Error loading user stats", e)
            null
        }
    }

    private fun userStatsToJson(stats: UserStats): String {
        val json = org.json.JSONObject()
        json.put("name", stats.name)
        json.put("gender", stats.gender)
        json.put("age", stats.age)
        json.put("height", stats.heightCm)
        json.put("weight", stats.weightKg)
        json.put("primaryGoal", stats.primaryGoal)
        json.put("daysPerWeek", stats.daysPerWeek)
        json.put("sessionDuration", stats.sessionDuration)
        json.put("experience", stats.experience)
        json.put("trainingDuration", stats.trainingDuration)
        
        val equipmentArray = org.json.JSONArray()
        stats.equipment.forEach { equipmentArray.put(it) }
        json.put("equipment", equipmentArray)
        
        json.put("location", stats.location)
        json.put("injuries", stats.injuries)
        
        val focusAreasArray = org.json.JSONArray()
        stats.focusAreas.forEach { focusAreasArray.put(it) }
        json.put("focusAreas", focusAreasArray)
        
        json.put("timeOfDay", stats.timeOfDay)
        json.put("sleepHours", stats.sleepHours)
        json.put("exercisePreference", stats.exercisePreference)
        json.put("additionalInfo", stats.additionalInfo)
        json.put("country", stats.country)
        return json.toString()
    }

    private fun jsonToUserStats(jsonStr: String): UserStats {
        val json = org.json.JSONObject(jsonStr)
        
        val equipment = mutableListOf<String>()
        val equipmentArray = json.optJSONArray("equipment")
        if (equipmentArray != null) {
            for (i in 0 until equipmentArray.length()) {
                equipment.add(equipmentArray.getString(i))
            }
        }
        
        val focusAreas = mutableListOf<String>()
        val focusAreasArray = json.optJSONArray("focusAreas")
        if (focusAreasArray != null) {
            for (i in 0 until focusAreasArray.length()) {
                focusAreas.add(focusAreasArray.getString(i))
            }
        }

        return UserStats(
            name = json.optString("name"),
            gender = json.optString("gender"),
            age = json.optInt("age"),
            heightCm = json.optDouble("height"),
            weightKg = json.optDouble("weight"),
            primaryGoal = json.optString("primaryGoal"),
            daysPerWeek = json.optInt("daysPerWeek"),
            sessionDuration = json.optString("sessionDuration"),
            experience = json.optString("experience"),
            trainingDuration = json.optString("trainingDuration"),
            equipment = equipment,
            location = json.optString("location"),
            injuries = json.optString("injuries"),
            focusAreas = focusAreas,
            timeOfDay = json.optString("timeOfDay"),
            sleepHours = json.optString("sleepHours"),
            exercisePreference = json.optString("exercisePreference"),
            additionalInfo = json.optString("additionalInfo"),
            country = json.optString("country")
        )
    }

    // --- Workout Plan Persistence ---

    fun saveWorkoutPlan(plan: WeeklyPlan) {
        try {
            val json = weeklyPlanToJson(plan)
            prefs.edit().putString(KEY_WORKOUT_PLAN, json).apply()
        } catch (e: Exception) {
            Log.e("SessionManager", "Error saving plan", e)
        }
    }

    fun getWorkoutPlan(): WeeklyPlan? {
        val json = prefs.getString(KEY_WORKOUT_PLAN, null) ?: return null
        return try {
            jsonToWeeklyPlan(json)
        } catch (e: Exception) {
            Log.e("SessionManager", "Error loading plan", e)
            null
        }
    }

    // --- Body Metrics Persistence (Local Only) ---

    fun saveBodyMetric(metric: BodyMetric) {
        val metrics = getBodyMetrics().toMutableList()
        // If it's a new metric, generate ID
        val metricToSave = if (metric.id.isEmpty()) metric.copy(id = java.util.UUID.randomUUID().toString()) else metric
        
        // Replace if exists, else add
        val index = metrics.indexOfFirst { it.id == metricToSave.id }
        if (index != -1) {
            metrics[index] = metricToSave
        } else {
            metrics.add(0, metricToSave) // Add to top
        }
        
        saveMetricsList(metrics)
    }

    fun getBodyMetrics(): List<BodyMetric> {
        val json = prefs.getString(KEY_METRICS_LIST, null) ?: return emptyList()
        return try {
            val array = org.json.JSONArray(json)
            val list = mutableListOf<BodyMetric>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(BodyMetric(
                    id = obj.optString("id"),
                    date = obj.optLong("date"),
                    weight = if (obj.has("weight")) obj.getDouble("weight") else null,
                    bodyFatPercentage = if (obj.has("fat")) obj.getDouble("fat") else null,
                    muscleMass = if (obj.has("muscle")) obj.getDouble("muscle") else null,
                    waterPercentage = if (obj.has("water")) obj.getDouble("water") else null,
                    visceralFat = if (obj.has("visceral")) obj.getDouble("visceral") else null,
                    boneMass = if (obj.has("bone")) obj.getDouble("bone") else null
                ))
            }
            list.sortedByDescending { it.date }
        } catch (e: Exception) {
            Log.e("SessionManager", "Error loading metrics", e)
            emptyList()
        }
    }

    fun deleteBodyMetric(metricId: String) {
        val metrics = getBodyMetrics().filter { it.id != metricId }
        saveMetricsList(metrics)
    }

    private fun saveMetricsList(list: List<BodyMetric>) {
        try {
            val array = org.json.JSONArray()
            list.forEach { metric ->
                val obj = org.json.JSONObject()
                obj.put("id", metric.id)
                obj.put("date", metric.date)
                metric.weight?.let { obj.put("weight", it) }
                metric.bodyFatPercentage?.let { obj.put("fat", it) }
                metric.muscleMass?.let { obj.put("muscle", it) }
                metric.waterPercentage?.let { obj.put("water", it) }
                metric.visceralFat?.let { obj.put("visceral", it) }
                metric.boneMass?.let { obj.put("bone", it) }
                array.put(obj)
            }
            prefs.edit().putString(KEY_METRICS_LIST, array.toString()).apply()
        } catch (e: Exception) {
            Log.e("SessionManager", "Error saving metrics list", e)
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

    fun saveNotificationTime(hour: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_NOTIFICATION_HOUR, hour)
            .putInt(KEY_NOTIFICATION_MINUTE, minute)
            .apply()
    }

    fun getNotificationHour(): Int = prefs.getInt(KEY_NOTIFICATION_HOUR, 8)
    fun getNotificationMinute(): Int = prefs.getInt(KEY_NOTIFICATION_MINUTE, 0)

    fun logout() {
        prefs.edit().putBoolean(KEY_IS_LOGGED_IN, false).apply()
    }

    // --- Completion State Persistence ---

    fun setExerciseCompleted(weekIndex: Int, dayIndex: Int, exerciseIndex: Int, completed: Boolean) {
        prefs.edit().putBoolean("ex_comp_${weekIndex}_${dayIndex}_${exerciseIndex}", completed).apply()
    }

    fun isExerciseCompleted(weekIndex: Int, dayIndex: Int, exerciseIndex: Int): Boolean {
        return prefs.getBoolean("ex_comp_${weekIndex}_${dayIndex}_${exerciseIndex}", false)
    }

    fun setDayCompleted(weekIndex: Int, dayIndex: Int, completed: Boolean) {
        prefs.edit().putBoolean("day_comp_${weekIndex}_${dayIndex}", completed).apply()
    }

    fun isDayCompleted(weekIndex: Int, dayIndex: Int): Boolean {
        return prefs.getBoolean("day_comp_${weekIndex}_${dayIndex}", false)
    }
}
