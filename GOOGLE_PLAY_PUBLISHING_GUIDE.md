# Google Play Publishing Guide - YouFit

## ✅ Pre-Publishing Checklist

### Build Status
- ✅ Release AAB built: `app/build/outputs/bundle/release/app-release.aab` (11 MB)
- ✅ Signed with production keystore
- ✅ ProGuard/R8 minification enabled
- ✅ Resource shrinking enabled

### App Information
- **Package Name**: com.hadi.youfit
- **Version Code**: 1
- **Version Name**: 1.0
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

---

## Step 1: Get Release SHA-1 Fingerprint for Firebase

Run this command and enter your keystore password when prompted:

```bash
"/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/keytool" -list -v \
  -keystore youfit-release.keystore \
  -alias youfit-key
```

Look for the line that says `SHA1:` and copy the fingerprint (format: XX:XX:XX:...)

Then:
1. Go to Firebase Console: https://console.firebase.google.com
2. Select your project (youfitappproject)
3. Project Settings → Your apps → Android app
4. Add this SHA-1 fingerprint under "SHA certificate fingerprints"
5. Download the updated `google-services.json` if prompted (optional for existing app)

**Why**: This allows Google Sign-In to work in the release version of your app.

---

## Step 2: Prepare Required Assets

### A. App Icon
- **Size**: 512x512 pixels
- **Format**: 32-bit PNG (with alpha)
- **Location**: You likely already have this as your launcher icon
- Find it at: `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (resize to 512x512)

### B. Feature Graphic
- **Size**: 1024x500 pixels
- **Format**: PNG or JPG
- **Content**: Eye-catching banner for your app
- **Suggestion**: Create with Canva or similar tool
  - Show app logo + Persian text "برنامه تمرینی شخصی‌سازی شده با هوش مصنوعی"
  - Use your app's color scheme

### C. Screenshots
**Phone Screenshots** (Minimum 2, Maximum 8):
- **Size**: Recommended 1080x2400 or similar 16:9 aspect ratio
- **How to capture**:
  1. Install app on emulator or device
  2. Navigate to key screens
  3. Take screenshots of:
     - Onboarding screen
     - Workout plan display
     - Day view with exercises
     - Profile/Settings screen

**Tablet Screenshots** (Optional):
- Same process but on tablet emulator (1920x1200 or similar)

### D. Privacy Policy URL
You already have `PRIVACY_POLICY.md`. You need to:
1. Host it online (options):
   - **GitHub Pages**: Create a repo, enable Pages, upload HTML version
   - **Firebase Hosting**: `firebase deploy --only hosting`
   - **Simple hosting**: Netlify, Vercel (free tiers)

2. Or use a privacy policy generator website and host there

**Example Privacy Policy URL Format**:
- `https://yourusername.github.io/youfit-privacy-policy.html`
- `https://youfit.web.app/privacy-policy`

---

## Step 3: Google Play Console Setup

### Create App (If Not Done)
1. Go to https://play.google.com/console
2. Click "Create app"
3. Fill in:
   - **App name**: YouFit - یوفیت (or just "YouFit")
   - **Default language**: English (or Farsi/Persian if available)
   - **App or game**: App
   - **Free or paid**: Free
4. Accept declarations and create

### Complete Store Listing

Navigate to: **App > Dashboard > Store presence > Main store listing**

#### Basic Information
- **App name**: YouFit
- **Short description** (80 chars max):
  ```
  AI-powered personalized Persian workout plans for all fitness levels
  ```

- **Full description** (4000 chars max):
  ```
  YouFit creates personalized workout plans tailored to your fitness goals,
  available equipment, and experience level.

  ✨ KEY FEATURES:
  • AI-powered workout generation using Google Gemini
  • Completely in Persian/Farsi (فارسی)
  • Personalized based on 16 detailed questions
  • Weekly workout plans with daily exercises
  • Detailed exercise descriptions and safety warnings
  • No equipment? No problem - home workout options
  • Track your body metrics over time
  • Share workout plans with friends

  🎯 PERFECT FOR:
  • Beginners starting their fitness journey
  • Experienced athletes looking for structured plans
  • Home workouts with limited equipment
  • Gym-goers with full equipment access
  • Anyone who prefers Persian language fitness guidance

  💪 PERSONALIZATION:
  Tell us about your goals, experience, equipment, injuries, and preferences.
  Our AI creates a safe, effective workout plan just for you.

  🇮🇷 PERSIAN LANGUAGE:
  Full Persian/Farsi interface and content designed for Iranian users.

  📊 TRACK PROGRESS:
  Log body metrics (weight, body fat, muscle mass) and track changes over time.

  🔒 PRIVACY:
  Your data stays private. Sign in with Google or email to save your workouts.

  Start your fitness journey with YouFit today!
  ```

#### Graphics
- Upload app icon (512x512)
- Upload feature graphic (1024x500)
- Upload at least 2 phone screenshots

#### Categorization
- **App category**: Health & Fitness
- **Tags**: fitness, workout, exercise, Persian, Farsi, AI

#### Contact Details
- **Email**: ataeii@gmail.com
- **Website** (optional): Your privacy policy URL
- **Privacy policy URL**: (Required) Your hosted privacy policy

#### Save and continue

---

## Step 4: Content Rating

Navigate to: **App > Dashboard > Policy > App content > Content rating**

1. Click "Start questionnaire"
2. **Email**: ataeii@gmail.com
3. **Category**: Utility, Productivity, Communication, or Other
4. Answer questions honestly:
   - Violence: None
   - Sexual content: None
   - Language: None (or mild if exercise descriptions mention anatomy)
   - Controlled substances: None
   - Gambling: None
   - User generated content: No (unless you add community features)
   - User interaction: No (unless you add chat/social)

5. Submit - You'll likely receive "Everyone" or "Teen" rating

---

## Step 5: App Access

Navigate to: **App > Dashboard > Policy > App content > App access**

Choose one:
- **All or some functionality is restricted**:
  - Provide demo credentials if Google needs to test
  - Or explain that users can create free account
- **All functionality is available without special access**:
  - Choose if users can sign up freely

Recommended: Select "All or some functionality is restricted" and note:
```
Users can create a free account using email/password or Google Sign-In.
No demo account needed - sign-up is instant.
```

---

## Step 6: Data Safety

Navigate to: **App > Dashboard > Policy > App content > Data safety**

**Data Collection**:
1. **Does your app collect user data?**: Yes
2. **Data types collected**:
   - Personal info → Name, Email address
   - Health and fitness → Fitness info (workout plans, body metrics)
3. **Data usage**:
   - App functionality (authentication, saving workouts)
   - Personalization (customized workout plans)
4. **Data sharing**: No data shared with third parties
5. **Encryption**:
   - In transit: Yes (HTTPS, Firebase)
   - At rest: Yes (Firebase Firestore)
6. **Data deletion**: Users can request deletion via email

Fill out the questionnaire honestly based on your Firebase usage.

---

## Step 7: Upload Release AAB

Navigate to: **App > Dashboard > Release > Production**

1. Click "Create new release"
2. Click "Upload" and select `app/build/outputs/bundle/release/app-release.aab`
3. **Release name**: Version 1.0 (or keep auto-generated)
4. **Release notes** (in Persian and English):

**Persian**:
```
نسخه اول یوفیت!

✨ امکانات:
• ساخت برنامه تمرینی شخصی‌سازی شده با هوش مصنوعی
• واسط کاربری کاملاً فارسی
• ۱۶ سؤال تخصصی برای شخصی‌سازی دقیق
• برنامه هفتگی با تمرین‌های روزانه
• توضیحات کامل هر تمرین
• پشتیبانی از تمرین در خانه یا باشگاه
• ثبت شاخص‌های بدن (وزن، چربی، عضله)
• اشتراک برنامه با دوستان
```

**English**:
```
First release of YouFit!

Features:
• AI-powered personalized workout plans
• Full Persian/Farsi interface
• 16 detailed questions for precise customization
• Weekly plans with daily exercises
• Detailed exercise descriptions
• Home or gym workout support
• Body metrics tracking
• Share plans with friends
```

5. **Rollout percentage**: Start with 100% (or 20% for gradual rollout)
6. Review and click "Start rollout to Production"

---

## Step 8: Review and Submit

1. Check that all sections have green checkmarks:
   - ✅ Store listing
   - ✅ Content rating
   - ✅ App access
   - ✅ Data safety
   - ✅ Release (AAB uploaded)

2. Click "Send for review"

3. **Review time**: Typically 1-7 days
   - Google will test your app automatically
   - You'll receive email updates

4. **Common review issues**:
   - Privacy policy not accessible
   - Screenshots don't match app
   - Content rating inaccurate
   - App crashes on specific devices

---

## Step 9: Post-Publication

### After Approval:
1. App goes live on Google Play
2. Share with friends/family for initial reviews
3. Monitor crash reports in Play Console
4. Respond to user reviews

### Future Updates:
To release version 1.1, 1.2, etc.:

1. Update `app/build.gradle.kts`:
   ```kotlin
   versionCode = 2  // Increment
   versionName = "1.1"  // Update
   ```

2. Make your code changes

3. Build new AAB:
   ```bash
   ./gradlew bundleRelease
   ```

4. Upload to Play Console → Create new release

5. Add release notes describing changes

---

## Troubleshooting

### "Invalid AAB" Error
- Ensure AAB is signed with release keystore
- Check that versionCode is higher than previous

### Google Sign-In Not Working
- Verify SHA-1 fingerprint added to Firebase
- Check package name matches exactly

### App Rejected
- Read rejection email carefully
- Common fixes:
  - Update privacy policy
  - Fix crashes shown in pre-launch report
  - Update content rating
  - Improve store listing clarity

### Users Can't Sign In (Iran)
- Ensure Cloudflare Worker is running
- Check Firebase authentication enabled
- Email/password should work without VPN
- Google Sign-In may require VPN in Iran

---

## Important Files

**Keep Secure** (Never commit to Git):
- `youfit-release.keystore` - Your signing key (BACKUP!)
- `local.properties` - Contains passwords and API keys

**Version Control**:
- `.gitignore` should include:
  ```
  local.properties
  *.keystore
  *.jks
  google-services.json  # Optional
  ```

---

## Quick Reference Commands

```bash
# Build release AAB
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew bundleRelease

# Verify signing
"$JAVA_HOME/bin/jarsigner" -verify -verbose -certs \
  app/build/outputs/bundle/release/app-release.aab

# Get SHA-1 fingerprint
"$JAVA_HOME/bin/keytool" -list -v \
  -keystore youfit-release.keystore \
  -alias youfit-key

# Install release APK for testing (need to build APK first)
./gradlew assembleRelease
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Support

- **Firebase Console**: https://console.firebase.google.com
- **Google Play Console**: https://play.google.com/console
- **Your Cloudflare Worker**: https://youfitproxy.ataeii.workers.dev

**Your email**: ataeii@gmail.com

---

Good luck with your launch! 🚀💪
