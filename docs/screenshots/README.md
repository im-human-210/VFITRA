# VFITRA design previews

The PNG files in this folder are **design previews** of the VFITRA interface. They show the app's real Compose colour palette, typography, layout structure and content examples, recreated in HTML/CSS and rendered at 1080 × 1920. They are **not** screenshots captured from a phone or emulator.

| File | Screen |
|---|---|
| `01-home.png` | Home dashboard, dark theme |
| `02-onboarding.png` | Welcome and onboarding start, light theme |
| `03-workouts.png` | Weekly plan, light theme |
| `04-workout-player.png` | Active workout player, dark theme |
| `05-meals.png` | Pakistani meal planner, light theme |
| `06-progress.png` | Progress dashboard, light theme |
| `07-urdu-home.png` | Home dashboard in Urdu with RTL layout, dark theme |
| `feature-graphic.png` | 1024 × 500 feature graphic for GitHub and Play listing |
| `app-icon-512.png` | 512 × 512 icon on the brand background |
| `social-preview.png` | 1280 × 640 social preview image |

## Why previews

No Android device or emulator was available in the build environment, so real runtime screenshots could not be taken. Real device screenshots should replace these previews before submitting the app to Google Play, and can also replace them in the README after a device test pass.

## Source files

- `preview.html` — renders the seven phone screens. Open with `?screen=home`, `onboarding`, `workouts`, `player`, `meals`, `progress` or `urdu` at a 1080 × 1920 viewport.
- `feature.html` — renders the 1024 × 500 feature graphic at a 1024 × 500 viewport.
- Fonts and the logo are loaded from `app/src/main/res/`.
- Fonts: Manrope and Noto Nastaliq Urdu, both bundled with the app.

## How to replace them with real screenshots

1. Install the signed release APK on a phone or emulator.
2. Capture the main screens in portrait orientation, ideally at 1080 × 1920 or another 9:16 size.
3. Remove notifications and personal or health information from the status bar and screen.
4. Overwrite the matching files in `docs/screenshots/` and in `fastlane/metadata/android/*/images/phoneScreenshots/`.
5. Update the wording in `README.md` to say the images are real device screenshots.
