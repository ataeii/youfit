import SwiftUI
import Charts

// MARK: - ViewModel
@MainActor
class ProgressViewModel: ObservableObject {
    @Published var timeRange: TimeRange = .month
    @Published var showingAddMetric = false
    @Published var latestBodyMetric: BodyMeasurement?

    enum TimeRange: String, CaseIterable {
        case week = "هفته"
        case month = "ماه"
        case all = "کل"
    }

    func sync() async {
        await WorkoutHistoryService.shared.syncWithCloud()
    }

    func addMetric(_ metric: BodyMeasurement) {
        latestBodyMetric = metric
    }
}

// MARK: - ProgressAnalyticsView
struct ProgressAnalyticsView: View {
    @StateObject private var vm = ProgressViewModel()
    @StateObject private var historyService = WorkoutHistoryService.shared

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.ignoresSafeArea()

                ScrollView(showsIndicators: false) {
                    VStack(spacing: 20) {
                        // Time range picker
                        Picker("بازه زمانی", selection: $vm.timeRange) {
                            ForEach(ProgressViewModel.TimeRange.allCases, id: \.self) {
                                Text($0.rawValue).tag($0)
                            }
                        }
                        .pickerStyle(SegmentedPickerStyle())
                        .padding(.horizontal)

                        // Summary stat cards
                        summaryCards

                        // Body metrics
                        bodyMetricsSection

                        // Activity chart
                        chartSection

                        // Recent workouts
                        recentHistorySection

                        Spacer().frame(height: 80)
                    }
                    .padding(.top, 12)
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("آمار و پیشرفت")
                        .font(.headline.weight(.bold))
                        .foregroundColor(UfitTheme.textPrimary)
                }
            }
            .sheet(isPresented: $vm.showingAddMetric) {
                AddBodyMetricView(isPresented: $vm.showingAddMetric, onSave: vm.addMetric)
            }
            .onAppear { Task { await vm.sync() } }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .navigationViewStyle(StackNavigationViewStyle())
    }

    // MARK: - Summary

    private var summaryCards: some View {
        let stats = historyService.getStats()
        return LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            ProgressCard(
                title: "تمرینات ثبت شده",
                value: "\(stats["totalWorkouts"] ?? 0)",
                icon: "dumbbell.fill",
                color: UfitTheme.accent
            )
            ProgressCard(
                title: "زمان کل (min)",
                value: String(format: "%.0f", (stats["totalDuration"] as? Double ?? 0) / 60),
                icon: "clock.fill",
                color: UfitTheme.info
            )
        }
        .padding(.horizontal)
    }

    // MARK: - Body Metrics

    private var bodyMetricsSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                SectionHeader(title: "شاخص‌های بدن", icon: "figure.arms.open")
                Spacer()
                Button(action: { vm.showingAddMetric = true }) {
                    Label("ثبت جدید", systemImage: "plus.circle.fill")
                        .font(.caption.weight(.semibold))
                        .foregroundColor(UfitTheme.accent)
                }
            }
            .padding(.horizontal)

            if let metric = vm.latestBodyMetric {
                let items: [(String, String, String, Color)] = [
                    ("وزن", "\(metric.weightKg)", "kg", .blue),
                    metric.bodyFatPercentage.map { ("چربی", "\($0)", "%", .orange) },
                    metric.muscleMassPercentage.map { ("عضله", "\($0)", "%", .red) },
                    metric.waist.map { ("کمر", "\($0)", "cm", UfitTheme.accent) },
                    metric.chest.map { ("سینه", "\($0)", "cm", .pink) },
                    (metric.biceps ?? metric.arms).map { ("بازو", "\($0)", "cm", .purple) },
                ].compactMap { $0 }

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(items.indices, id: \.self) { i in
                            MetricCard(
                                title: items[i].0,
                                value: items[i].1,
                                unit: items[i].2,
                                icon: metricIcon(for: items[i].0),
                                color: items[i].3
                            )
                        }
                    }
                    .padding(.horizontal)
                }
            } else {
                emptyMetricsBanner
            }
        }
    }

    private var emptyMetricsBanner: some View {
        Button(action: { vm.showingAddMetric = true }) {
            HStack(spacing: 12) {
                Image(systemName: "plus.circle.fill")
                    .font(.title2)
                    .foregroundColor(UfitTheme.accent)
                VStack(alignment: .leading, spacing: 3) {
                    Text("شاخص‌های بدن را ثبت کنید")
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(UfitTheme.textPrimary)
                    Text("وزن، چربی، سایزها و پیشرفت را دنبال کنید")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                }
                Spacer()
            }
            .padding()
            .background(UfitTheme.accentDim)
            .cornerRadius(UfitTheme.cornerRadius)
            .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                .stroke(UfitTheme.accentBorder, lineWidth: 1))
            .padding(.horizontal)
        }
        .buttonStyle(PlainButtonStyle())
    }

    private func metricIcon(for title: String) -> String {
        switch title {
        case "وزن": return "scalemass.fill"
        case "چربی": return "drop.fill"
        case "عضله": return "figure.walk"
        case "کمر": return "arrow.left.and.right"
        case "سینه": return "heart.fill"
        case "بازو": return "figure.arms.open"
        default: return "ruler"
        }
    }

    // MARK: - Chart

    private var chartSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            SectionHeader(title: "روند فعالیت", icon: "chart.bar.xaxis")
                .padding(.horizontal)

            if #available(iOS 16.0, *) {
                ChartView(history: historyService.workoutHistory)
                    .frame(height: 220)
                    .padding(.horizontal, UfitTheme.padding)
                    .padding(.vertical, 16)
                    .background(UfitTheme.surface)
                    .cornerRadius(UfitTheme.cornerRadius)
                    .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                        .stroke(UfitTheme.borderSubtle, lineWidth: 1))
                    .padding(.horizontal)
            } else {
                Text("نمودار نیازمند iOS 16 است")
                    .foregroundColor(UfitTheme.textSecondary)
                    .frame(maxWidth: .infinity).frame(height: 120)
                    .background(UfitTheme.surface).cornerRadius(UfitTheme.cornerRadius)
                    .padding(.horizontal)
            }
        }
    }

    // MARK: - Recent History

    private var recentHistorySection: some View {
        VStack(alignment: .leading, spacing: 14) {
            SectionHeader(title: "تاریخچه تمرینات", icon: "clock.arrow.circlepath")
                .padding(.horizontal)

            if historyService.workoutHistory.isEmpty {
                Text("هنوز تمرینی ثبت نشده است")
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.textSecondary)
                    .frame(maxWidth: .infinity)
                    .padding()
            } else {
                VStack(spacing: 8) {
                    ForEach(historyService.workoutHistory.prefix(5)) { workout in
                        HistoryRow(workout: workout)
                    }
                }
            }
        }
    }
}

// MARK: - SectionHeader
struct SectionHeader: View {
    let title: String
    let icon: String

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: icon)
                .font(.subheadline)
                .foregroundColor(UfitTheme.accent)
            Text(title)
                .font(.headline)
                .foregroundColor(UfitTheme.textPrimary)
        }
    }
}

// MARK: - MetricCard
struct MetricCard: View {
    let title: String
    let value: String
    let unit: String
    let icon: String
    let color: Color

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.caption)
                    .foregroundColor(color)
                    .padding(6)
                    .background(color.opacity(0.12))
                    .clipShape(Circle())
                Text(title)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
            HStack(alignment: .firstTextBaseline, spacing: 2) {
                Text(value)
                    .font(.title3.weight(.bold))
                    .foregroundColor(UfitTheme.textPrimary)
                Text(unit)
                    .font(.caption2)
                    .foregroundColor(UfitTheme.textTertiary)
            }
        }
        .padding(14)
        .frame(width: 118)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(color.opacity(0.2), lineWidth: 1))
    }
}

// MARK: - Chart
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
            AxisMarks(position: .leading) { _ in
                AxisGridLine().foregroundStyle(UfitTheme.borderSubtle)
                AxisTick().foregroundStyle(UfitTheme.borderSubtle)
                AxisValueLabel().foregroundStyle(UfitTheme.textTertiary)
            }
        }
        .chartXAxis {
            AxisMarks(values: .stride(by: .day)) { _ in
                AxisGridLine().foregroundStyle(UfitTheme.borderSubtle)
                AxisValueLabel(format: .dateTime.day()).foregroundStyle(UfitTheme.textTertiary)
            }
        }
        .chartPlotStyle { content in
            content.background(Color.clear)
        }
    }
}

// MARK: - HistoryRow
struct HistoryRow: View {
    let workout: WorkoutHistory

    var body: some View {
        HStack(spacing: 14) {
            // Date badge
            ZStack {
                RoundedRectangle(cornerRadius: 8)
                    .fill(UfitTheme.accentDim)
                    .frame(width: 40, height: 40)
                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(UfitTheme.accentBorder, lineWidth: 1))
                Image(systemName: "checkmark")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(UfitTheme.accent)
            }

            VStack(alignment: .leading, spacing: 3) {
                Text(workout.formattedDate)
                    .font(.subheadline.weight(.medium))
                    .foregroundColor(UfitTheme.textPrimary)
                Text("\(Int(workout.totalDuration / 60)) دقیقه تمرین")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }

            Spacer()

            Image(systemName: "chevron.left")
                .font(.caption.weight(.semibold))
                .foregroundColor(UfitTheme.textTertiary)
        }
        .padding(14)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        .padding(.horizontal)
    }
}

// MARK: - AddBodyMetricView
struct AddBodyMetricView: View {
    @Binding var isPresented: Bool
    var onSave: (BodyMeasurement) -> Void

    @State private var weight = ""
    @State private var bodyFat = ""
    @State private var muscleMass = ""
    @State private var waist = ""
    @State private var chest = ""
    @State private var arms = ""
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
                    TextField("وزن (kg) *", text: $weight).keyboardType(.decimalPad)
                    TextField("چربی بدن (%) — اختیاری", text: $bodyFat).keyboardType(.decimalPad)
                    TextField("توده عضلانی (%) — اختیاری", text: $muscleMass).keyboardType(.decimalPad)
                }
                Section(header: Text("سایزها (cm) — اختیاری")) {
                    TextField("دور کمر", text: $waist).keyboardType(.decimalPad)
                    TextField("دور سینه", text: $chest).keyboardType(.decimalPad)
                    TextField("دور بازو", text: $arms).keyboardType(.decimalPad)
                    TextField("دور باسن", text: $glutes).keyboardType(.decimalPad)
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
                    if isSaving { ProgressView() } else { Text("ذخیره") }
                }
                .disabled(weight.isEmpty || isSaving)
            )
        }
        .environment(\.layoutDirection, .rightToLeft)
    }

    private func saveMetric() {
        guard let weightVal = Double(weight),
              let userId = AuthenticationService.shared.currentUserId else { return }
        isSaving = true
        let metric = BodyMeasurement(
            userId: userId, weightKg: weightVal,
            bodyFatPercentage: Double(bodyFat), muscleMassPercentage: Double(muscleMass),
            chest: Double(chest), waist: Double(waist), hips: nil,
            arms: Double(arms), thighs: Double(thighs), neck: Double(neck),
            shoulders: Double(shoulders), biceps: nil,
            glutes: Double(glutes), calves: Double(calves)
        )
        Task {
            do {
                try await FirestoreService.shared.saveBodyMeasurement(metric: metric)
                await MainActor.run { onSave(metric); isPresented = false; isSaving = false }
            } catch {
                await MainActor.run { isSaving = false }
            }
        }
    }
}
