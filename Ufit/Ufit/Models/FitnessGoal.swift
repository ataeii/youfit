import Foundation

enum GoalType: String, Codable, CaseIterable {
    case weightLoss = "کاهش وزن"
    case muscleGain = "عضله سازی"
    case strength = "افزایش قدرت"
    case consistency = "تداوم تمرین"
    case cardio = "هوازی"
}

struct FitnessGoal: Codable, Identifiable {
    let id: String
    let userId: String
    let type: GoalType
    let title: String
    let targetValue: Double
    let startValue: Double
    let currentValue: Double
    let unit: String
    let startDate: Date
    let targetDate: Date
    var isCompleted: Bool
    
    var progress: Double {
        guard targetValue != startValue else { return 0 }
        let progressAmount = abs(currentValue - startValue)
        let totalAmount = abs(targetValue - startValue)
        return min(max(progressAmount / totalAmount, 0.0), 1.0)
    }
    
    var daysRemaining: Int {
        let calendar = Calendar.current
        let components = calendar.dateComponents([.day], from: Date(), to: targetDate)
        return max(components.day ?? 0, 0)
    }
    
    init(
        id: String = UUID().uuidString,
        userId: String,
        type: GoalType,
        title: String,
        targetValue: Double,
        startValue: Double,
        currentValue: Double,
        unit: String,
        startDate: Date = Date(),
        targetDate: Date,
        isCompleted: Bool = false
    ) {
        self.id = id
        self.userId = userId
        self.type = type
        self.title = title
        self.targetValue = targetValue
        self.startValue = startValue
        self.currentValue = currentValue
        self.unit = unit
        self.startDate = startDate
        self.targetDate = targetDate
        self.isCompleted = isCompleted
    }
}
