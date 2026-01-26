import SwiftUI

struct MotivationalLoadingView: View {
    @State private var currentQuoteIndex = 0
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
    
    // 12 motivational images
    let motivationalImages = [
        "motivational_1", "motivational_2", "motivational_3",
        "motivational_4", "motivational_5", "motivational_6",
        "motivational_7", "motivational_8", "motivational_9",
        "motivational_10", "motivational_11", "motivational_12"
    ]
    
    var body: some View {
        ZStack {
            // Single background image with transition
            if let image = UIImage(named: motivationalImages[currentQuoteIndex]) {
                Image(uiImage: image)
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: UIScreen.main.bounds.width, height: UIScreen.main.bounds.height)
                    .overlay(Color.black.opacity(0.75))
                    .edgesIgnoringSafeArea(.all)
                    .transition(.opacity)
                    .id(currentQuoteIndex) // Force SwiftUI to treat each image as unique
            }
            
            VStack(spacing: 30) {
                Spacer()
                
                // Progress indicator
                ProgressView()
                    .progressViewStyle(CircularProgressViewStyle(tint: UfitTheme.accent))
                    .scaleEffect(1.5)
                
                Text("در حال ساخت برنامه اختصاصی شما...")
                    .font(.headline)
                    .foregroundColor(.white)
                
                // Rotating motivational quote
                Text(quotes[currentQuoteIndex])
                    .font(.title3)
                    .fontWeight(.semibold)
                    .foregroundColor(UfitTheme.accent)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 40)
                    .opacity(opacity)
                    .id(currentQuoteIndex) // Force re-render
                
                Spacer()
            }
        }
        .onAppear {
            startQuoteRotation()
        }
    }
    
    func startQuoteRotation() {
        Timer.scheduledTimer(withTimeInterval: 3.0, repeats: true) { _ in
            withAnimation(.easeInOut(duration: 0.8)) {
                currentQuoteIndex = (currentQuoteIndex + 1) % quotes.count
            }
        }
    }
}
