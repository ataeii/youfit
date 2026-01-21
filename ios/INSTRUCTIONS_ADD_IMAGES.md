# Adding Motivational Images to Ufit

## Quick Instructions

I've generated 6 professional workout images for you. To add them to your app:

### Step 1: Copy Images to Desktop
The images are located at:
```
/Users/hadiataei/.gemini/antigravity/brain/25f7a172-4a01-4fc4-a672-8c4b87f950a6/
```

Files:
- `woman_hijab_workout_1_1768379428512.png`
- `woman_hijab_workout_2_1768379447745.png`
- `man_workout_1_1768379466921.png`
- `woman_hijab_workout_3_1768379486027.png`
- `man_workout_2_1768379506716.png`
- `woman_hijab_workout_4_1768379529958.png`

### Step 2: Add to Xcode
1. Open Xcode
2. In the Project Navigator, find `Assets.xcassets`
3. Right-click on `Assets.xcassets` → "New Image Set"
4. Name them: `motivational_1`, `motivational_2`, `motivational_3`, `motivational_4`, `motivational_5`, `motivational_6`
5. Drag each PNG file into its corresponding image set (into the "1x" or "Any" slot)

### Step 3: Done!
The app is already configured to use these images. Once you add them to Assets, they'll appear automatically during workout generation.

---

## Alternative: I can update the code to use SF Symbols temporarily
If you want to skip adding images for now, I can revert to using the built-in SF Symbols icons.
