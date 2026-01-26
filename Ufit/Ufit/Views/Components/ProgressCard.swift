import SwiftUI

struct ProgressCard: View {
    let title: String
    let value: String
    let icon: String
    var color: Color = UfitTheme.accent
    
    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Image(systemName: icon)
                    .font(.title2)
                    .foregroundColor(color)
                    .padding(8)
                    .background(color.opacity(0.1))
                    .clipShape(Circle())
                
                Spacer()
            }
            
            VStack(alignment: .leading, spacing: 4) {
                Text(value)
                    .font(.system(size: 24, weight: .bold, design: .rounded))
                    .foregroundColor(UfitTheme.textPrimary)
                
                Text(title)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
            }
        }
        .padding()
        .background(UfitTheme.surface)
        .cornerRadius(16)
        .shadow(color: UfitTheme.cardShadow, radius: 10, x: 0, y: 5)
    }
}
