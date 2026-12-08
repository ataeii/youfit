import SwiftUI

// MARK: - ViewModel
@MainActor
class WorkoutViewModel: ObservableObject {
    @Published var latestWorkout: [String: Any]?
    @Published var isLoading = true
    @Published var errorMessage: String?
    @Published var completedDayIndices: Set<Int> = []
    @Published var trackingSession: TrackingSession?
    @Published var selectedWorkoutHistory: WorkoutHistory?
    @Published var showQuestionnaire = false

    struct TrackingSession: Identifiable {
        let id = UUID()
        let exercises: [Exercise]
        let dayIndex: Int
    }

    func load() {
        Task {
            do {
                guard let userId = AuthenticationService.shared.currentUserId else {
                    errorMessage = "کاربر وارد نشده است"
                    isLoading = false
                    return
                }
                latestWorkout = try await FirestoreService.shared.getLatestWorkoutPlan(userId: userId)
                isLoading = false
                checkCompletedDays()
            } catch {
                errorMessage = error.localizedDescription
                isLoading = false
            }
        }
    }

    func checkCompletedDays() {
        guard latestWorkout != nil else { return }
        let calendar = Calendar.current
        let recent = WorkoutHistoryService.shared.workoutHistory.filter {
            (calendar.dateComponents([.day], from: $0.completedDate, to: Date()).day ?? 8) < 7
        }
        completedDayIndices = Set(recent.compactMap { $0.planDayIndex })
    }

    func getDays(from workout: [String: Any]) -> [[String: Any]] {
        guard let plan = workout["plan"] as? [String: Any] else { return [] }
        if let weeks = plan["weeks"] as? [[String: Any]],
           let days = weeks.first?["days"] as? [[String: Any]] { return days }
        return plan["days"] as? [[String: Any]] ?? []
    }

    func startWorkout(exercises: [Exercise], dayIndex: Int) {
        trackingSession = TrackingSession(exercises: exercises, dayIndex: dayIndex)
    }

    func onTrackingDismiss() {
        checkCompletedDays()
        Task { await WorkoutHistoryService.shared.syncWithCloud() }
    }

    func shareWorkout() {
        guard let workout = latestWorkout else { return }
        var text = "برنامه تمرینی من در Ufit:\n"
        for day in getDays(from: workout) {
            if let name = day["dayName"] as? String { text += "\n\(name):\n" }
            for w in (day["workouts"] as? [[String: Any]] ?? []) {
                if let n = w["name"] as? String { text += "- \(n)\n" }
            }
        }
        let av = UIActivityViewController(activityItems: [text], applicationActivities: nil)
        if let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
           let vc = scene.windows.first?.rootViewController {
            vc.present(av, animated: true)
        }
    }

    func selectHistory(forDayIndex index: Int) {
        if let match = WorkoutHistoryService.shared.workoutHistory.first(where: { $0.planDayIndex == index }) {
            selectedWorkoutHistory = match
        }
    }
}

// MARK: - WorkoutView
struct WorkoutView: View {
    @StateObject private var vm = WorkoutViewModel()

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.ignoresSafeArea()

                if vm.isLoading {
                    loadingState
                } else if let workout = vm.latestWorkout {
                    workoutList(workout)
                } else {
                    emptyState
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("تمرینات")
                        .font(.headline.weight(.bold))
                        .foregroundColor(UfitTheme.textPrimary)
                }
                if vm.latestWorkout != nil {
                    ToolbarItem(placement: .navigationBarLeading) {
                        Button(action: { vm.showQuestionnaire = true }) {
                            Image(systemName: "arrow.clockwise")
                                .foregroundColor(UfitTheme.accent)
                        }
                    }
                    ToolbarItem(placement: .navigationBarTrailing) {
                        Button(action: vm.shareWorkout) {
                            Image(systemName: "square.and.arrow.up")
                                .foregroundColor(UfitTheme.accent)
                        }
                    }
                }
            }
            .sheet(isPresented: $vm.showQuestionnaire) {
                QuestionnaireView(isPresented: $vm.showQuestionnaire, onPlanGenerated: { vm.load() })
            }
            .sheet(item: $vm.selectedWorkoutHistory) { history in
                WorkoutHistoryDetailView(workoutHistory: history)
            }
            .onAppear { vm.load() }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .fullScreenCover(item: $vm.trackingSession, onDismiss: vm.onTrackingDismiss) { session in
            WorkoutTrackingView(exercises: session.exercises, dayIndex: session.dayIndex)
        }
    }

    // MARK: States

    private var loadingState: some View {
        VStack(spacing: 16) {
            ProgressView()
                .progressViewStyle(CircularProgressViewStyle(tint: UfitTheme.accent))
                .scaleEffect(1.3)
            Text("در حال دریافت برنامه...")
                .font(.subheadline)
                .foregroundColor(UfitTheme.textSecondary)
        }
    }

    private var emptyState: some View {
        VStack(spacing: 28) {
            Spacer()

            ZStack {
                Circle()
                    .fill(UfitTheme.accentDim)
                    .frame(width: 120, height: 120)
                    .overlay(Circle().stroke(UfitTheme.accentBorder, lineWidth: 1))
                Image(systemName: "dumbbell.fill")
                    .font(.system(size: 44))
                    .foregroundColor(UfitTheme.accent)
            }

            VStack(spacing: 10) {
                Text("هنوز برنامه‌ای ندارید")
                    .font(.title3.weight(.bold))
                    .foregroundColor(UfitTheme.textPrimary)
                Text("هوش مصنوعی با پاسخ به چند سوال، برنامه اختصاصی شما را می‌سازد.")
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.textSecondary)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 32)
            }

            Button(action: { vm.showQuestionnaire = true }) {
                HStack(spacing: 8) {
                    Image(systemName: "wand.and.stars")
                    Text("ساخت برنامه هوشمند")
                }
            }
            .buttonStyle(PrimaryButtonStyle())
            .padding(.horizontal, 40)

            Spacer()
        }
        .sheet(isPresented: $vm.showQuestionnaire) {
            QuestionnaireView(isPresented: $vm.showQuestionnaire, onPlanGenerated: { vm.load() })
        }
    }

    private func workoutList(_ workout: [String: Any]) -> some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 14) {
                // Header strip
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("آخرین برنامه")
                            .font(.title3.weight(.bold))
                            .foregroundColor(UfitTheme.textPrimary)
                        let days = vm.getDays(from: workout)
                        Text("\(days.count) روز تمرینی")
                            .font(.caption)
                            .foregroundColor(UfitTheme.textSecondary)
                    }
                    Spacer()
                    HStack(spacing: 6) {
                        Image(systemName: "bolt.fill")
                        Text("\(vm.completedDayIndices.count) تکمیل شده")
                    }
                    .accentTag()
                }
                .padding(.horizontal)
                .padding(.top, 4)

                ForEach(Array(vm.getDays(from: workout).enumerated()), id: \.offset) { index, dayData in
                    DaySection(
                        dayData: dayData,
                        dayIndex: index,
                        isCompleted: vm.completedDayIndices.contains(index),
                        onStartWorkout: { exercises in vm.startWorkout(exercises: exercises, dayIndex: index) },
                        onViewDetails: { vm.selectHistory(forDayIndex: index) }
                    )
                }

                Spacer().frame(height: 80)
            }
            .padding(.top, 12)
        }
    }
}

// MARK: - DaySection
struct DaySection: View {
    let dayData: [String: Any]
    let dayIndex: Int
    var isCompleted: Bool = false
    var onStartWorkout: (([Exercise]) -> Void)?
    var onViewDetails: (() -> Void)?

    private var exerciseCount: Int {
        (dayData["workouts"] as? [[String: Any]])?.count ?? 0
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            // Card header
            HStack(spacing: 12) {
                // Day badge
                ZStack {
                    RoundedRectangle(cornerRadius: 10)
                        .fill(isCompleted ? UfitTheme.accentDim : UfitTheme.surfaceSecondary)
                        .frame(width: 44, height: 44)
                        .overlay(RoundedRectangle(cornerRadius: 10)
                            .stroke(isCompleted ? UfitTheme.accentBorder : UfitTheme.borderSubtle, lineWidth: 1))
                    if isCompleted {
                        Image(systemName: "checkmark")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(UfitTheme.accent)
                    } else {
                        Text("\(dayIndex + 1)")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(UfitTheme.textSecondary)
                    }
                }

                VStack(alignment: .leading, spacing: 3) {
                    Text(dayData["dayName"] as? String ?? "روز تمرین")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                    HStack(spacing: 12) {
                        Label("\(exerciseCount) حرکت", systemImage: "figure.strengthtraining.traditional")
                            .font(.caption)
                            .foregroundColor(UfitTheme.textSecondary)
                        if isCompleted {
                            Text("انجام شده")
                                .accentTag()
                        }
                    }
                }
                Spacer()
            }
            .padding(.horizontal, UfitTheme.padding)
            .padding(.top, UfitTheme.padding)
            .padding(.bottom, 12)

            Divider()
                .background(UfitTheme.borderSubtle)

            // Exercises list
            if let workouts = dayData["workouts"] as? [[String: Any]] {
                VStack(spacing: 0) {
                    ForEach(workouts.indices, id: \.self) { i in
                        ExerciseRow(exerciseData: workouts[i])
                        if i < workouts.count - 1 {
                            Divider()
                                .background(UfitTheme.borderSubtle)
                                .padding(.leading, 56)
                        }
                    }
                }

                Divider().background(UfitTheme.borderSubtle)

                // CTA button
                Group {
                    if isCompleted {
                        Button(action: { onViewDetails?() }) {
                            Label("مشاهده جزئیات", systemImage: "doc.text.magnifyingglass")
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .foregroundColor(UfitTheme.accent)
                        }
                        .background(UfitTheme.accentDim)
                    } else {
                        Button(action: {
                            let exercises = workouts.compactMap { dict -> Exercise? in
                                guard let name = dict["name"] as? String ?? dict["nameEn"] as? String,
                                      let sets = dict["sets"] as? Int else { return nil }
                                return Exercise(
                                    name: name,
                                    nameEn: dict["nameEn"] as? String ?? name,
                                    description: dict["description"] as? String ?? "",
                                    videoUrl: dict["videoUrl"] as? String ?? "",
                                    sets: sets,
                                    reps: dict["reps"] as? String ?? "10",
                                    restSeconds: dict["restSeconds"] as? Int ?? 60,
                                    commonMistakes: dict["commonMistakes"] as? [String] ?? [],
                                    injuryWarnings: dict["injuryWarnings"] as? [String] ?? []
                                )
                            }
                            onStartWorkout?(exercises)
                        }) {
                            Label("شروع تمرین", systemImage: "play.fill")
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .foregroundColor(.white)
                                .background(UfitTheme.primaryGradient)
                        }
                    }
                }
                .font(.subheadline.weight(.semibold))
                .cornerRadius(0)
            }
        }
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadiusLarge)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusLarge)
            .stroke(isCompleted ? UfitTheme.accentBorder : UfitTheme.borderSubtle, lineWidth: 1))
        .shadow(color: isCompleted ? UfitTheme.accentShadow : UfitTheme.cardShadow, radius: 8, x: 0, y: 4)
        .padding(.horizontal)
        .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusLarge))
    }
}

// MARK: - ExerciseRow
struct ExerciseRow: View {
    let exerciseData: [String: Any]
    @State private var isExpanded = false

    var body: some View {
        VStack(spacing: 0) {
            Button(action: { withAnimation(.spring(response: 0.3, dampingFraction: 0.8)) { isExpanded.toggle() } }) {
                HStack(spacing: 14) {
                    // Sets badge
                    ZStack {
                        Circle()
                            .fill(UfitTheme.accentDim)
                            .frame(width: 36, height: 36)
                            .overlay(Circle().stroke(UfitTheme.accentBorder, lineWidth: 1))
                        Text("\(exerciseData["sets"] as? Int ?? 0)")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(UfitTheme.accent)
                    }

                    VStack(alignment: .leading, spacing: 3) {
                        Text(exerciseData["name"] as? String ?? exerciseData["nameEn"] as? String ?? "حرکت")
                            .font(.subheadline.weight(.semibold))
                            .foregroundColor(UfitTheme.textPrimary)
                            .lineLimit(1)

                        HStack(spacing: 10) {
                            Text("\(exerciseData["reps"] as? String ?? "0") تکرار")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            if let rest = exerciseData["restSeconds"] as? Int {
                                HStack(spacing: 3) {
                                    Image(systemName: "timer")
                                        .font(.system(size: 9))
                                    Text("\(rest)s")
                                }
                                .font(.caption)
                                .foregroundColor(UfitTheme.textTertiary)
                            }
                        }
                    }

                    Spacer()

                    Image(systemName: "chevron.down")
                        .font(.caption.weight(.semibold))
                        .foregroundColor(UfitTheme.textTertiary)
                        .rotationEffect(.degrees(isExpanded ? 180 : 0))
                        .animation(.spring(response: 0.3), value: isExpanded)
                }
                .padding(.horizontal, UfitTheme.padding)
                .padding(.vertical, 12)
                .contentShape(Rectangle())
            }
            .buttonStyle(PlainButtonStyle())

            if isExpanded {
                VStack(alignment: .leading, spacing: 12) {
                    Divider().background(UfitTheme.borderSubtle)

                    if let desc = exerciseData["description"] as? String, !desc.isEmpty {
                        Text(desc)
                            .font(.caption)
                            .foregroundColor(UfitTheme.textSecondary)
                            .padding(.horizontal, UfitTheme.padding)
                    }

                    Link(destination: URL(string: "https://www.youtube.com/results?search_query=\(exerciseData["name"] as? String ?? "")")
                            ?? URL(string: "https://www.youtube.com")!) {
                        Label("جستجو ویدیو در یوتیوب", systemImage: "play.circle.fill")
                            .font(.caption.weight(.medium))
                            .foregroundColor(UfitTheme.accent)
                    }
                    .padding(.horizontal, UfitTheme.padding)

                    if let mistakes = exerciseData["commonMistakes"] as? [String], !mistakes.isEmpty {
                        infoList(title: "اشتباهات رایج", icon: "exclamationmark.triangle.fill",
                                 color: UfitTheme.warning, items: mistakes)
                    }
                    if let warnings = exerciseData["injuryWarnings"] as? [String], !warnings.isEmpty {
                        infoList(title: "هشدارهای آسیب", icon: "cross.circle.fill",
                                 color: UfitTheme.error, items: warnings)
                    }
                }
                .padding(.bottom, 12)
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
    }

    private func infoList(title: String, icon: String, color: Color, items: [String]) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Label(title, systemImage: icon)
                .font(.caption.weight(.semibold))
                .foregroundColor(color)
            ForEach(items.indices, id: \.self) { i in
                HStack(alignment: .top, spacing: 6) {
                    Circle().fill(color.opacity(0.5)).frame(width: 5, height: 5).padding(.top, 5)
                    Text(items[i]).font(.caption).foregroundColor(UfitTheme.textSecondary)
                }
            }
        }
        .padding(.horizontal, UfitTheme.padding)
    }
}
