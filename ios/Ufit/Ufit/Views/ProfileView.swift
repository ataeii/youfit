import SwiftUI

struct ProfileView: View {
    @State private var profile: UserProfile?
    @State private var isLoading = true
    @State private var errorMessage: String?
    @State private var showStats = false

    @State private var showingEditProfile = false
    
    @AppStorage("isImperial") private var isImperial = false

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.edgesIgnoringSafeArea(.all)
                
                if isLoading {
                    VStack(spacing: 20) {
                        SkeletonView(height: 100, cornerRadius: 50)
                            .frame(width: 100)
                        SkeletonView(height: 200)
                        SkeletonView(height: 150)
                    }
                    .padding()
                } else if let profile = profile {
                    ScrollView {
                        VStack(spacing: 24) {
                            // Header with Photo
                            VStack(spacing: 16) {
                                ZStack {
                                    Circle()
                                        .stroke(UfitTheme.accent, lineWidth: 2)
                                        .frame(width: 100, height: 100)
                                    
                                    Image(systemName: "person.fill")
                                        .font(.system(size: 40))
                                        .foregroundColor(UfitTheme.textSecondary)
                                }
                                .shadow(color: UfitTheme.accent.opacity(0.3), radius: 10)
                                
                                VStack(spacing: 8) {
                                    Text(profile.name.isEmpty ? "نامشخص" : profile.name)
                                        .font(.title2)
                                        .fontWeight(.bold)
                                        .foregroundColor(UfitTheme.textPrimary)
                                    
                                    Text(profile.email)
                                        .font(.subheadline)
                                        .foregroundColor(UfitTheme.textSecondary)
                                }
                            }
                            .padding(.top, 20)
                            .animateOnAppear { showStats = true }
                            
                            // Statistics Grid
                            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 16) {
                                ProgressCard(
                                    title: "تمرینات تکمیل شده",
                                    value: "\(profile.totalWorkoutsCompleted)",
                                    icon: "dumbbell.fill",
                                    color: UfitTheme.accent
                                )
                                
                                ProgressCard(
                                    title: "روز استریک",
                                    value: "\(profile.currentStreak)",
                                    icon: "flame.fill",
                                    color: UfitTheme.warning
                                )
                                
                                ProgressCard(
                                    title: isImperial ? "وزن (lbs)" : "وزن (kg)",
                                    value: String(format: "%.1f", isImperial ? profile.weightKg * 2.20462 : profile.weightKg),
                                    icon: "scalemass.fill",
                                    color: UfitTheme.info
                                )
                                
                                ProgressCard(
                                    title: "هدف",
                                    value: profile.primaryGoal.isEmpty ? "-" : profile.primaryGoal,
                                    icon: "target",
                                    color: UfitTheme.success
                                )
                            }
                            .padding(.horizontal)
                            .opacity(showStats ? 1 : 0)
                            .offset(y: showStats ? 0 : 20)
                            .animation(.spring().delay(0.2), value: showStats)
                            
                            // User Info Section
                            VStack(spacing: 0) {
                                HeaderRow(title: "اطلاعات شخصی", icon: "person.text.rectangle")
                                Divider().background(UfitTheme.surfaceSecondary)
                                
                                InfoRow(label: "سن", value: "\(profile.getAge()) سال")
                                InfoRow(label: isImperial ? "قد (in)" : "قد (cm)", value: isImperial ? String(format: "%.0f", profile.heightCm / 2.54) : "\(Int(profile.heightCm)) سانتی‌متر")
                                InfoRow(label: "جنسیت", value: profile.gender)
                                InfoRow(label: "تجهیزات", value: profile.equipment.joined(separator: "، "))
                                if !profile.injuries.isEmpty {
                                    InfoRow(label: "محدودیت‌ها", value: profile.injuries)
                                }
                            }
                            .cardStyle()
                            .padding(.horizontal)
                            .opacity(showStats ? 1 : 0)
                            .offset(y: showStats ? 0 : 20)
                            .animation(.spring().delay(0.4), value: showStats)
                            
                            Button(action: {
                                showingEditProfile = true
                            }) {
                                Text("ویرایش پروفایل")
                            }
                            .buttonStyle(SecondaryButtonStyle())
                            .padding()
                            
                            Spacer(minLength: 50)
                        }
                    }
                    .refreshable {
                        fetchProfile()
                    }
                    .sheet(isPresented: $showingEditProfile) {
                        EditProfileView(profile: profile, isPresented: $showingEditProfile) { updatedProfile in
                            self.profile = updatedProfile
                            Task {
                                try? await FirestoreService.shared.saveUserProfile(profile: updatedProfile)
                            }
                        }
                    }
                } else if let error = errorMessage {
                    VStack {
                        Image(systemName: "exclamationmark.triangle")
                            .font(.largeTitle)
                            .foregroundColor(UfitTheme.error)
                        Text(error)
                            .foregroundColor(UfitTheme.textSecondary)
                            .multilineTextAlignment(.center)
                            .padding()
                        
                        Button("تلاش مجدد") {
                            fetchProfile()
                        }
                        .buttonStyle(PrimaryButtonStyle())
                        .frame(maxWidth: 200)
                    }
                } else {
                    // Empty state (New User)
                     VStack(spacing: 20) {
                        Image(systemName: "person.crop.circle.badge.plus")
                            .font(.system(size: 60))
                            .foregroundColor(UfitTheme.accent)
                        
                        Text("پروفایل شما کامل نیست")
                            .font(.title3)
                            .foregroundColor(UfitTheme.textPrimary)
                        
                        Text("لطفاً برای دریافت برنامه تمرینی دقیق، پروفایل خود را تکمیل کنید.")
                            .multilineTextAlignment(.center)
                            .foregroundColor(UfitTheme.textSecondary)
                            .padding(.horizontal)
                        
                         Button("تکمیل پروفایل") {
                             // Create a default profile to edit
                             if let userId = AuthenticationService.shared.currentUserId {
                                 self.profile = UserProfile(userId: userId)
                                 showingEditProfile = true
                             }
                         }
                         .buttonStyle(PrimaryButtonStyle())
                         .frame(maxWidth: 200)
                    }
                     .sheet(isPresented: $showingEditProfile) {
                         if let profile = profile {
                             EditProfileView(profile: profile, isPresented: $showingEditProfile) { updatedProfile in
                                 self.profile = updatedProfile
                                 Task {
                                     try? await FirestoreService.shared.saveUserProfile(profile: updatedProfile)
                                 }
                             }
                         }
                     }
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("پروفایل من")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textPrimary)
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: {
                         try? AuthenticationService.shared.signOut()
                    }) {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                            .foregroundColor(UfitTheme.error)
                    }
                }
            }
            .onAppear {
                fetchProfile()
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .navigationViewStyle(StackNavigationViewStyle())
    }

    func fetchProfile() {
        Task {
            do {
                guard let userId = AuthenticationService.shared.currentUserId else {
                    self.errorMessage = "کاربر وارد نشده است"
                    self.isLoading = false
                    return
                }
                
                // Simulate network delay for skeleton loading
                if isLoading {
                    try await Task.sleep(nanoseconds: 1 * 1_000_000_000)
                }
                
                self.profile = try await FirestoreService.shared.getUserProfile(userId: userId)
                
                withAnimation {
                    self.isLoading = false
                }
            } catch {
                self.errorMessage = "خطا در دریافت اطلاعات: \(error.localizedDescription)"
                self.isLoading = false
            }
        }
    }
}

struct EditProfileView: View {
    @State var profile: UserProfile
    @Binding var isPresented: Bool
    var onSave: (UserProfile) -> Void
    
    @State private var name: String
    @State private var weight: String
    @State private var height: String
    @State private var age: String
    @State private var goal: String
    
    @AppStorage("isImperial") private var isImperial = false
    
    init(profile: UserProfile, isPresented: Binding<Bool>, onSave: @escaping (UserProfile) -> Void) {
        self._profile = State(initialValue: profile)
        self._isPresented = isPresented
        self.onSave = onSave
        
        self._name = State(initialValue: profile.name)
        self._weight = State(initialValue: String(profile.weightKg))
        self._height = State(initialValue: String(Int(profile.heightCm)))
        self._age = State(initialValue: String(profile.getAge()))
        self._goal = State(initialValue: profile.primaryGoal.isEmpty ? "کاهش وزن" : profile.primaryGoal)
    }
    
    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("تنظیمات")) {
                    Toggle("استفاده از سیستم امپریال (Lbs/Ft)", isOn: $isImperial)
                        .onChange(of: isImperial) { _ in
                             // Conversions could happen here if we wanted to change stored values, 
                             // but better to keep stored as Metric and just convert on display/edit.
                             // However, for the edit view, users expect to see values in their preferred unit.
                             updateEditFieldsForUnitChange()
                        }
                }
                
                Section(header: Text("اطلاعات عمومی")) {
                    VStack(alignment: .leading) {
                        Text("نام").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $name)
                    }
                    
                    VStack(alignment: .leading) {
                        Text(isImperial ? "وزن (lbs)" : "وزن (kg)").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $weight)
                            .keyboardType(.decimalPad)
                    }
                    
                    VStack(alignment: .leading) {
                        Text(isImperial ? "قد (ft/in - وارد کنید: cm)" : "قد (cm)").font(.caption).foregroundColor(.secondary)
                        // Implementing full ft/in input is complex for this step. 
                        // For now keep as cm input but labeled clearly, or auto-convert?
                        // User expectation: If imperial, I enter 150 lbs.
                        // I will assume input is in the selected unit and convert on save.
                        TextField("", text: $height)
                            .keyboardType(.numberPad)
                    }
                    
                    VStack(alignment: .leading) {
                        Text("سن").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $age)
                            .keyboardType(.numberPad)
                    }
                }
                
                Section(header: Text("جنسیت")) {
                    Picker("جنسیت", selection: $profile.gender) {
                        Text("مرد").tag("مرد")
                        Text("زن").tag("زن")
                    }
                    .pickerStyle(SegmentedPickerStyle())
                }
                Section(header: Text("هدف")) {
                    Picker("هدف اصلی", selection: $goal) {
                        ForEach(["کاهش وزن", "عضله سازی", "افزایش قدرت", "تناسب اندام"], id: \.self) {
                            Text($0).tag($0)
                        }
                    }
                }
            }
            .navigationTitle("ویرایش پروفایل")
            .navigationBarItems(
                leading: Button("انصراف") { isPresented = false },
                trailing: Button("ذخیره") {
                    var updatedProfile = profile
                    updatedProfile.name = name
                    updatedProfile.primaryGoal = goal
                    
                    if let weightVal = Double(weight) {
                        // Store in KG always. Convert if input was Lbs.
                        updatedProfile.weightKg = isImperial ? weightVal / 2.20462 : weightVal
                    }
                    
                    if let heightVal = Double(height) {
                        // Store in CM always. Convert if input was In/Ft? 
                        // Let's assume input is just scalar for now to avoid complexity, 
                        // or user converting naturally. 
                        // User said "switch to imperial".
                        // Logic: Input is in chosen unit.
                        // If imperial, height input is likely Inches or just raw?
                        // Let's assume Inches for simplicity if Imperial, Height is usually 5'9" -> 69 inches.
                        updatedProfile.heightCm = isImperial ? heightVal * 2.54 : heightVal
                    }
                    
                    if let ageInt = Int(age), ageInt > 0 {
                         updatedProfile.yearOfBirth = Calendar.current.component(.year, from: Date()) - ageInt
                    }
                    
                    onSave(updatedProfile)
                    isPresented = false
                }
            )
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
    
    // Helper to update fields when view loads or toggle changes
    func updateEditFieldsForUnitChange() {
        // From Profile (Metric) to Edit Fields (Metric or Imperial)
        if isImperial {
             // Kg -> Lbs
             let lbs = profile.weightKg * 2.20462
             weight = String(format: "%.1f", lbs)
             
             // Cm -> Inches
             let inches = profile.heightCm / 2.54
             height = String(format: "%.0f", inches)
        } else {
             weight = String(format: "%.1f", profile.weightKg)
             height = String(format: "%.0f", profile.heightCm)
        }
    }
}

struct HeaderRow: View {
    let title: String
    let icon: String
    
    var body: some View {
        HStack {
            Image(systemName: icon)
                .foregroundColor(UfitTheme.accent)
            Text(title)
                .font(.headline)
                .foregroundColor(UfitTheme.textPrimary)
            Spacer()
        }
        .padding()
    }
}

struct InfoRow: View {
    let label: String
    let value: String

    var body: some View {
        HStack {
            Text(label)
                .foregroundColor(UfitTheme.textSecondary)
            Spacer()
            Text(value)
                .fontWeight(.medium)
                .foregroundColor(UfitTheme.textPrimary)
        }
        .padding()
    }
}

struct ProfileView_Previews: PreviewProvider {
    static var previews: some View {
        ProfileView()
    }
}
