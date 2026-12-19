# Google Play publishing guide

This guide prepares VFITRA for a future Google Play release. The app is **not yet on Google Play**; Google Play publishing requires a Play Console account and a review by Google. Always confirm the latest requirements in [Play Console Help](https://support.google.com/googleplay/android-developer/) before you submit, because policies and target API requirements change.

Store metadata and graphics are in [`fastlane/metadata/android/`](../fastlane/metadata/android/), and the data safety answers are in [`store/DATA_SAFETY.md`](../store/DATA_SAFETY.md).

## 1. Release identity

| Item | Value |
|---|---|
| App name | VFITRA |
| Application ID | `com.asharabbas.vfitra` |
| Version name | `1.0.0` |
| Version code | `1` |
| Minimum SDK | 26 (Android 8.0) |
| Compile / target SDK | 34 (Android 14) |
| Category | Health & Fitness |
| Price | Free |
| Ads | None |
| In-app purchases | None |
| Accounts | None |
| Signing | Private release keystore, Play App Signing recommended |
| AAB for Play | `dist/VFITRA-v1.0.0-release.aab` (local build artifact, not in Git) |
| APK for GitHub Releases | `dist/VFITRA-v1.0.0.apk` |

The release signing key is kept in `signing/` and `keystore.properties`, both ignored by Git. **Never upload the keystore, `keystore.properties` or `signing/KEY-INFO.txt` to GitHub, Play Console notes, issues or cloud storage without protection.** Without the same key, future updates cannot be signed unless you use Play App Signing with an upload key. Keep encrypted backups in at least two safe places.

## 2. Required work before submitting to Play

Do these items before you upload a production bundle:

1. **Replace preview images with real device screenshots.** The files under `fastlane/metadata/android/*/images/phoneScreenshots/` are design previews, not device captures. Google Play requires screenshots that show the actual app. Install the release APK on a phone or emulator and capture at least 4–8 phone screenshots (1080 × 1920 or similar, 9:16). Replace the files, keeping the same names or removing old ones.
2. **Meet the current target API requirement.** Google Play requires new submissions to target a recent Android API level. This release compiles and targets API 34. Check the current requirement in Play Console Help; if your submission requires a newer level, raise `compileSdk` and `targetSdk`, update the Android Gradle Plugin if needed, and retest before you build the bundle for Play.
3. **Do a real-device test pass.** Startup and splash, onboarding, plan generation, a timed and a repetition workout, saving a session, water add and undo, meal swap and eaten, reminders with notification permission, reboot restore, theme switching, English and Urdu RTL layout, and data erase. The automated checks in this repository do not replace a device pass.
4. **Create the app in Play Console.** Use the same app name and default language, enroll in Play App Signing, and reserve the application ID `com.asharabbas.vfitra`.
5. **Publish the privacy policy at a public HTTPS URL.** After GitHub Pages is enabled for this repository, use `https://im-human-210.github.io/VFITRA/privacy.html`. The Markdown copy is [`PRIVACY.md`](../PRIVACY.md).
6. **Complete the declarations in section 5.**

## 3. Build the Android App Bundle

One-time setup on your computer:

```bash
keytool -genkeypair -v -keystore signing/vfitra-release.jks -storetype PKCS12 \
  -alias vfitra -keyalg RSA -keysize 4096 -validity 10000
```

Create `keystore.properties` in the project root:

```properties
storeFile=signing/vfitra-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=vfitra
keyPassword=YOUR_KEY_PASSWORD
```

Build and verify:

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew testDebugUnitTest bundleRelease assembleRelease
ls -lh app/build/outputs/bundle/release/app-release.aab
ls -lh app/build/outputs/apk/release/app-release.apk
apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
```

The AAB is the upload format for Google Play. The signed APK is for GitHub Releases and direct installation. If `keystore.properties` is missing, the build still works, but the release output is unsigned.

> If you use a different keystore than the one from the 1.0.0 GitHub release, that is fine for a first Play upload as long as the Play Console account and upgrade path stay consistent. Do not change signing keys for updates distributed outside Play under the same package.

## 4. Store listing

Copy the text files from `fastlane/metadata/android/` into the matching Play Console fields, or upload the images manually.

| Asset | File | Requirement |
|---|---|---|
| App icon | `docs/screenshots/app-icon-512.png` | 512 × 512 PNG, 32-bit |
| Feature graphic | `docs/screenshots/feature-graphic.png` | 1024 × 500 PNG/JPEG, no transparency |
| Phone screenshots | `docs/screenshots/01-home.png` … `07-urdu-home.png` | 1080 × 1920 PNG; replace with real device screenshots before submission |
| Title | `fastlane/metadata/android/en-US/title.txt` | 30 characters maximum |
| Short description | `fastlane/metadata/android/en-US/short_description.txt` | 80 characters maximum |
| Full description | `fastlane/metadata/android/en-US/full_description.txt` | 4000 characters maximum |
| Release notes | `fastlane/metadata/android/en-US/changelogs/1.txt` | 500 characters maximum |
| Urdu listing | `fastlane/metadata/android/ur/` | Optional secondary language |

Listing facts to keep consistent:

- **Free**, with no ads, no subscriptions and no paid features.
- **Offline**, with no account and no `INTERNET` permission.
- General fitness and meal guidance, **not medical advice**, and no weight-loss or calorie-deficit targets.
- Developer credit: **Ashar Abbas**, Instagram [@imashar_99](https://www.instagram.com/imashar_99/).
- Support link: [GitHub Issues](https://github.com/im-human-210/VFITRA/issues).
- Privacy policy: [VFITRA Privacy Policy](https://im-human-210.github.io/VFITRA/privacy.html).

## 5. Play Console declarations

Answer each section from the real behavior of version 1.0.0. Check the exact wording in Play Console because forms are updated from time to time.

### App access

- All functionality is available without a login or special access.
- Select **All functionality is available without special access**. There are no test credentials to provide.

### Ads

- **No, my app does not contain ads.**

### Data safety

Use [`store/DATA_SAFETY.md`](../store/DATA_SAFETY.md) as the answer sheet. In short:

- No data types are collected or shared.
- Data is processed only on the device and is not transmitted off the device.
- No account is created.
- Users can delete all local data inside the app or by uninstalling it.
- No independent security review, no ads, no analytics and no tracking.

### Content rating

- Complete the questionnaire honestly for a fitness app with no violence, sexual content, profanity, gambling, drugs, alcohol, tobacco or user-generated content.
- Content is general fitness and food information. Mark that the app does not contain user-generated content or social features.
- The expected result is a rating suitable for teens and adults; the exact rating is decided by the rating authority, not by the developer.

### Target audience and content

- Recommended: select **13+** (Teen and Adult). VFITRA includes safeguards for teenage users but is not designed for children under 13.
- If you select an age group under 13, Google Play Families policy requirements apply and you must review them separately.
- The app has no ads, so no ad-related Families declarations are needed. If you later add an ads SDK, you must revisit this and keep the app free of paid features.

### Health, fitness and medical claims

- VFITRA is a general fitness and wellness app, not a medical device and not a substitute for professional care.
- It does not diagnose, treat, cure or prevent any disease, and it does not provide calorie-deficit or weight-loss prescriptions.
- The onboarding, About screen and README contain safety and medical disclaimers. Keep them visible in any future version.
- Check Play Console's current Health apps policy and complete any fitness declaration that applies.

### Permissions

Declared by the app:

- `POST_NOTIFICATIONS` — optional local reminders on Android 13+.
- `VIBRATE` — optional workout vibration cue.
- `RECEIVE_BOOT_COMPLETED` — restores reminder schedules after reboot.

Added by the AndroidX WorkManager library and merged into the manifest:

- `ACCESS_NETWORK_STATE`
- `WAKE_LOCK`
- `FOREGROUND_SERVICE`
- `com.asharabbas.vfitra.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (app-private signature permission)

**Not declared:** `INTERNET`. The app has no network code. Do not add the internet permission without a public design review, privacy policy update and store data safety update.

### Other declarations

- Government app: no.
- News app: no.
- Financial features: no.
- COVID-19 contact tracing: no.
- Data deletion: users can erase data in **Settings → Offline Storage → Erase all data**, or uninstall the app. There is no account or server-side data to delete.

## 6. Testing and release tracks

1. Upload the AAB to **Internal testing** first. Add your own email as a tester, install through the Play link and repeat the device test pass.
2. Review the **Pre-launch report** for crashes, accessibility problems and policy warnings.
3. Move to **Closed testing**, then **Open testing** if you want public feedback before production.
4. For **Production**, use a staged rollout (for example 10% → 50% → 100%). Keep the GitHub Release APK available so users without Google Play can still install VFITRA.

Each new release needs a higher `versionCode`. Update `versionName`, add release notes to `CHANGELOG.md` and `docs/releases/`, build and sign again with the same key, and keep the privacy policy accurate.

## 7. Optional Fastlane upload

The metadata uses the standard fastlane layout:

```text
fastlane/metadata/android/
├── en-US/
│   ├── title.txt
│   ├── short_description.txt
│   ├── full_description.txt
│   ├── changelogs/1.txt
│   └── images/
│       ├── icon.png
│       ├── featureGraphic.png
│       └── phoneScreenshots/01.png … 07.png
└── ur/
    └── (same structure)
```

After installing fastlane and creating a Play Console service account or using interactive login:

```bash
fastlane supply --package_name com.asharabbas.vfitra \
  --aab dist/VFITRA-v1.0.0-release.aab \
  --track internal \
  --metadata_path fastlane/metadata/android
```

Fastlane is optional. Manual upload in Play Console works the same way. Do not commit Play service account JSON keys to this repository.
