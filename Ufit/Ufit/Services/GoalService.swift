import Foundation

class GoalService: ObservableObject {
    static let shared = GoalService()
    
    @Published var goals: [FitnessGoal] = []
    private let storageKey = "user_fitness_goals"
    
    private init() {
        loadGoals()
    }
    
    func loadGoals() {
        if let data = UserDefaults.standard.data(forKey: storageKey) {
            do {
                let decoder = JSONDecoder()
                self.goals = try decoder.decode([FitnessGoal].self, from: data)
            } catch {
                print("Error loading goals: \(error)")
            }
        }
    }
    
    func addGoal(_ goal: FitnessGoal) {
        self.goals.append(goal)
        save()
    }
    
    func updateGoal(_ goal: FitnessGoal) {
        if let index = goals.firstIndex(where: { $0.id == goal.id }) {
            goals[index] = goal
            save()
        }
    }
    
    func deleteGoal(_ id: String) {
        self.goals.removeAll { $0.id == id }
        save()
    }
    
    private func save() {
        do {
            let encoder = JSONEncoder()
            let data = try encoder.encode(self.goals)
            UserDefaults.standard.set(data, forKey: storageKey)
        } catch {
            print("Error saving goals: \(error)")
        }
    }
    
    func getActiveGoals() -> [FitnessGoal] {
        return goals.filter { !$0.isCompleted }
    }
    
    func getCompletedGoals() -> [FitnessGoal] {
        return goals.filter { $0.isCompleted }
    }
}
