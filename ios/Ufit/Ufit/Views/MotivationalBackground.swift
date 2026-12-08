import SwiftUI

struct MotivationalBackground: View {
    @State private var currentImageIndex = Int.random(in: 0..<12)

    let motivationalImages = (1...12).map { "motivational_\($0)" }

    var body: some View {
        if let image = UIImage(named: motivationalImages[currentImageIndex]) {
            Image(uiImage: image)
                .resizable()
                .aspectRatio(contentMode: .fill)
                .frame(width: UIScreen.main.bounds.width, height: UIScreen.main.bounds.height)
                .overlay(Color.black.opacity(0.8))
                .ignoresSafeArea()
        } else {
            UfitTheme.background.ignoresSafeArea()
        }
    }
}
