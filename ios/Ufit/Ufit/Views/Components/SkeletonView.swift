import SwiftUI

struct SkeletonView: View {
    var height: CGFloat = 20
    var cornerRadius: CGFloat = 8
    
    var body: some View {
        Rectangle()
            .fill(UfitTheme.surfaceSecondary)
            .frame(height: height)
            .cornerRadius(cornerRadius)
            .shimmering()
    }
}
