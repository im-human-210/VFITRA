# Google Play Data Safety answers — VFITRA 1.0.0

Use this sheet when completing **Policy → App content → Data safety** in Google Play Console. Google changes its forms from time to time. Confirm the wording in Play Console and keep these answers aligned with the app's real permissions and behavior.

Google Play defines **collection** as transmitting data off the device. VFITRA stores user-entered data only in the app's private local storage and has no `INTERNET` permission, so it does not collect or share data.

## Overview

| Question | Answer |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | Not applicable — no data leaves the device |
| Do you provide a way for users to request that their data is deleted? | Not applicable for server data; users can delete all local data in **Settings → Offline Storage → Erase all data** or by uninstalling the app |
| Has your app been independently validated against a global security standard? | **No** |
| Does your app contain ads? | **No** |
| Does your app allow users to create accounts? | **No** |

When Play asks "What data types does your app collect?", select **None** if the form allows it. If you prefer to list categories explicitly, mark every category **Not collected** and **Not shared**.

## Data types checklist

| Data type | Collected? | Shared? | Why |
|---|---|---|---|
| Approximate location | No | No | Not requested or used |
| Precise location | No | No | Not requested or used |
| Name | No | No | Not requested |
| Email address | No | No | No account or login |
| User IDs | No | No | No account or identifier |
| Address | No | No | Not requested |
| Phone number | No | No | Not requested |
| Race and ethnicity | No | No | Not requested |
| Political or religious beliefs | No | No | Not requested |
| Sexual orientation | No | No | Not requested |
| Other personal info | No | No | Gender, age, height and weight are entered for local plan personalization and never leave the device |
| Financial info | No | No | No payments or purchases |
| Health and fitness | No | No | Limitations, goals, workouts, water, meals and optional measurements stay on the device and are not transmitted |
| Messages | No | No | No messaging feature |
| Emails | No | No | No email feature |
| SMS or MMS | No | No | No messaging feature |
| Other in-app messages | No | No | No messaging feature |
| Photos or videos | No | No | App does not request media access |
| Voice or sound recordings | No | No | Text-to-Speech output only; no microphone access or recording |
| Music files | No | No | No music library access |
| Other audio files | No | No | No audio file access |
| Files and docs | No | No | No file access |
| Calendar | No | No | No calendar access |
| Contacts | No | No | No contacts access |
| App interactions | No | No | No analytics or event logging |
| In-app search history | No | No | Exercise search is local only and not logged |
| Installed apps | No | No | Not requested |
| Other user-generated content | No | No | No content is uploaded |
| Other actions | No | No | No analytics or tracking |
| Web browsing history | No | No | No browser feature |
| App info and performance (crash logs, diagnostics) | No | No | No crash or diagnostics SDK |
| Device or other IDs | No | No | No advertising ID or device identifier is accessed |

## Permissions statement

| Permission | Source | Purpose |
|---|---|---|
| `POST_NOTIFICATIONS` | App manifest | Optional local reminders on Android 13+ |
| `VIBRATE` | App manifest | Optional workout vibration cue |
| `RECEIVE_BOOT_COMPLETED` | App manifest | Restore reminder scheduling after reboot or app update |
| `ACCESS_NETWORK_STATE` | AndroidX WorkManager manifest merge | Lets WorkManager evaluate scheduling constraints; the app has no internet permission and sends no data |
| `WAKE_LOCK` | AndroidX WorkManager manifest merge | Lets WorkManager finish scheduled background reminder checks |
| `FOREGROUND_SERVICE` | AndroidX WorkManager manifest merge | Declared by the library; VFITRA does not run a foreground service |
| `com.asharabbas.vfitra.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | AndroidX library manifest merge | App-private signature permission for internal broadcast receivers |
| `INTERNET` | **Not present** | The app has no network code, servers, ads, analytics or remote sync |

## Store listing declarations

- **Ads:** No ads.
- **In-app purchases / subscriptions:** None.
- **Account creation / login:** None.
- **Families / target audience:** Recommended target audience is 13+. If you target under 13, review the Families policy requirements and update this sheet.
- **Health apps:** General fitness and wellness guidance only. No diagnosis, treatment, cure, prevention or calorie-deficit claims. Disclaimers are shown during onboarding, in About and in the store listing.
- **Data deletion:** Available in app via **Settings → Offline Storage → Erase all data**; uninstalling the app also removes local data. Android backup is disabled (`android:allowBackup="false"`).

## Review trigger

Review this sheet whenever a release adds a permission, SDK, network feature, account, purchase, ad, analytics or data export. Any of those changes requires a privacy policy update and a new Data safety form.
