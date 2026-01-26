import Foundation

struct BodyMeasurement: Codable, Identifiable {
    let id: String
    let userId: String
    let date: Date
    let weightKg: Double
    let bodyFatPercentage: Double?
    let muscleMassPercentage: Double?
    
    // Circumferences (cm)
    let chest: Double?
    let waist: Double?
    let hips: Double?
    let arms: Double?
    let thighs: Double?
    
    let neck: Double?
    let shoulders: Double?
    let biceps: Double?
    let glutes: Double?
    let calves: Double?
    
    let photoFrontUrl: String?
    let photoSideUrl: String?
    let photoBackUrl: String?
    let notes: String?
    
    init(
        id: String = UUID().uuidString,
        userId: String,
        date: Date = Date(),
        weightKg: Double,
        bodyFatPercentage: Double? = nil,
        muscleMassPercentage: Double? = nil,
        chest: Double? = nil,
        waist: Double? = nil,
        hips: Double? = nil,
        arms: Double? = nil,
        thighs: Double? = nil,
        neck: Double? = nil,
        shoulders: Double? = nil,
        biceps: Double? = nil,
        glutes: Double? = nil,
        calves: Double? = nil,
        photoFrontUrl: String? = nil,
        photoSideUrl: String? = nil,
        photoBackUrl: String? = nil,
        notes: String? = nil
    ) {
        self.id = id
        self.userId = userId
        self.date = date
        self.weightKg = weightKg
        self.bodyFatPercentage = bodyFatPercentage
        self.muscleMassPercentage = muscleMassPercentage
        self.chest = chest
        self.waist = waist
        self.hips = hips
        self.arms = arms
        self.thighs = thighs
        self.neck = neck
        self.shoulders = shoulders
        self.biceps = biceps
        self.glutes = glutes
        self.calves = calves
        self.photoFrontUrl = photoFrontUrl
        self.photoSideUrl = photoSideUrl
        self.photoBackUrl = photoBackUrl
        self.notes = notes
    }
}
