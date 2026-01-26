import SwiftUI

struct GoalsView: View {
    @StateObject private var goalService = GoalService.shared
    @State private var showAddSheet = false
    
    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                if goalService.goals.isEmpty {
                     VStack(spacing: 20) {
                        Image(systemName: "target")
                            .font(.system(size: 60))
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        Text("هنوز هدفی تعیین نشده است")
                            .font(.headline)
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        Button("تعیین هدف جدید") {
                            showAddSheet = true
                        }
                        .buttonStyle(PrimaryButtonStyle())
                        .frame(maxWidth: 200)
                    }
                } else {
                    ScrollView {
                        LazyVStack(spacing: 16) {
                            ForEach(goalService.getActiveGoals()) { goal in
                                GoalCard(goal: goal)
                            }
                            
                            if !goalService.getCompletedGoals().isEmpty {
                                Text("تکمیل شده")
                                    .font(.headline)
                                    .padding(.top)
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .padding(.horizontal)
                                
                                ForEach(goalService.getCompletedGoals()) { goal in
                                    GoalCard(goal: goal)
                                        .opacity(0.7)
                                }
                            }
                        }
                        .padding(.vertical)
                    }
                }
            }
            .navigationTitle("اهداف من")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAddSheet = true }) {
                        Image(systemName: "plus")
                    }
                }
            }
            .sheet(isPresented: $showAddSheet) {
                // Simplified Add Goal for MVP
                Text("افزودن هدف (به زودی)")
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
}

struct GoalCard: View {
    let goal: FitnessGoal
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text(goal.title)
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                    
                    Text("\(Int(goal.daysRemaining)) روز باقی مانده")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                }
                
                Spacer()
                
                if goal.isCompleted {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(UfitTheme.success)
                        .font(.title2)
                } else {
                    Text("\(Int(goal.progress * 100))%")
                        .font(.headline)
                        .foregroundColor(UfitTheme.accent)
                }
            }
            
            ProgressView(value: goal.progress)
                .progressViewStyle(LinearProgressViewStyle(tint: goal.isCompleted ? UfitTheme.success : UfitTheme.accent))
            
            HStack {
                Text("\(Int(goal.currentValue)) \(goal.unit)")
                Spacer()
                Text("\(Int(goal.targetValue)) \(goal.unit)")
            }
            .font(.caption)
            .foregroundColor(UfitTheme.textSecondary)
        }
        .cardStyle()
        .padding(.horizontal)
    }
}
