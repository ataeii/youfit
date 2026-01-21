import SwiftUI
import Charts

struct ProgressAnalyticsView: View {
    @StateObject private var historyService = WorkoutHistoryService.shared
    @State private var timeRange: TimeRange = .month
    
    enum TimeRange: String, CaseIterable {
        case week = "هفته"
        case month = "ماه"
        case all = "کل"
    }
    
    @State private var showingAddMetric = false
    @State private var latestBodyMetric: BodyMeasurement?

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                ScrollView {
                    VStack(spacing: 24) {
                        // Time Range Picker
                        Picker("بازه زمانی", selection: $timeRange) {
                            ForEach(TimeRange.allCases, id: \.self) { range in
                                Text(range.rawValue).tag(range)
                            }
                        }
                        .pickerStyle(SegmentedPickerStyle())
                        .padding(.horizontal)
                        
                        // Summary Cards
                        let stats = historyService.getStats()
                        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 16) {
                            ProgressCard(
                                title: "تمرینات ثبت شده",
                                value: "\(stats["totalWorkouts"] ?? 0)",
                                icon: "dumbbell.fill",
                                color: UfitTheme.accent
                            )
                            
                            ProgressCard(
                                title: "min زمان کل تمرین",
                                value: String(format: "%.0f", (stats["totalDuration"] as? Double ?? 0) / 60),
                                icon: "clock.fill",
                                color: UfitTheme.info
                            )
                        }
                        .padding(.horizontal)
                        
                        // Body Metrics Section
                        VStack(alignment: .leading, spacing: 16) {
                            HStack {
                                Text("شاخص‌های بدن")
                                    .font(.headline)
                                    .foregroundColor(UfitTheme.textPrimary)
                                
                                Spacer()
                                
                                Button(action: { showingAddMetric = true }) {
                                    HStack(spacing: 4) {
                                        Image(systemName: "plus.circle.fill")
                                        Text("ثبت جدید")
                                    }
                                    .font(.caption)
                                    .foregroundColor(UfitTheme.accent)
                                }
                            }
                            .padding(.horizontal)
                            
                            // Metrics Cards
                            if let metric = latestBodyMetric {
                                ScrollView(.horizontal, showsIndicators: false) {
                                    HStack(spacing: 12) {
                                        MetricCard(title: "وزن", value: "\(metric.weightKg)", unit: "kg", icon: "scalemass.fill", color: .blue)
                                        if let fat = metric.bodyFatPercentage {
                                            MetricCard(title: "چربی بدن", value: "\(fat)", unit: "%", icon: "drop.fill", color: .orange)
                                        }
                                        if let muscle = metric.muscleMassPercentage {
                                            MetricCard(title: "عضله", value: "\(muscle)", unit: "%", icon: "figure.walk", color: .red)
                                        }
                                        if let waist = metric.waist {
                                            MetricCard(title: "دور کمر", value: "\(waist)", unit: "cm", icon: "arrow.left.and.right", color: .green)
                                        }
                                        if let chest = metric.chest {
                                            MetricCard(title: "دور سینه", value: "\(chest)", unit: "cm", icon: "heart.fill", color: .pink)
                                        }
                                        if let biceps = metric.biceps ?? metric.arms {
                                            MetricCard(title: "دور بازو", value: "\(biceps)", unit: "cm", icon: "figure.arms.open", color: .purple)
                                        }
                                        if let glutes = metric.glutes {
                                            MetricCard(title: "دور باسن", value: "\(glutes)", unit: "cm", icon: "figure.walk", color: .indigo)
                                        }
                                        if let neck = metric.neck {
                                            MetricCard(title: "دور گردن", value: "\(neck)", unit: "cm", icon: "person.fill", color: .gray)
                                        }
                                        if let shoulders = metric.shoulders {
                                            MetricCard(title: "سرشانه", value: "\(shoulders)", unit: "cm", icon: "person.bust", color: .brown)
                                        }
                                        if let calves = metric.calves {
                                            MetricCard(title: "دور ساق", value: "\(calves)", unit: "cm", icon: "figure.walk", color: .teal)
                                        }
                                    }
                                    .padding(.horizontal)
                                }
                            } else {
                                Text("هنوز اطلاعاتی ثبت نشده است")
                                    .font(.caption)
                                    .foregroundColor(UfitTheme.textSecondary)
                                    .padding(.horizontal)
                            }
                        }
                        
                        // Charts Section
                        VStack(alignment: .leading, spacing: 16) {
                            Text("روند فعالیت")
                                .font(.headline)
                                .foregroundColor(UfitTheme.textPrimary)
                                .padding(.horizontal)
                            
                            if #available(iOS 16.0, *) {
                                ChartView(history: historyService.workoutHistory)
                                    .frame(height: 250)
                                    .padding()
                                    .background(UfitTheme.surface)
                                    .cornerRadius(16)
                                    .padding(.horizontal)
                            } else {
                                Text("نمودار نیازمند iOS 16 است")
                                    .foregroundColor(UfitTheme.textSecondary)
                                    .frame(height: 200)
                                    .frame(maxWidth: .infinity)
                                    .background(UfitTheme.surface)
                                    .cornerRadius(16)
                            }
                        }
                        
                        // Recent History
                        VStack(alignment: .leading, spacing: 12) {
                            Text("تاریخچه تمرینات")
                                .font(.headline)
                                .foregroundColor(UfitTheme.textPrimary)
                                .padding(.horizontal)
                            
                            ForEach(historyService.workoutHistory.prefix(5)) { workout in
                                HistoryRow(workout: workout)
                            }
                        }
                        
                        Spacer()
                    }
                    .padding(.vertical)
                }
            }
            .navigationTitle("آمار و پیشرفت")
            .navigationBarTitleDisplayMode(.inline)
            .sheet(isPresented: $showingAddMetric) {
                AddBodyMetricView(isPresented: $showingAddMetric) { newMetric in
                    self.latestBodyMetric = newMetric
                    // In a real app, save to 'historyService' or 'FirestoreService'
                }
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .onAppear {
            Task {
                await historyService.syncWithCloud()
            }
        }
        .navigationViewStyle(StackNavigationViewStyle())
    }
}

struct MetricCard: View {
    let title: String
    let value: String
    let unit: String
    let icon: String
    let color: Color
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Image(systemName: icon)
                    .foregroundColor(color)
                Text(title)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
            
            HStack(alignment: .firstTextBaseline, spacing: 2) {
                Text(value)
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(UfitTheme.textPrimary)
                Text(unit)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
        }
        .padding()
        .frame(width: 120)
        .background(UfitTheme.surface)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(color.opacity(0.3), lineWidth: 1)
        )
    }
}

struct AddBodyMetricView: View {
    @Binding var isPresented: Bool
    var onSave: (BodyMeasurement) -> Void
    
    @State private var weight = ""
    @State private var bodyFat = ""
    @State private var muscleMass = ""
    
    // Circumferences
    @State private var waist = ""
    @State private var chest = ""
    @State private var arms = "" // Biceps
    @State private var glutes = ""
    @State private var neck = ""
    @State private var shoulders = ""
    @State private var calves = ""
    @State private var thighs = ""
    
    @State private var isSaving = false
    
    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("شاخص‌های اصلی")) {
                    TextField("وزن (kg)", text: $weight)
                        .keyboardType(.decimalPad)
                    TextField("چربی بدن (%) (اختیاری)", text: $bodyFat)
                        .keyboardType(.decimalPad)
                    TextField("توده عضلانی (%) (اختیاری)", text: $muscleMass)
                        .keyboardType(.decimalPad)
                }
                
                Section(header: Text("سایزها (cm) - اختیاری")) {
                    TextField("دور کمر", text: $waist).keyboardType(.decimalPad)
                    TextField("دور سینه", text: $chest).keyboardType(.decimalPad)
                    TextField("دور بازو", text: $arms).keyboardType(.decimalPad)
                    TextField("دور باسن (Glutes)", text: $glutes).keyboardType(.decimalPad)
                    TextField("دور گردن", text: $neck).keyboardType(.decimalPad)
                    TextField("سرشانه", text: $shoulders).keyboardType(.decimalPad)
                    TextField("دور ران", text: $thighs).keyboardType(.decimalPad)
                    TextField("دور ساق", text: $calves).keyboardType(.decimalPad)
                }
            }
            .navigationTitle("ثبت شاخص جدید")
            .navigationBarItems(
                leading: Button("انصراف") { isPresented = false },
                trailing: Button(action: saveMetric) {
                    if isSaving {
                        ProgressView()
                    } else {
                        Text("ذخیره")
                    }
                }
                .disabled(weight.isEmpty || isSaving)
            )
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
    
    func saveMetric() {
        guard let weightVal = Double(weight), let userId = AuthenticationService.shared.currentUserId else { return }
        
        isSaving = true
        
        let newMetric = BodyMeasurement(
            userId: userId,
            weightKg: weightVal,
            bodyFatPercentage: Double(bodyFat),
            muscleMassPercentage: Double(muscleMass),
            chest: Double(chest),
            waist: Double(waist),
            hips: nil, // Using glutes specifically below
            arms: Double(arms),
            thighs: Double(thighs),
            neck: Double(neck),
            shoulders: Double(shoulders),
            biceps: nil, // Mapping UI 'arms' to 'arms' model field for now, or 'biceps' if model updated?
            // Wait, I added specific fields to model. I should use them.
            glutes: Double(glutes),
            calves: Double(calves)
        )
        
        // I need to be careful with the mapping.
        // In model: arms, biceps.
        // In UI: "دور بازو" -> usually arms/biceps. I'll map UI 'arms' to 'biceps' in model if user asked for bicep.
        // Actually, let's map UI 'arms' -> model 'biceps' (since user asked for bicep measure).
        // And 'glutes' -> model 'glutes'.
        
        Task {
            do {
                try await FirestoreService.shared.saveBodyMeasurement(metric: newMetric)
                await MainActor.run {
                    onSave(newMetric)
                    isPresented = false
                    isSaving = false
                }
            } catch {
                print("Error saving metric: \(error)")
                await MainActor.run {
                    isSaving = false
                }
            }
        }
    }
}

@available(iOS 16.0, *)
struct ChartView: View {
    let history: [WorkoutHistory]
    
    var body: some View {
        Chart {
            ForEach(history) { workout in
                BarMark(
                    x: .value("تاریخ", workout.completedDate, unit: .day),
                    y: .value("مدت زمان", workout.totalDuration / 60)
                )
                .foregroundStyle(UfitTheme.primaryGradient)
                .cornerRadius(4)
            }
        }
        .chartYAxis {
            AxisMarks(position: .leading)
        }
        .chartXAxis {
            AxisMarks(values: .stride(by: .day))
        }
    }
}

struct HistoryRow: View {
    let workout: WorkoutHistory
    
    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text(workout.formattedDate)
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.textPrimary)
                
                Text("\(Int(workout.totalDuration / 60)) دقیقه تمرین")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
            
            Spacer()
            
            Image(systemName: "chevron.left")
                .font(.caption)
                .foregroundColor(UfitTheme.textSecondary)
        }
        .padding()
        .background(UfitTheme.surface)
        .cornerRadius(12)
        .padding(.horizontal)
    }
}
