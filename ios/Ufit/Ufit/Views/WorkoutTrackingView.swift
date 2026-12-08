import SwiftUI

// MARK: - ViewModel
@MainActor
class WorkoutTrackingViewModel: ObservableObject {
    @Published var exercises: [Exercise]
    @Published var userNotes: String
    @Published var showCompletion = false
    @Published var showQuitAlert = false

    let startTime: Date
    let dayIndex: Int
    let existingHistory: WorkoutHistory?
    private let historyService = WorkoutHistoryService.shared

    var progress: Double {
        Double(exercises.filter { $0.isCompleted }.count) / Double(max(exercises.count, 1))
    }

    var completedCount: Int { exercises.filter { $0.isCompleted }.count }
    var totalCount: Int { exercises.count }

    init(exercises: [Exercise], dayIndex: Int, existingHistory: WorkoutHistory? = nil) {
        self.dayIndex = dayIndex
        self.existingHistory = existingHistory

        if let history = existingHistory {
            startTime = history.completedDate.addingTimeInterval(-history.totalDuration)
            userNotes = history.notes ?? ""
            self.exercises = exercises.map { ex in
                var m = ex
                if let h = history.exercises.first(where: { $0.exerciseName == ex.name }) {
                    m.isCompleted = h.isCompleted
                }
                return m
            }
        } else {
            startTime = Date()
            userNotes = ""
            self.exercises = exercises
        }
    }

    func completeWorkout() {
        let data = exercises.map { ex in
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
            let updated = WorkoutHistory(
                id: existing.id, userId: existing.userId,
                workoutPlanId: existing.workoutPlanId, planDayIndex: existing.planDayIndex,
                completedDate: existing.completedDate,
                exercises: data, totalDuration: duration,
                notes: note, difficultyRating: existing.difficultyRating
            )
            historyService.updateWorkout(updated)
        } else {
            let history = WorkoutHistory(
                userId: AuthenticationService.shared.currentUserId ?? "unknown",
                workoutPlanId: nil, planDayIndex: dayIndex,
                completedDate: Date(), exercises: data,
                totalDuration: duration, notes: note
            )
            historyService.saveWorkout(history)
        }
        HapticManager.shared.notification(type: .success)
        showCompletion = true
    }
}

// MARK: - WorkoutTrackingView
struct WorkoutTrackingView: View {
    @Environment(\.presentationMode) var presentationMode
    @StateObject private var vm: WorkoutTrackingViewModel

    init(exercises: [Exercise], dayIndex: Int, existingHistory: WorkoutHistory? = nil) {
        _vm = StateObject(wrappedValue: WorkoutTrackingViewModel(
            exercises: exercises, dayIndex: dayIndex, existingHistory: existingHistory))
    }

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.ignoresSafeArea()

                VStack(spacing: 0) {
                    // Progress header
                    progressHeader

                    // Exercise list
                    ScrollView(showsIndicators: false) {
                        LazyVStack(spacing: 10) {
                            ForEach($vm.exercises) { $exercise in
                                ExerciseTrackingCard(exercise: $exercise)
                            }

                            // Notes
                            notesCard

                            Spacer().frame(height: 100)
                        }
                        .padding(.top, 12)
                    }
                }

                // Floating complete button
                VStack {
                    Spacer()
                    completeButton
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { vm.showQuitAlert = true }) {
                        Image(systemName: "xmark")
                            .foregroundColor(UfitTheme.textSecondary)
                    }
                }
                ToolbarItem(placement: .principal) {
                    Text(vm.startTime, style: .timer)
                        .font(.system(.headline, design: .monospaced))
                        .foregroundColor(UfitTheme.textPrimary)
                }
            }
            .alert(isPresented: $vm.showQuitAlert) {
                Alert(
                    title: Text(vm.existingHistory != nil ? "لغو ویرایش" : "لغو تمرین"),
                    message: Text("آیا مطمئن هستید؟ تغییرات ذخیره نخواهد شد."),
                    primaryButton: .destructive(Text("بله")) {
                        presentationMode.wrappedValue.dismiss()
                    },
                    secondaryButton: .cancel(Text("خیر"))
                )
            }
            .sheet(isPresented: $vm.showCompletion) {
                WorkoutCompletionView(
                    completedCount: vm.completedCount,
                    totalCount: vm.totalCount,
                    dismissAction: {
                        vm.showCompletion = false
                        presentationMode.wrappedValue.dismiss()
                    }
                )
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .navigationViewStyle(StackNavigationViewStyle())
    }

    // MARK: - Subviews

    private var progressHeader: some View {
        HStack(spacing: 16) {
            VStack(alignment: .leading, spacing: 4) {
                Text(vm.existingHistory != nil ? "ویرایش تمرین" : "در حال تمرین")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                Text("\(vm.completedCount) از \(vm.totalCount) حرکت")
                    .font(.headline)
                    .foregroundColor(UfitTheme.textPrimary)
            }
            Spacer()
            CircularProgressView(progress: vm.progress, lineWidth: 5)
                .frame(width: 48, height: 48)
                .overlay(
                    Text("\(Int(vm.progress * 100))%")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundColor(UfitTheme.accent)
                )
        }
        .padding(.horizontal, UfitTheme.padding)
        .padding(.vertical, 14)
        .background(UfitTheme.surface)
        .overlay(
            Rectangle().frame(height: 1).foregroundColor(UfitTheme.borderSubtle),
            alignment: .bottom
        )
    }

    private var notesCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            Label("یادداشت تمرین", systemImage: "note.text")
                .font(.subheadline.weight(.semibold))
                .foregroundColor(UfitTheme.textPrimary)

            TextEditor(text: $vm.userNotes)
                .frame(height: 90)
                .padding(10)
                .background(UfitTheme.surfaceSecondary)
                .cornerRadius(UfitTheme.cornerRadiusSmall)
                .foregroundColor(UfitTheme.textPrimary)
                .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusSmall)
                    .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        }
        .padding()
        .cardStyle()
        .padding(.horizontal)
    }

    private var completeButton: some View {
        Button(action: vm.completeWorkout) {
            HStack(spacing: 8) {
                Image(systemName: "checkmark.seal.fill")
                Text(vm.existingHistory != nil ? "ذخیره تغییرات" : "پایان تمرین و ثبت")
            }
        }
        .buttonStyle(PrimaryButtonStyle())
        .padding(.horizontal)
        .padding(.bottom, 28)
        .background(
            LinearGradient(colors: [.clear, UfitTheme.background], startPoint: .top, endPoint: .bottom)
                .frame(height: 100)
        )
    }
}

// MARK: - ExerciseTrackingCard
struct ExerciseTrackingCard: View {
    @Binding var exercise: Exercise
    @State private var isExpanded = false

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 14) {
                ExerciseCheckbox(isCompleted: $exercise.isCompleted)

                VStack(alignment: .leading, spacing: 4) {
                    Text(exercise.name)
                        .font(.headline)
                        .foregroundColor(exercise.isCompleted ? UfitTheme.textSecondary : UfitTheme.textPrimary)
                        .strikethrough(exercise.isCompleted, color: UfitTheme.textSecondary)

                    Text("\(exercise.sets) ست × \(exercise.reps)")
                        .font(.subheadline)
                        .foregroundColor(exercise.isCompleted ? UfitTheme.textTertiary : UfitTheme.accent)
                }

                Spacer()

                Button(action: { withAnimation(.spring(response: 0.3)) { isExpanded.toggle() } }) {
                    Image(systemName: "chevron.down")
                        .rotationEffect(.degrees(isExpanded ? 180 : 0))
                        .foregroundColor(UfitTheme.textTertiary)
                        .padding(8)
                }
            }
            .padding()

            if isExpanded {
                Divider().background(UfitTheme.borderSubtle)

                VStack(alignment: .leading, spacing: 10) {
                    if !exercise.commonMistakes.isEmpty {
                        VStack(alignment: .leading, spacing: 6) {
                            Label("اشتباهات رایج", systemImage: "exclamationmark.triangle")
                                .font(.caption.weight(.semibold))
                                .foregroundColor(UfitTheme.warning)
                            ForEach(exercise.commonMistakes, id: \.self) { mistake in
                                HStack(alignment: .top, spacing: 6) {
                                    Circle().fill(UfitTheme.warning.opacity(0.6))
                                        .frame(width: 5, height: 5).padding(.top, 5)
                                    Text(mistake).font(.caption).foregroundColor(UfitTheme.textSecondary)
                                }
                            }
                        }
                    }

                    if !exercise.videoUrl.isEmpty, let url = URL(string: exercise.videoUrl) {
                        Link(destination: url) {
                            Label("مشاهده ویدیو آموزشی", systemImage: "play.circle.fill")
                                .font(.caption.weight(.medium))
                                .foregroundColor(UfitTheme.accent)
                        }
                    }
                }
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(UfitTheme.surfaceSecondary.opacity(0.5))
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(exercise.isCompleted ? UfitTheme.accentBorder : UfitTheme.borderSubtle, lineWidth: 1))
        .shadow(color: exercise.isCompleted ? UfitTheme.accentShadow : UfitTheme.cardShadow, radius: 6, x: 0, y: 3)
        .padding(.horizontal)
        .opacity(exercise.isCompleted ? 0.65 : 1.0)
        .animation(.spring(response: 0.3), value: exercise.isCompleted)
    }
}

// MARK: - WorkoutCompletionView
struct WorkoutCompletionView: View {
    let completedCount: Int
    let totalCount: Int
    var dismissAction: () -> Void

    @State private var appeared = false

    var body: some View {
        ZStack {
            UfitTheme.background.ignoresSafeArea()

            VStack(spacing: 32) {
                Spacer()

                // Trophy + glow
                ZStack {
                    Circle()
                        .fill(UfitTheme.accentDim)
                        .frame(width: 130, height: 130)
                        .overlay(Circle().stroke(UfitTheme.accentBorder, lineWidth: 1.5))
                        .scaleEffect(appeared ? 1 : 0.6)
                        .opacity(appeared ? 1 : 0)

                    Image(systemName: "trophy.fill")
                        .font(.system(size: 52))
                        .foregroundColor(UfitTheme.warning)
                        .scaleEffect(appeared ? 1 : 0.5)
                        .opacity(appeared ? 1 : 0)
                }
                .animation(.spring(response: 0.5, dampingFraction: 0.65).delay(0.1), value: appeared)

                VStack(spacing: 10) {
                    Text("خسته نباشید!")
                        .font(.title.weight(.bold))
                        .foregroundColor(UfitTheme.textPrimary)
                        .opacity(appeared ? 1 : 0)
                        .animation(.easeOut(duration: 0.5).delay(0.3), value: appeared)

                    Text("تمرین شما با موفقیت ثبت شد")
                        .font(.subheadline)
                        .foregroundColor(UfitTheme.textSecondary)
                        .opacity(appeared ? 1 : 0)
                        .animation(.easeOut(duration: 0.5).delay(0.4), value: appeared)

                    HStack(spacing: 16) {
                        statPill(value: "\(completedCount)", label: "حرکت انجام شده", color: UfitTheme.accent)
                        statPill(value: "\(totalCount - completedCount)", label: "رد شده", color: UfitTheme.textSecondary)
                    }
                    .opacity(appeared ? 1 : 0)
                    .animation(.easeOut(duration: 0.5).delay(0.5), value: appeared)
                }

                Button(action: dismissAction) {
                    Text("بازگشت به خانه")
                }
                .buttonStyle(PrimaryButtonStyle())
                .padding(.horizontal, 40)
                .opacity(appeared ? 1 : 0)
                .animation(.easeOut(duration: 0.5).delay(0.6), value: appeared)

                Spacer()
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .onAppear { appeared = true }
    }

    private func statPill(value: String, label: String, color: Color) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.title2.weight(.bold))
                .foregroundColor(color)
            Text(label)
                .font(.caption)
                .foregroundColor(UfitTheme.textSecondary)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 12)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(color.opacity(0.2), lineWidth: 1))
    }
}
