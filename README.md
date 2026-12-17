# Daily Assistant 🌿

A calm, private daily helper: tasks and steps, top 3, time blocks, meetings, workouts, meditation with gong bells and a gentle mentor voice, breathing, water, sleep, journal and gratitude. Everything stays on your phone. No account, no ads.

> **Status: testing.** The app is waiting for Google Play and the App Store. Until then, testers can get it here.

## 🙋 For testers

### Android phone
1. Open **[Releases](../../releases/latest)** on your phone and download **DailyAssistant-tester.apk**.
2. Tap the downloaded file. If Android asks, allow **Install unknown apps** for your browser.
3. Open **Daily Assistant** and type your name. That's it!

Updating: download the newer APK from Releases and install it over the old one. Your data stays.

### iPhone (or any browser)
1. Open the web app in **Safari**: **https://riyaznadaf.github.io/daily-assistant/**
2. Tap **Share** › **Add to Home Screen**.
3. Open it from the new icon.

On iPhone, reminders only ring while the app is open. The full iPhone app is coming through TestFlight.

### Tell us what you think
Use **[Issues › New issue](../../issues/new/choose)**, or the feedback form your organiser shared. Please write:
- your phone model, and Android or iPhone
- what you did, what you expected, what happened
- a screenshot if you can

See **[TESTING.md](TESTING.md)** for the 14-day test plan.

## 🛠 For developers

- `www/` is the whole app (one `index.html`, plus `vendor/` fonts, libraries and gong sounds, and `voice/` mentor recordings).
- Native shells use Capacitor 8: `android/` and `ios/`.
- Build Android: `npm ci && npx cap sync android && cd android && ./gradlew assembleRelease`. Signing needs a `keystore.properties` file that is **never** committed.
- Build iOS without a Mac: `codemagic.yaml` (Codemagic → TestFlight).
- The mentor voices were made with [Piper](https://github.com/rhasspy/piper) from public-domain LibriVox voices (Cori, Kristin, John).
