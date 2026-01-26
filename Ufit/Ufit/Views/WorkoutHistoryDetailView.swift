import SwiftUI

struct WorkoutHistoryDetailView: View {
    @State var workoutHistory: WorkoutHistory // Made State for local updates
    @Environment(\.presentationMode) var presentationMode
    @State private var isEditingDuration = false
    @State private var editedDurationMinutes: String = ""
    @State private var showEditTracking = false
    
    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Header Stats
                        HStack(spacing: 20) {
                            StatCard(
                                title: "مدت زمان",
                                value: formatDuration(workoutHistory.totalDuration),
                                icon: "clock.fill",
                                showEdit: true
                            ) {
                                editedDurationMinutes = String(Int(workoutHistory.totalDuration / 60))
                                isEditingDuration = true
                            }
                            
                            StatCard(
                                title: "تعداد حرکات",
                                value: "\(workoutHistory.exercises.count)",
                                icon: "dumbbell.fill"
                            )
                        }
                        .padding(.horizontal)
                        .padding(.top)
                        
                        // Edit/Resume Button
                        Button(action: {
                            showEditTracking = true
                        }) {
                            HStack {
                                Image(systemName: "pencil.circle.fill")
                                Text("ویرایش / ادامه تمرین")
                                    .fontWeight(.bold)
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(UfitTheme.accent)
                            .foregroundColor(UfitTheme.surface)
                            .cornerRadius(12)
                        }
                        .padding(.horizontal)
                        
                        // Notes Section
                        if let notes = workoutHistory.notes, !notes.isEmpty {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("یادداشت شما")
                                    .font(.headline)
                                    .foregroundColor(UfitTheme.textPrimary)
                                
                                Text(notes)
                                    .font(.body)
                                    .foregroundColor(UfitTheme.textSecondary)
                                    .padding()
                                    .frame(maxWidth: .infinity, alignment: .leading)
                                    .background(UfitTheme.surface)
                                    .cornerRadius(12)
                            }
                            .padding(.horizontal)
                        }
                        
                        // Exercises List
                        VStack(alignment: .leading, spacing: 12) {
                            Text("حرکات انجام شده")
                                .font(.headline)
                                .foregroundColor(UfitTheme.textPrimary)
                                .padding(.horizontal)
                            
                            ForEach(workoutHistory.exercises) { exercise in
                                HStack {
                                    VStack(alignment: .leading, spacing: 4) {
                                        Text(exercise.exerciseName)
                                            .font(.subheadline)
                                            .fontWeight(.semibold)
                                            .foregroundColor(UfitTheme.textPrimary)
                                        
                                        HStack {
                                            Text("\(exercise.completedSets)/\(exercise.plannedSets) ست")
                                                .font(.caption)
                                                .foregroundColor(UfitTheme.textSecondary)
                                            
                                            if let weight = exercise.weightKg {
                                                Text("• \(Int(weight)) kg")
                                                    .font(.caption)
                                                    .foregroundColor(UfitTheme.textSecondary)
                                            }
                                        }
                                    }
                                    
                                    Spacer()
                                    
                                    if exercise.isCompleted {
                                        Image(systemName: "checkmark.circle.fill")
                                            .foregroundColor(UfitTheme.success)
                                    }
                                }
                                .padding()
                                .background(UfitTheme.surface)
                                .cornerRadius(10)
                                .padding(.horizontal)
                            }
                        }
                        
                        Spacer(minLength: 40)
                    }
                }
            }
            .navigationTitle("جزئیات تمرین")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("بستن") {
                        presentationMode.wrappedValue.dismiss()
                    }
                }
            }
            .alert("ویرایش زمان", isPresented: $isEditingDuration) {
                TextField("دقیقه", text: $editedDurationMinutes)
                    .keyboardType(.numberPad)
                Button("ذخیره", action: saveDuration)
                Button("لغو", role: .cancel) { }
            } message: {
                Text("مدت زمان تمرین به دقیقه را وارد کنید.")
            }
            .fullScreenCover(isPresented: $showEditTracking, onDismiss: {
                // Refresh data after edit
                 if let updated = WorkoutHistoryService.shared.workoutHistory.first(where: { $0.id == workoutHistory.id }) {
                     self.workoutHistory = updated
                 }
            }) {
                // Reconstruct exercises from history for editing
                // This is slightly complex because we need the original Exercise objects if possible,
                // but we only have ExerciseHistory.
                // We'll reconstruct simplified Exercise objects from history.
                // NOTE: This loses video URLs and descriptions if we don't fetch the plan again.
                // Ideally we should fetch the original plan, but history might be old.
                // We will create exercise objects from history data.
                
                let exercisesToEdit = workoutHistory.exercises.map { h -> Exercise in
                    Exercise(
                        name: h.exerciseName,
                        nameEn: h.exerciseName,
                        description: "",
                        videoUrl: "",
                        sets: h.plannedSets,
                        reps: "0", // Lost in history
                        restSeconds: 60,
                        commonMistakes: [],
                        injuryWarnings: []
                    )
                }
                
                // We need to attach completion status
                let finalExercises = exercisesToEdit.map { ex -> Exercise in
                    var modified = ex
                    if let hist = workoutHistory.exercises.first(where: { $0.exerciseName == ex.name }) {
                        modified.isCompleted = hist.isCompleted
                        modified.notes = hist.notes ?? ""
                    }
                    return modified
                }
                
                WorkoutTrackingView(exercises: finalExercises, dayIndex: workoutHistory.planDayIndex ?? 0, existingHistory: workoutHistory)
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
    
    func saveDuration() {
        if let minutes = Double(editedDurationMinutes) {
            let newDuration = minutes * 60
            
            // Create updated copy
            let updated = WorkoutHistory(
                id: workoutHistory.id,
                userId: workoutHistory.userId,
                workoutPlanId: workoutHistory.workoutPlanId,
                planDayIndex: workoutHistory.planDayIndex,
                completedDate: workoutHistory.completedDate,
                exercises: workoutHistory.exercises,
                totalDuration: newDuration, // Updated
                notes: workoutHistory.notes,
                difficultyRating: workoutHistory.difficultyRating
            )
            
            // Save
            WorkoutHistoryService.shared.updateWorkout(updated)
            self.workoutHistory = updated
        }
    }
    
    func formatDuration(_ duration: TimeInterval) -> String {
        let formatter = DateComponentsFormatter()
        formatter.allowedUnits = [.hour, .minute]
        formatter.unitsStyle = .abbreviated
        return formatter.string(from: duration) ?? ""
    }
}

struct StatCard: View {
    let title: String
    let value: String
    let icon: String
    var showEdit: Bool = false
    var onEdit: (() -> Void)? = nil
    
    var body: some View {
        ZStack(alignment: .topTrailing) {
            VStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.title2)
                    .foregroundColor(UfitTheme.accent)
                
                Text(value)
                    .font(.headline)
                    .foregroundColor(UfitTheme.textPrimary)
                
                Text(title)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
            .frame(maxWidth: .infinity)
            .padding()
            
            if showEdit {
                Button(action: { onEdit?() }) {
                    Image(systemName: "pencil.circle.fill")
                        .foregroundColor(UfitTheme.accent)
                        .padding(8)
                }
            }
        }
        .background(UfitTheme.surface)
        .cornerRadius(12)
        .shadow(color: Color.black.opacity(0.05), radius: 4, x: 0, y: 2)
    }
}
