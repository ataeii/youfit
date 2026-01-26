import SwiftUI

struct LoginView: View {
    @State private var email = ""
    @State private var password = ""
    @State private var isLoading = false
    @State private var errorMessage: String?
    @State private var showResetPassword = false
    @State private var isSignUp = false
    @State private var name = ""
    
    @State private var agreedToPrivacy = false
    
    // Animation states
    @State private var showContent = false
    
    var body: some View {
        ZStack {
            // Background
            UfitTheme.background
                .edgesIgnoringSafeArea(.all)
            
            // Decorative Gradients
            VStack {
                HStack {
                    Circle()
                        .fill(UfitTheme.accent)
                        .blur(radius: 60)
                        .frame(width: 200, height: 200)
                        .opacity(0.15)
                        .offset(x: -100, y: -100)
                    Spacer()
                }
                Spacer()
                HStack {
                    Spacer()
                    Circle()
                        .fill(UfitTheme.accent)
                        .blur(radius: 60)
                        .frame(width: 200, height: 200)
                        .opacity(0.15)
                        .offset(x: 100, y: 100)
                }
            }
            .edgesIgnoringSafeArea(.all)
            
            VStack(spacing: 30) {
                Spacer()
                
                // Logo & Title
                VStack(spacing: 15) {
                    Image("youfit_icon_original")
                        .resizable()
                        .scaledToFit()
                        .frame(width: 100, height: 100)
                        .shadow(color: UfitTheme.accent.opacity(0.5), radius: 20, x: 0, y: 0)
                        .pulsate(scale: 1.05, duration: 2.0)
                    
                    Text("UFIT")
                        .font(.system(size: 40, weight: .heavy, design: .rounded))
                        .foregroundColor(UfitTheme.accent)
                        .tracking(4)
                    
                    Text("همراه هوشمند تناسب اندام شما")
                        .font(.headline)
                        .foregroundColor(UfitTheme.textSecondary)
                }
                .opacity(showContent ? 1 : 0)
                .offset(y: showContent ? 0 : -20)
                .animation(.easeOut(duration: 0.8).delay(0.2), value: showContent)
                
                Spacer()
                
                // Form Fields
                VStack(spacing: 20) {
                    if isSignUp {
                        VStack(alignment: .leading, spacing: 8) {
                            Text("نام و نام خانوادگی")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            
                            TextField("نام شما", text: $name)
                                .textFieldStyle(DarkTextFieldStyle())
                                .colorScheme(.dark)
                                .textContentType(.name)
                        }
                        .transition(.move(edge: .top).combined(with: .opacity))
                    }

                    VStack(alignment: .leading, spacing: 8) {
                        Text("ایمیل")
                            .font(.caption)
                            .foregroundColor(UfitTheme.textSecondary)
                        
                        TextField("example@email.com", text: $email)
                            .textFieldStyle(DarkTextFieldStyle())
                            .keyboardType(.emailAddress)
                            .autocapitalization(.none)
                            .colorScheme(.dark)
                            .textContentType(.emailAddress)
                    }
                    
                    VStack(alignment: .leading, spacing: 8) {
                        HStack {
                            Text("رمز عبور")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            Spacer()
                            Button(action: { showResetPassword = true }) {
                                Text("فراموشی رمز؟")
                                    .font(.caption)
                                    .foregroundColor(UfitTheme.accent)
                            }
                        }
                        
                        SecureField("••••••••", text: $password)
                            .textFieldStyle(DarkTextFieldStyle())
                            .colorScheme(.dark)
                            .textContentType(.password)
                    }
                    
                    // Privacy Policy Checkbox
                    Toggle(isOn: $agreedToPrivacy) {
                        HStack(spacing: 4) {
                            Text("من با")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                            
                            Link("قوانین و حریم خصوصی", destination: URL(string: "https://youfit-app.com/privacy-policy")!)
                                .font(.caption)
                                .foregroundColor(UfitTheme.accent)
                            
                            Text("موافقم")
                                .font(.caption)
                                .foregroundColor(UfitTheme.textSecondary)
                        }
                    }
                    .toggleStyle(CheckboxToggleStyle())
                }
                .padding(.horizontal)
                .opacity(showContent ? 1 : 0)
                .offset(y: showContent ? 0 : 20)
                .animation(.easeOut(duration: 0.8).delay(0.4), value: showContent)
                
                // Error Message
                if let error = errorMessage {
                    HStack {
                        Image(systemName: "exclamationmark.triangle.fill")
                        Text(error)
                            .font(.caption)
                    }
                    .foregroundColor(UfitTheme.error)
                    .padding()
                    .background(UfitTheme.error.opacity(0.1))
                    .cornerRadius(8)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
                    .animation(.spring(), value: errorMessage)
                }
                
                // Action Buttons
                VStack(spacing: 16) {
                    Button(action: handleAction) {
                        HStack {
                            if isLoading {
                                ProgressView()
                                    .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                    .padding(.trailing, 8)
                            }
                            Text(isSignUp ? "ثبت نام" : "ورود به حساب")
                        }
                    }
                    .buttonStyle(PrimaryButtonStyle(isDisabled: isLoading || email.isEmpty || password.isEmpty || (isSignUp && name.isEmpty) || !agreedToPrivacy))
                    .disabled(isLoading || email.isEmpty || password.isEmpty || (isSignUp && name.isEmpty) || !agreedToPrivacy)
                    .hapticFeedback(style: .medium)
                    
                    // Google Sign-In Button
                    Button(action: handleGoogleSignIn) {
                        HStack(spacing: 12) {
                            if isLoading {
                                ProgressView()
                                    .progressViewStyle(CircularProgressViewStyle(tint: .black))
                            } else {
                                Image(systemName: "g.circle.fill")
                                    .foregroundColor(.red)
                                Text("ورود با گوگل")
                                    .fontWeight(.semibold)
                            }
                        }
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color.white)
                        .foregroundColor(.black)
                        .cornerRadius(12)
                        .shadow(color: .black.opacity(0.1), radius: 5, x: 0, y: 2)
                    }
                    .disabled(isLoading || !agreedToPrivacy)
                    .hapticFeedback(style: .medium)
                    
                    Button(action: {
                        withAnimation {
                            isSignUp.toggle()
                        }
                    }) {
                        Text(isSignUp ? "حساب کاربری دارید؟ وارد شوید" : "ساخت حساب جدید")
                    }
                    .buttonStyle(SecondaryButtonStyle())
                    .hapticFeedback(style: .light)
                }
                .padding(.horizontal)
                .opacity(showContent ? 1 : 0)
                .offset(y: showContent ? 0 : 20)
                .animation(.easeOut(duration: 0.8).delay(0.6), value: showContent)
                
                Spacer()
                
                Text("نسخه ۱.۰.۰")
                    .font(.caption2)
                    .foregroundColor(UfitTheme.textSecondary)
                    .opacity(0.5)
            }
            .padding()
        }
        .edgesIgnoringSafeArea(.all)
        .environment(\.layoutDirection, .rightToLeft)
        .onAppear {
            showContent = true
        }
    }
    
    func handleAction() {
        HapticManager.shared.impact(style: .medium)
        isLoading = true
        errorMessage = nil
        
        Task {
            do {
                if isSignUp {
                    try await AuthenticationService.shared.signUp(email: email, password: password, name: name)
                } else {
                    try await AuthenticationService.shared.signIn(email: email, password: password)
                }
                HapticManager.shared.notification(type: .success)
                isLoading = false
            } catch {
                HapticManager.shared.notification(type: .error)
                isLoading = false
                errorMessage = "خطا: \(error.localizedDescription)"
            }
        }
    }
    
    func handleGoogleSignIn() {
        if !agreedToPrivacy {
            errorMessage = "لطفاً با قوانین موافقت کنید"
            return
        }
        
        HapticManager.shared.impact(style: .medium)
        isLoading = true
        errorMessage = nil
        
        Task {
            do {
                try await AuthenticationService.shared.signInWithGoogle()
                HapticManager.shared.notification(type: .success)
                isLoading = false
            } catch {
                HapticManager.shared.notification(type: .error)
                isLoading = false
                errorMessage = "خطا در ورود با گوگل: \(error.localizedDescription)"
            }
        }
    }
}

struct CheckboxToggleStyle: ToggleStyle {
    func makeBody(configuration: Configuration) -> some View {
        Button(action: {
            configuration.isOn.toggle()
        }) {
            HStack {
                Image(systemName: configuration.isOn ? "checkmark.square.fill" : "square")
                    .foregroundColor(configuration.isOn ? UfitTheme.accent : UfitTheme.textSecondary)
                configuration.label
            }
        }
    }
}

struct LoginView_Previews: PreviewProvider {
    static var previews: some View {
        LoginView()
    }
}
