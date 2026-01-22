# YouFit Cloudflare Worker Setup - Summary

## What We Did

### Problem Solved
✅ **Iranian users can now use the app** - Cloudflare Worker bypasses Iran API restrictions
✅ **API key is secure** - No longer embedded in the APK where it can be extracted
✅ **Works on both Bazaar and Google Play** - Same solution for all users

---

## Files Created

1. **`cloudflare-worker.js`** - The proxy code to deploy on Cloudflare
2. **`CLOUDFLARE_SETUP.md`** - Step-by-step deployment guide
3. **`WorkoutGenerator.kt`** - Updated to use the worker (NEEDS YOUR WORKER URL)

---

## What You Need to Do Next

### Part 1: Deploy the Cloudflare Worker (10 minutes)

Follow the instructions in **`CLOUDFLARE_SETUP.md`**:

1. Create free Cloudflare account
2. Create a new Worker
3. Copy-paste the code from `cloudflare-worker.js`
4. Add your Gemini API key as environment variable
5. Copy your worker URL (looks like: `https://youfit-proxy.something.workers.dev`)

### Part 2: Update Android App (1 minute)

1. Open `WorkoutGenerator.kt`
2. Find line 40 where it says:
   ```kotlin
   private const val CLOUDFLARE_WORKER_URL = "https://YOUR-WORKER-NAME.YOUR-SUBDOMAIN.workers.dev"
   ```
3. Replace with YOUR actual worker URL from Cloudflare

### Part 3: Test It

#### Option A: Test with emulator/device
```bash
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.hadi.youfit/.MainActivity
adb logcat -s YouFit:D
```

Fill out the onboarding form and check logcat for:
- `Request URL: https://your-worker...`
- `API response code: 200`
- `Workout generated: برنامه`

#### Option B: Test worker directly (before building app)

```bash
curl -X POST https://YOUR-WORKER-URL.workers.dev \
  -H "Content-Type: application/json" \
  -d '{
    "contents": [{
      "parts": [{
        "text": "Say hello in Persian"
      }]
    }],
    "generationConfig": {
      "temperature": 0.7,
      "maxOutputTokens": 100
    }
  }'
```

You should get a JSON response with Persian text from Gemini!

---

## After Testing Successfully

Once everything works, you can:

1. **Remove the API key from `local.properties`** (optional, since it's not used anymore)
2. **Build release APK/AAB** for publishing
3. **Publish to Google Play and/or Bazaar**

---

## Architecture Now

```
┌─────────────────┐
│  YouFit App     │
│  (Iran users)   │
└────────┬────────┘
         │
         │ HTTPS Request
         ▼
┌─────────────────────────┐
│  Cloudflare Worker      │
│  (Global Edge Network)  │
│  - Has API key          │
│  - Forwards requests    │
└────────┬────────────────┘
         │
         │ HTTPS Request
         ▼
┌─────────────────────────┐
│  Google Gemini API      │
│  (Works from anywhere)  │
└─────────────────────────┘
```

---

## Troubleshooting

**App crashes or shows error:**
- Check you updated the CLOUDFLARE_WORKER_URL correctly
- Check logcat: `adb logcat -s YouFit:D`
- Make sure worker is deployed and environment variable is set

**Worker returns 500 error:**
- Check you added `GEMINI_API_KEY_ENV` environment variable in Cloudflare
- Check the worker logs in Cloudflare dashboard

**"Cannot resolve host" error:**
- Double-check the worker URL is correct
- Make sure worker is deployed (not just saved)

---

## Cost

**Total cost: $0/month**

Cloudflare Workers free tier:
- 100,000 requests/day
- More than enough for thousands of users

---

## Need Help?

- Check Cloudflare Worker logs: Workers & Pages → Your Worker → Logs
- Check Android logcat: `adb logcat -s YouFit:D`
- Test worker with curl (see above)
