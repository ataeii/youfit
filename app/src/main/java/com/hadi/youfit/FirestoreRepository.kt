package com.hadi.youfit

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirestoreRepository {
    private const val TAG = "FirestoreRepository"
    private val db = FirebaseFirestore.getInstance()

    // ==================== User Profile Operations ====================

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            db.collection("users")
                .document(profile.userId)
                .collection("profile")
                .document("data")
                .set(profile)
                .await()
            Log.d(TAG, "Profile saved successfully for user: ${profile.userId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving profile", e)
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(userId: String): Result<UserProfile?> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .get()
                .await()
            
            val profile = snapshot.toObject(UserProfile::class.java)
            Log.d(TAG, "Profile retrieved for user: $userId")
            Result.success(profile)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting profile", e)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(userId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            val updateData = updates.toMutableMap()
            updateData["updatedAt"] = System.currentTimeMillis()
            
            db.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .update(updateData)
                .await()
            Log.d(TAG, "Profile updated for user: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating profile", e)
            Result.failure(e)
        }
    }

    // ==================== Feedback Operations ====================

    suspend fun submitFeedback(feedback: FeedbackData): Result<String> {
        return try {
            // Save to user's feedback subcollection
            val userFeedbackRef = db.collection("users")
                .document(feedback.userId)
                .collection("feedback")
                .document()
            
            val feedbackWithId = feedback.copy(feedbackId = userFeedbackRef.id)
            userFeedbackRef.set(feedbackWithId).await()

            // Also save to global feedback collection for admin access
            db.collection("feedback")
                .document(userFeedbackRef.id)
                .set(feedbackWithId)
                .await()

            Log.d(TAG, "Feedback submitted successfully: ${userFeedbackRef.id}")
            Result.success(userFeedbackRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error submitting feedback", e)
            Result.failure(e)
        }
    }

    suspend fun getUserFeedbackHistory(userId: String): Result<List<FeedbackData>> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("feedback")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val feedbackList = snapshot.documents.mapNotNull { 
                it.toObject(FeedbackData::class.java) 
            }
            Log.d(TAG, "Retrieved ${feedbackList.size} feedback items for user: $userId")
            Result.success(feedbackList)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting feedback history", e)
            Result.failure(e)
        }
    }

    // ==================== Workout History Operations ====================

    suspend fun saveWorkoutPlan(userId: String, plan: WeeklyPlan, userStats: UserStats): Result<String> {
        return try {
            val workoutRef = db.collection("users")
                .document(userId)
                .collection("workouts")
                .document()

            val workoutData = hashMapOf(
                "workoutId" to workoutRef.id,
                "plan" to plan,
                "userStats" to userStats,
                "timestamp" to System.currentTimeMillis()
            )

            workoutRef.set(workoutData).await()

            // Update profile with last workout generated timestamp
            updateUserProfile(userId, mapOf("lastWorkoutGenerated" to System.currentTimeMillis()))

            Log.d(TAG, "Workout plan saved: ${workoutRef.id}")
            Result.success(workoutRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving workout plan", e)
            Result.failure(e)
        }
    }

    suspend fun getWorkoutHistory(userId: String, limit: Int = 10): Result<List<Map<String, Any>>> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("workouts")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()

            val workouts = snapshot.documents.mapNotNull { it.data }
            Log.d(TAG, "Retrieved ${workouts.size} workout plans for user: $userId")
            Result.success(workouts)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting workout history", e)
            Result.failure(e)
        }
    }

    suspend fun getLatestWorkoutPlan(userId: String): Result<WeeklyPlan?> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("workouts")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()

            val latestWorkout = snapshot.documents.firstOrNull()
            val plan = latestWorkout?.get("plan") as? WeeklyPlan
            
            Log.d(TAG, "Retrieved latest workout plan for user: $userId")
            Result.success(plan)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting latest workout plan", e)
            Result.failure(e)
        }
    }
}
