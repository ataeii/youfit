import SwiftUI

struct QuestionnaireView: View {
    @Binding var isPresented: Bool
    var onPlanGenerated: () -> Void
    
    // Fields (Default to empty/zero for correct new user experience)
    @State private var goal = "کاهش وزن"
    @State private var experience = "مبتدی"
    @State private var daysPerWeek = 3
    
    @State private var gender = "مرد"
    @State private var ageString = ""
    @State private var weightString = ""
    @State private var heightString = ""
    @State private var equipmentType = "Gym"
    @State private var injuries = ""
    
    @State private var isLoading = false
    @State private var isFetchingProfile = true
    @State private var errorMessage: String?
    
    let goals = ["کاهش وزن", "عضله سازی", "افزایش قدرت", "تناسب اندام"]
    let experienceLevels = ["مبتدی", "متوسط", "حرفه‌ای"]
    
    var body: some View {
        ZStack {
            NavigationView {
                ZStack {
                    MotivationalBackground()
                    
                    if isFetchingProfile {
                        ProgressView("در حال دریافت اطلاعات...")
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    } else {
                        formContent
                    }
                }
                .navigationBarHidden(true)
            }
            .environment(\.layoutDirection, .rightToLeft)
            .onAppear(perform: loadUserProfile)
            
            // Motivational loading overlay (outside NavigationView for full screen coverage)
            if isLoading {
                MotivationalLoadingView()
            }
        }
    }
    
    var formContent: some View {
        ScrollView {
            VStack(spacing: 25) {
                Text("ساخت برنامه تمرینی هوشمند")
                    .font(.title2)
                    .fontWeight(.bold)
                    .foregroundColor(UfitTheme.textPrimary)
                    .padding(.top)
                
                Text("برای دریافت برنامه اختصاصی، به سوالات زیر پاسخ دهید")
                    .font(.subheadline)
                    .foregroundColor(UfitTheme.textSecondary)
                    .multilineTextAlignment(.center)
                
                // 1. Personal Info Section
                VStack(alignment: .leading, spacing: 16) {
                    Text("اطلاعات فردی")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                    
                    // Gender
                    Picker("Gender", selection: $gender) {
                        Text("مرد").tag("مرد")
                        Text("زن").tag("زن")
                    }
                    .pickerStyle(SegmentedPickerStyle())
                    .colorScheme(.dark)
                    
                    Divider().background(UfitTheme.surfaceSecondary)
                    
                    // Age/Weight/Height Row
                    HStack(spacing: 12) {
                        // Age
                        VStack(alignment: .center, spacing: 4) {
                            Text("سن")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            TextField("مثال: 25", text: $ageString)
                                .keyboardType(.numberPad)
                                .multilineTextAlignment(.center)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                        }
                        
                        // Weight
                        VStack(alignment: .center, spacing: 4) {
                            Text("وزن (kg)")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            TextField("مثال: 75", text: $weightString)
                                .keyboardType(.decimalPad)
                                .multilineTextAlignment(.center)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                        }
                        
                        // Height
                        VStack(alignment: .center, spacing: 4) {
                            Text("قد (cm)")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            TextField("مثال: 175", text: $heightString)
                                .keyboardType(.numberPad)
                                .multilineTextAlignment(.center)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                        }
                    }
                }
                .padding()
                .background(UfitTheme.surface)
                .cornerRadius(12)

                // 2. Goal & Experience
                VStack(alignment: .leading, spacing: 16) {
                    Text("هدف و تجربه")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                    
                    Picker("Goal", selection: $goal) {
                        ForEach(goals, id: \.self) { goal in
                            Text(goal).tag(goal)
                        }
                    }
                    .pickerStyle(SegmentedPickerStyle())
                    .colorScheme(.dark)
                    
                    VStack(alignment: .leading, spacing: 8) {
                        Text("سطح تجربه: \(experience)")
                            .font(.caption)
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        Picker("Experience", selection: $experience) {
                            ForEach(experienceLevels, id: \.self) { level in
                                Text(level).tag(level)
                            }
                        }
                        .pickerStyle(SegmentedPickerStyle())
                        .colorScheme(.dark)
                    }
                }
                .padding()
                .background(UfitTheme.surface)
                .cornerRadius(12)
                
                // 3. Logistics (Days & Equipment)
                VStack(alignment: .leading, spacing: 16) {
                    Text("شرایط تمرین")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                    
                    // Days
                    VStack(alignment: .leading) {
                        Text("تعداد روزهای تمرین: \(daysPerWeek) روز")
                            .font(.subheadline)
                        Slider(value: Binding(
                            get: { Double(daysPerWeek) },
                            set: { daysPerWeek = Int($0) }
                        ), in: 2.0...6.0, step: 1.0)
                        .accentColor(UfitTheme.accent)
                    }
                    
                    Divider().background(UfitTheme.surfaceSecondary)
                    
                    // Equipment
                    VStack(alignment: .leading, spacing: 8) {
                        Text("تجهیزات در دسترس")
                            .font(.subheadline)
                        
                        Picker("Equipment", selection: $equipmentType) {
                            Text("بدون تجهیزات (در خانه)").tag("Home/Bodyweight")
                            Text("باشگاه کامل").tag("Gym")
                            Text("دمبل و هالتر").tag("Dumbbells")
                        }
                        .pickerStyle(MenuPickerStyle())
                        .accentColor(UfitTheme.accent)
                        .padding(.vertical, 4)
                    }
                    
                    // Injuries
                    VStack(alignment: .leading, spacing: 8) {
                        Text("آسیب‌دیدگی یا محدودیت (اختیاری)")
                            .font(.subheadline)
                        
                        TextField("مثل: زانو درد، دیسک کمر...", text: $injuries)
                            .textFieldStyle(RoundedBorderTextFieldStyle())
                            .colorScheme(.light) 
                    }
                }
                .padding()
                .background(UfitTheme.surface)
                .cornerRadius(12)
            
                if let error = errorMessage {
                    Text(error)
                        .foregroundColor(.red)
                        .font(.caption)
                        .multilineTextAlignment(.center)
                }
                
                // Action Button
                Button(action: generatePlan) {
                    if isLoading {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    } else {
                        HStack {
                            Image(systemName: "sparkles")
                            Text("ساخت برنامه با هوش مصنوعی")
                        }
                    }
                }
                .buttonStyle(PrimaryButtonStyle())
                .disabled(isLoading || ageString.isEmpty || weightString.isEmpty || heightString.isEmpty)
                .padding(.top, 10)
                
                Spacer(minLength: 50)
            }
            .padding()
            .padding()
        }
        .scrollDismissesKeyboard(.interactively)
        .toolbar {
             ToolbarItemGroup(placement: .keyboard) {
                 Spacer()
                 Button("بستن") {
                     UIApplication.shared.endEditing()
                 }
             }
        }
    }
    
    func loadUserProfile() {
        guard let userId = AuthenticationService.shared.currentUserId else {
            isFetchingProfile = false
            return
        }
        
        Task {
            do {
                if let profile = try await FirestoreService.shared.getUserProfile(userId: userId) {
                    await MainActor.run {
                        // Pre-fill fields if they have non-default values
                        self.gender = profile.gender.isEmpty ? "مرد" : profile.gender
                        
                        if profile.yearOfBirth > 0 {
                            let calculatedAge = Calendar.current.component(.year, from: Date()) - profile.yearOfBirth
                            self.ageString = "\(calculatedAge)"
                        }
                        
                        if profile.weightKg > 0 {
                            self.weightString = "\(Int(profile.weightKg))"
                        }
                        
                        if profile.heightCm > 0 {
                            self.heightString = "\(Int(profile.heightCm))"
                        }
                        
                        if !profile.primaryGoal.isEmpty { self.goal = profile.primaryGoal }
                        if !profile.experience.isEmpty { self.experience = profile.experience }
                        if profile.daysPerWeek > 0 { self.daysPerWeek = profile.daysPerWeek }
                        if let equip = profile.equipment.first, !equip.isEmpty { self.equipmentType = equip }
                        self.injuries = profile.injuries
                    }
                }
            } catch {
                print("Error loading profile: \(error)")
            }
            await MainActor.run {
                isFetchingProfile = false
            }
        }
    }
    
    func generatePlan() {
        guard let userStart = AuthenticationService.shared.user else {
            print("QuestionnaireView: No user logged in")
            return
        }
        
        // Convert strings to numbers
        guard let age = Int(ageString),
              let weight = Double(weightString),
              let height = Double(heightString) else {
            errorMessage = "لطفاً اطلاعات عددی را به درستی وارد کنید"
            return
        }
        
        print("QuestionnaireView: Generating plan for user \(userStart.uid)")
        
        isLoading = true
        errorMessage = nil
            
        // Record start time for minimum loading duration
        let startTime = Date()
        
        Task {
            do {
                // 1. Fetch current profile
                print("QuestionnaireView: Fetching profile...")
                var currentProfile = try await FirestoreService.shared.getUserProfile(userId: userStart.uid)
                
                // If nil (first time), create a temp one w/ defaults
                if currentProfile == nil {
                     print("QuestionnaireView: Profile is nil, creating default...")
                     let birthYear = Calendar.current.component(.year, from: Date()) - age
                     currentProfile = UserProfile(
                        userId: userStart.uid,
                        name: "کاربر جدید",
                        yearOfBirth: birthYear,
                        gender: gender,
                        weightKg: weight,
                        heightCm: height,
                        primaryGoal: goal,
                        daysPerWeek: daysPerWeek,
                        experience: experience,
                        equipment: [equipmentType],
                        injuries: injuries
                     )
                } else {
                    print("QuestionnaireView: Updating existing profile for generation...")
                    // Update potentially changed fields
                    currentProfile?.primaryGoal = goal
                    currentProfile?.daysPerWeek = daysPerWeek
                    currentProfile?.experience = experience
                    currentProfile?.weightKg = weight
                    currentProfile?.heightCm = height
                    currentProfile?.gender = gender
                    currentProfile?.equipment = [equipmentType]
                    currentProfile?.injuries = injuries
                    // Approx update birth year if age changed significantly
                    currentProfile?.yearOfBirth = Calendar.current.component(.year, from: Date()) - Int(age)
                }
                
                guard let profileForGen = currentProfile else {
                    print("QuestionnaireView: Failed to prepare profile")
                    errorMessage = "خطا در بازیابی پروفایل"
                    isLoading = false
                    return
                }
                
                // 2. Call Gemini API
                print("QuestionnaireView: Calling GeminiService...")
                let generatedPlan = try await GeminiService.shared.generateWorkout(profile: profileForGen)
                print("QuestionnaireView: GeminiService returned plan with keys: \(generatedPlan.keys)")
                
                // 3. Save to Firestore (Mock)
                print("QuestionnaireView: Saving to Firestore...")
                try await FirestoreService.shared.saveWorkoutPlan(userId: userStart.uid, plan: generatedPlan)
                print("QuestionnaireView: Saved successfully")
                
                // 4. Ensure minimum 15-second loading experience
                let elapsed = Date().timeIntervalSince(startTime)
                let minimumDuration: TimeInterval = 15.0
                if elapsed < minimumDuration {
                    let remainingTime = minimumDuration - elapsed
                    print("QuestionnaireView: Waiting \(remainingTime)s to meet minimum loading time")
                    try await Task.sleep(nanoseconds: UInt64(remainingTime * 1_000_000_000))
                }
                
                // 5. Update UI
                await MainActor.run {
                    print("QuestionnaireView: Updating UI and closing sheet")
                    isLoading = false
                    isPresented = false
                    onPlanGenerated()
                }
                
            } catch {
                print("QuestionnaireView: Error caught - \(error.localizedDescription)")
                await MainActor.run {
                    isLoading = false
                    errorMessage = "خطا در تولید برنامه: \(error.localizedDescription)"
                }
            }
        }
    }
}

extension UIApplication {
    func endEditing() {
        sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
    }
}
