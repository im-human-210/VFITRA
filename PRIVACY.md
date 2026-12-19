# VFITRA Privacy Policy

**Effective date:** 19 December 2026  
**App:** VFITRA — Home Fitness Coach  
**Package:** `com.asharabbas.vfitra`  
**Developer:** Ashar Abbas

This policy explains how VFITRA handles information. It applies to the Android app and to this website and repository.

## Short version

**VFITRA does not collect or share your personal data.** The app has no internet permission, no account, no ads, no analytics and no servers. Everything you enter stays in the app's private storage on your device.

## Information you enter in the app

You may enter:

- gender, date of birth, height, weight and fitness experience;
- goals, workout days, session length, start time and preferred workout days;
- injuries, physical limitations and any notes you add;
- food preferences, allergies and other foods to avoid;
- your choice of language, theme, water goal and glass size;
- water entries, meal records, workout sessions and optional body measurements;
- reminder settings and meal swaps.

This information is stored only in a local database and local settings on your device. It is not sent to the developer or to any third party. The app does not request the `INTERNET` permission, so it cannot send this information over a network.

You can delete all app data at any time from **Settings → Offline Storage → Erase all data**. Uninstalling the app also removes its local data. Android backup is disabled for VFITRA, so app data is not copied to your Google account by Android Backup.

## Permissions

VFITRA requests only the permissions needed for local features:

| Permission | Why it is used |
|---|---|
| Notifications (`POST_NOTIFICATIONS`, Android 13+) | Optional. Shows workout, meal, water, rest-day and weekly reminders when you turn them on. |
| Vibration (`VIBRATE`) | Optional. Gives a short vibration cue during workouts when vibration is enabled. |
| Start at boot (`RECEIVE_BOOT_COMPLETED`) | Restores your saved reminder schedule after the phone restarts or the app is updated. |

The AndroidX WorkManager library also adds `ACCESS_NETWORK_STATE`, `WAKE_LOCK` and `FOREGROUND_SERVICE` to the app manifest so it can decide when to run scheduled reminder checks. VFITRA does not use these permissions to send or receive personal data, and the app has no internet permission.

## Voice coaching and sound

Voice coaching uses your phone's built-in Android Text-to-Speech engine. The words to be spoken are sent to the selected system speech service on your device so it can produce audio. VFITRA does not record your voice, store audio, or receive any data back from the speech service. Sound cues are generated on the device.

## Notifications

Reminders are created and checked on your device. Reminder content is not sent through a push notification service and no push token is created. You can turn each reminder off in the app, and you can block notifications in Android settings.

## Health and fitness information

VFITRA gives general fitness and food guidance. It does not diagnose, treat or prevent any disease, and it is not a medical device. Information you enter about injuries, health limitations or body measurements stays on your device as described above. Speak to a qualified doctor before starting a new exercise routine, especially if you are pregnant, recovering from an injury or living with a health condition.

## Children and teenagers

VFITRA is not directed to children under 13. It includes age-appropriate plan limits for teenage users and never prescribes calorie deficits or restrictive diets. The app does not collect personal information from anyone, including children. If you believe a child has entered information in the app, you can remove it on the device with **Erase all data** or by uninstalling the app.

## Analytics, advertising and third parties

VFITRA contains no advertising, no advertising identifier usage, no analytics, no crash-reporting SDK, no social login and no third-party tracking. The app does not sell or share data. The app is distributed through GitHub Releases; downloading the file from GitHub is subject to GitHub's own privacy practices.

## This website and repository

If you visit the public website or repository, GitHub may process standard technical information such as your IP address as described in the [GitHub Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement). If you open an issue, the information you choose to put in that issue is public. Do not include personal health details, passwords or other sensitive information in an issue. For security reports, use GitHub Security Advisories as described in [SECURITY.md](https://github.com/im-human-210/VFITRA/blob/main/SECURITY.md).

## Changes to this policy

If this policy changes, the updated version will be published in this repository with a new effective date. A material change will also be noted in the release notes or changelog.

## Contact

Questions or requests about this policy can be sent through the public issue tracker: [GitHub Issues](https://github.com/im-human-210/VFITRA/issues). Please do not include private health information in a public issue.

---

**Developer:** Ashar Abbas · Instagram [@imashar_99](https://www.instagram.com/imashar_99/)
