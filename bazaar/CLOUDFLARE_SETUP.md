# Cloudflare Worker Setup Guide for YouFit

## Step 1: Create Cloudflare Account (FREE)

1. Go to https://dash.cloudflare.com/sign-up
2. Sign uبp with your email (completely free, no credit card needed)
3. Verify your email

## Step 2: Create a Worker
##youfitproxy.ataeii.workers.dev
1. After logging in, click **"Workers & Pages"** in the left sidebar
2. Click **"Create application"**
3. Click **"Create Worker"**
4. Give it a name: `youfit-proxy` (or any name you want)
5. Click **"Deploy"**

## Step 3: Add Your Code

1. After deployment, click **"Edit code"** button
2. Delete all the default code in the editor
3. Copy the entire contents of `cloudflare-worker.js` from this project
4. Paste it into the Cloudflare editor
5. Click **"Save and Deploy"** (top right)

## Step 4: Add Your Gemini API Key as Environment Variable

1. Go back to your worker page (click the worker name in breadcrumb)
2. Click the **"Settings"** tab
3. Scroll down to **"Environment Variables"**
4. Click **"Add variable"**
5. Enter:
   - **Variable name:** `GEMINI_API_KEY_ENV`
   - **Value:** Your actual Gemini API key (from local.properties)
6. Click **"Save"**
7. Click **"Deploy"** to apply changes

## Step 5: Get Your Worker URL

1. Go back to the worker overview page
2. You'll see your worker URL, it looks like:
   ```
   https://youfit-proxy.YOUR-SUBDOMAIN.workers.dev
   ```
3. **Copy this URL** - you'll need it for the Android app

## Step 6: Test Your Worker (Optional)

You can test it with curl:

```bash
curl -X POST https://youfit-proxy.YOUR-SUBDOMAIN.workers.dev \
  -H "Content-Type: application/json" \
  -d '{
    "contents": [{
      "parts": [{
        "text": "Say hello in one word"
      }]
    }]
  }'
```

If it works, you should get a JSON response from Gemini!

## Next Steps

Once you have your worker URL, we'll update the Android app to use it instead of calling Gemini directly.

---

## Troubleshooting

**"GEMINI_API_KEY_ENV is not defined"**
- Make sure you added the environment variable exactly as `GEMINI_API_KEY_ENV`
- Make sure you clicked "Deploy" after saving the variable

**CORS errors**
- The worker already handles CORS, this shouldn't happen

**Worker not responding**
- Check the "Logs" tab in your worker to see errors
- Make sure you deployed the code

---

## Free Tier Limits

Cloudflare Workers free tier includes:
- **100,000 requests per day**
- **10ms CPU time per request**
- **More than enough for a workout app!**

If you get popular and need more, paid plan is $5/month for 10 million requests.
