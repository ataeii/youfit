import SwiftUI

struct UfitTheme {
    // Core Colors
    static let background = Color(hex: "000000") // Pure Black
    static let surface = Color(hex: "1C1C1E") // Dark Gray Card
    static let surfaceSecondary = Color(hex: "2C2C2E") // Slightly Lighter Gray
    static let accent = Color(hex: "FF9500") // Deep Orange (Fitbod style)
    static let accentDim = Color(hex: "FF9500").opacity(0.3)
    
    // Semantic Colors
    static let success = Color(hex: "34C759") // Green
    static let warning = Color(hex: "FFCC00") // Yellow
    static let error = Color(hex: "FF3B30") // Red
    static let info = Color(hex: "007AFF") // Blue
    
    // Text Colors
    static let textPrimary = Color.white
    static let textSecondary = Color(hex: "8E8E93")
    static let textTertiary = Color(hex: "48484A")
    
    // Gradients
    static let primaryGradient = LinearGradient(
        gradient: Gradient(colors: [Color(hex: "FF9500"), Color(hex: "FF5E3A")]),
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )
    
    static let darkGradient = LinearGradient(
        gradient: Gradient(colors: [Color(hex: "1C1C1E"), Color.black]),
        startPoint: .top,
        endPoint: .bottom
    )
    
    // Shadows
    static let cardShadow = Color.black.opacity(0.3)
    
    // Layout
    static let cornerRadius: CGFloat = 16
    static let padding: CGFloat = 16
}

extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3: // RGB (12-bit)
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6: // RGB (24-bit)
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8: // ARGB (32-bit)
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (1, 1, 1, 0)
        }
        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue: Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}

// MARK: - Button Styles

struct PrimaryButtonStyle: ButtonStyle {
    var isDisabled: Bool = false
    
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding()
            .frame(maxWidth: .infinity)
            .background(
                isDisabled ? LinearGradient(colors: [Color.gray], startPoint: .leading, endPoint: .trailing) : UfitTheme.primaryGradient
            )
            .foregroundColor(.white)
            .font(.headline)
            .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius))
            .shadow(color: isDisabled ? .clear : UfitTheme.accent.opacity(0.3), radius: 10, x: 0, y: 5)
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .opacity(isDisabled ? 0.6 : 1.0)
            .animation(.spring(response: 0.3, dampingFraction: 0.6), value: configuration.isPressed)
    }
}

struct SecondaryButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding()
            .frame(maxWidth: .infinity)
            .background(UfitTheme.surfaceSecondary)
            .foregroundColor(UfitTheme.textPrimary)
            .font(.headline)
            .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius))
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .animation(.spring(response: 0.3, dampingFraction: 0.6), value: configuration.isPressed)
    }
}

struct OutlineButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding()
            .frame(maxWidth: .infinity)
            .background(Color.clear)
            .foregroundColor(UfitTheme.accent)
            .font(.headline)
            .overlay(
                RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                    .stroke(UfitTheme.accent, lineWidth: 2)
            )
            .scaleEffect(configuration.isPressed ? 0.98 : 1.0)
            .animation(.spring(response: 0.3, dampingFraction: 0.6), value: configuration.isPressed)
    }
}

// MARK: - TextField Styles

struct DarkTextFieldStyle: TextFieldStyle {
    func _body(configuration: TextField<Self._Label>) -> some View {
        configuration
            .padding()
            .background(UfitTheme.surface)
            .cornerRadius(UfitTheme.cornerRadius)
            .foregroundColor(UfitTheme.textPrimary)
            .overlay(
                RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                    .stroke(UfitTheme.surfaceSecondary, lineWidth: 1)
            )
    }
}

// MARK: - View Modifiers

struct CardModifier: ViewModifier {
    func body(content: Content) -> some View {
        content
            .background(UfitTheme.surface)
            .cornerRadius(UfitTheme.cornerRadius)
            .shadow(color: UfitTheme.cardShadow, radius: 10, x: 0, y: 5)
    }
}

extension View {
    func cardStyle() -> some View {
        self.modifier(CardModifier())
    }
}
