import SwiftUI

// MARK: - ViewModel
@MainActor
class ProfileViewModel: ObservableObject {
    @Published var profile: UserProfile?
    @Published var isLoading = true
    @Published var errorMessage: String?
    @Published var showEditProfile = false
    @Published var showStats = false

    func fetchProfile() {
        Task {
            do {
                guard let userId = AuthenticationService.shared.currentUserId else {
                    errorMessage = "کاربر وارد نشده است"
                    isLoading = false
                    return
                }
                if isLoading { try await Task.sleep(nanoseconds: 800_000_000) }
                profile = try await FirestoreService.shared.getUserProfile(userId: userId)
                withAnimation { isLoading = false }
            } catch {
                errorMessage = error.localizedDescription
                isLoading = false
            }
        }
    }

    func saveProfile(_ updated: UserProfile) {
        profile = updated
        Task { try? await FirestoreService.shared.saveUserProfile(profile: updated) }
    }

    func signOut() {
        try? AuthenticationService.shared.signOut()
    }
}

// MARK: - ProfileView
struct ProfileView: View {
    @StateObject private var vm = ProfileViewModel()
    @AppStorage("isImperial") private var isImperial = false

    var body: some View {
        NavigationView {
            ZStack {
                UfitTheme.background.ignoresSafeArea()

                if vm.isLoading {
                    skeletonState
                } else if let profile = vm.profile {
                    profileContent(profile)
                } else if let error = vm.errorMessage {
                    errorState(error)
                } else {
                    emptyState
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("پروفایل من")
                        .font(.headline.weight(.bold))
                        .foregroundColor(UfitTheme.textPrimary)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: vm.signOut) {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                            .foregroundColor(UfitTheme.error)
                    }
                }
            }
            .onAppear { vm.fetchProfile() }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .navigationViewStyle(StackNavigationViewStyle())
    }

    // MARK: - States

    private var skeletonState: some View {
        VStack(spacing: 16) {
            SkeletonView(height: 100, cornerRadius: 50).frame(width: 100)
            SkeletonView(height: 20).frame(width: 160)
            SkeletonView(height: 14).frame(width: 120)
            SkeletonView(height: 140)
            SkeletonView(height: 200)
        }
        .padding()
    }

    private func profileContent(_ profile: UserProfile) -> some View {
        ScrollView(showsIndicators: false) {
            VStack(spacing: 20) {
                // Hero header card
                heroCard(profile)

                // Stats grid
                statsGrid(profile)

                // Info card
                infoCard(profile)

                // Edit button
                Button(action: { vm.showEditProfile = true }) {
                    Text("ویرایش پروفایل")
                }
                .buttonStyle(OutlineButtonStyle())
                .padding(.horizontal)

                Spacer(minLength: 80)
            }
            .padding(.top, 8)
        }
        .refreshable { vm.fetchProfile() }
        .sheet(isPresented: $vm.showEditProfile) {
            EditProfileView(profile: profile, isPresented: $vm.showEditProfile) { updated in
                vm.saveProfile(updated)
            }
        }
    }

    private func heroCard(_ profile: UserProfile) -> some View {
        ZStack(alignment: .bottom) {
            // Gradient background
            UfitTheme.heroGradient
                .frame(height: 180)

            VStack(spacing: 12) {
                // Avatar
                ZStack {
                    Circle()
                        .fill(UfitTheme.accentDim)
                        .frame(width: 88, height: 88)
                        .overlay(Circle().stroke(UfitTheme.accent, lineWidth: 2))
                    Image(systemName: "person.fill")
                        .font(.system(size: 36))
                        .foregroundColor(UfitTheme.accent)
                }
                .shadow(color: UfitTheme.accentShadow, radius: 14)

                VStack(spacing: 4) {
                    Text(profile.name.isEmpty ? "کاربر عزیز" : profile.name)
                        .font(.title3.weight(.bold))
                        .foregroundColor(UfitTheme.textPrimary)
                    Text(profile.email)
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                }
            }
            .padding(.bottom, 20)
        }
        .frame(maxWidth: .infinity)
        .cornerRadius(UfitTheme.cornerRadiusLarge)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusLarge)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        .padding(.horizontal)
    }

    private func statsGrid(_ profile: UserProfile) -> some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            ProgressCard(
                title: "تمرینات تکمیل شده",
                value: "\(profile.totalWorkoutsCompleted)",
                icon: "dumbbell.fill",
                color: UfitTheme.accent
            )
            ProgressCard(
                title: "استریک فعلی",
                value: "\(profile.currentStreak) روز",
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
                value: profile.primaryGoal.isEmpty ? "—" : profile.primaryGoal,
                icon: "target",
                color: UfitTheme.success
            )
        }
        .padding(.horizontal)
    }

    private func infoCard(_ profile: UserProfile) -> some View {
        VStack(spacing: 0) {
            // Section header
            HStack(spacing: 8) {
                Image(systemName: "person.text.rectangle.fill")
                    .foregroundColor(UfitTheme.accent)
                    .font(.subheadline)
                Text("اطلاعات شخصی")
                    .font(.headline)
                    .foregroundColor(UfitTheme.textPrimary)
                Spacer()
            }
            .padding()

            Divider().background(UfitTheme.borderSubtle)

            Group {
                InfoRow(label: "سن", value: "\(profile.getAge()) سال")
                Divider().background(UfitTheme.borderSubtle).padding(.leading)
                InfoRow(label: isImperial ? "قد (in)" : "قد (cm)",
                        value: isImperial
                            ? String(format: "%.0f in", profile.heightCm / 2.54)
                            : "\(Int(profile.heightCm)) cm")
                Divider().background(UfitTheme.borderSubtle).padding(.leading)
                InfoRow(label: "جنسیت", value: profile.gender)
                if !profile.equipment.isEmpty {
                    Divider().background(UfitTheme.borderSubtle).padding(.leading)
                    InfoRow(label: "تجهیزات", value: profile.equipment.joined(separator: "، "))
                }
                if !profile.injuries.isEmpty {
                    Divider().background(UfitTheme.borderSubtle).padding(.leading)
                    InfoRow(label: "محدودیت‌ها", value: profile.injuries)
                }
            }
        }
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        .padding(.horizontal)
    }

    private func errorState(_ message: String) -> some View {
        VStack(spacing: 16) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.system(size: 48))
                .foregroundColor(UfitTheme.error)
            Text(message)
                .foregroundColor(UfitTheme.textSecondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal)
            Button("تلاش مجدد") { vm.fetchProfile() }
                .buttonStyle(PrimaryButtonStyle())
                .frame(maxWidth: 200)
        }
    }

    private var emptyState: some View {
        VStack(spacing: 20) {
            Image(systemName: "person.crop.circle.badge.plus")
                .font(.system(size: 64))
                .foregroundColor(UfitTheme.accent)
            Text("پروفایل شما کامل نیست")
                .font(.title3.weight(.bold))
                .foregroundColor(UfitTheme.textPrimary)
            Text("برای دریافت برنامه تمرینی دقیق، پروفایل خود را تکمیل کنید.")
                .multilineTextAlignment(.center)
                .foregroundColor(UfitTheme.textSecondary)
                .padding(.horizontal)
            Button("تکمیل پروفایل") {
                if let userId = AuthenticationService.shared.currentUserId {
                    vm.profile = UserProfile(userId: userId)
                    vm.showEditProfile = true
                }
            }
            .buttonStyle(PrimaryButtonStyle())
            .frame(maxWidth: 220)
        }
        .sheet(isPresented: $vm.showEditProfile) {
            if let profile = vm.profile {
                EditProfileView(profile: profile, isPresented: $vm.showEditProfile) { updated in
                    vm.saveProfile(updated)
                }
            }
        }
    }
}

// MARK: - EditProfileView (unchanged logic, refreshed UI)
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
        self._name   = State(initialValue: profile.name)
        self._weight = State(initialValue: String(profile.weightKg))
        self._height = State(initialValue: String(Int(profile.heightCm)))
        self._age    = State(initialValue: String(profile.getAge()))
        self._goal   = State(initialValue: profile.primaryGoal.isEmpty ? "کاهش وزن" : profile.primaryGoal)
    }

    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("تنظیمات")) {
                    Toggle("سیستم امپریال (Lbs/Ft)", isOn: $isImperial)
                        .onChange(of: isImperial) { _ in updateFields() }
                }
                Section(header: Text("اطلاعات عمومی")) {
                    VStack(alignment: .leading) {
                        Text("نام").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $name)
                    }
                    VStack(alignment: .leading) {
                        Text(isImperial ? "وزن (lbs)" : "وزن (kg)").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $weight).keyboardType(.decimalPad)
                    }
                    VStack(alignment: .leading) {
                        Text(isImperial ? "قد (inches)" : "قد (cm)").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $height).keyboardType(.numberPad)
                    }
                    VStack(alignment: .leading) {
                        Text("سن").font(.caption).foregroundColor(.secondary)
                        TextField("", text: $age).keyboardType(.numberPad)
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
                    var updated = profile
                    updated.name = name
                    updated.primaryGoal = goal
                    if let w = Double(weight) { updated.weightKg = isImperial ? w / 2.20462 : w }
                    if let h = Double(height) { updated.heightCm = isImperial ? h * 2.54 : h }
                    if let a = Int(age), a > 0 {
                        updated.yearOfBirth = Calendar.current.component(.year, from: Date()) - a
                    }
                    onSave(updated)
                    isPresented = false
                }
            )
        }
        .environment(\.layoutDirection, .rightToLeft)
    }

    private func updateFields() {
        if isImperial {
            weight = String(format: "%.1f", profile.weightKg * 2.20462)
            height = String(format: "%.0f", profile.heightCm / 2.54)
        } else {
            weight = String(format: "%.1f", profile.weightKg)
            height = String(format: "%.0f", profile.heightCm)
        }
    }
}

// MARK: - Reusable Row Components
struct HeaderRow: View {
    let title: String
    let icon: String

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: icon).foregroundColor(UfitTheme.accent)
            Text(title).font(.headline).foregroundColor(UfitTheme.textPrimary)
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
                .font(.subheadline)
                .foregroundColor(UfitTheme.textSecondary)
            Spacer()
            Text(value)
                .font(.subheadline.weight(.medium))
                .foregroundColor(UfitTheme.textPrimary)
        }
        .padding(.horizontal)
        .padding(.vertical, 12)
    }
}

struct ProfileView_Previews: PreviewProvider {
    static var previews: some View { ProfileView() }
}
