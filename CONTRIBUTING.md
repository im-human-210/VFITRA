# Contributing to VFITRA

Thank you for helping improve VFITRA. The app stays **free, private and offline**: no ads, no paid features, no accounts, no analytics and no `INTERNET` permission.

## Ways to help

- Report a bug with the [bug report form](https://github.com/im-human-210/VFITRA/issues/new?template=bug_report.yml).
- Suggest an improvement with the [feature request form](https://github.com/im-human-210/VFITRA/issues/new?template=feature_request.yml).
- Share general feedback with the [feedback form](https://github.com/im-human-210/VFITRA/issues/new?template=feedback.yml).
- Improve English or Urdu text, exercise instructions, meal data, accessibility or documentation.
- Test a release on a real Android device and report what you find.

Please do not include personal health information, passwords, keystores or tokens in an issue, pull request, commit or screenshot.

## Before you code

1. Open an issue for large changes, new features or anything that could affect safety guidance, health claims or privacy. Small fixes can go straight to a pull request.
2. Keep existing app functionality and design stable unless the issue explicitly asks for a change.
3. Read [PRIVACY.md](PRIVACY.md) and [SECURITY.md](SECURITY.md).

## Project principles

- **Offline first:** all features must work without a network. Do not add internet permission, remote APIs, ads, analytics or crash-reporting SDKs.
- **Free for everyone:** no subscriptions, locked features, paywalls or donation prompts inside the app.
- **Private by default:** personal data stays in Room or DataStore on the device. Do not log personal health details.
- **Safe guidance:** no weight-loss targets or calorie deficits, especially for minors. Workouts must stay home-friendly and injury-aware.
- **Bilingual:** every new user-facing string needs an English and Urdu entry in `Strings.kt` with matching format placeholders. Exercise and meal content uses `Bi(en, ur)`.
- **Original art:** keep exercise and meal illustrations as original Compose Canvas drawings or original assets. Do not add copyrighted images.

## Development setup

Requirements:

- JDK 17
- Android SDK Platform 34 and Build-Tools 34.0.0
- Android Studio Hedgehog or newer (optional)

```bash
git clone https://github.com/im-human-210/VFITRA.git
cd VFITRA
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

On Windows use `gradlew.bat`.

The debug build uses the application ID `com.asharabbas.vfitra.debug`, so it can be installed beside a release build.

## Checks before a pull request

Run the smallest useful set of checks:

```bash
./gradlew testDebugUnitTest assembleDebug
```

- Add or update a pure-JVM test in `app/src/test` for logic changes in plan generation, meal filtering, safety rules or content data.
- Check that English and Urdu string keys and placeholders still match.
- If you changed UI, describe what you checked on a device or emulator, including light and dark themes and, when relevant, Urdu RTL layout.

## Commit and pull request style

- Keep commits focused and write a short message that explains why the change is needed.
- Fill in the pull request template. Link the related issue.
- Do not bump the version code or version name in a normal pull request. Releases are prepared separately.
- Do not commit build output, APKs, AABs, screenshots of private data, keystores, `keystore.properties` or `local.properties`.

## Signing and releases

Release signing values live in an untracked `keystore.properties` and a private keystore outside version control. Never commit them. Maintainers build the signed APK and Android App Bundle, tag the version and publish the GitHub Release.

## Code of conduct

By taking part, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
