import SwiftUI

// MARK: - Design System
struct UfitTheme {
    // MARK: Backgrounds
    static let background           = Color(hex: "080808")
    static let surface              = Color(hex: "141414")
    static let surfaceSecondary     = Color(hex: "1E1E1E")
    static let surfaceTertiary      = Color(hex: "2A2A2A")

    // MARK: Brand — Emerald Green
    static let accent               = Color(hex: "22C55E")
    static let accentLight          = Color(hex: "4ADE80")
    static let accentDeep           = Color(hex: "16A34A")
    static let accentDim            = Color(hex: "22C55E").opacity(0.12)
    static let accentBorder         = Color(hex: "22C55E").opacity(0.35)

    // MARK: Semantic
    static let success              = Color(hex: "22C55E")
    static let warning              = Color(hex: "FBBF24")
    static let error                = Color(hex: "EF4444")
    static let info                 = Color(hex: "60A5FA")

    // MARK: Text
    static let textPrimary          = Color.white
    static let textSecondary        = Color(hex: "A1A1AA")
    static let textTertiary         = Color(hex: "52525B")

    // MARK: Borders
    static let borderSubtle         = Color.white.opacity(0.06)
    static let borderMedium         = Color.white.opacity(0.12)

    // MARK: Gradients
    static let primaryGradient = LinearGradient(
        colors: [Color(hex: "22C55E"), Color(hex: "16A34A")],
        startPoint: .topLeading, endPoint: .bottomTrailing
    )
    static let heroGradient = LinearGradient(
        colors: [Color(hex: "052E16").opacity(0.9), Color(hex: "080808")],
        startPoint: .top, endPoint: .bottom
    )
    static let darkGradient = LinearGradient(
        colors: [Color(hex: "1A1A1A"), Color(hex: "080808")],
        startPoint: .top, endPoint: .bottom
    )

    // MARK: Shadows
    static let cardShadow           = Color.black.opacity(0.5)
    static let accentShadow         = Color(hex: "22C55E").opacity(0.25)

    // MARK: Layout
    static let cornerRadius:        CGFloat = 16
    static let cornerRadiusSmall:   CGFloat = 10
    static let cornerRadiusLarge:   CGFloat = 24
    static let padding:             CGFloat = 16
    static let paddingSmall:        CGFloat = 10
    static let paddingLarge:        CGFloat = 24
}

// MARK: - Hex Color Init
extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3: (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6: (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8: (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default: (a, r, g, b) = (255, 0, 0, 0)
        }
        self.init(.sRGB,
                  red: Double(r) / 255,
                  green: Double(g) / 255,
                  blue: Double(b) / 255,
                  opacity: Double(a) / 255)
    }
}

// MARK: - Button Styles

struct PrimaryButtonStyle: ButtonStyle {
    var isDisabled: Bool = false

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding(.vertical, 15)
            .padding(.horizontal, 20)
            .frame(maxWidth: .infinity)
            .background(
                Group {
                    if isDisabled {
                        AnyView(UfitTheme.surfaceSecondary)
                    } else {
                        AnyView(UfitTheme.primaryGradient)
                    }
                }
            )
            .foregroundColor(isDisabled ? UfitTheme.textTertiary : .white)
            .font(.system(size: 16, weight: .semibold))
            .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius))
            .shadow(color: isDisabled ? .clear : UfitTheme.accentShadow, radius: 14, x: 0, y: 6)
            .scaleEffect(configuration.isPressed ? 0.97 : 1.0)
            .opacity(isDisabled ? 0.5 : 1.0)
            .animation(.spring(response: 0.25, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

struct SecondaryButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding(.vertical, 15)
            .padding(.horizontal, 20)
            .frame(maxWidth: .infinity)
            .background(UfitTheme.surface)
            .foregroundColor(UfitTheme.textPrimary)
            .font(.system(size: 16, weight: .semibold))
            .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius))
            .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                .stroke(UfitTheme.borderMedium, lineWidth: 1))
            .scaleEffect(configuration.isPressed ? 0.97 : 1.0)
            .animation(.spring(response: 0.25, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

struct OutlineButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding(.vertical, 15)
            .padding(.horizontal, 20)
            .frame(maxWidth: .infinity)
            .background(UfitTheme.accentDim)
            .foregroundColor(UfitTheme.accent)
            .font(.system(size: 16, weight: .semibold))
            .clipShape(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius))
            .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                .stroke(UfitTheme.accentBorder, lineWidth: 1.5))
            .scaleEffect(configuration.isPressed ? 0.97 : 1.0)
            .animation(.spring(response: 0.25, dampingFraction: 0.7), value: configuration.isPressed)
    }
}

// MARK: - TextField Style

struct DarkTextFieldStyle: TextFieldStyle {
    func _body(configuration: TextField<Self._Label>) -> some View {
        configuration
            .padding(.vertical, 14)
            .padding(.horizontal, 16)
            .background(UfitTheme.surface)
            .cornerRadius(UfitTheme.cornerRadius)
            .foregroundColor(UfitTheme.textPrimary)
            .overlay(
                RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                    .stroke(UfitTheme.borderSubtle, lineWidth: 1)
            )
    }
}

// MARK: - Card Modifier

struct CardModifier: ViewModifier {
    func body(content: Content) -> some View {
        content
            .background(UfitTheme.surface)
            .cornerRadius(UfitTheme.cornerRadius)
            .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
                .stroke(UfitTheme.borderSubtle, lineWidth: 1))
            .shadow(color: UfitTheme.cardShadow, radius: 8, x: 0, y: 4)
    }
}

extension View {
    func cardStyle() -> some View { modifier(CardModifier()) }
}

// MARK: - Tag / Badge Style

struct AccentTagStyle: ViewModifier {
    func body(content: Content) -> some View {
        content
            .font(.caption.weight(.semibold))
            .foregroundColor(UfitTheme.accent)
            .padding(.horizontal, 10)
            .padding(.vertical, 4)
            .background(UfitTheme.accentDim)
            .clipShape(Capsule())
            .overlay(Capsule().stroke(UfitTheme.accentBorder, lineWidth: 1))
    }
}

extension View {
    func accentTag() -> some View { modifier(AccentTagStyle()) }
}
