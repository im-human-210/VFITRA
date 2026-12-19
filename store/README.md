# Store publishing assets

This folder holds material for the future Google Play release.

| Path | Purpose |
|---|---|
| `DATA_SAFETY.md` | Answer sheet for the Play Console Data safety form |
| `../docs/PLAY_STORE_GUIDE.md` | Full publishing guide and declarations |
| `../docs/PLAY_STORE_CHECKLIST.md` | Checklist for each submission |
| `../fastlane/metadata/android/en-US/` | English listing text, release notes and images |
| `../fastlane/metadata/android/ur/` | Urdu listing text, release notes and images |
| `../docs/screenshots/app-icon-512.png` | 512 × 512 Play icon |
| `../docs/screenshots/feature-graphic.png` | 1024 × 500 feature graphic |

## About the images

The phone screenshots in `docs/screenshots/` and `fastlane/metadata/android/*/images/phoneScreenshots/` are **design previews** built from VFITRA's Compose layout, colours, fonts and real content. They are not captures from a physical device or emulator. The HTML sources used to render them are `docs/screenshots/preview.html` and `docs/screenshots/feature.html`.

Google Play requires screenshots that show the actual app. Before uploading to Play Console, install the signed release APK on a phone or emulator, take real screenshots of the main screens, and replace these files. Keep the 9:16 portrait format (1080 × 1920 or similar) and remove any personal or health information from status bars and notifications.

The design previews are fine for the GitHub README when clearly labelled as previews.

## Not stored here

The signed APK, the signed Android App Bundle, the release keystore, `keystore.properties` and Play service account keys are deliberately excluded from Git. See the repository root `.gitignore` and `docs/PLAY_STORE_GUIDE.md`.
