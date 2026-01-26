import Foundation

class WorkoutHistoryService: ObservableObject {
    static let shared = WorkoutHistoryService()
    
    @Published var workoutHistory: [WorkoutHistory] = []
    private let storageKey = "user_workout_history"
    
    private init() {
        loadHistory()
        Task {
            await syncWithCloud()
        }
    }
    
    func loadHistory() {
        if let data = UserDefaults.standard.data(forKey: storageKey) {
            do {
                let decoder = JSONDecoder()
                self.workoutHistory = try decoder.decode([WorkoutHistory].self, from: data)
                // Sort by date descending
                self.workoutHistory.sort { $0.completedDate > $1.completedDate }
            } catch {
                print("Error loading workout history: \(error)")
            }
        }
    }
    
    func syncWithCloud() async {
        guard let userId = AuthenticationService.shared.currentUserId else { return }
        
        do {
            let cloudHistory = try await FirestoreService.shared.fetchCompletedWorkouts(userId: userId)
            if !cloudHistory.isEmpty {
                await MainActor.run {
                    self.workoutHistory = cloudHistory
                    self.saveToLocal() // Update local cache
                    self.updateStreaks() // Recalculate streaks
                }
            }
        } catch {
            print("Error syncing with cloud: \(error)")
        }
    }
    
    func saveWorkout(_ workout: WorkoutHistory) {
        var currentHistory = self.workoutHistory
        currentHistory.append(workout)
        
        // Update local state
        self.workoutHistory = currentHistory.sorted { $0.completedDate > $1.completedDate }
        
        // Persist Local
        saveToLocal()
        
        // Persist Cloud
        Task {
            try? await FirestoreService.shared.saveCompletedWorkout(workout: workout)
        }
        
        // Calculate and update streaks (handles Firestore sync)
        updateStreaks()
    }
    
    func updateWorkout(_ workout: WorkoutHistory) {
        // Find and replace the workout with the same ID
        if let index = workoutHistory.firstIndex(where: { $0.id == workout.id }) {
            workoutHistory[index] = workout
            
            // Re-sort in case date changed (though usually unlikely to change order drastically)
            workoutHistory.sort { $0.completedDate > $1.completedDate }
            
            // Persist Local
            saveToLocal()
            
            // Persist Cloud
            Task {
                try? await FirestoreService.shared.saveCompletedWorkout(workout: workout)
            }
            
            // Recalculate streaks in case completion date changed
            updateStreaks()
        }
    }
    
    private func saveToLocal() {
        do {
            let encoder = JSONEncoder()
            let data = try encoder.encode(workoutHistory)
            UserDefaults.standard.set(data, forKey: storageKey)
        } catch {
            print("Error saving workout history: \(error)")
        }
    }
    
    private func updateStreaks() {
        let sortedHistory = workoutHistory.sorted { $0.completedDate > $1.completedDate }
        
        // Count total workouts
        let total = sortedHistory.count
        
        // Calculate Streak
        var currentStreak = 0
        
        if !sortedHistory.isEmpty {
            let calendar = Calendar.current
            // Group by day to handle multiple workouts per day
            let uniqueDates = Set(sortedHistory.map { calendar.startOfDay(for: $0.completedDate) }).sorted(by: >)
            
            if let firstDate = uniqueDates.first {
                let today = calendar.startOfDay(for: Date())
                let yesterday = calendar.date(byAdding: .day, value: -1, to: today)!
                
                // If last workout was not today or yesterday, streak is broken (0)
                // Unless we want to be lenient and say streak starts from the last workout?
                // Standard logic: if you missed yesterday and today, streak is broken.
                if firstDate == today || firstDate == yesterday {
                    currentStreak = 1
                    var previousDate = firstDate
                    
                    for i in 1..<uniqueDates.count {
                        let date = uniqueDates[i]
                        if let expectedPrevDay = calendar.date(byAdding: .day, value: -1, to: previousDate),
                           calendar.isDate(date, inSameDayAs: expectedPrevDay) {
                            currentStreak += 1
                            previousDate = date
                        } else {
                            break
                        }
                    }
                }
            }
        }
        
        print("Updated history. Total workouts: \(total), Current Streak: \(currentStreak)")
        
        // Update User Profile Stats in background
        if let userId = workoutHistory.first?.userId {
            Task {
                await FirestoreService.shared.updateUserStats(userId: userId, totalWorkouts: total, streak: currentStreak)
            }
        }
    }
    
    func getStats(for period: Calendar.Component = .day) -> [String: Any] {
        return [
            "totalWorkouts": workoutHistory.count,
            "totalDuration": workoutHistory.reduce(0) { $0 + $1.totalDuration }
        ]
    }
}
