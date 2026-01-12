package com.hadi.youfit

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("youfit_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PHONE_NUMBER = "phone_number"
        private const val KEY_USER_PROFILE = "user_profile"
        private const val KEY_WORKOUT_PLAN = "workout_plan"
    }

    fun saveLogin(phoneNumber: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_PHONE_NUMBER, phoneNumber)
            apply()
        }
    }

    private fun getPrefixedKey(key: String): String {
        val phoneNumber = getPhoneNumber() ?: "anonymous"
        return "${phoneNumber}_$key"
    }

    fun saveProfile(profile: UserProfile) {
        val json = org.json.JSONObject().apply {
            put("userId", profile.userId)
            put("name", profile.name)
            put("email", profile.email)
            put("yearOfBirth", profile.yearOfBirth)
            put("gender", profile.gender)
            put("weightKg", profile.weightKg)
            put("heightCm", profile.heightCm)
            put("country", profile.country)
            put("createdAt", profile.createdAt)
            put("lastWorkoutGenerated", profile.lastWorkoutGenerated)
            
            // Questionnaire Fields
            put("primaryGoal", profile.primaryGoal)
            put("daysPerWeek", profile.daysPerWeek)
            put("sessionDuration", profile.sessionDuration)
            put("experience", profile.experience)
            put("trainingDuration", profile.trainingDuration)
            put("location", profile.location)
            put("injuries", profile.injuries)
            put("timeOfDay", profile.timeOfDay)
            put("sleepHours", profile.sleepHours)
            put("exercisePreference", profile.exercisePreference)
            put("additionalInfo", profile.additionalInfo)
            
            put("equipment", org.json.JSONArray().apply {
                profile.equipment.forEach { put(it) }
            })
            put("focusAreas", org.json.JSONArray().apply {
                profile.focusAreas.forEach { put(it) }
            })
        }
        prefs.edit().putString(getPrefixedKey(KEY_USER_PROFILE), json.toString()).apply()
    }

    fun getProfile(): UserProfile? {
        val jsonString = prefs.getString(getPrefixedKey(KEY_USER_PROFILE), null) ?: return null
        return try {
            val json = org.json.JSONObject(jsonString)
            
            val equipmentList = mutableListOf<String>()
            val equipJson = json.optJSONArray("equipment")
            if (equipJson != null) {
                for (i in 0 until equipJson.length()) equipmentList.add(equipJson.getString(i))
            }

            val focusList = mutableListOf<String>()
            val focusJson = json.optJSONArray("focusAreas")
            if (focusJson != null) {
                for (i in 0 until focusJson.length()) focusList.add(focusJson.getString(i))
            }

            UserProfile(
                userId = json.optString("userId"),
                name = json.optString("name"),
                email = json.optString("email"),
                yearOfBirth = json.optInt("yearOfBirth"),
                gender = json.optString("gender"),
                weightKg = json.optDouble("weightKg"),
                heightCm = json.optDouble("heightCm"),
                country = json.optString("country"),
                createdAt = json.optLong("createdAt"),
                lastWorkoutGenerated = json.optLong("lastWorkoutGenerated"),
                
                primaryGoal = json.optString("primaryGoal"),
                daysPerWeek = json.optInt("daysPerWeek", 3),
                sessionDuration = json.optString("sessionDuration"),
                experience = json.optString("experience"),
                trainingDuration = json.optString("trainingDuration"),
                location = json.optString("location"),
                injuries = json.optString("injuries"),
                timeOfDay = json.optString("timeOfDay"),
                sleepHours = json.optString("sleepHours"),
                exercisePreference = json.optString("exercisePreference"),
                additionalInfo = json.optString("additionalInfo"),
                equipment = equipmentList,
                focusAreas = focusList
            )
        } catch (e: Exception) {
            android.util.Log.e("YouFit", "Error loading profile", e)
            e.printStackTrace()
            null
        }
    }

    fun saveWorkoutPlan(plan: WeeklyPlan) {
        val json = org.json.JSONObject().apply {
            put("name", plan.name)
            put("description", plan.description)
            put("targetAudience", plan.targetAudience)
            put("weeks", org.json.JSONArray().apply {
                plan.weeks.forEach { week ->
                    put(org.json.JSONObject().apply {
                        put("weekNumber", week.weekNumber)
                        put("days", org.json.JSONArray().apply {
                            week.days.forEach { day ->
                                put(org.json.JSONObject().apply {
                                    put("dayNumber", day.dayNumber)
                                    put("dayName", day.dayName)
                                    put("workouts", org.json.JSONArray().apply {
                                        day.workouts.forEach { exercise ->
                                            put(org.json.JSONObject().apply {
                                                put("name", exercise.name)
                                                put("nameEn", exercise.nameEn)
                                                put("description", exercise.description)
                                                put("videoUrl", exercise.videoUrl)
                                                put("sets", exercise.sets)
                                                put("reps", exercise.reps)
                                                put("restSeconds", exercise.restSeconds)
                                                
                                                put("commonMistakes", org.json.JSONArray().apply {
                                                    exercise.commonMistakes.forEach { put(it) }
                                                })
                                                put("injuryWarnings", org.json.JSONArray().apply {
                                                    exercise.injuryWarnings.forEach { put(it) }
                                                })
                                            })
                                        }
                                    })
                                })
                            }
                        })
                    })
                }
            })
        }
        prefs.edit().putString(getPrefixedKey(KEY_WORKOUT_PLAN), json.toString()).apply()
    }

    fun getWorkoutPlan(): WeeklyPlan? {
        val jsonString = prefs.getString(getPrefixedKey(KEY_WORKOUT_PLAN), null) ?: return null
        return try {
            val json = org.json.JSONObject(jsonString)
            
            val weeksList = mutableListOf<Week>()
            val weeksJson = json.optJSONArray("weeks")
            if (weeksJson != null) {
                for (i in 0 until weeksJson.length()) {
                    val weekJson = weeksJson.getJSONObject(i)
                    val daysList = mutableListOf<Day>()
                    val daysJson = weekJson.optJSONArray("days")
                    if (daysJson != null) {
                        for (j in 0 until daysJson.length()) {
                            val dayJson = daysJson.getJSONObject(j)
                            val exercisesList = mutableListOf<Exercise>()
                            val workoutsJson = dayJson.optJSONArray("workouts")
                            if (workoutsJson != null) {
                                for (k in 0 until workoutsJson.length()) {
                                    val exJson = workoutsJson.getJSONObject(k)
                                    val mistakes = mutableListOf<String>()
                                    val mistakesJson = exJson.optJSONArray("commonMistakes")
                                    if (mistakesJson != null) {
                                        for (m in 0 until mistakesJson.length()) mistakes.add(mistakesJson.getString(m))
                                    }
                                    val warnings = mutableListOf<String>()
                                    val warningsJson = exJson.optJSONArray("injuryWarnings")
                                    if (warningsJson != null) {
                                        for (w in 0 until warningsJson.length()) warnings.add(warningsJson.getString(w))
                                    }

                                    exercisesList.add(Exercise(
                                        name = exJson.optString("name"),
                                        nameEn = exJson.optString("nameEn"),
                                        description = exJson.optString("description"),
                                        videoUrl = exJson.optString("videoUrl"),
                                        sets = exJson.optInt("sets"),
                                        reps = exJson.optString("reps"),
                                        restSeconds = exJson.optInt("restSeconds"),
                                        commonMistakes = mistakes,
                                        injuryWarnings = warnings
                                    ))
                                }
                            }
                            daysList.add(Day(
                                dayNumber = dayJson.optInt("dayNumber"),
                                dayName = dayJson.optString("dayName"),
                                workouts = exercisesList
                            ))
                        }
                    }
                    weeksList.add(Week(
                        weekNumber = weekJson.optInt("weekNumber"),
                        days = daysList
                    ))
                }
            }

            WeeklyPlan(
                name = json.optString("name"),
                description = json.optString("description"),
                targetAudience = json.optString("targetAudience"),
                weeks = weeksList
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getPhoneNumber(): String? {
        return prefs.getString(KEY_PHONE_NUMBER, null)
    }

    fun logout() {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, false)
            remove(KEY_PHONE_NUMBER)
            apply()
        }
    }
}

