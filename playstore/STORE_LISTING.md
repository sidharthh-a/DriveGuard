# Play Store listing drafts

## App title (30 chars max)

```
DriveGuard: Drowsiness Alert
```

## Short description (80 chars max)

```
On-device alerts for signs of driver drowsiness. Private, offline, no account.
```

## Full description

```
DriveGuard helps you stay alert on the road. Using your phone's front camera
and on-device machine learning, it watches for sustained eye closure — one of
the most common visible signs of drowsiness — and alerts you before it grows
into a microsleep.

HOW IT WORKS
• Mount your phone, start monitoring, and keep your face in view.
• DriveGuard analyses eye state in real time, entirely on your phone.
• If your eyes stay closed for about two seconds (adjustable to 1.5–3 s), you
  get an escalating alert: a bright warning, an alarm tone and vibration.
• Alerts repeat only as needed — never spam — and escalate from "Stay Alert"
  to "Please stop and rest".

PRIVATE BY DESIGN
• Camera frames are processed in memory and never saved, uploaded or shared.
• The app has no internet permission — it cannot send your data anywhere.
• No account, no ads, no analytics, no tracking.

CLEAR FEEDBACK
• "Monitoring" while your eyes are open.
• "Face not detected" guidance if the camera loses sight of you — it is never
  treated as drowsiness.
• Session history: duration, alerts and interruptions, stored only on your
  device and deletable at any time.

ADJUSTABLE
• Sensitivity: how quickly the app reacts.
• Sound and vibration toggles.
• Light / dark / system theme.

IMPORTANT
DriveGuard is an assistance tool, not a safety system. It does not replace
responsible driving, adequate rest or professional driver-monitoring systems.
If you feel tired, stop and rest. Results depend on lighting, camera position
and glasses. It can miss events or raise false alerts.
```

## Feature list (for Play "key features" / graphics)

1. Real-time eye-state monitoring, fully on-device
2. Escalating visual + audio + vibration alerts
3. 3-second continuous-closure rule with anti-false-alarm hysteresis
4. Face-aware guidance ("Face not detected" is not drowsiness)
5. Session history with one-tap deletion
6. Sensitivity, sound and vibration settings
7. Dark mode and system theme support
8. No internet permission — nothing leaves your phone
9. No account, no ads, no tracking
10. TalkBack-accessible UI

## Release notes (v1.0.0)

```
Initial release.
• Real-time drowsiness alerts from front-camera eye monitoring
• On-device processing only — no internet permission
• Escalating alert levels with cooldown
• Session history and summary
• Sensitivity, alert and appearance settings
```

## Graphics (ready to upload)

| Asset | File | Spec |
|---|---|---|
| App icon | `graphics/icon-512.png` | 512×512 PNG |
| Feature graphic | `graphics/feature-graphic-1024x500.png` | 1024×500 PNG |
| Launcher preview | `graphics/adaptive-icon-preview.png` | 432×432 PNG |
| Phone screenshots | `graphics/phoneScreenshots/01…08` | 1080×1920 (9:16) |

## Screenshot set (min 2, max 8; 1080×1920, 9:16)

| # | File | Screen | Message |
|---|---|---|---|
| 1 | `01-home.png` | Home (light) | The product in one screen |
| 2 | `02-home-dark.png` | Home (dark) | Consistent dark mode |
| 3 | `03-onboarding.png` | Onboarding | Safety framing and privacy promise |
| 4 | `04-precheck.png` | Pre-drive checklist | Preparation builds correct use |
| 5 | `05-driving.png` | Driving overlay | Live monitoring state + timer |
| 6 | `06-summary.png` | Session summary | Measured, on-device metrics |
| 7 | `07-history.png` | History | Deletable local records |
| 8 | `08-settings.png` | Settings | Sensitivity, alerts, appearance |

Screens are rendered from the shipped Compose UI by
`ScreenshotCaptureTest` (1080×1920, no emulator). The driving screen's camera
area is a neutral gradient because the headless renderer has no camera; re-shoot
on a device if you want a real camera frame in the store listing. The full
capture set — including the alert state and dark settings — is in `tools/`.
