# How to Run YouFit on iOS

Since this project was originally built for Android, you will need to perform a few manual steps in Xcode to get the iOS version running.

## Prerequisites
- A Mac with **Xcode** installed.
- **CocoaPods** or **Swift Package Manager** (we'll use SPM).
- Your Firebase Project configured for iOS.

## Step 1: Create a New Xcode Project
1. Open Xcode and select **File > New > Project**.
2. Choose **iOS > App** and click **Next**.
3. Set the following:
   - **Product Name**: `YouFit`
   - **Organization Identifier**: `com.hadi`
   - **Interface**: `SwiftUI`
   - **Language**: `Swift`
4. Save the project inside the `ios/` folder of this repository.

## Step 2: Skip Firebase (Mock Mode)
Since we are running in **Mock Mode**, you **DO NOT** need to add any Firebase packages.

The app is currently configured to use simulated local data, so you can build and run it immediately without downloading the heavy Firebase SDKs.

## Step 3: Add `GoogleService-Info.plist` (Optional)
You can skip this step for Mock Mode.
1. Go to your **Firebase Console**.
2. Add a new **iOS App** to your project with the bundle ID `com.hadi.youfit`.
3. Download the `GoogleService-Info.plist`.
4. Drag and drop this file into your Xcode project (ensure "Copy items if needed" is checked).

## Step 4: Add Source Files
Since you created your project as `Ufit`, I have automatically moved the generated files into your project folder.

1. Open your project in Xcode.
2. In the Project Navigator (left sidebar), right-click on the yellow `Ufit` folder.
3. Choose **Add Files to "Ufit"...**.
4. Navigate to `ios/Ufit/Ufit/` and select:
   - `Models`
   - `Services`
   - `Views`
5. Ensure **"Create groups"** is selected and click **Add**.

## Step 5: Set App Icon & Assets
1. Open `Assets.xcassets` in Xcode.
2. Build your App Icon:
   - Locate `youfit_icon_original.png` in the root folder (or `app_logo` folder).
   - Drag it into the **AppIcon** set in `Assets` (1024x1024 slot).
3. Add the Logo Asset:
   - Right-click in the asset list > **New Image Set**.
   - Name it `youfit_icon_original`.
   - Drag the same png file into the 1x, 2x, 3x slots (or just Universal).

```swift
import SwiftUI
import FirebaseCore

class AppDelegate: NSObject, UIApplicationDelegate {
  func application(_ application: UIApplication,
                   didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil) -> Bool {
    FirebaseApp.configure()
    return true
  }
}

@main
struct YouFitApp: App {
  @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate

  var body: some Scene {
    WindowGroup {
      ProfileView() // Or your main initial view
    }
  }
}
```

## Step 6: Build and Run
1. Look at the top toolbar in Xcode (near the Play button).
2. Click the device name.
3. Select a Simulator (e.g., **iPhone 16**) OR your connected **iPhone**.
4. Press the **Play** button or **Cmd + R**.

### Running on a Real iPhone
- Connect your iPhone via USB.
- You **MUST** have an active internet connection on the iPhone (Wi-Fi or 5G/LTE). The internet does **not** come through the USB cable from your Mac.
- If you see an "Untrusted Developer" error, go to **Settings > General > VPN & Device Management** on your iPhone and trust your Apple ID.

### Improving Setup issues
#### Enable Developer Mode (iOS 16+)
If Xcode says "Developer Mode disabled":
1. Open **Settings** on your iPhone.
2. Go to **Privacy & Security**.
3. Scroll to the bottom and tap **Developer Mode**.
4. Turn it **ON**.
5. Restart your iPhone.
6. After restart, unlock your phone and tap **Turn On** in the alert popup.

## Troubleshooting

### "No such module 'FirebaseFirestore'"
This means the Firebase libraries haven't been linked to your app target yet.
1. Click on the root **Ufit** (blue icon) in the Project Navigator.
2. Select the **Ufit** target in the middle pane.
3. Go to the **General** tab.
4. Scroll down to **Frameworks, Libraries, and Embedded Content**.
5. Click the **+** button.
6. Search for `FirebaseFirestore`, `FirebaseFirestoreSwift`, and `FirebaseAuth` and add them.
