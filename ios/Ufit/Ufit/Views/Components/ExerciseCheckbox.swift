import SwiftUI

struct ExerciseCheckbox: View {
    @Binding var isCompleted: Bool

    var body: some View {
        Button(action: {
            withAnimation(.spring(response: 0.25, dampingFraction: 0.6)) {
                isCompleted.toggle()
            }
            HapticManager.shared.impact(style: .medium)
        }) {
            ZStack {
                Circle()
                    .stroke(isCompleted ? UfitTheme.accent : UfitTheme.borderMedium, lineWidth: 2)
                    .frame(width: 26, height: 26)

                if isCompleted {
                    Circle()
                        .fill(UfitTheme.accentDim)
                        .frame(width: 26, height: 26)
                        .transition(.scale)

                    Image(systemName: "checkmark")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(UfitTheme.accent)
                        .transition(.scale.combined(with: .opacity))
                }
            }
            .contentShape(Circle())
        }
        .buttonStyle(PlainButtonStyle())
    }
}
