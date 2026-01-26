import Foundation
import FirebaseCore
import FirebaseFirestore

class FirestoreService: ObservableObject {
    static let shared = FirestoreService()
    private let db = Firestore.firestore()
    private let TAG = "FirestoreService"
    
    private init() {}

    // ==================== User Profile Operations ====================

    func saveUserProfile(profile: UserProfile) async throws {
        let docRef = db.collection("users").document(profile.userId)
        try docRef.setData(from: profile)
        print("\(TAG): Profile saved to Firestore for user: \(profile.userId)")
    }

    func getUserProfile(userId: String) async throws -> UserProfile? {
        let docRef = db.collection("users").document(userId)
        let document = try await docRef.getDocument()
        
        if document.exists {
            return try document.data(as: UserProfile.self)
        }
        
        return nil
    }

    func updateUserProfile(userId: String, updates: [String: Any]) async throws {
        let docRef = db.collection("users").document(userId)
        var finalUpdates = updates
        finalUpdates["updatedAt"] = Int64(Date().timeIntervalSince1970)
        try await docRef.updateData(finalUpdates)
        print("\(TAG): Profile updated in Firestore for user: \(userId)")
    }
    
    // ==================== Workout History Operations ====================

    func saveWorkoutPlan(userId: String, plan: [String: Any]) async throws {
        // Store in subcollection "workout_plans" under the user doc to match security rules
        let docRef = db.collection("users").document(userId)
                       .collection("workout_plans").document("latest")
        
        try await docRef.setData(plan)
        print("\(TAG): Workout plan saved to Firestore subcollection for user: \(userId)")
    }

    func getLatestWorkoutPlan(userId: String) async throws -> [String: Any]? {
        let docRef = db.collection("users").document(userId)
                       .collection("workout_plans").document("latest")
        let document = try await docRef.getDocument()
        
        return document.data()
    }
    
    func updateUserStats(userId: String, totalWorkouts: Int, streak: Int) async {
        do {
            let docRef = db.collection("users").document(userId)
            let document = try await docRef.getDocument()
            
            var profile: UserProfile
            if document.exists {
                profile = try document.data(as: UserProfile.self)
            } else {
                profile = UserProfile(userId: userId)
            }
            
            profile.totalWorkoutsCompleted = totalWorkouts
            profile.currentStreak = streak
            
            if streak > profile.longestStreak {
                profile.longestStreak = streak
            }
            
            profile.updatedAt = Int64(Date().timeIntervalSince1970)
            try docRef.setData(from: profile)
            
            print("\(TAG): Stats updated in Firestore - Total: \(totalWorkouts), Streak: \(streak)")
        } catch {
            print("\(TAG): Error updating player stats in Firestore: \(error)")
        }
    }
    // ==================== Body Measurements ====================
    
    func saveBodyMeasurement(metric: BodyMeasurement) async throws {
        let docRef = db.collection("users").document(metric.userId)
                       .collection("body_measurements").document(metric.id)
        try docRef.setData(from: metric)
        print("\(TAG): Body measurement saved: \(metric.id)")
    }
    
    func getLatestBodyMeasurement(userId: String) async throws -> BodyMeasurement? {
        let snapshot = try await db.collection("users").document(userId)
            .collection("body_measurements")
            .order(by: "date", descending: true)
            .limit(to: 1)
            .getDocuments()
            
        return try snapshot.documents.first?.data(as: BodyMeasurement.self)
    }
    // ==================== Completed Workout History ====================
    
    func saveCompletedWorkout(workout: WorkoutHistory) async throws {
        let docRef = db.collection("users").document(workout.userId)
                       .collection("completed_workouts").document(workout.id)
        try docRef.setData(from: workout)
        print("\(TAG): Completed workout saved: \(workout.id)")
    }
    
    func fetchCompletedWorkouts(userId: String) async throws -> [WorkoutHistory] {
        let snapshot = try await db.collection("users").document(userId)
            .collection("completed_workouts")
            .order(by: "completedDate", descending: true)
            .getDocuments()
            
        return snapshot.documents.compactMap { try? $0.data(as: WorkoutHistory.self) }
    }
}
