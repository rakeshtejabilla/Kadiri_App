# Ward 20 Grievance App — Build Instructions

## Prerequisites

- **Android Studio** (Hedgehog 2023.1.1 or newer): https://developer.android.com/studio
- **Java 17+** (bundled with Android Studio)
- **Android SDK** (installed via Android Studio SDK Manager)
  - SDK Platform: Android 14 (API 34)
  - Build Tools: 34.0.0
  - Min SDK device: Android 7.0 (API 24) or higher

---

## Step 1 — Open in Android Studio

1. Launch Android Studio
2. Click **File → Open**
3. Navigate to and select the `Ward20GrievanceApp/` folder
4. Let Gradle sync complete (first sync downloads dependencies — needs internet)

---

## Step 2 — Configure local.properties

Android Studio will create `local.properties` automatically pointing to your SDK.
If it doesn't, copy `local.properties.template` to `local.properties` and set your SDK path:

```
sdk.dir=/home/YOUR_NAME/Android/Sdk          # Linux
sdk.dir=/Users/YOUR_NAME/Library/Android/sdk  # macOS
sdk.dir=C\:\\Users\\YOUR_NAME\\AppData\\Local\\Android\\Sdk  # Windows
```

---

## Step 3 — (Optional) Add Noto Sans Telugu font

For the best Telugu text rendering:

1. Download **NotoSansTelugu-Regular.ttf** from:  
   https://fonts.google.com/noto/specimen/Noto+Sans+Telugu
2. Place it at: `app/src/main/res/font/noto_telugu.ttf`
3. Uncomment the font line in `themes.xml` if you want to use it globally

The app works fine without this — Android ships a system Telugu font.

---

## Step 4 — Build Debug APK

In Android Studio:
- **Build → Build Bundle(s) / APK(s) → Build APK(s)**

Or via terminal:
```bash
cd Ward20GrievanceApp
./gradlew assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`

---

## Step 5 — Install on device / emulator

```bash
# Connect phone via USB with USB debugging ON, then:
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or drag-drop the APK to an emulator, or share the file to the phone and open it.

---

## Step 6 — Configure server URL in the app

After installing, tap the **⚙️ settings icon** in the top-right of the complaint screen and set:

```
http://freedombox.local:5050
```

Or use the FreedomBox's IP address (e.g. `http://192.168.1.100:5050`) if mDNS doesn't resolve.

---

## Build Release APK (for distribution)

1. **Build → Generate Signed Bundle / APK**
2. Create or choose a keystore
3. Select **APK**, fill in keystore details, click **Finish**

Output: `app/build/outputs/apk/release/app-release.apk`

---

## Project Structure

```
Ward20GrievanceApp/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/ward20/grievance/
│   │   │   ├── MainActivity.kt          ← Main flow: register, record, submit
│   │   │   ├── WaveformView.kt          ← Live audio waveform visualiser
│   │   │   ├── SettingsActivity.kt      ← Server URL configuration
│   │   │   └── ComplaintHistoryActivity.kt ← Local complaint history
│   │   └── res/
│   │       ├── layout/                  ← XML screen layouts
│   │       ├── drawable/                ← Vector icons + shape backgrounds
│   │       ├── values/                  ← Colors, strings, themes
│   │       ├── mipmap-*/                ← App launcher icons (all densities)
│   │       ├── font/                    ← (Add NotoSansTelugu here)
│   │       └── xml/                     ← network_security_config.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
├── gradle.properties
└── BUILD_INSTRUCTIONS.md  ← You are here
```

---

## How the app works

| Screen | Description |
|---|---|
| **Splash** | 1.2 s branded intro |
| **Register** | Name + 10-digit phone; saved to SharedPreferences (persists across launches) |
| **Complaint** | Street spinner → Record button → Live waveform → Play back → Send |
| **Success** | Confirmation with timestamp reference |
| **History** | Last 50 complaints saved locally (viewable offline) |
| **Settings** | Set FreedomBox server URL |

The app POSTs a `multipart/form-data` request to `{server_url}/submit` with fields:  
`name`, `phone`, `street`, `audio` (M4A/AAC file)

This matches the Flask `app.py` backend exactly.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `Could not resolve dependencies` | Check internet; run Gradle sync again |
| `SDK location not found` | Set `sdk.dir` in `local.properties` |
| `Microphone permission denied` | Grant in Android Settings → Apps → Ward 20 → Permissions |
| `Network error` | Check server URL in Settings; ensure phone is on the mesh WiFi |
| `Transcription failed` | Check `OPENAI_API_KEY` on FreedomBox |
