# YouFit iOS - Project Status & Architecture

**Last Updated:** 2026-01-15
**Version:** 0.1.0 (Alpha)

## 📌 Project Overview
YouFit iOS is a native Swift/SwiftUI application designed to provide personalized workout plans and fitness tracking for Persian-speaking users. It replicates the core functionality of the Android app but tailored for the iOS ecosystem.

## 🏗 Architecture
The app follows the **MVVM (Model-View-ViewModel)** pattern with a service repository layer.

### Directory Structure
- **Models/**: Data structures (`UserProfile`, `Exercise`, `WorkoutHistory`).
- **Views/**: SwiftUI Views.
  - `LoginView`: Authentication.
  - `ProfileView`: User stats and details.
  - `WorkoutView`: Main hub for starting workouts.
  - `WorkoutTrackingView`: Active workout session.
  - `ProgressAnalyticsView`: Charts and history.
- **Services/**: Logic and Data persistence.
  - `AuthenticationService`: Manages user sessions (currently Mock).
  - `FirestoreService`: Handles data storage (currently Mock with local persistence).
  - `WorkoutHistoryService`: Calculates stats and manages history.
- **Utils/**: Helpers and extensions.

### Data persistence
Currently, the app uses a **Mock Service Architecture** with **local persistence**:
- **Authentication**: Simulates login/signup logic; no real backend connection yet.
- **Database**: `FirestoreService` mimics a remote DB but saves data to `UserDefaults` for persistence across app restarts.
- **Statistics**: Computed locally by `WorkoutHistoryService` and cached in the mock profile.

## ✅ Current Progress

### Features Implemented
1.  **Authentication Flow**:
    -   Login & Sign Up UI (Persian).
    -   Mock authentication logic.
    -   Form validation.
2.  **Workout Tracking**:
    -   Active workout view with timer.
    -   Exercise checkbox tracking.
    -   "Complete Workout" flow with stats calculation.
3.  **User Profile**:
    -   Displays personal info.
    -   **Real-time Stats**: Total workouts and streaks are now calculated and persisted.
4.  **Analytics**:
    -   `ProgressAnalyticsView` shows history and basic charts (iOS 16+).
5.  **UI/UX**:
    -   Custom "YouFit" Dark Theme (`Theme.swift`).
    -   RTL (Right-to-Left) layout support.

## 🚀 Roadmap & Next Steps

### Immediate Priorities
- [ ] **Real Firebase Integration**: Replace Mock services with actual Firebase SDK (Auth & Firestore).
- [ ] **Workout Generation**: Integrate the Gemini API (via Cloudflare Proxy) to generate real workout plans based on user profiles.
- [ ] **Onboarding**: Create a questionnaire flow to populate `UserProfile` with real data (Goal, Weight, Equipment).

### Future Improvements
- [ ] **Settings**: Allow users to change theme, language, or reset data.
- [ ] **Offline Mode**: Ensure `FirestoreService` caches data robustly.
- [ ] **Localization**: Complete String localization (currently hardcoded Persian).

## 🛠 How to Continue Work
1.  **Check `task.md`**: For the immediate granular tasks.
2.  **Review `Services/`**: When ready to go to production, rewrite `AuthenticationService` and `FirestoreService` to use real Firebase instances by removing the mock delays and `UserDefaults` logic.
3.  **Test Persistence**: Run the app, complete a workout, restart the app, and verify the Profile stats remain.
