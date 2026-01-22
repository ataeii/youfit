package com.hadi.youfit

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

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
            val snapshot = withTimeout(10000L) {
                db.collection("users")
                    .document(userId)
                    .collection("profile")
                    .document("data")
                    .get()
                    .await()
            }

            val profile = snapshot.toObject(UserProfile::class.java)
            Log.d(TAG, "Profile retrieved for user: $userId - profile ${if (profile != null) "found" else "not found"}")
            Result.success(profile)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting profile: ${e.message}", e)
            // If timeout or offline, still return success with null (treat as no profile)
            if (e is kotlinx.coroutines.TimeoutCancellationException) {
                Log.w(TAG, "Profile fetch timed out, treating as no profile")
                Result.success(null)
            } else {
                Result.failure(e)
            }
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

    // ==================== Freemium Limit Operations ====================

    suspend fun checkCanGenerateWorkout(userId: String): Result<CanGenerateResult> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .get()
                .await()

            val isPremium = snapshot.getBoolean("isPremium") ?: false
            val lastGenerationAt = snapshot.getLong("lastGenerationAt") ?: 0L
            val currentTime = System.currentTimeMillis()
            val timeSinceLastGeneration = currentTime - lastGenerationAt
            val hoursRemaining = ((4 * 60 * 60 * 1000) - timeSinceLastGeneration) / (60 * 60 * 1000)

            val canGenerate = if (isPremium) {
                true // Premium users have unlimited access
            } else {
                // Free users: 1 generation per 4 hours
                timeSinceLastGeneration >= (4 * 60 * 60 * 1000) || lastGenerationAt == 0L
            }

            val result = CanGenerateResult(
                canGenerate = canGenerate,
                isPremium = isPremium,
                hoursUntilNext = if (canGenerate) 0 else hoursRemaining.toInt()
            )

            Log.d(TAG, "Can generate workout for user $userId: $result")
            Result.success(result)
        } catch (e: Exception) {
            Log.e(TAG, "Error checking can generate workout", e)
            Result.failure(e)
        }
    }

    suspend fun recordWorkoutGeneration(userId: String): Result<Unit> {
        return try {
            db.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .update("lastGenerationAt", System.currentTimeMillis())
                .await()

            Log.d(TAG, "Workout generation recorded for user: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error recording workout generation", e)
            Result.failure(e)
        }
    }

    suspend fun redeemPromoCode(userId: String, code: String): Result<PromoCodeResult> {
        return try {
            // Check if code is valid (simple validation for now)
            val isValid = when (code.uppercase()) {
                "PREMIUM" -> true // Example: PREMIUM code gives premium access
                "FREE24" -> true  // Example: FREE24 gives 24 hours free access
                else -> false
            }

            if (!isValid) {
                return Result.success(PromoCodeResult(success = false, message = "کد وارد شده معتبر نیست"))
            }

            // Grant premium access based on code
            val updates = when (code.uppercase()) {
                "PREMIUM" -> mapOf(
                    "isPremium" to true,
                    "premiumActivatedAt" to System.currentTimeMillis(),
                    "promoCodeUsed" to code.uppercase()
                )
                "FREE24" -> mapOf(
                    "lastGenerationAt" to 0L, // Reset timer
                    "promoCodeUsed" to code.uppercase()
                )
                else -> emptyMap()
            }

            db.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .update(updates)
                .await()

            val message = when (code.uppercase()) {
                "PREMIUM" -> "تبریک! اکانت شما به نسخه پریمیوم ارتقا یافت"
                "FREE24" -> "تبریک! زمان انتظار شما صفر شد"
                else -> "کد با موفقیت فعال شد"
            }

            Log.d(TAG, "Promo code redeemed: $code for user: $userId")
            Result.success(PromoCodeResult(success = true, message = message))
        } catch (e: Exception) {
            Log.e(TAG, "Error redeeming promo code", e)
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
            // Try to get the latest by timestamp with timeout
            var snapshot = withTimeout(10000L) {
                db.collection("users")
                    .document(userId)
                    .collection("workouts")
                    .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .await()
            }

            if (snapshot.isEmpty) {
                Log.d(TAG, "No workouts found with timestamp. Trying fallback (unordered).")
                // Fallback: Get any document (for legacy data without timestamp)
                snapshot = db.collection("users")
                    .document(userId)
                    .collection("workouts")
                    .limit(1)
                    .get()
                    .await()
            }

            val latestWorkout = snapshot.documents.firstOrNull()
            
            if (latestWorkout != null) {
                Log.d(TAG, "Raw document data: ${latestWorkout.data}")
                try {
                    val workoutDoc = latestWorkout.toObject(WorkoutDocument::class.java)
                    Log.d(TAG, "Deserialized doc: $workoutDoc")
                    val plan = workoutDoc?.plan
                    Log.d(TAG, "Extracted plan: $plan")
                    Result.success(plan)
                } catch (e: Exception) {
                    Log.e(TAG, "Error deserializing workout doc", e)
                    Result.failure(e)
                }
            } else {
                Log.d(TAG, "No workout documents found for user: $userId")
                Result.success(null)
            }
        } catch (e: Exception) {
            if (e is java.util.concurrent.CancellationException) throw e
            Log.e(TAG, "Error getting latest workout plan", e)
            Result.failure(e)
        }
    }

    // Body Metrics
    suspend fun saveBodyMetric(userId: String, metric: BodyMetric): Result<Unit> {
        return try {
            val collection = db.collection("users").document(userId).collection("metrics")
            val docRef = if (metric.id.isEmpty()) collection.document() else collection.document(metric.id)

            val metricToSave = metric.copy(id = docRef.id)
            Log.d(TAG, "Saving metric with ID: ${docRef.id} for user: $userId")
            Log.d(TAG, "Metric data: $metricToSave")
            docRef.set(metricToSave).await()
            Log.d(TAG, "Metric saved successfully: ${docRef.id}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving body metric", e)
            Result.failure(e)
        }
    }

    suspend fun getBodyMetrics(userId: String): Result<List<BodyMetric>> {
        return try {
            val snapshot = db.collection("users")
                .document(userId)
                .collection("metrics")
                .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            // Manually map documents to ensure IDs are set
            val metrics = snapshot.documents.mapNotNull { doc ->
                doc.toObject(BodyMetric::class.java)?.copy(id = doc.id)
            }
            Log.d(TAG, "Retrieved ${metrics.size} metrics for user: $userId")
            metrics.forEach { metric ->
                Log.d(TAG, "Loaded metric with ID: '${metric.id}'")
            }
            Result.success(metrics)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting body metrics", e)
            Result.failure(e)
        }
    }

    suspend fun deleteBodyMetric(userId: String, metricId: String): Result<Unit> {
        return try {
            Log.d(TAG, "Starting delete for metric: $metricId")
            // Add 5 second timeout to prevent hanging
            withTimeout(5000L) {
                db.collection("users")
                    .document(userId)
                    .collection("metrics")
                    .document(metricId)
                    .delete()
                    .await()
            }
            Log.d(TAG, "Deleted metric: $metricId for user: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting body metric: ${e.message}", e)
            // If timeout or permission error, assume local delete succeeded
            if (e is kotlinx.coroutines.TimeoutCancellationException ||
                e.message?.contains("PERMISSION_DENIED") == true) {
                Log.d(TAG, "Delete succeeded locally (offline/timeout)")
                Result.success(Unit)
            } else {
                Result.failure(e)
            }
        }
    }

}

// Helper class for Firestore deserialization
@com.google.firebase.firestore.IgnoreExtraProperties
data class WorkoutDocument(
    val workoutId: String = "",
    val plan: WeeklyPlan? = null,
    val userStats: UserStats? = null,
    val timestamp: Long = 0
)

// Data classes for freemium
data class CanGenerateResult(
    val canGenerate: Boolean,
    val isPremium: Boolean,
    val hoursUntilNext: Int
)

data class PromoCodeResult(
    val success: Boolean,
    val message: String
)
