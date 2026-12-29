# Amar Voice AI (Android)

Android voice assistant app built with Kotlin and Jetpack Compose featuring:
- **Floating Microphone Bubble** (`FloatingBubbleService`) — draggable system overlay with foreground microphone service.
- **Bilingual Language Detection** (`LanguageDetector`) — automatic Bangla (bn-BD) and English (en-US) detection based on Unicode script range and keyword heuristics.
- **Settings Password Lock** (`PreferencesManager`) — SHA-256 hashed PIN/password lock protecting app settings.
- **Profile Persistence** (`PreferencesManager`) — DataStore-backed user profile (display name, default language, voice speed, auto-listen preference).
- **GitHub Actions CI** (`.github/workflows/android-ci.yml`) — automated Gradle build, unit tests, and debug APK artifact upload.

## Repository Structure
```text
AmarVoiceAI/
├── .github/workflows/android-ci.yml
├── settings.gradle.kts
├── build.gradle.kts
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/amarvoice/ai/
│           ├── MainActivity.kt
│           ├── data/PreferencesManager.kt
│           ├── service/FloatingBubbleService.kt
│           ├── ui/SettingsScreen.kt
│           └── utils/LanguageDetector.kt
└── README.md
```

## Quick Start (Push to GitHub)
1. Download the files from this Drive folder and place them into the directory structure above.
2. Initialize git and push:
   ```bash
   git init
   git add .
   git commit -m "Initial commit: Amar Voice AI"
   git branch -M main
   git remote add origin https://github.com/<your-username>/AmarVoiceAI.git
   git push -u origin main
   ```
3. GitHub Actions will automatically build the debug APK on every push to `main` or pull request.

## Required Permissions
- `RECORD_AUDIO` — voice input
- `SYSTEM_ALERT_WINDOW` — floating microphone bubble overlay
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_MICROPHONE` — keeping the bubble active
- `POST_NOTIFICATIONS` — foreground service notification (Android 13+)
- `INTERNET` — optional cloud AI endpoints
