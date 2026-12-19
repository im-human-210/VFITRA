# Google Play release checklist

Use this checklist for each Play Store submission. Tick items only after you verify them.

## Project status for 1.0.0

| Item | Status |
|---|---|
| Application ID defined (`com.asharabbas.vfitra`) | Ready |
| Version name and version code set (`1.0.0`, `1`) | Ready |
| Release signing configured outside version control | Ready |
| Signed release APK verified | Ready |
| Signed release AAB built | Ready (local artifact) |
| R8 code and resource shrinking enabled | Ready |
| Unit tests (7 JVM tests) | Passing |
| App icon 512 × 512 | Ready |
| Feature graphic 1024 × 500 | Ready |
| English listing text | Ready |
| Urdu listing text | Ready |
| Data safety answer sheet | Ready |
| Privacy policy in repository | Ready |
| Privacy policy on public HTTPS URL | Enable GitHub Pages, then verify `https://im-human-210.github.io/VFITRA/privacy.html` |
| Real phone screenshots | **Needed before Play upload** — current files are design previews |
| Manual device test pass | **Needed before Play upload** — no device or emulator was available during preparation |
| Target SDK meets the current Play requirement | **Check in Play Console** — current build targets API 34 |
| Play Console app created | To do by account owner |
| Internal testing | To do |
| Production review and rollout | To do |

## Pre-submission checklist

- [ ] Play Console account is active and the developer profile is complete.
- [ ] App is created with default language English (United States).
- [ ] App name, package name and category (Health & Fitness) match this repository.
- [ ] App access: all functionality is available without special access.
- [ ] Ads declaration: no ads.
- [ ] Data safety form matches [`store/DATA_SAFETY.md`](../store/DATA_SAFETY.md).
- [ ] Content rating questionnaire is completed.
- [ ] Target audience is selected (recommended: 13+). If under 13 is selected, Families policy is reviewed.
- [ ] Health and fitness declarations are completed; no medical or treatment claims.
- [ ] Privacy policy URL loads publicly without a login.
- [ ] Support URL points to GitHub Issues (or another monitored channel you control).
- [ ] Store listing text matches `fastlane/metadata/android/`.
- [ ] 512 × 512 icon, 1024 × 500 feature graphic and at least 4 phone screenshots are uploaded.
- [ ] Phone screenshots show the real app; design previews are replaced.
- [ ] App is free in all countries; no ads, no in-app products and no subscriptions are configured.
- [ ] Signed AAB is signed with the correct key and Play App Signing is enabled.
- [ ] Version code is higher than the previous upload.
- [ ] Release notes are under 500 characters per language and match the release.
- [ ] Internal testing build is installed and tested on at least one physical device.
- [ ] Pre-launch report has no blocking crashes or serious warnings.
- [ ] Keystore, passwords and service account keys are backed up safely and are not in Git, screenshots, issues or build logs.
- [ ] The GitHub Release for the same version has the signed APK attached.

## Device test pass

- [ ] Fresh install and first launch; splash and launcher icon show the VFITRA logo.
- [ ] Onboarding accepts valid data, rejects invalid data, and creates a weekly plan.
- [ ] Home shows today's workout, water card, meals and weekly summary.
- [ ] Start a timed exercise and a repetition exercise; test pause, resume, skip, previous, next and rest.
- [ ] Voice coaching, sound and vibration switches work; finish and save a workout.
- [ ] Water +glass, custom amount and undo work; the daily reset works after midnight.
- [ ] Meals respect preferences and allergies; swap and eaten actions persist.
- [ ] Weekly calendar shows completed, planned and rest days; moving a day works.
- [ ] Progress charts, milestones, history and optional measurements work.
- [ ] Reminders show after the chosen time, respect quiet hours and survive a reboot.
- [ ] Notification permission denied state shows clear guidance.
- [ ] Light, dark and system themes work on every main screen.
- [ ] English and Urdu switch correctly; Urdu uses RTL layout and Nastaliq text.
- [ ] About shows **Version 1.0.0**, developer name and Instagram link.
- [ ] **Settings → Offline Storage → Erase all data** removes data and returns to onboarding.
- [ ] Airplane mode test: every feature works with no network connection.
- [ ] App has no ads, no purchase links and no account prompt.
