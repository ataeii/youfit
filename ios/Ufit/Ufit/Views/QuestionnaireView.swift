import SwiftUI

// MARK: - ViewModel
@MainActor
class QuestionnaireViewModel: ObservableObject {
    @Published var goal = "کاهش وزن"
    @Published var experience = "مبتدی"
    @Published var daysPerWeek = 3
    @Published var gender = "مرد"
    @Published var ageString = ""
    @Published var weightString = ""
    @Published var heightString = ""
    @Published var equipmentType = "Gym"
    @Published var injuries = ""
    @Published var isLoading = false
    @Published var isFetchingProfile = true
    @Published var errorMessage: String?

    let goals = ["کاهش وزن", "عضله سازی", "افزایش قدرت", "تناسب اندام"]
    let experienceLevels = ["مبتدی", "متوسط", "حرفه‌ای"]

    var canGenerate: Bool {
        !ageString.isEmpty && !weightString.isEmpty && !heightString.isEmpty && !isLoading
    }

    func loadUserProfile() {
        guard let userId = AuthenticationService.shared.currentUserId else {
            isFetchingProfile = false
            return
        }
        Task {
            do {
                if let profile = try await FirestoreService.shared.getUserProfile(userId: userId) {
                    if !profile.gender.isEmpty { gender = profile.gender }
                    if profile.yearOfBirth > 0 {
                        let age = Calendar.current.component(.year, from: Date()) - profile.yearOfBirth
                        ageString = "\(age)"
                    }
                    if profile.weightKg > 0 { weightString = "\(Int(profile.weightKg))" }
                    if profile.heightCm > 0 { heightString = "\(Int(profile.heightCm))" }
                    if !profile.primaryGoal.isEmpty { goal = profile.primaryGoal }
                    if !profile.experience.isEmpty { experience = profile.experience }
                    if profile.daysPerWeek > 0 { daysPerWeek = profile.daysPerWeek }
                    if let eq = profile.equipment.first, !eq.isEmpty { equipmentType = eq }
                    injuries = profile.injuries
                }
            } catch { }
            isFetchingProfile = false
        }
    }

    func generatePlan(onSuccess: @escaping () -> Void, dismiss: @escaping () -> Void) {
        guard let user = AuthenticationService.shared.user,
              let age = Int(ageString),
              let weight = Double(weightString),
              let height = Double(heightString) else {
            errorMessage = "لطفاً اطلاعات عددی را به درستی وارد کنید"
            return
        }
        isLoading = true
        errorMessage = nil
        let startTime = Date()

        Task {
            do {
                var profile = try await FirestoreService.shared.getUserProfile(userId: user.uid)
                if profile == nil {
                    profile = UserProfile(
                        userId: user.uid, name: "کاربر جدید",
                        yearOfBirth: Calendar.current.component(.year, from: Date()) - age,
                        gender: gender, weightKg: weight, heightCm: height,
                        primaryGoal: goal, daysPerWeek: daysPerWeek,
                        experience: experience, equipment: [equipmentType], injuries: injuries
                    )
                } else {
                    profile?.primaryGoal = goal; profile?.daysPerWeek = daysPerWeek
                    profile?.experience = experience; profile?.weightKg = weight
                    profile?.heightCm = height; profile?.gender = gender
                    profile?.equipment = [equipmentType]; profile?.injuries = injuries
                    profile?.yearOfBirth = Calendar.current.component(.year, from: Date()) - age
                }
                guard let finalProfile = profile else { return }

                let plan = try await GeminiService.shared.generateWorkout(profile: finalProfile)
                try await FirestoreService.shared.saveWorkoutPlan(userId: user.uid, plan: plan)

                let elapsed = Date().timeIntervalSince(startTime)
                if elapsed < 15 { try await Task.sleep(nanoseconds: UInt64((15 - elapsed) * 1_000_000_000)) }

                await MainActor.run {
                    isLoading = false
                    onSuccess()
                    dismiss()
                }
            } catch {
                await MainActor.run {
                    isLoading = false
                    errorMessage = "خطا در تولید برنامه: \(error.localizedDescription)"
                }
            }
        }
    }
}

// MARK: - QuestionnaireView
struct QuestionnaireView: View {
    @Binding var isPresented: Bool
    var onPlanGenerated: () -> Void

    @StateObject private var vm = QuestionnaireViewModel()

    var body: some View {
        ZStack {
            NavigationView {
                ZStack {
                    UfitTheme.background.ignoresSafeArea()

                    if vm.isFetchingProfile {
                        VStack(spacing: 16) {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: UfitTheme.accent))
                                .scaleEffect(1.2)
                            Text("در حال دریافت اطلاعات...")
                                .font(.subheadline)
                                .foregroundColor(UfitTheme.textSecondary)
                        }
                    } else {
                        formContent
                    }
                }
                .navigationBarHidden(true)
            }
            .environment(\.layoutDirection, .rightToLeft)
            .onAppear { vm.loadUserProfile() }

            if vm.isLoading {
                MotivationalLoadingView()
            }
        }
    }

    private var formContent: some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 20) {
                // Header
                VStack(spacing: 8) {
                    HStack {
                        Button(action: { isPresented = false }) {
                            Image(systemName: "xmark")
                                .font(.body.weight(.semibold))
                                .foregroundColor(UfitTheme.textSecondary)
                                .padding(8)
                                .background(UfitTheme.surfaceSecondary)
                                .clipShape(Circle())
                        }
                        Spacer()
                    }

                    HStack(spacing: 10) {
                        Image(systemName: "sparkles")
                            .foregroundColor(UfitTheme.accent)
                        Text("ساخت برنامه هوشمند")
                            .font(.title3.weight(.bold))
                            .foregroundColor(UfitTheme.textPrimary)
                    }
                    Text("اطلاعات خود را وارد کنید تا برنامه اختصاصی شما ساخته شود")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.top, 8)

                // Section 1: Personal info
                formSection(title: "اطلاعات فردی", icon: "person.fill") {
                    AnyView(personalInfoContent)
                }

                // Section 2: Goal & Experience
                formSection(title: "هدف و تجربه", icon: "target") {
                    AnyView(goalExperienceContent)
                }

                // Section 3: Logistics
                formSection(title: "شرایط تمرین", icon: "dumbbell.fill") {
                    AnyView(logisticsContent)
                }

                if let error = vm.errorMessage {
                    HStack(spacing: 8) {
                        Image(systemName: "exclamationmark.triangle.fill").font(.caption)
                        Text(error).font(.caption).multilineTextAlignment(.leading)
                    }
                    .foregroundColor(UfitTheme.error)
                    .padding(12)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(UfitTheme.error.opacity(0.1))
                    .cornerRadius(UfitTheme.cornerRadiusSmall)
                }

                Button(action: {
                    vm.generatePlan(onSuccess: onPlanGenerated, dismiss: { isPresented = false })
                }) {
                    HStack(spacing: 8) {
                        Image(systemName: "wand.and.stars")
                        Text("ساخت برنامه با هوش مصنوعی")
                    }
                }
                .buttonStyle(PrimaryButtonStyle(isDisabled: !vm.canGenerate))
                .disabled(!vm.canGenerate)

                Spacer().frame(height: 40)
            }
            .padding(.horizontal, UfitTheme.padding)
        }
        .scrollDismissesKeyboard(.interactively)
        .toolbar {
            ToolbarItemGroup(placement: .keyboard) {
                Spacer()
                Button("بستن") { UIApplication.shared.endEditing() }
            }
        }
    }

    // MARK: - Form Sections

    private var personalInfoContent: some View {
        VStack(spacing: 14) {
            Picker("جنسیت", selection: $vm.gender) {
                Text("مرد").tag("مرد")
                Text("زن").tag("زن")
            }
            .pickerStyle(SegmentedPickerStyle())

            HStack(spacing: 10) {
                compactField(label: "سن", placeholder: "25", text: $vm.ageString, keyboard: .numberPad)
                compactField(label: "وزن (kg)", placeholder: "75", text: $vm.weightString, keyboard: .decimalPad)
                compactField(label: "قد (cm)", placeholder: "175", text: $vm.heightString, keyboard: .numberPad)
            }
        }
    }

    private var goalExperienceContent: some View {
        VStack(spacing: 14) {
            VStack(alignment: .leading, spacing: 8) {
                Text("هدف اصلی")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                Picker("هدف", selection: $vm.goal) {
                    ForEach(vm.goals, id: \.self) { Text($0).tag($0) }
                }
                .pickerStyle(SegmentedPickerStyle())
            }
            VStack(alignment: .leading, spacing: 8) {
                Text("سطح تجربه")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                Picker("تجربه", selection: $vm.experience) {
                    ForEach(vm.experienceLevels, id: \.self) { Text($0).tag($0) }
                }
                .pickerStyle(SegmentedPickerStyle())
            }
        }
    }

    private var logisticsContent: some View {
        VStack(spacing: 14) {
            VStack(alignment: .leading, spacing: 6) {
                HStack {
                    Text("روزهای تمرین")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                    Spacer()
                    Text("\(vm.daysPerWeek) روز در هفته")
                        .accentTag()
                }
                Slider(value: Binding(get: { Double(vm.daysPerWeek) }, set: { vm.daysPerWeek = Int($0) }),
                       in: 2...6, step: 1)
                .accentColor(UfitTheme.accent)
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("تجهیزات در دسترس")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                Picker("تجهیزات", selection: $vm.equipmentType) {
                    Text("بدون تجهیزات (خانه)").tag("Home/Bodyweight")
                    Text("باشگاه کامل").tag("Gym")
                    Text("دمبل و هالتر").tag("Dumbbells")
                }
                .pickerStyle(MenuPickerStyle())
                .accentColor(UfitTheme.accent)
            }

            VStack(alignment: .leading, spacing: 8) {
                Text("آسیب‌دیدگی یا محدودیت (اختیاری)")
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                TextField("مثل: زانو درد، دیسک کمر...", text: $vm.injuries)
                    .textFieldStyle(DarkTextFieldStyle())
            }
        }
    }

    private func formSection(title: String, icon: String, content: () -> AnyView) -> some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.accent)
                Text(title)
                    .font(.headline)
                    .foregroundColor(UfitTheme.textPrimary)
            }
            content()
        }
        .padding(UfitTheme.padding)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
    }

    private func compactField(label: String, placeholder: String,
                               text: Binding<String>, keyboard: UIKeyboardType) -> some View {
        VStack(alignment: .center, spacing: 6) {
            Text(label)
                .font(.caption)
                .foregroundColor(UfitTheme.textSecondary)
            TextField(placeholder, text: text)
                .keyboardType(keyboard)
                .multilineTextAlignment(.center)
                .padding(.vertical, 10)
                .padding(.horizontal, 8)
                .background(UfitTheme.surfaceSecondary)
                .cornerRadius(UfitTheme.cornerRadiusSmall)
                .foregroundColor(UfitTheme.textPrimary)
                .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusSmall)
                    .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        }
        .frame(maxWidth: .infinity)
    }
}

extension UIApplication {
    func endEditing() {
        sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
}
