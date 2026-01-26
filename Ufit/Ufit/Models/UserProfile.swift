import Foundation


struct UserProfile: Codable, Identifiable {
    var id: String { userId }
    let userId: String
    var name: String
    var email: String
    var yearOfBirth: Int
    var gender: String
    var weightKg: Double
    var heightCm: Double
    var country: String
    var createdAt: Int64
    var updatedAt: Int64
    var lastWorkoutGenerated: Int64
    
    // Questionnaire Fields
    var primaryGoal: String
    var daysPerWeek: Int
    var sessionDuration: String
    var experience: String
    var trainingDuration: String
    var equipment: [String]
    var location: String
    var injuries: String
    var focusAreas: [String]
    var timeOfDay: String
    var sleepHours: String
    var exercisePreference: String
    var additionalInfo: String
    
    // Statistics
    var totalWorkoutsCompleted: Int
    var currentStreak: Int
    var longestStreak: Int
    var profilePhotoUrl: String?

    init(
        userId: String = "",
        name: String = "",
        email: String = "",
        yearOfBirth: Int = 0,
        gender: String = "",
        weightKg: Double = 0.0,
        heightCm: Double = 0.0,
        country: String = "",
        createdAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000),
        updatedAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000),
        lastWorkoutGenerated: Int64 = 0,
        primaryGoal: String = "",
        daysPerWeek: Int = 3,
        sessionDuration: String = "",
        experience: String = "",
        trainingDuration: String = "",
        equipment: [String] = [],
        location: String = "",
        injuries: String = "",
        focusAreas: [String] = [],
        timeOfDay: String = "",
        sleepHours: String = "",
        exercisePreference: String = "",
        additionalInfo: String = "",
        totalWorkoutsCompleted: Int = 0,
        currentStreak: Int = 0,
        longestStreak: Int = 0,
        profilePhotoUrl: String? = nil
    ) {
        self.userId = userId
        self.name = name
        self.email = email
        self.yearOfBirth = yearOfBirth
        self.gender = gender
        self.weightKg = weightKg
        self.heightCm = heightCm
        self.country = country
        self.createdAt = createdAt
        self.updatedAt = updatedAt
        self.lastWorkoutGenerated = lastWorkoutGenerated
        self.primaryGoal = primaryGoal
        self.daysPerWeek = daysPerWeek
        self.sessionDuration = sessionDuration
        self.experience = experience
        self.trainingDuration = trainingDuration
        self.equipment = equipment
        self.location = location
        self.injuries = injuries
        self.focusAreas = focusAreas
        self.timeOfDay = timeOfDay
        self.sleepHours = sleepHours
        self.exercisePreference = exercisePreference
        self.additionalInfo = additionalInfo
        self.totalWorkoutsCompleted = totalWorkoutsCompleted
        self.currentStreak = currentStreak
        self.longestStreak = longestStreak
        self.profilePhotoUrl = profilePhotoUrl
    }

    func getAge() -> Int {
        if yearOfBirth <= 0 { return 0 }
        let currentYear = Calendar.current.component(.year, from: Date())
        return currentYear - yearOfBirth
    }
}
