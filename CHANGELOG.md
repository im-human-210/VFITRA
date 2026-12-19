# Changelog

All notable changes to VFITRA are recorded in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and releases use [Semantic Versioning](https://semver.org/).

## [1.0.0] - 2026-12-19

First public release.

### Added

- Complete offline home fitness app for Android 8.0 and newer.
- Personal onboarding: gender, date of birth and age, height, weight, experience, goal, workout days, session length, start time, limitations, food preferences, allergies, language and water goal.
- Personalized weekly workout plans with recovery days, minor safety limits and injury substitutions.
- Library of 28 home exercises with original form illustrations, steps, posture tips, breathing guidance, common mistakes, easier and harder variations, and bilingual content.
- Workout player with preparation countdown, active and rest timers, repetition and timed sets, pause and resume, skip controls, optional voice coaching and sound cues, vibration, and a completion summary.
- Pakistani meal planner with four daily meal slots, swaps for preferences and allergies, and eaten tracking.
- Water tracker with goal and glass size, custom amounts, undo, animated glass, history and midnight reset.
- Weekly calendar with day swapping and workout preference editing.
- Progress dashboard with activity charts, water history, milestones, recent sessions and optional body measurements.
- Local reminders for workouts, meals, water, rest days and weekly check-ins, with reboot recovery.
- Light, dark and system themes.
- Full English and Urdu interface with right-to-left layout.
- VFITRA brand logo on the splash screen, launcher icon and in-app branding.
- Branding credit: **DEVELOPED BY ASHAR ABBAS** and Instagram [@imashar_99](https://www.instagram.com/imashar_99/).

### Privacy

- No account, no ads, no subscriptions, no in-app purchases, no analytics and no internet permission.
- All personal data stays in local app storage.

### Technical

- Kotlin 1.9.24, Jetpack Compose with Material 3, Room, DataStore, WorkManager and Navigation Compose.
- Release build with R8 code shrinking and resource shrinking, signed with a private release key.
- Added unit tests for plan generation, injury substitutions, minor limits, meal safety and content completeness.
- Added release signing configuration, MIT License, privacy policy, security policy, contribution guide, issue templates and Android CI workflow.
- Added Google Play listing metadata and store graphics in English and Urdu.

### Verification

- `assembleRelease`, `bundleRelease` and `testDebugUnitTest` complete successfully.
- 7 JVM tests pass.
- Release APK signature is valid (APK Signature Scheme v2).
- Release APK declares no `INTERNET` permission.
- No physical Android device or emulator was available during preparation, so runtime flows and real-device screenshots were not exercised. See [Release notes](docs/releases/v1.0.0.md) for details.

[1.0.0]: https://github.com/im-human-210/VFITRA/releases/tag/v1.0.0
