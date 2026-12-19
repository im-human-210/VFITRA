# VFITRA — Home Fitness Coach

**Free, private and offline. No ads. No account. No subscriptions.**

[![Latest release](https://img.shields.io/github/v/release/im-human-210/VFITRA?display_name=tag&sort=semver)](https://github.com/im-human-210/VFITRA/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-A8CC5A.svg)](LICENSE)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/oreo)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)

![VFITRA — Your home fitness coach](docs/screenshots/feature-graphic.png)

VFITRA is a complete native Android home fitness and wellness app. It builds a personal weekly workout plan around your body, goal, schedule and physical limitations. It also includes 28 guided exercises, a Pakistani meal planner, a water tracker, progress charts and local reminders in **English and Urdu**.

The app is **100% free**. There are no advertisements, no paid features, no subscriptions, no analytics and no `INTERNET` permission. Your data stays on your phone.

**DEVELOPED BY ASHAR ABBAS** · Instagram [@imashar_99](https://www.instagram.com/imashar_99/)

---

## Download and install

| | |
|---|---|
| **Direct APK download** | [VFITRA-v1.0.0.apk](https://github.com/im-human-210/VFITRA/releases/download/v1.0.0/VFITRA-v1.0.0.apk) |
| **All releases** | [github.com/im-human-210/VFITRA/releases](https://github.com/im-human-210/VFITRA/releases/latest) |
| **Version** | 1.0.0 (version code 1), released 19 December 2026 |
| **File size** | 3.7 MB |
| **Requires** | Android 8.0 (API 26) or newer |
| **SHA-256** | `7db30f3d434d1da443431ecb17dfec73690bcec336e4f89a3359dc4544d93d6d` |

The APK is a public GitHub Release asset. **Anyone can download it worldwide without a GitHub account.** GitHub may ask you to accept its normal downloads page; direct downloads also work from any browser.

### Install steps

1. Open the [direct APK link](https://github.com/im-human-210/VFITRA/releases/download/v1.0.0/VFITRA-v1.0.0.apk) on your Android phone.
2. Download `VFITRA-v1.0.0.apk`.
3. Open the downloaded file. If Android asks, allow your browser or file manager to install unknown apps for this one install.
4. Install and open **VFITRA**. VFITRA asks for notification permission only when you turn on reminders.

> VFITRA is not yet on Google Play. See [Google Play readiness](#google-play-readiness) for the store package and remaining steps.

Verify the APK on a computer:

```bash
sha256sum VFITRA-v1.0.0.apk
# 7db30f3d434d1da443431ecb17dfec73690bcec336e4f89a3359dc4544d93d6d
```

---

## Screenshots

> **Design previews:** These images show VFITRA's real colour palette, fonts, layout and content examples. They were rendered from the app's Compose design and are **not on-device screenshots**. Real phone screenshots will replace them after a device test pass. See [docs/screenshots/README.md](docs/screenshots/README.md).

<p align="center">
  <img src="docs/screenshots/01-home.png" width="24%" alt="Home dashboard in dark theme">
  <img src="docs/screenshots/02-onboarding.png" width="24%" alt="Welcome and onboarding">
  <img src="docs/screenshots/03-workouts.png" width="24%" alt="Weekly workout plan">
  <img src="docs/screenshots/04-workout-player.png" width="24%" alt="Workout player">
</p>
<p align="center">
  <img src="docs/screenshots/05-meals.png" width="24%" alt="Pakistani meal planner">
  <img src="docs/screenshots/06-progress.png" width="24%" alt="Progress dashboard">
  <img src="docs/screenshots/07-urdu-home.png" width="24%" alt="Urdu home screen with RTL layout">
</p>

---

## Features

### Personal onboarding and weekly plan

- Enter gender, date of birth (age is calculated automatically), height, weight, fitness experience, goal, workout days, preferred weekdays, daily workout time, start time, limitations or injuries, food preferences, allergies, language and water goal.
- Choose from six goals: Build Strength, Improve Overall Fitness, Improve Core Strength, Improve Mobility & Flexibility, Improve Endurance, and Maintain Healthy Fitness.
- Plans cover full body, upper body, lower body, core, mobility, endurance and recovery days.
- Moves that may stress an injured knee, back, shoulder, wrist or ankle are replaced or removed. Heart and blood-pressure limitations switch to low-impact movements.
- Users under 18 get age-appropriate difficulty and set limits. No weight-loss targets, restrictive diets or calorie deficits are prescribed.
- Edit any detail later in Settings; the weekly plan updates safely.

### 28 exercise guides

- Every exercise has an original form illustration, target muscles, step-by-step instructions, posture guidance, breathing cues, common mistakes, difficulty level, sets, reps or time, rest, and easier or harder variations.
- All content is bilingual (English and Urdu) and needs no equipment.
- Search the exercise library and filter by strength, core, mobility or cardio.

### Guided workout player

- 5-second preparation countdown, active and rest timers, repetition and timed exercises.
- Pause and resume, previous, next, skip exercise and skip rest.
- Timers use a monotonic clock, so they stay accurate across recompositions, navigation and app background/foreground changes.
- Optional voice coaching through Android Text-to-Speech (English and Urdu), sound cues and vibration.
- Completion summary with time, exercises, sets and reps; saving writes the session to local history.

### Pakistani meal planner

- Breakfast, lunch, evening snack and dinner from familiar Pakistani home foods: daal, roti, chicken, fish, rice, yogurt, fruit, vegetables, chana, eggs and nuts.
- Meals adjust to vegetarian or no-red-meat preferences and common allergies (dairy, nuts, eggs, fish, gluten, soy and custom notes).
- Swap any meal for another suitable option and mark meals as eaten.
- For minors, the focus is regular meals and healthy habits, never calorie restriction.

### Water tracker

- Editable daily goal and glass size.
- Animated glass, one-tap `+200 ml` (or your chosen glass size), custom amount, undo, daily midnight reset, 7-day history and optional interval reminders.

### Progress and calendar

- Weekly calendar with completed, upcoming and rest days, full session preview and day swapping.
- Progress dashboard with total workouts, minutes, sets, reps, weekly consistency, activity chart, water history, milestones, recent sessions and optional body measurements.

### Reminders and themes

- Optional local reminders for workouts, meals, water, rest days and a weekly check-in.
- Reminder settings are saved on the device; WorkManager restores the schedule after reboot or app update.
- Notifications are never posted for a switched-off reminder.
- Light, dark and system themes.
- Complete English and Urdu interface with right-to-left layout and Nastaliq typography.

### Privacy and safety

- **No account, ads, analytics, trackers or `INTERNET` permission.**
- `android:allowBackup="false"`; data is kept in local app storage and can be erased from **Settings → Offline Storage → Erase all data**.
- VFITRA gives general fitness and food guidance, not medical advice. Safety notes appear during onboarding and in About. Stop if you feel sharp pain, dizziness or chest discomfort, and speak to a doctor when needed.

---

## Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose, Material 3, Navigation Compose, ViewModel, Coroutines and Flow |
| Local database | Room 2.6.1 (via KSP) |
| Settings | DataStore Preferences 1.1.1 |
| Background work | WorkManager 2.9.0 |
| Voice and feedback | Android TextToSpeech, ToneGenerator, Vibrator |
| Build | Android Gradle Plugin 8.5.2, Gradle 8.7, JDK 17 |
| SDK | compileSdk 34, targetSdk 34, minSdk 26 |
| Tests | JUnit 4 pure-JVM tests |

Single `:app` module. Package: `com.asharabbas.vfitra`. Debug builds use the suffix `.debug` so they can be installed beside a release build.

### Project structure

```text
app/src/main/java/com/asharabbas/vfitra/
├── VFitraApp.kt              Application: notification channels and reminder restore
├── MainActivity.kt           Edge-to-edge host, splash screen and Compose entry point
├── data/
│   ├── Models.kt             Domain models, enums and bilingual text (Bi)
│   ├── ExerciseLibrary.kt    28 exercises with full bilingual coaching content
│   ├── MealLibrary.kt        24 meals with nutrition, allergens and filtering
│   ├── PlanGenerator.kt      Safe weekly plan rules
│   ├── SettingsStore.kt      DataStore: theme, reminders and meal swaps
│   ├── FitnessRepository.kt  Single source of truth for the UI
│   └── local/                Room entities, DAOs and database
├── notifications/            Channels, WorkManager reminder worker and boot receiver
└── ui/
    ├── Strings.kt            English and Urdu UI dictionary
    ├── AppViewModel.kt       App-wide state and actions
    ├── PlayerViewModel.kt    Workout state machine, timers, TTS and haptics
    ├── VFitraRoot.kt         Theme, navigation and bottom navigation shell
    ├── theme/                Material 3 schemes, Manrope and Noto Nastaliq Urdu
    ├── components/           Shared UI, form controls, original Canvas artwork
    └── screens/              Splash, onboarding, home, workouts, player, meals,
                              progress, settings, profile, reminders, storage, about
```

`UI (Compose) → ViewModel → FitnessRepository → Room / DataStore`, with Flows flowing state back to the UI. All screens and libraries work without a network.

---

## Build from source

Requirements:

- JDK 17
- Android SDK Platform 34 and Build-Tools 34.0.0
- Android Studio Hedgehog or newer (optional)

```bash
git clone https://github.com/im-human-210/VFITRA.git
cd VFITRA
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew testDebugUnitTest assembleDebug
```

On Windows use `gradlew.bat` and set `JAVA_HOME` / `ANDROID_HOME` for your system. `local.properties` is machine-specific and ignored by Git.

Outputs:

```text
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
app/build/outputs/bundle/release/app-release.aab
```

If you do not create a `keystore.properties` file, the release outputs are built unsigned. GitHub Actions runs the same tests and builds on every push and pull request; see [.github/workflows/android-ci.yml](.github/workflows/android-ci.yml).

### Release signing

Release signing is read from an untracked `keystore.properties` in the project root:

```properties
storeFile=signing/vfitra-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=vfitra
keyPassword=YOUR_KEY_PASSWORD
```

Create your own keystore before building a signed release:

```bash
keytool -genkeypair -v -keystore signing/vfitra-release.jks -storetype PKCS12 \
  -alias vfitra -keyalg RSA -keysize 4096 -validity 10000
./gradlew testDebugUnitTest bundleRelease assembleRelease
```

R8 code shrinking and resource shrinking are enabled for release builds. **Never commit keystores, `keystore.properties`, passwords or tokens.** They are listed in `.gitignore`. The 1.0.0 release key is not part of this repository; keep the original key and its passwords in a safe, encrypted backup because future APK updates need the same key.

---

## Feedback and bug reports

Feedback is welcome through GitHub Issues. You need a GitHub account only to post an issue, **not** to download or use the app.

| I want to… | Use this link |
|---|---|
| Report a bug or crash | [Open a bug report](https://github.com/im-human-210/VFITRA/issues/new?template=bug_report.yml) |
| Suggest a feature or improvement | [Open a feature request](https://github.com/im-human-210/VFITRA/issues/new?template=feature_request.yml) |
| Share general feedback or a translation correction | [Open a feedback issue](https://github.com/im-human-210/VFITRA/issues/new?template=feedback.yml) |
| See open issues | [github.com/im-human-210/VFITRA/issues](https://github.com/im-human-210/VFITRA/issues) |
| Report a security problem privately | [GitHub Security Advisories](https://github.com/im-human-210/VFITRA/security/advisories/new) — do not open a public issue |

Helpful bug reports include the app version (Settings → About App), Android version, phone model, the area of the app, steps to reproduce, what you expected and what happened. Screenshots are welcome. **Do not post passwords, tokens, keystores or personal health details in an issue.**

---

## Version and release notes

| Version | Date | Highlights | Notes |
|---|---|---|---|
| **1.0.0** | 19 December 2026 | First public release: personal weekly plans, 28 exercises, workout player, Pakistani meal planner, water tracker, progress, reminders, English and Urdu, light and dark themes | [Release notes](docs/releases/v1.0.0.md) · [APK](https://github.com/im-human-210/VFITRA/releases/download/v1.0.0/VFITRA-v1.0.0.apk) |

- Full history: [CHANGELOG.md](CHANGELOG.md)
- Release notes: [docs/releases/v1.0.0.md](docs/releases/v1.0.0.md)
- Current APK checksum: `7db30f3d434d1da443431ecb17dfec73690bcec336e4f89a3359dc4544d93d6d` (SHA-256)
- Signing certificate SHA-256: `5dae1cf82250725ed2f4a948ae0f633578fd003ddcfbab40483ec036bea4ac7a`

### Verification performed

- `assembleRelease`, `bundleRelease` and `testDebugUnitTest` pass.
- 7 JVM tests pass: plan validity across all goals × 2–7 days × 4 durations, recovery days for 6–7 day plans, minor caps, knee/shoulder/wrist substitutions, meal allergy and vegetarian safety, and content library completeness.
- Release APK verified with `apksigner`: APK Signature Scheme v2 valid. `aapt2` reports package `com.asharabbas.vfitra`, versionName `1.0.0`, versionCode `1`, label `VFITRA`, and no `INTERNET` permission.
- English and Urdu dictionaries were checked for key parity and matching format placeholders.
- **Not verified at runtime:** no physical Android device or emulator was available. Splash and launcher icon display, onboarding touch flows, TTS voice output, notification timing, vibration, theme switching and Urdu RTL rendering on a device still need a manual pass. Please report anything that differs from the description above.

---

## Google Play readiness

VFITRA is **not yet published on Google Play**, but the project includes the material needed for a future release:

- **Signed Android App Bundle** built from the same source: `dist/VFITRA-v1.0.0-release.aab` (local build artifact, not committed to Git; build it with `./gradlew bundleRelease`).
- **Store listing metadata** in English and Urdu: [`fastlane/metadata/android/`](fastlane/metadata/android/).
- **Store graphics:** 512 × 512 [app icon](docs/screenshots/app-icon-512.png), 1024 × 500 [feature graphic](docs/screenshots/feature-graphic.png) and seven 1080 × 1920 phone previews.
- **Play checklist:** [docs/PLAY_STORE_CHECKLIST.md](docs/PLAY_STORE_CHECKLIST.md).
- **Publishing guide:** [docs/PLAY_STORE_GUIDE.md](docs/PLAY_STORE_GUIDE.md).
- **Data safety answers:** [store/DATA_SAFETY.md](store/DATA_SAFETY.md).
- **Privacy policy:** [PRIVACY.md](PRIVACY.md) and the public HTTPS page at [im-human-210.github.io/VFITRA/privacy.html](https://im-human-210.github.io/VFITRA/privacy.html).
- **No ads, no accounts, no in-app purchases and no data collection**, which keeps the Play declarations simple.

Before submitting to Play, the account owner still needs to: replace the design previews with real phone screenshots, run a real-device test pass, check the current Google Play target API requirement (this release targets API 34), create the app in Play Console, complete the declarations, upload the AAB to internal testing, and roll out to production.

---

## Contributing

Contributions are welcome: bug fixes, accessibility improvements, exercise and meal content, English and Urdu text, and documentation. Read [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) first. Security reports go through [SECURITY.md](SECURITY.md).

All contributions must keep VFITRA free, offline, private and free of ads or paid features.

---

## License

VFITRA is released under the [MIT License](LICENSE). You may use, modify and share the code with the copyright notice. The VFITRA name and logo belong to their owner; see [artwork/](artwork/) for the supplied brand asset.

VFITRA gives general fitness and food guidance, not medical advice. Read the [Privacy Policy](PRIVACY.md) for how the app handles data.

---

**DEVELOPED BY ASHAR ABBAS**  
Instagram: [@imashar_99](https://www.instagram.com/imashar_99/)  
© 2026 Ashar Abbas. Licensed under the MIT License.
