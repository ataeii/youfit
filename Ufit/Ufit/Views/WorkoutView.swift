import SwiftUI

struct WorkoutView: View {
    @State private var latestWorkout: [String: Any]?
    @State private var isLoading = true
    @State private var errorMessage: String?
    @State private var showQuestionnaire = false
    
    // Using Item-based presentation for robustness
    @State private var trackingSession: TrackingSession?
    @State private var selectedWorkoutHistory: WorkoutHistory?
    
    // Track completed workouts for today
    @State private var completedDayIndices: Set<Int> = []

    struct TrackingSession: Identifiable {
        let id = UUID()
        let exercises: [Exercise]
        let dayIndex: Int
    }

    var body: some View {
        NavigationView {
            ZStack {
                MotivationalBackground()
                
                if isLoading {
                    ProgressView("در حال دریافت برنامه ورزشی...")
                        .progressViewStyle(CircularProgressViewStyle(tint: UfitTheme.accent))
                        .foregroundColor(UfitTheme.textSecondary)
                } else if let workout = latestWorkout {
                    ScrollView {
                        VStack(alignment: .leading, spacing: 20) {
                            HStack {
                                Text("آخرین برنامه")
                                    .font(.title2)
                                    .fontWeight(.bold)
                                    .foregroundColor(UfitTheme.textPrimary)
                                Spacer()
                                Image(systemName: "flame.fill")
                                    .foregroundColor(UfitTheme.accent)
                                    .font(.title2)
                            }
                            .padding(.horizontal)
                            
                            ForEach(0..<getDays(from: workout).count, id: \.self) { index in
                                DaySection(
                                    dayData: getDays(from: workout)[index],
                                    isCompleted: completedDayIndices.contains(index),
                                    onStartWorkout: { exercises in
                                        // Mark this index as potentially being completed after return
                                        startWorkout(with: exercises, dayIndex: index)
                                    },
                                    onViewDetails: {
                                         // Find the workout history for this day
                                         // We look for the most recent one matching this index
                                         let history = WorkoutHistoryService.shared.workoutHistory
                                         if let match = history.first(where: { $0.planDayIndex == index }) {
                                             selectedWorkoutHistory = match
                                         } else {
                                             // Fallback: try to match by date if today?
                                             // Or show error? For now just ignore if not found (shouldn't happen if isCompleted is true)
                                         }
                                    }
                                )
                            }
                        }
                        .padding(.vertical)
                        .padding(.top, 100) //  Increased padding for Navigation Bar
                        .padding(.bottom, 80) // Add padding for TabBar
                    }
                } else {
                    // Empty State with Call to Action
                    VStack(spacing: 30) {
                        Spacer()
                        
                        Image(systemName: "dumbbell.fill")
                            .font(.system(size: 80))
                            .foregroundColor(UfitTheme.surface)
                        
                        Text("هنوز برنامه ورزشی ندارید؟")
                            .font(.title3)
                            .fontWeight(.bold)
                            .foregroundColor(UfitTheme.textPrimary)
                        
                        Text("با پاسخ به ۳ سوال، هوش مصنوعی برنامه اختصاصی شما را می‌سازد.")
                            .font(.subheadline)
                            .foregroundColor(UfitTheme.textSecondary)
                            .multilineTextAlignment(.center)
                            .padding(.horizontal)
                        
                        Button(action: { showQuestionnaire = true }) {
                            HStack {
                                Image(systemName: "wand.and.stars")
                                Text("ساخت برنامه جدید")
                            }
                        }
                        .buttonStyle(PrimaryButtonStyle())
                        .padding(.horizontal, 40)
                        
                        Spacer()
                    }
                    .sheet(isPresented: $showQuestionnaire) {
                        QuestionnaireView(isPresented: $showQuestionnaire, onPlanGenerated: {
                            fetchLatestWorkout()
                        })
                    }
                }
            }
            .navigationTitle("تمرینات")
            .navigationBarTitleDisplayMode(.inline)
            .navigationBarItems(
                leading: leadingButton,
                trailing: shareButton
            )
            .sheet(isPresented: $showQuestionnaire) {
                QuestionnaireView(isPresented: $showQuestionnaire, onPlanGenerated: {
                    fetchLatestWorkout()
                })
            }
            .sheet(item: $selectedWorkoutHistory) { history in
                WorkoutHistoryDetailView(workoutHistory: history)
            }
            .onAppear {
                fetchLatestWorkout()
                checkIfDaysCompleted()
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .fullScreenCover(item: $trackingSession, onDismiss: {
            // Refresh completion status when returning from tracking
            checkIfDaysCompleted()
            
            // Also refresh overall stats in background
            Task {
                await WorkoutHistoryService.shared.syncWithCloud()
            }
        }) { session in
            WorkoutTrackingView(exercises: session.exercises, dayIndex: session.dayIndex)
        }
    }
    
    // Extracted view to help compiler inference
    @ViewBuilder
    var leadingButton: some View {
        if latestWorkout != nil {
            Button(action: { showQuestionnaire = true }) {
                Image(systemName: "arrow.clockwise")
                    .foregroundColor(UfitTheme.accent)
            }
        }
    }

    @ViewBuilder
    var shareButton: some View {
        if latestWorkout != nil {
            Button(action: {
                if let workout = latestWorkout {
                    shareWorkoutPlan(workout)
                }
            }) {
                Image(systemName: "square.and.arrow.up")
                    .foregroundColor(UfitTheme.accent)
            }
        }
    }

    
    // Helper function to extract days from workout dictionary
    func getDays(from workout: [String: Any]) -> [[String: Any]] {
        guard let plan = workout["plan"] as? [String: Any] else {

            return []
        }
        

        
        // Handle both structure formats (direct days vs weeks -> days)
        if let weeks = plan["weeks"] as? [[String: Any]] {

            if let firstWeek = weeks.first,
               let days = firstWeek["days"] as? [[String: Any]] {

                return days
            }
        } else if let directDays = plan["days"] as? [[String: Any]] {

            return directDays
        }
        

        return []
    }
    
    func checkIfDaysCompleted() {
        guard let workout = latestWorkout else { return }
        _ = getDays(from: workout)
        var completed = Set<Int>()
        
        let history = WorkoutHistoryService.shared.workoutHistory
        let calendar = Calendar.current
        
        // Robust logic using planDayIndex
        // Also look for recent workouts (last 7 days?) to show as completed in the current view?
        // Or just today?
        // Usually "completion" in a weekly plan context means "done for this week"
        // Let's look at workouts from the last 7 days.
        
        let recentWorkouts = history.filter {
            guard let days = calendar.dateComponents([.day], from: $0.completedDate, to: Date()).day else { return false }
            return days < 7
        }
        
        for workoutHistory in recentWorkouts {
            if let index = workoutHistory.planDayIndex {
                completed.insert(index)
            } else {
                 // Fallback for old data or data without index (backward compatibility)
                 // If a workout was done TODAY, and has no index, maybe we shouldn't guess,
                 // to avoid the bug the user reported.
                 // OR, strictly only match if exercises match exactly.
            }
        }
        
        self.completedDayIndices = completed
    }

    func shareWorkoutPlan(_ workout: [String: Any]) {
        var text = "برنامه تمرینی من در Ufit:\n"
        let days = getDays(from: workout)
        for day in days {
            if let name = day["dayName"] as? String {
                text += "\n\(name):\n"
            }
            if let workouts = day["workouts"] as? [[String: Any]] {
                for w in workouts {
                    if let wName = w["name"] as? String {
                        text += "- \(wName)\n"
                    }
                }
            }
        }
        
        let av = UIActivityViewController(activityItems: [text], applicationActivities: nil)
        
        if let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
           let rootVC = windowScene.windows.first?.rootViewController {
            rootVC.present(av, animated: true, completion: nil)
        }
    }
    
    func fetchLatestWorkout() {
        Task {
            do {
                guard let userId = AuthenticationService.shared.currentUserId else {
                    self.errorMessage = "کاربر وارد نشده است"
                    self.isLoading = false
                    return
                }
                
                self.latestWorkout = try await FirestoreService.shared.getLatestWorkoutPlan(userId: userId)
                
                // Success: data is already bound to @State
                self.isLoading = false
            } catch {
                self.errorMessage = "خطا در دریافت برنامه: \(error.localizedDescription)"
                self.isLoading = false
            }
        }
    }
    
    func startWorkout(with exercises: [Exercise], dayIndex: Int) {
        self.trackingSession = TrackingSession(exercises: exercises, dayIndex: dayIndex)
    }
}

struct DaySection: View {
    let dayData: [String: Any]
    var isCompleted: Bool = false
    var onStartWorkout: (([Exercise]) -> Void)? = nil
    var onViewDetails: (() -> Void)? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            // Header
            HStack {
                Text(dayData["dayName"] as? String ?? "روز")
                    .font(.headline)
                    .foregroundColor(UfitTheme.textPrimary)
                Spacer()
                if isCompleted {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(UfitTheme.success)
                        .font(.title3)
                }
            }
            .padding()
            .background(UfitTheme.surface.opacity(0.8))
            
            Divider().background(Color.gray.opacity(0.3))
            
            // Start Workout / View Details Button
            if let workouts = dayData["workouts"] as? [[String: Any]], !workouts.isEmpty {
                HStack(spacing: 10) {
                    if isCompleted {
                         // View Details Button
                        Button(action: {
                            onViewDetails?()
                        }) {
                            HStack {
                                Image(systemName: "doc.text.magnifyingglass")
                                Text("مشاهده جزئیات")
                                    .fontWeight(.bold)
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(UfitTheme.surfaceSecondary)
                            .foregroundColor(UfitTheme.accent)
                            .cornerRadius(12)
                        }
                    } else {
                        // Start Button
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
                            HStack {
                                Image(systemName: "play.circle.fill")
                                Text("شروع تمرین")
                                    .fontWeight(.bold)
                            }
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(UfitTheme.accent)
                            .foregroundColor(UfitTheme.surface)
                            .cornerRadius(12)
                        }
                        .padding(.bottom, 8)
                    }
                }
                .padding(.horizontal)
                .padding(.top, 16)
            }

            
            // Exercises (called "workouts" in the Gemini response)
            if let workouts = dayData["workouts"] as? [[String: Any]] {
                VStack(spacing: 0) {
                    ForEach(0..<workouts.count, id: \.self) { index in
                        ExerciseRow(exerciseData: workouts[index])
                        if index < workouts.count - 1 {
                            Divider().background(Color.gray.opacity(0.2))
                                .padding(.leading)
                        }
                    }
                }
                .padding(.vertical, 8)
            } else {
                // Debug: Show what keys are actually present
                Text("No workouts found. Keys: \(dayData.keys.joined(separator: ", "))")
                    .font(.caption)
                    .foregroundColor(.red)
                    .padding()
            }
        }
        .background(UfitTheme.surface)
        .cornerRadius(12)
        .padding(.horizontal)
    }
}

struct ExerciseRow: View {
    let exerciseData: [String: Any]
    @State private var isExpanded = false
    
    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            // Main row (always visible)
            Button(action: { withAnimation { isExpanded.toggle() } }) {
                HStack(spacing: 15) {
                    // Number Circle
                    ZStack {
                        Circle()
                            .stroke(UfitTheme.accent, lineWidth: 2)
                            .frame(width: 36, height: 36)
                        
                        Text("\(exerciseData["sets"] as? Int ?? 0)")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(UfitTheme.accent)
                    }
                    
                    VStack(alignment: .leading, spacing: 4) {
                        // Persian name if available, otherwise English
                        Text(exerciseData["name"] as? String ?? exerciseData["nameEn"] as? String ?? "Exercise")
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(UfitTheme.textPrimary)
                        
                        HStack(spacing: 8) {
                            Text("\(exerciseData["reps"] as? String ?? "0") تکرار")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            
                            if let rest = exerciseData["restSeconds"] as? Int {
                                Text("•")
                                    .foregroundColor(UfitTheme.textSecondary)
                                Text("\(rest)s استراحت")
                                    .font(.caption)
                                    .foregroundColor(UfitTheme.textSecondary)
                            }
                        }
                    }
                    
                    Spacer()
                    
                    Image(systemName: isExpanded ? "chevron.up" : "chevron.down")
                        .foregroundColor(UfitTheme.accent)
                        .font(.caption)
                }
                .padding(.horizontal)
                .padding(.vertical, 12)
            }
            .buttonStyle(PlainButtonStyle())
            
            // Expanded details
            if isExpanded {
                VStack(alignment: .leading, spacing: 12) {
                    Divider()
                        .background(Color.gray.opacity(0.3))
                        .padding(.horizontal)
                    
                    // Description
                    if let description = exerciseData["description"] as? String, !description.isEmpty {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("توضیحات")
                                .font(.caption)
                                .fontWeight(.semibold)
                                .foregroundColor(UfitTheme.accent)
                            Text(description)
                                .font(.subheadline)
                                .foregroundColor(UfitTheme.textPrimary)
                        }
                        .padding(.horizontal)
                    }
                    
                    // Video link - Always use YouTube Search for reliability
                    Link(destination: URL(string: "https://www.youtube.com/results?search_query=\(exerciseData["name"] as? String ?? "")") ?? URL(string: "https://www.youtube.com")!) {
                        HStack {
                            Image(systemName: "play.circle.fill")
                            Text("جستجو ویدیو در یوتیوب")
                                .font(.subheadline)
                        }
                        .foregroundColor(UfitTheme.accent)
                    }
                    .padding(.horizontal)
                    
                    // Common Mistakes
                    if let mistakes = exerciseData["commonMistakes"] as? [String], !mistakes.isEmpty {
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Image(systemName: "exclamationmark.triangle.fill")
                                    .foregroundColor(.orange)
                                    .font(.caption)
                                Text("اشتباهات رایج")
                                    .font(.caption)
                                    .fontWeight(.semibold)
                                    .foregroundColor(.orange)
                            }
                            ForEach(mistakes.indices, id: \.self) { index in
                                HStack(alignment: .top, spacing: 6) {
                                    Text("•")
                                        .foregroundColor(UfitTheme.textSecondary)
                                    Text(mistakes[index])
                                        .font(.caption)
                                        .foregroundColor(UfitTheme.textPrimary)
                                }
                            }
                        }
                        .padding(.horizontal)
                    }
                    
                    // Injury Warnings
                    if let warnings = exerciseData["injuryWarnings"] as? [String], !warnings.isEmpty {
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Image(systemName: "cross.circle.fill")
                                    .foregroundColor(.red)
                                    .font(.caption)
                                Text("هشدارهای آسیب")
                                    .font(.caption)
                                    .fontWeight(.semibold)
                                    .foregroundColor(.red)
                            }
                            ForEach(warnings.indices, id: \.self) { index in
                                HStack(alignment: .top, spacing: 6) {
                                    Text("•")
                                        .foregroundColor(UfitTheme.textSecondary)
                                    Text(warnings[index])
                                        .font(.caption)
                                        .foregroundColor(UfitTheme.textPrimary)
                                }
                            }
                        }
                        .padding(.horizontal)
                    }
                }
                .padding(.bottom, 12)
                .transition(.opacity)
            }
        }
    }
}
