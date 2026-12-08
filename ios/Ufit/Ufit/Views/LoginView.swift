import SwiftUI

// MARK: - ViewModel
@MainActor
class LoginViewModel: ObservableObject {
    @Published var email = ""
    @Published var password = ""
    @Published var name = ""
    @Published var isSignUp = false
    @Published var agreedToPrivacy = false
    @Published var isLoading = false
    @Published var errorMessage: String?

    var canSubmit: Bool {
        !email.isEmpty && !password.isEmpty &&
        (!isSignUp || !name.isEmpty) &&
        agreedToPrivacy && !isLoading
    }

    func submit() {
        Task {
            isLoading = true
            errorMessage = nil
            do {
                if isSignUp {
                    try await AuthenticationService.shared.signUp(email: email, password: password, name: name)
                } else {
                    try await AuthenticationService.shared.signIn(email: email, password: password)
                }
                HapticManager.shared.notification(type: .success)
            } catch {
                HapticManager.shared.notification(type: .error)
                errorMessage = error.localizedDescription
            }
            isLoading = false
        }
    }

    func signInWithGoogle() {
        guard agreedToPrivacy else {
            errorMessage = "لطفاً با قوانین موافقت کنید"
            return
        }
        Task {
            isLoading = true
            errorMessage = nil
            do {
                try await AuthenticationService.shared.signInWithGoogle()
                HapticManager.shared.notification(type: .success)
            } catch {
                HapticManager.shared.notification(type: .error)
                errorMessage = error.localizedDescription
            }
            isLoading = false
        }
    }
}

// MARK: - View
struct LoginView: View {
    @StateObject private var vm = LoginViewModel()
    @State private var showContent = false

    var body: some View {
        ZStack {
            UfitTheme.background.ignoresSafeArea()

            // Subtle green ambient glow
            VStack {
                Circle()
                    .fill(UfitTheme.accent)
                    .blur(radius: 80)
                    .frame(width: 300, height: 300)
                    .opacity(0.07)
                    .offset(x: -60, y: -120)
                Spacer()
            }
            .ignoresSafeArea()

            ScrollView(showsIndicators: false) {
                VStack(spacing: 32) {
                    Spacer().frame(height: 20)

                    // Hero
                    heroSection

                    // Form card
                    formCard

                    // Error
                    if let error = vm.errorMessage {
                        errorBanner(error)
                    }

                    // Action buttons
                    actionButtons

                    Text("نسخه ۱.۰.۰")
                        .font(.caption2)
                        .foregroundColor(UfitTheme.textTertiary)

                    Spacer().frame(height: 20)
                }
                .padding(.horizontal, UfitTheme.padding)
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
        .onAppear { withAnimation(.easeOut(duration: 0.6)) { showContent = true } }
    }

    // MARK: - Sections

    private var heroSection: some View {
        VStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(UfitTheme.accentDim)
                    .frame(width: 110, height: 110)
                    .overlay(Circle().stroke(UfitTheme.accentBorder, lineWidth: 1.5))

                Image("youfit_icon_original")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 70, height: 70)
                    .clipShape(Circle())
            }
            .shadow(color: UfitTheme.accentShadow, radius: 20)
            .pulsate(scale: 1.04, duration: 2.2)

            Text("UFIT")
                .font(.system(size: 38, weight: .heavy, design: .rounded))
                .foregroundColor(UfitTheme.accent)
                .tracking(5)

            Text("همراه هوشمند تناسب اندام شما")
                .font(.subheadline)
                .foregroundColor(UfitTheme.textSecondary)
        }
        .opacity(showContent ? 1 : 0)
        .offset(y: showContent ? 0 : -16)
        .animation(.easeOut(duration: 0.7).delay(0.1), value: showContent)
    }

    private var formCard: some View {
        VStack(spacing: 18) {
            if vm.isSignUp {
                LabeledField(label: "نام و نام خانوادگی", icon: "person") {
                    TextField("نام شما", text: $vm.name)
                        .textContentType(.name)
                        .colorScheme(.dark)
                }
                .transition(.move(edge: .top).combined(with: .opacity))
            }

            LabeledField(label: "ایمیل", icon: "envelope") {
                TextField("example@email.com", text: $vm.email)
                    .keyboardType(.emailAddress)
                    .autocapitalization(.none)
                    .textContentType(.emailAddress)
                    .colorScheme(.dark)
            }

            LabeledField(label: "رمز عبور", icon: "lock", trailing: {
                Button("فراموشی رمز؟") {}
                    .font(.caption)
                    .foregroundColor(UfitTheme.accent)
            }) {
                SecureField("••••••••", text: $vm.password)
                    .textContentType(.password)
                    .colorScheme(.dark)
            }

            // Privacy toggle
            privacyToggle
        }
        .padding(UfitTheme.paddingLarge)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadiusLarge)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusLarge)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        .shadow(color: UfitTheme.cardShadow, radius: 12, x: 0, y: 6)
        .opacity(showContent ? 1 : 0)
        .offset(y: showContent ? 0 : 20)
        .animation(.easeOut(duration: 0.7).delay(0.25), value: showContent)
    }

    private var privacyToggle: some View {
        Button(action: { vm.agreedToPrivacy.toggle() }) {
            HStack(spacing: 10) {
                ZStack {
                    RoundedRectangle(cornerRadius: 5)
                        .stroke(vm.agreedToPrivacy ? UfitTheme.accent : UfitTheme.borderMedium, lineWidth: 1.5)
                        .frame(width: 20, height: 20)
                    if vm.agreedToPrivacy {
                        RoundedRectangle(cornerRadius: 4)
                            .fill(UfitTheme.accent)
                            .frame(width: 12, height: 12)
                            .transition(.scale)
                    }
                }
                .animation(.spring(response: 0.2), value: vm.agreedToPrivacy)

                HStack(spacing: 4) {
                    Text("موافقت با")
                        .font(.caption)
                        .foregroundColor(UfitTheme.textSecondary)
                    Link("قوانین و حریم خصوصی",
                         destination: URL(string: "https://youfit-app.com/privacy-policy")!)
                        .font(.caption)
                        .foregroundColor(UfitTheme.accent)
                }
            }
        }
        .buttonStyle(PlainButtonStyle())
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private func errorBanner(_ message: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.caption)
            Text(message)
                .font(.caption)
                .multilineTextAlignment(.leading)
        }
        .foregroundColor(UfitTheme.error)
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(UfitTheme.error.opacity(0.1))
        .cornerRadius(UfitTheme.cornerRadiusSmall)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadiusSmall)
            .stroke(UfitTheme.error.opacity(0.3), lineWidth: 1))
        .transition(.move(edge: .top).combined(with: .opacity))
        .animation(.spring(), value: vm.errorMessage)
    }

    private var actionButtons: some View {
        VStack(spacing: 12) {
            Button(action: vm.submit) {
                HStack(spacing: 8) {
                    if vm.isLoading {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                            .scaleEffect(0.9)
                    }
                    Text(vm.isSignUp ? "ثبت نام" : "ورود به حساب")
                }
            }
            .buttonStyle(PrimaryButtonStyle(isDisabled: !vm.canSubmit))
            .disabled(!vm.canSubmit)

            Button(action: vm.signInWithGoogle) {
                HStack(spacing: 10) {
                    Image(systemName: "g.circle.fill")
                        .foregroundColor(.red)
                        .font(.title3)
                    Text("ورود با گوگل")
                        .fontWeight(.semibold)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 15)
                .background(Color.white)
                .foregroundColor(Color(hex: "111111"))
                .cornerRadius(UfitTheme.cornerRadius)
                .shadow(color: .black.opacity(0.15), radius: 6, x: 0, y: 3)
            }
            .disabled(vm.isLoading || !vm.agreedToPrivacy)
            .opacity((vm.isLoading || !vm.agreedToPrivacy) ? 0.5 : 1)

            Button(action: {
                withAnimation(.spring(response: 0.3, dampingFraction: 0.8)) {
                    vm.isSignUp.toggle()
                }
            }) {
                Text(vm.isSignUp ? "حساب کاربری دارید؟ وارد شوید" : "ساخت حساب جدید")
                    .foregroundColor(UfitTheme.textSecondary)
                    .font(.subheadline)
            }
            .padding(.top, 4)
        }
        .opacity(showContent ? 1 : 0)
        .animation(.easeOut(duration: 0.7).delay(0.4), value: showContent)
    }
}

// MARK: - Labeled Input Field

struct LabeledField<Content: View, Trailing: View>: View {
    let label: String
    let icon: String
    var trailing: (() -> Trailing)?
    let content: () -> Content

    init(label: String,
         icon: String,
         trailing: (() -> Trailing)? = nil,
         @ViewBuilder content: @escaping () -> Content) {
        self.label = label
        self.icon = icon
        self.trailing = trailing
        self.content = content
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Label(label, systemImage: icon)
                    .font(.caption.weight(.medium))
                    .foregroundColor(UfitTheme.textSecondary)
                Spacer()
                trailing?()
            }
            content()
                .textFieldStyle(DarkTextFieldStyle())
        }
    }
}

// Convenience init when no trailing view is needed
extension LabeledField where Trailing == EmptyView {
    init(label: String,
         icon: String,
         @ViewBuilder content: @escaping () -> Content) {
        self.init(label: label, icon: icon, trailing: nil, content: content)
    }
}

struct LoginView_Previews: PreviewProvider {
    static var previews: some View {
        LoginView()
    }
}
