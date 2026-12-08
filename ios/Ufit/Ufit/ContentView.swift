import SwiftUI

struct ContentView: View {
    @StateObject private var authService = AuthenticationService.shared

    init() {
        let tabAppearance = UITabBarAppearance()
        tabAppearance.configureWithOpaqueBackground()
        tabAppearance.backgroundColor = UIColor(UfitTheme.surface)

        // Selected item
        tabAppearance.stackedLayoutAppearance.selected.iconColor = UIColor(UfitTheme.accent)
        tabAppearance.stackedLayoutAppearance.selected.titleTextAttributes = [
            .foregroundColor: UIColor(UfitTheme.accent),
            .font: UIFont.systemFont(ofSize: 10, weight: .semibold)
        ]
        // Normal item
        tabAppearance.stackedLayoutAppearance.normal.iconColor = UIColor(UfitTheme.textTertiary)
        tabAppearance.stackedLayoutAppearance.normal.titleTextAttributes = [
            .foregroundColor: UIColor(UfitTheme.textTertiary),
            .font: UIFont.systemFont(ofSize: 10, weight: .regular)
        ]

        UITabBar.appearance().standardAppearance = tabAppearance
        UITabBar.appearance().scrollEdgeAppearance = tabAppearance

        let navAppearance = UINavigationBarAppearance()
        navAppearance.configureWithOpaqueBackground()
        navAppearance.backgroundColor = UIColor(UfitTheme.background)
        navAppearance.shadowColor = UIColor(UfitTheme.borderSubtle)
        navAppearance.titleTextAttributes = [
            .foregroundColor: UIColor(UfitTheme.textPrimary),
            .font: UIFont.systemFont(ofSize: 17, weight: .semibold)
        ]

        UINavigationBar.appearance().standardAppearance = navAppearance
        UINavigationBar.appearance().compactAppearance = navAppearance
        UINavigationBar.appearance().scrollEdgeAppearance = navAppearance
    }

    var body: some View {
        Group {
            if authService.user != nil {
                TabView {
                    ProfileView()
                        .tabItem { Label("پروفایل", systemImage: "person.circle.fill") }

                    WorkoutView()
                        .tabItem { Label("تمرین", systemImage: "dumbbell.fill") }

                    ProgressAnalyticsView()
                        .tabItem { Label("پیشرفت", systemImage: "chart.bar.fill") }
                }
                .accentColor(UfitTheme.accent)
            } else {
                LoginView()
            }
        }
        .environment(\.layoutDirection, .rightToLeft)
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View { ContentView() }
}
