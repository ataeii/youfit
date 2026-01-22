# How to Test YouFit on Your Physical Device

## Method 1: Install Debug APK (Easiest)

### Step 1: Enable Developer Options on Your Phone
1. Go to **Settings** → **About Phone**
2. Tap **Build Number** 7 times (you'll see "You are now a developer!")
3. Go back to **Settings** → **System** → **Developer Options**
4. Enable **USB Debugging**

### Step 2: Connect Your Phone
1. Connect phone to computer via USB cable
2. On phone, allow USB debugging when prompted
3. On computer, verify connection:
   ```bash
   /Users/hadiataei/Library/Android/sdk/platform-tools/adb devices
   ```
   You should see your device listed

### Step 3: Install Debug APK
```bash
cd /Users/hadiataei/Documents/claudeprojects/gemini/youfit

# Build debug APK
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleDebug

# Install on device
/Users/hadiataei/Library/Android/sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Step 4: Launch App
- Find "YouFit" in your app drawer
- Tap to open and test!

---

## Method 2: Install Release APK (For Real Testing)

This creates a signed APK like the one users would get from Google Play.

### Build Release APK
```bash
cd /Users/hadiataei/Documents/claudeprojects/gemini/youfit

export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew assembleRelease

# Install on device
/Users/hadiataei/Library/Android/sdk/platform-tools/adb install -r app/build/outputs/apk/release/app-release.apk
```

**Note**: Release APK is optimized (minified, obfuscated) just like the production version.

---

## Method 3: Install via APK File Sharing

### Step 1: Build APK
```bash
./gradlew assembleDebug
# OR
./gradlew assembleRelease
```

### Step 2: Transfer APK to Phone
**Option A: USB Transfer**
1. Connect phone to computer
2. Copy APK file to phone's Download folder:
   - Debug: `app/build/outputs/apk/debug/app-debug.apk`
   - Release: `app/build/outputs/apk/release/app-release.apk`

**Option B: Cloud Transfer**
1. Upload APK to Google Drive, Dropbox, etc.
2. Download on phone

### Step 3: Install on Phone
1. Open file manager on phone
2. Navigate to Downloads
3. Tap the APK file
4. Allow "Install from unknown sources" if prompted
5. Tap "Install"

---

## Method 4: Google Play Internal Testing (Best for Beta Testing)

### Setup
1. Go to Google Play Console
2. Navigate to **Testing** → **Internal Testing**
3. Create release and upload APK/AAB
4. Add testers (up to 100 email addresses)

### For Testers
1. Receive email invitation
2. Click opt-in link
3. Install from Google Play Store
4. Get updates automatically

**Benefits**:
- Real Google Play experience
- Automatic updates
- Can test in-app billing
- Access to pre-launch reports

---

## Method 5: Wireless Installation (No Cable)

### One-Time Setup
1. Connect phone via USB
2. Enable USB debugging
3. Run on computer:
   ```bash
   /Users/hadiataei/Library/Android/sdk/platform-tools/adb tcpip 5555
   ```
4. Find phone's IP address (Settings → About → Status → IP)
5. Disconnect USB cable

### Connect Wirelessly
```bash
# Replace with your phone's IP address
/Users/hadiataei/Library/Android/sdk/platform-tools/adb connect 192.168.1.XXX:5555

# Install APK
/Users/hadiataei/Library/Android/sdk/platform-tools/adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Note**: Phone and computer must be on same WiFi network.

---

## Quick Commands Reference

```bash
# Check connected devices
/Users/hadiataei/Library/Android/sdk/platform-tools/adb devices

# Install APK
/Users/hadiataei/Library/Android/sdk/platform-tools/adb install -r path/to/app.apk

# Uninstall app
/Users/hadiataei/Library/Android/sdk/platform-tools/adb uninstall com.hadi.youfit

# View logs
/Users/hadiataei/Library/Android/sdk/platform-tools/adb logcat | grep YouFit

# Clear app data
/Users/hadiataei/Library/Android/sdk/platform-tools/adb shell pm clear com.hadi.youfit

# Launch app
/Users/hadiataei/Library/Android/sdk/platform-tools/adb shell am start -n com.hadi.youfit/.MainActivity
```

---

## Troubleshooting

### "Device unauthorized"
- Disconnect and reconnect USB
- On phone, tap "Always allow from this computer"

### "adb: command not found"
- Use full path: `/Users/hadiataei/Library/Android/sdk/platform-tools/adb`

### "Installation failed"
- Uninstall existing version first
- Enable "Install unknown apps" for your browser/file manager

### App crashes on launch
- Check logs: `adb logcat | grep YouFit`
- Clear app data: `adb shell pm clear com.hadi.youfit`

---

## Recommended Testing Flow

1. **Install Debug APK** first (for quick testing)
2. Test all features thoroughly
3. Fix bugs and rebuild
4. **Install Release APK** (final testing before publishing)
5. Test again to ensure minification didn't break anything
6. If all good, upload AAB to Google Play

