import Foundation

class MeasurementService: ObservableObject {
    static let shared = MeasurementService()
    
    @Published var measurements: [BodyMeasurement] = []
    private let storageKey = "user_measurements"
    
    private init() {
        loadMeasurements()
    }
    
    func loadMeasurements() {
        if let data = UserDefaults.standard.data(forKey: storageKey) {
            do {
                let decoder = JSONDecoder()
                self.measurements = try decoder.decode([BodyMeasurement].self, from: data)
                self.measurements.sort { $0.date > $1.date }
            } catch {
                print("Error loading measurements: \(error)")
            }
        }
    }
    
    func addMeasurement(_ measurement: BodyMeasurement) {
        var current = self.measurements
        current.append(measurement)
        
        self.measurements = current.sorted { $0.date > $1.date }
        save()
    }
    
    func deleteMeasurement(_ id: String) {
        self.measurements.removeAll { $0.id == id }
        save()
    }
    
    private func save() {
        do {
            let encoder = JSONEncoder()
            let data = try encoder.encode(self.measurements)
            UserDefaults.standard.set(data, forKey: storageKey)
        } catch {
            print("Error saving measurements: \(error)")
        }
    }
    
    func getLatestWeight() -> Double? {
        return measurements.first?.weightKg
    }
    
    func getWeightProgress() -> Double {
        guard let first = measurements.last?.weightKg,
              let current = measurements.first?.weightKg else { return 0 }
        return current - first
    }
}
