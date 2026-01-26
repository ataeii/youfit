import SwiftUI

struct ContentView: View {
    @StateObject private var authService = AuthenticationService.shared
    
    init() {
        // Configure Tab Bar
        let tabAppearance = UITabBarAppearance()
        tabAppearance.configureWithOpaqueBackground()
        tabAppearance.backgroundColor = UIColor(UfitTheme.surface)
        
        UITabBar.appearance().standardAppearance = tabAppearance
        UITabBar.appearance().scrollEdgeAppearance = tabAppearance
        UITabBar.appearance().tintColor = UIColor(UfitTheme.accent)
        
        // Configure Navigation Bar
        let navAppearance = UINavigationBarAppearance()
        navAppearance.configureWithOpaqueBackground()
        navAppearance.backgroundColor = UIColor(UfitTheme.background)
        navAppearance.titleTextAttributes = [.foregroundColor: UIColor(UfitTheme.textPrimary)]
        navAppearance.largeTitleTextAttributes = [.foregroundColor: UIColor(UfitTheme.textPrimary)]
        
        UINavigationBar.appearance().standardAppearance = navAppearance
        UINavigationBar.appearance().compactAppearance = navAppearance
        UINavigationBar.appearance().scrollEdgeAppearance = navAppearance
    }
    
    var body: some View {
        Group {
            if authService.user != nil {
                TabView {
                    ProfileView()
                        .tabItem {
                            Label("پروفایل", systemImage: "person.circle")
                        }
                    
                    WorkoutView()
                        .tabItem {
                            Label("تمرین", systemImage: "dumbbell")
                        }
                    
                    ProgressAnalyticsView()
                        .tabItem {
                            Label("پیشرفت", systemImage: "chart.bar.fill")
                        }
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
    static var previews: some View {
        ContentView()
    }
}
