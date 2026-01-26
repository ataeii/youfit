import SwiftUI

struct ExerciseCheckbox: View {
    @Binding var isCompleted: Bool
    
    var body: some View {
        Button(action: {
            withAnimation(.spring(response: 0.3, dampingFraction: 0.6)) {
                isCompleted.toggle()
            }
            HapticManager.shared.impact(style: .medium)
        }) {
            ZStack {
                Circle()
                    .stroke(isCompleted ? UfitTheme.success : UfitTheme.textSecondary.opacity(0.3), lineWidth: 2)
                    .frame(width: 24, height: 24)
                
                if isCompleted {
                    Circle()
                        .fill(UfitTheme.success)
                        .frame(width: 14, height: 14)
                        .transition(.scale)
                }
            }
            .contentShape(Rectangle())
        }
    }
}
