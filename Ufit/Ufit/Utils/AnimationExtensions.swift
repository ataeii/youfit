import SwiftUI

extension View {
    // MARK: - Transitions
    
    func transitionFade(duration: Double = 0.3) -> some View {
        self.transition(.opacity.animation(.easeInOut(duration: duration)))
    }
    
    func transitionSlide(duration: Double = 0.3) -> some View {
        self.transition(.move(edge: .trailing).combined(with: .opacity).animation(.easeInOut(duration: duration)))
    }
    
    // MARK: - Animations
    
    func animateOnAppear(perform action: @escaping () -> Void) -> some View {
        self.onAppear {
            withAnimation {
                action()
            }
        }
    }
    
    // MARK: - Effects
    
    func pulsate(scale: CGFloat = 1.1, duration: Double = 1.0) -> some View {
        self.modifier(PulsateEffect(scale: scale, duration: duration))
    }
    
    func shimmering() -> some View {
        self.modifier(ShimmerEffect())
    }
}

struct PulsateEffect: ViewModifier {
    let scale: CGFloat
    let duration: Double
    @State private var isPulsing = false
    
    func body(content: Content) -> some View {
        content
            .scaleEffect(isPulsing ? scale : 1.0)
            .animation(
                Animation.easeInOut(duration: duration)
                    .repeatForever(autoreverses: true),
                value: isPulsing
            )
            .onAppear {
                isPulsing = true
            }
    }
}

struct ShimmerEffect: ViewModifier {
    @State private var phrase = false
    
    func body(content: Content) -> some View {
        content
            .overlay(
                GeometryReader { geometry in
                    Color.white.opacity(0.1)
                        .blur(radius: 5)
                        .mask(
                            Rectangle()
                                .fill(
                                    LinearGradient(gradient: Gradient(colors: [.clear, .white.opacity(0.5), .clear]), startPoint: .topLeading, endPoint: .bottomTrailing)
                                )
                                .rotationEffect(.init(degrees: 30))
                                .offset(x: phrase ? geometry.size.width + 100 : -geometry.size.width - 100, y: 0)
                        )
                }
            )
            .onAppear {
                withAnimation(Animation.linear(duration: 1.5).repeatForever(autoreverses: false)) {
                    phrase.toggle()
                }
            }
    }
}
