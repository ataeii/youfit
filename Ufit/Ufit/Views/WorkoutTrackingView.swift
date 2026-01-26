import SwiftUI

struct WorkoutTrackingView: View {
    @Environment(\.presentationMode) var presentationMode
    @StateObject private var historyService = WorkoutHistoryService.shared
    
    let workoutPlanId: String? = nil
    @State var exercises: [Exercise]
    var dayIndex: Int
    var existingHistory: WorkoutHistory? // For editing mode
    
    @State private var startTime: Date
    @State private var userNotes: String
    @State private var showQuitAlert = false
    @State private var showCompletion = false
    
    init(exercises: [Exercise], dayIndex: Int, existingHistory: WorkoutHistory? = nil) {
        self._exercises = State(initialValue: exercises)
        self.dayIndex = dayIndex
        self.existingHistory = existingHistory
        
        if let history = existingHistory {
            // Restore state from history
             self._startTime = State(initialValue: history.completedDate.addingTimeInterval(-history.totalDuration))
             self._userNotes = State(initialValue: history.notes ?? "")
             
             // Map history exercises back to tracking state
             // We need to match by name or index. Name is safest for now.
             let restoredExercises = exercises.map { ex -> Exercise in
                 var modified = ex
                 if let histEx = history.exercises.first(where: { $0.exerciseName == ex.name }) {
                     modified.isCompleted = histEx.isCompleted
                 }
                 return modified
             }
             self._exercises = State(initialValue: restoredExercises)
        } else {
            self._startTime = State(initialValue: Date())
            self._userNotes = State(initialValue: "")
        }
    }
    
    var progress: Double {
        let completed = exercises.filter { $0.isCompleted }.count
        return Double(completed) / Double(max(exercises.count, 1))
    }
    
    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                VStack(spacing: 0) {
                    // Header Status
                    HStack {
                        VStack(alignment: .leading) {
                            Text(existingHistory != nil ? "ویرایش تمرین" : "در حال تمرین")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            Text("\(Int(progress * 100))% تکمیل شده")
                                .font(.headline)
                                .foregroundColor(UfitTheme.accent)
                        }
                        
                        Spacer()
                        
                        CircularProgressView(progress: progress, lineWidth: 4)
                            .frame(width: 40, height: 40)
                    }
                    .padding()
                    .background(UfitTheme.surface)
                    
                    ScrollView {
                        LazyVStack(spacing: 16) {
                            ForEach($exercises) { $exercise in
                                ExerciseTrackingCard(exercise: $exercise)
                            }
                            
                            // Notes Section
                            VStack(alignment: .leading, spacing: 8) {
                                Text("یادداشت تمرین")
                                    .font(.headline)
                                    .foregroundColor(UfitTheme.textPrimary)
                                
                                TextEditor(text: $userNotes)
                                    .frame(height: 100)
                                    .padding(8)
                                    .background(UfitTheme.surfaceSecondary)
                                    .cornerRadius(8)
                                    .foregroundColor(UfitTheme.textPrimary)
                            }
                            .cardStyle()
                            .padding(.horizontal)
                            
                            Spacer(minLength: 100) // For floating button
                        }
                        .padding(.vertical)
                    }
                }
                
                // Floating Complete Button
                VStack {
                    Spacer()
                    Button(action: completeWorkout) {
                        HStack {
                            Image(systemName: "checkmark.seal.fill")
                            Text(existingHistory != nil ? "ذخیره تغییرات" : "پایان تمرین و ثبت")
                        }
                    }
                    .buttonStyle(PrimaryButtonStyle())
                    .padding()
                    .padding(.bottom, 20)
                    .background(
                        LinearGradient(colors: [.clear, UfitTheme.background], startPoint: .top, endPoint: .bottom)
                            .frame(height: 100)
                    )
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { showQuitAlert = true }) {
                        Image(systemName: "xmark")
                            .foregroundColor(UfitTheme.textSecondary)
                    }
                }
                
                ToolbarItem(placement: .principal) {
                    // In edit mode, maybe show total duration instead of timer?
                    // Or static timer since we calculated start time.
                    Text(startTime, style: .timer)
                        .font(.monospacedDigit(.headline)())
                        .foregroundColor(UfitTheme.textPrimary)
                }
            }
            .alert(isPresented: $showQuitAlert) {
                Alert(
                    title: Text(existingHistory != nil ? "لغو ویرایش" : "لغو تمرین"),
                    message: Text("آیا مطمئن هستید؟ تغییرات ذخیره نخواهد شد."),
                    primaryButton: .destructive(Text("بله")) {
                        presentationMode.wrappedValue.dismiss()
                    },
                    secondaryButton: .cancel(Text("خیر"))
                )
            }
            .sheet(isPresented: $showCompletion) {
                WorkoutCompletionView(dismissAction: {
                    showCompletion = false
                    presentationMode.wrappedValue.dismiss()
                })
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .navigationViewStyle(StackNavigationViewStyle())
    }
    
    func completeWorkout() {
        // Prepare data
        let exercisesData = exercises.map { ex in
            ExerciseHistory(
                exerciseName: ex.name,
                plannedSets: ex.sets,
                completedSets: ex.isCompleted ? ex.sets : 0,
                weightKg: nil,
                isCompleted: ex.isCompleted,
                notes: ex.notes
            )
        }
        
        let duration = Date().timeIntervalSince(startTime)
        let note = userNotes.isEmpty ? nil : userNotes
        
        if let existing = existingHistory {
            // Update existing
            let updatedHistory = WorkoutHistory(
                id: existing.id,
                userId: existing.userId,
                workoutPlanId: existing.workoutPlanId,
                planDayIndex: existing.planDayIndex,
                completedDate: existing.completedDate, // Keep original date or update? Usually keep original completion date is better for history.
                exercises: exercisesData,
                totalDuration: duration,
                notes: note,
                difficultyRating: existing.difficultyRating
            )
            historyService.updateWorkout(updatedHistory)
        } else {
            // Create new
            let history = WorkoutHistory(
                userId: AuthenticationService.shared.currentUserId ?? "unknown",
                workoutPlanId: workoutPlanId,
                planDayIndex: dayIndex,
                completedDate: Date(),
                exercises: exercisesData,
                totalDuration: duration,
                notes: note
            )
            historyService.saveWorkout(history)
        }

        HapticManager.shared.notification(type: .success)
        showCompletion = true
    }
}

struct ExerciseTrackingCard: View {
    @Binding var exercise: Exercise
    @State private var isExpanded = false
    
    var body: some View {
        VStack(spacing: 0) {
            HStack {
                ExerciseCheckbox(isCompleted: $exercise.isCompleted)
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(exercise.name)
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                        .strikethrough(exercise.isCompleted)
                    
                    Text("\(exercise.sets) ست × \(exercise.reps)")
                        .font(.subheadline)
                        .foregroundColor(UfitTheme.accent)
                }
                
                Spacer()
                
                Button(action: { withAnimation { isExpanded.toggle() } }) {
                    Image(systemName: "chevron.down")
                        .rotationEffect(.degrees(isExpanded ? 180 : 0))
                        .foregroundColor(UfitTheme.textSecondary)
                        .padding(8)
                }
            }
            .padding()
            
            if isExpanded {
                Divider().background(UfitTheme.surfaceSecondary)
                
                VStack(alignment: .leading, spacing: 12) {
                    // Quick stats/inputs could go here (weight, reps performed)
                    
                    if !exercise.commonMistakes.isEmpty {
                        Text("اشتباهات رایج:")
                            .font(.caption)
                            .foregroundColor(UfitTheme.warning)
                        
                        ForEach(exercise.commonMistakes, id: \.self) { mistake in
                            HStack(alignment: .top) {
                                Circle().fill(UfitTheme.warning).frame(width: 6, height: 6).padding(.top, 6)
                                Text(mistake).font(.caption).foregroundColor(UfitTheme.textSecondary)
                            }
                        }
                    }
                    
                    if !exercise.videoUrl.isEmpty {
                        Link(destination: URL(string: exercise.videoUrl)!) {
                            HStack {
                                Image(systemName: "play.circle.fill")
                                Text("مشاهده ویدیو آموزشی")
                            }
                            .font(.subheadline)
                            .foregroundColor(UfitTheme.accent)
                        }
                        .padding(.top, 4)
                    }
                }
                .padding()
                .background(UfitTheme.surfaceSecondary.opacity(0.3))
            }
        }
        .cardStyle()
        .padding(.horizontal)
        .opacity(exercise.isCompleted ? 0.6 : 1.0)
        .animation(.spring(), value: exercise.isCompleted)
    }
}

struct WorkoutCompletionView: View {
    var dismissAction: () -> Void
    
    var body: some View {
        ZStack {
            UfitTheme.background.edgesIgnoringSafeArea(.all)
            
            VStack(spacing: 30) {
                Image(systemName: "trophy.fill")
                    .font(.system(size: 80))
                    .foregroundColor(UfitTheme.warning)
                    .pulsate()
                
                VStack(spacing: 8) {
                    Text("خسته نباشید!")
                        .font(.title)
                        .fontWeight(.bold)
                        .foregroundColor(UfitTheme.textPrimary)
                    
                    Text("تمرین شما با موفقیت ثبت شد")
                        .font(.body)
                        .foregroundColor(UfitTheme.textSecondary)
                }
                
                Button(action: dismissAction) {
                    Text("بازگشت به خانه")
                }
                .buttonStyle(PrimaryButtonStyle())
                .padding(.horizontal, 40)
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
}
