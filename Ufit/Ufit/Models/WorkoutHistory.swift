import Foundation

struct WorkoutHistory: Codable, Identifiable {
    let id: String
    let userId: String
    let workoutPlanId: String?
    let planDayIndex: Int? // Added to identifying which day of the plan was completed
    let completedDate: Date
    let exercises: [ExerciseHistory]
    let totalDuration: TimeInterval
    let notes: String?
    let difficultyRating: Int? // 1-5
    
    // Calculated Properties
    var formattedDate: String {
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        formatter.timeStyle = .short
        return formatter.string(from: completedDate)
    }
    
    var completionPercentage: Double {
        guard !exercises.isEmpty else { return 0 }
        let completedCount = exercises.filter { $0.isCompleted }.count
        return Double(completedCount) / Double(exercises.count)
    }
    
    init(
        id: String = UUID().uuidString,
        userId: String,
        workoutPlanId: String? = nil,
        planDayIndex: Int? = nil,
        completedDate: Date = Date(),
        exercises: [ExerciseHistory],
        totalDuration: TimeInterval,
        notes: String? = nil,
        difficultyRating: Int? = nil
    ) {
        self.id = id
        self.userId = userId
        self.workoutPlanId = workoutPlanId
        self.planDayIndex = planDayIndex
        self.completedDate = completedDate
        self.exercises = exercises
        self.totalDuration = totalDuration
        self.notes = notes
        self.difficultyRating = difficultyRating
    }
}

struct ExerciseHistory: Codable, Identifiable {
    var id: String { exerciseName }
    let exerciseName: String
    let plannedSets: Int
    let completedSets: Int
    let weightKg: Double?
    let isCompleted: Bool
    let notes: String?
}
