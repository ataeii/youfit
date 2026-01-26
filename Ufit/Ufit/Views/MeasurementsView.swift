import SwiftUI

struct MeasurementsView: View {
    @StateObject private var measurementService = MeasurementService.shared
    @State private var showAddSheet = false
    
    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                if measurementService.measurements.isEmpty {
                    VStack(spacing: 20) {
                        Image(systemName: "ruler")
                            .font(.system(size: 60))
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        Text("هنوز اندازه‌گیری ثبت نشده است")
                            .font(.headline)
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        Button("ثبت اولین اندازه‌گیری") {
                            showAddSheet = true
                        }
                        .buttonStyle(PrimaryButtonStyle())
                        .frame(maxWidth: 200)
                    }
                } else {
                    ScrollView {
                        VStack(spacing: 20) {
                            // Weight Trend Card (Simplified)
                            VStack(alignment: .leading, spacing: 10) {
                                Text("تغییرات وزن")
                                    .font(.headline)
                                    .foregroundColor(UfitTheme.textPrimary)
                                
                                HStack(alignment: .bottom) {
                                    Text("\(String(format: "%.1f", measurementService.getLatestWeight() ?? 0))")
                                        .font(.system(size: 40, weight: .bold))
                                        .foregroundColor(UfitTheme.textPrimary)
                                    
                                    Text("kg")
                                        .font(.caption)
                                        .foregroundColor(UfitTheme.textSecondary)
                                        .padding(.bottom, 8)
                                        
                                    Spacer()
                                    
                                    let progress = measurementService.getWeightProgress()
                                    HStack(spacing: 4) {
                                        Image(systemName: progress <= 0 ? "arrow.down" : "arrow.up")
                                        Text("\(String(format: "%.1f", abs(progress)))")
                                    }
                                    .foregroundColor(progress <= 0 ? UfitTheme.success : UfitTheme.error)
                                    .padding(.bottom, 8)
                                }
                            }
                            .cardStyle()
                            .padding(.horizontal)
                            
                            // History List
                            LazyVStack(spacing: 12) {
                                ForEach(measurementService.measurements) { measurement in
                                    MeasurementRow(measurement: measurement)
                                }
                            }
                            .padding(.horizontal)
                        }
                        .padding(.vertical)
                    }
                }
            }
            .navigationTitle("اندازه‌گیری بدن")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAddSheet = true }) {
                        Image(systemName: "plus")
                    }
                }
            }
            .sheet(isPresented: $showAddSheet) {
                AddMeasurementView(isPresented: $showAddSheet)
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
}

struct MeasurementRow: View {
    let measurement: BodyMeasurement
    
    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text(formatDate(measurement.date))
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.textPrimary)
                
                if let fat = measurement.bodyFatPercentage {
                    Text("چربی: \(String(format: "%.1f", fat))%")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                }
            }
            
            Spacer()
            
            Text("\(String(format: "%.1f", measurement.weightKg)) kg")
                .font(.headline)
                .foregroundColor(UfitTheme.accent)
        }
        .padding()
        .background(UfitTheme.surface)
        .cornerRadius(12)
    }
    
    func formatDate(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        return formatter.string(from: date)
    }
}

struct AddMeasurementView: View {
    @Binding var isPresented: Bool
    @State private var weight: String = ""
    @State private var bodyFat: String = ""
    @StateObject private var service = MeasurementService.shared
    
    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("اطلاعات اصلی")) {
                    TextField("وزن (کیلوگرم)", text: $weight)
                        .keyboardType(.decimalPad)
                    
                    TextField("درصد چربی (اختیاری)", text: $bodyFat)
                        .keyboardType(.decimalPad)
                }
            }
            .navigationTitle("ثبت اندازه‌گیری جدید")
            .navigationBarItems(
                leading: Button("انصراف") { isPresented = false },
                trailing: Button("ذخیره") {
                    save()
                }
                .disabled(weight.isEmpty)
            )
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
    
    func save() {
        guard let weightVal = Double(weight) else { return }
        let fatVal = Double(bodyFat)
        
        let measurement = BodyMeasurement(
            userId: AuthenticationService.shared.currentUserId ?? "",
            weightKg: weightVal,
            bodyFatPercentage: fatVal
        )
        
        service.addMeasurement(measurement)
        isPresented = false
    }
}
