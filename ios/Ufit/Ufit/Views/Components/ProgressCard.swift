import SwiftUI

struct ProgressCard: View {
    let title: String
    let value: String
    let icon: String
    var color: Color = UfitTheme.accent

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            // Icon
            Image(systemName: icon)
                .font(.title3)
                .foregroundColor(color)
                .padding(10)
                .background(color.opacity(0.12))
                .clipShape(RoundedRectangle(cornerRadius: 10))
                .overlay(RoundedRectangle(cornerRadius: 10).stroke(color.opacity(0.2), lineWidth: 1))

            // Value + title
            VStack(alignment: .leading, spacing: 3) {
                Text(value)
                    .font(.system(size: 22, weight: .bold, design: .rounded))
                    .foregroundColor(UfitTheme.textPrimary)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)

                Text(title)
                    .font(.caption)
                    .foregroundColor(UfitTheme.textSecondary)
                    .lineLimit(2)
            }
        }
        .padding(UfitTheme.padding)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(UfitTheme.surface)
        .cornerRadius(UfitTheme.cornerRadius)
        .overlay(RoundedRectangle(cornerRadius: UfitTheme.cornerRadius)
            .stroke(UfitTheme.borderSubtle, lineWidth: 1))
        .shadow(color: UfitTheme.cardShadow, radius: 8, x: 0, y: 4)
    }
}
