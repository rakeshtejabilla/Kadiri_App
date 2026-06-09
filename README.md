# Ward 20 Voice Grievance System
## Setup Guide — FreedomBox Deployment

---

## What this does

1. User connects to WiFi mesh → opens the PWA in browser
2. Registers once with name + phone number (stored on device)
3. Selects their street, records a voice complaint (Telugu or English)
4. FreedomBox transcribes audio via OpenAI Whisper
5. Formats complaint with name/phone/street/time
6. Sends to preset WhatsApp number via CallMeBot
7. User sees confirmation screen

---

## Step 1: CallMeBot setup (recipient's phone)

The person who **receives** complaints must do this ONCE:

1. Save the number **+34 644 60 49 57** in their contacts as "CallMeBot"
2. Send this exact message: `I allow callmebot to send me messages`
3. You will receive an API key in reply (e.g. `1234567`)
4. Note down: your number in international format (e.g. `919876543210`) and the API key

---

## Step 2: OpenAI API key

1. Go to https://platform.openai.com/api-keys
2. Create a key with `whisper` access
3. Note it down — cost is ~₹0.10 per minute of audio

---

## Step 3: Deploy on FreedomBox

```bash
# SSH into FreedomBox
ssh admin@freedombox.local

# Install dependencies
sudo apt update && sudo apt install python3-pip python3-venv -y

# Copy the grievance_app folder to FreedomBox
# (from your machine:)
# scp -r grievance_app/ admin@freedombox.local:~/

cd ~/grievance_app
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
```

---

## Step 4: Configure environment variables

```bash
export OPENAI_API_KEY="sk-your-key-here"
export CALLMEBOT_PHONE="919876543210"       # recipient's number, no +
export CALLMEBOT_APIKEY="1234567"           # from Step 1
```

To make permanent, add to `~/.bashrc` or create a `.env` file and load with `python-dotenv`.

---

## Step 5: Run with gunicorn (production)

```bash
source venv/bin/activate
gunicorn -w 2 -b 0.0.0.0:5050 app:app --daemon --log-file ~/grievance.log
```

The app runs at `http://freedombox.local:5050`

---

## Step 6: Captive portal / auto-open (optional)

To make the app open automatically when users join the WiFi:

In your mesh router admin panel, set the captive portal redirect URL to:
```
http://freedombox.local:5050
```

Or configure nginx on FreedomBox to serve on port 80:

```nginx
server {
    listen 80;
    location / {
        proxy_pass http://127.0.0.1:5050;
    }
}
```

---

## Step 7: Install as PWA (tell users)

On Android Chrome: open the URL → three-dot menu → "Add to Home Screen"

The app installs like a native app. On subsequent visits, it opens directly.

---

## Complaint format sent via WhatsApp

```
📢 వార్డ్ 20 ఫిర్యాదు / Ward 20 Complaint
━━━━━━━━━━━━━━━━━━━
👤 పేరు: Ravi Kumar
📱 ఫోన్: +919876543210
🏘️ వీధి: గాంధీ నగర్
🕐 సమయం: 14/04/2026 11:32
━━━━━━━━━━━━━━━━━━━
📝 ఫిర్యాదు:
మా వీధిలో నీరు నిలబడి దోమలు పెరుగుతున్నాయి...
```

---

## Street list customisation

Edit `STREETS` list in `app.py` to match actual Ward 20 street names.

---

## Troubleshooting

| Issue | Check |
|---|---|
| WhatsApp not delivered | Verify CALLMEBOT_PHONE has no + prefix; re-send activation message |
| Transcription blank | Check OPENAI_API_KEY; verify audio file size > 0 |
| Mic not working | User must grant microphone permission in browser |
| App not loading | Check gunicorn is running: `ps aux | grep gunicorn` |
