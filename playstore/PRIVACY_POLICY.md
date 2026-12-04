# DriveGuard — Privacy Policy

**Effective date:** 3 December 2026
**App:** DriveGuard (`com.driveguard.app`)
**Developer contact:** [your contact email here]

DriveGuard is an offline driver-assistance app that watches for sustained eye
closure through the phone's front camera and raises alerts. This policy
describes exactly what the app does with data. It is written to match the
implementation — there are no hidden data flows.

## Summary

- No account, no sign-up, no ads, no analytics, no tracking.
- Camera frames are processed in memory and are **never saved, uploaded or
  shared**.
- The app ships **without the INTERNET permission**, so it is technically
  incapable of transmitting data off the device.
- The only stored data is a local session history you can delete at any time.

## Camera and images

DriveGuard requests the CAMERA permission and uses the front camera **only
while a monitoring session is active**, which you start and stop. Each frame is
analysed in real time on the device to estimate eye state. Frames exist only in
memory for the duration of processing. They are never written to storage, never
included in session records, and never transmitted. When monitoring stops, the
camera is released.

## On-device processing

Face detection and eye-state estimation use Google ML Kit's face model, which
is bundled inside the app. All computation happens on your device, including in
airplane mode. The release build removes the network permissions that an ML Kit
transitive dependency declares; the shipped app requests no INTERNET or
network-state permission and contains no cloud inference.

## Data the app stores on your device

| Data | Purpose | Where |
|---|---|---|
| Session start time and duration | Session history and summary | Local Room database |
| Number of alerts and monitoring interruptions | Session history and summary | Local Room database |
| Average per-frame analysis time | Performance summary | Local Room database |
| Sensitivity, sound/vibration, appearance, onboarding state | Remember your settings | Local DataStore |

Nothing else is stored. There is no location data, no contacts, no microphone
access, no photos or files, and no advertising identifier.

## Data sharing

None. The app has no third-party analytics, advertising, crash-reporting or
social SDKs, and no server of its own. Because it has no network permission, it
cannot send data to the developer or anyone else.

## Retention and deletion

Session records stay on your device until you delete them:

- delete a single session from **History**, or
- clear everything from **Settings → Clear session history** (a confirmation is
  required), or
- uninstall the app, which removes all local data.

Settings are removed when you clear the app's storage or uninstall it. Cloud
backup and device-to-device transfer are disabled for this app
(`allowBackup=false` plus explicit data-extraction rules), so the local data is
not copied off the device by the operating system.

## Permissions

| Permission | Why | When |
|---|---|---|
| `CAMERA` | Real-time eye-state monitoring | Requested at runtime, used only during a session |
| `VIBRATE` | Drowsiness alert vibration | During alerts |
| `POST_NOTIFICATIONS` (Android 13+) | The persistent "monitoring active" notice required for the foreground service | Requested at runtime |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CAMERA` | Keep camera monitoring alive while the app is backgrounded mid-session | While monitoring |
| `WAKE_LOCK` | Keep a monitoring session consistent while driving | While monitoring |

The app never requests location, contacts, microphone, storage, SMS, phone or
network permissions.

## Children

DriveGuard is a driving-assistance utility intended for licensed drivers. It is
not directed at children, has no child-directed content, and does not knowingly
collect data from anyone, including children.

## Safety disclaimer

DriveGuard is an assistance tool, not a safety system or medical device. It can
miss events or raise false alerts. It does not replace adequate rest or
responsible driving.

## Changes to this policy

If a future version adds network capability or any new data handling, this
policy and the Play Store Data safety section will be updated before that
version is released, and the effective date above will change.

## Contact

Questions about this policy or the app's data handling:
**[your contact email here]**

---

### Hosting this policy

Play Console requires a public HTTPS URL. `privacy-policy.html` in this folder
is the same text, styled and ready to publish (no external assets). Two easy
options:

- **GitHub Pages:** put `privacy-policy.html` in a public repository's `docs/`
  folder, enable Pages, and use
  `https://<user>.github.io/<repo>/privacy-policy.html`.
- **Any static host:** upload the single HTML file.

Replace `[your contact email here]` in both files before publishing.
