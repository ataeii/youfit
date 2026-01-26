import Foundation

struct Exercise: Codable, Identifiable {
    var id: String { nameEn }
    let name: String
    let nameEn: String
    let description: String
    let videoUrl: String
    let sets: Int
    let reps: String
    let restSeconds: Int
    let commonMistakes: [String]
    let injuryWarnings: [String]
    
    // Tracking properties
    var isCompleted: Bool
    var completedSets: Int
    var notes: String?

    init(
        name: String = "",
        nameEn: String = "",
        description: String = "",
        videoUrl: String = "",
        sets: Int = 0,
        reps: String = "",
        restSeconds: Int = 0,
        commonMistakes: [String] = [],
        injuryWarnings: [String] = [],
        isCompleted: Bool = false,
        completedSets: Int = 0,
        notes: String? = nil
    ) {
        self.name = name
        self.nameEn = nameEn
        self.description = description
        self.videoUrl = videoUrl
        self.sets = sets
        self.reps = reps
        self.restSeconds = restSeconds
        self.commonMistakes = commonMistakes
        self.injuryWarnings = injuryWarnings
        self.isCompleted = isCompleted
        self.completedSets = completedSets
        self.notes = notes
    }
}
