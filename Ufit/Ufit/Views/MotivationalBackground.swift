import SwiftUI

// Reusable background component for consistent app-wide backgrounds
struct MotivationalBackground: View {
    @State private var currentImageIndex = Int.random(in: 0..<12)
    
    let motivationalImages = [
        "motivational_1", "motivational_2", "motivational_3",
        "motivational_4", "motivational_5", "motivational_6",
        "motivational_7", "motivational_8", "motivational_9",
        "motivational_10", "motivational_11", "motivational_12"
    ]
    
    var body: some View {
        if let image = UIImage(named: motivationalImages[currentImageIndex]) {
            Image(uiImage: image)
                .resizable()
                .aspectRatio(contentMode: .fill)
                .frame(width: UIScreen.main.bounds.width, height: UIScreen.main.bounds.height)
                .overlay(Color.black.opacity(0.75))
                .edgesIgnoringSafeArea(.all)
        } else {
            UfitTheme.background.edgesIgnoringSafeArea(.all)
        }
    }
}
