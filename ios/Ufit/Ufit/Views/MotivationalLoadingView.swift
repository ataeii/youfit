import SwiftUI

struct MotivationalLoadingView: View {
    @State private var currentIndex = 0
    @State private var opacity: Double = 1.0

    let quotes = [
        "تنها یک تمرین با شکست فاصله داری!",
        "قدرت از درون می‌آید، نه از بیرون",
        "بدنت می‌تواند، ذهنت را متقاعد کن",
        "پیشرفت، نه کمال",
        "هر تمرین، یک قدم به جلو",
        "امروز سخت‌تر، فردا قوی‌تر",
        "هر روز فرصتی تازه است",
        "قدرت واقعی در پایداری است",
        "تو قوی‌تر از آنچه فکر می‌کنی هستی",
        "موفقیت نتیجه تلاش مداوم است",
        "بدنت شاهکار توست",
        "امروز را با انرژی شروع کن"
    ]

    let motivationalImages = (1...12).map { "motivational_\($0)" }

    var body: some View {
        ZStack {
            // Background image
            if let image = UIImage(named: motivationalImages[currentIndex]) {
                Image(uiImage: image)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: UIScreen.main.bounds.width, height: UIScreen.main.bounds.height)
                    .overlay(Color.black.opacity(0.78))
                    .ignoresSafeArea()
                    .transition(.opacity)
                    .id(currentIndex)
            } else {
                UfitTheme.background.ignoresSafeArea()
            }

            VStack(spacing: 28) {
                Spacer()

                // Animated logo ring
                ZStack {
                    Circle()
                        .stroke(UfitTheme.accentBorder, lineWidth: 2)
                        .frame(width: 80, height: 80)
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: UfitTheme.accent))
                        .scaleEffect(1.6)
                }

                VStack(spacing: 12) {
                    Text("در حال ساخت برنامه اختصاصی شما...")
                        .font(.headline)
                        .foregroundColor(.white)

                    Text(quotes[currentIndex])
                        .font(.title3.weight(.semibold))
                        .foregroundColor(UfitTheme.accent)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 40)
                        .opacity(opacity)
                        .id(currentIndex)
                }

                Spacer()
            }
        }
        .onAppear(perform: startRotation)
    }

    private func startRotation() {
        Timer.scheduledTimer(withTimeInterval: 3.0, repeats: true) { _ in
            withAnimation(.easeInOut(duration: 0.7)) {
                currentIndex = (currentIndex + 1) % quotes.count
            }
        }
    }
}
