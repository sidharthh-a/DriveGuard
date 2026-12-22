# DriveGuard — Real-Time Driver Drowsiness Detection

DriveGuard is an Android driver-assistance application that watches the driver's
eyes through the front camera and raises escalating alerts when it detects
sustained eye closure — a widely used proxy for drowsiness. All processing is
performed **entirely on-device**: the app has no network permission, no
accounts, no analytics and no ads.

> **Safety disclaimer.** DriveGuard is an assistance tool, not a safety system.
> It does not replace responsible driving, adequate rest, or professional
> driver-monitoring systems. It can miss events or raise false alerts. No
> accuracy claim is made for the eye-state signal.

Website: the static site in [`website/`](website/) is deployed to GitHub Pages at
https://sidharthh-a.github.io/DriveGuard/ and offers the APK download, version,
SHA-256 checksum, install steps, privacy summary and safety disclaimer.

---

## Features

- **Real-time eye-state monitoring** — ML Kit's per-eye openness probability
  drives the eye state at camera rate (a single, calibrated signal — no second
  classifier in the frame path), with the temporal decision engine enforcing a
  2-second continuous-closure rule before alerting (1.5–3 s selectable).
- **Escalating alerts** — Level 1 *"Stay Alert"* → Level 2 *"Drowsiness
  Detected"* → Level 3 *"Please stop and rest"*, with visual, audible (alarm
  stream + audio focus) and vibratory output, cooldown and hysteresis.
- **Face-aware pipeline** — ML Kit face detection gates the eye-state signal;
  analyzer-level tracking bridges brief detection gaps, a 2 s grace window
  freezes evidence across short occlusions, and the UI distinguishes
  *Eyes open* or *Eyes closed*, *Face temporarily lost*, *Face not detected*
  or *Move phone closer*.
- **Picture-in-picture** — Back or Home while monitoring shrinks the session
  into a floating mini window (9:16, status + timer, stop remote action);
  detection keeps running and tapping the window returns to full screen.
- **Session records** — duration, alert count, monitoring interruptions and
  measured average inference latency, stored locally (Room), viewable and
  deletable.
- **Polished UX** — onboarding, pre-drive checklist, glanceable driving screen,
  session summary, history, settings (sensitivity / alerts / appearance),
  privacy page; a dark-first theme with a light option in bundled Inter;
  TalkBack labels throughout.

## Design system

- **Palette** — dark is the default: canvas `#0F141B`, surface `#171E27`,
  raised `#1F2833`, hairline border `#2C3744`, text `#E6EDF3`, muted text
  `#9AA8B7`. One soft-teal accent (`#7FB7BE`) is used for actions and links;
  soft mint `#8FCB9B`, gold `#E8C47C` and coral `#E88388` are reserved for
  state (monitoring / caution / alert) so colour always means something. Light
  mode is a selectable option. Theme tokens live in `ui/theme/Color.kt` and
  adapt per mode via the `ColorScheme.success` / `successContainer` /
  `attentionContainer` extensions rather than reading the system setting, so
  the in-app appearance override is exact.
- **Alerts stay loud** — calm styling never weakens alerts. The driving
  overlay switches to a bold, high-contrast alert surface with the current
  level's message (`AlertEngine.AlertLevel`); Level 3 is the largest and
  strongest, with a thicker border and a solid alert container in both the
  full-screen and picture-in-picture layouts.
- **Type** — Inter (Regular / Medium / SemiBold / Bold) is bundled in
  `res/font`, so rendering is identical offline and on devices without
  Play Services. No downloadable fonts, no network.
- **Surfaces** — one card style (surface, 1dp border, 18dp radius, no shadow),
  one button geometry, one 60dp page header with a visible back control, and
  softened spacing throughout.
- **Dark and light** — dark is the default (`AppearanceMode.DARK`); System and
  Light remain options. Status-bar and navigation-bar icon appearance follows
  the selected mode, and the splash screen has light and night variants.
- **Icon** — a clean shield enclosing a watchful eye in soft teal `#7FB7BE`.
  Adaptive icon, themed monochrome variant, light/night splash marks, in-app
  mark, status icon and the website favicon all share the same geometry.

## Architecture

```
┌──────────────────────────── Android app (single module) ────────────────────────────┐
│                                                                                     │
│  ui/            Compose screens + ViewModels (StateFlow, Navigation)                │
│    │  Home · Onboarding · PreCheck · Driving · Summary · History · Settings ·       │
│    │  About · Privacy        MonitoringViewModel = session orchestrator             │
│    ▼                                                                                │
│  camera/        CameraX ImageAnalysis (KEEP_ONLY_LATEST, single-thread executor)    │
│    │            DrowsinessFrameAnalyzer (ML Kit face + openness → verdict)          │
│    ▼                                                                                │
│  ml/            EyeStateClassifier.combineEyes (agreement-aware)                    │
│    ▼                                                                                │
│  detection/     DrowsinessDetector (temporal state machine) · DrowsinessConfig      │
│    ▼            Sensitivity presets                                                 │
│  alerts/        AlertEngine (escalation) → AlertPlayer (SoundPlayer + Vibrator)     │
│    ▼                                                                                │
│  service/       MonitoringService — camera-type foreground service + notification   │
│    ▼                                                                                │
│  data/          Room (sessions) · DataStore (settings) · SessionRecorder (metrics)  │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

Frame path per analysis frame:

```
CameraX (front camera, YUV_420_888)
  → ML Kit face detection (bundled, fast mode)
  → ML Kit eye openness → P(closed) = 1 − openness, per eye
     (an eye ML Kit cannot score counts as open — no fallback classifier)
  → agreement-aware combination → DrowsinessDetector (temporal rules)
  → AlertEngine → UI/alerts
```

## Technology stack

| Layer | Choice |
|---|---|
| Language | Kotlin 2.2, Coroutines, StateFlow |
| UI | Jetpack Compose + Material 3, bundled Inter, Navigation-Compose, splash screen |
| Camera | CameraX 1.6 (Preview + ImageAnalysis, `STRATEGY_KEEP_ONLY_LATEST`) |
| Face detection & eye state | ML Kit Face Detection 16.1 (bundled — fully offline) |
| Persistence | Room 2.8 (session history), DataStore Preferences (settings) |
| Min / target SDK | 26 / 36 (compiled against 37 per navigation dependency) |

## Drowsiness algorithm

`DrowsinessDetector` is a pure, deterministic state machine (clock injected):

- **Eye signal** — ML Kit's per-eye openness probability is converted to
  `P(closed) = 1 − openness`. This is the signal the validated reference
  prototype used, and the reason its alerts were stable: the probability comes
  from the same face model that found the face, so it stays calibrated in dim
  light, at an angle and with glasses. There is no fallback classifier behind
  it: an eye ML Kit reports no openness for counts as open, exactly as in the
  reference, so an unusable reading can never manufacture closure.
- **Eye combination** — the per-eye probabilities are combined so that one
  unusable reading (hair, a hand, one lid caught half-down) cannot read as a
  microsleep: if the two eyes disagree by more than 0.35 the average is used,
  which lands in the hysteresis band. The worse eye speaks for the frame only
  when both eyes agree.
- **Closed** frame: `P ≥ confidenceThreshold` (default 0.60, i.e. average eye
  openness below 0.40 — the reference cutoff; 0.50 / 0.60 / 0.70 for the HIGH /
  MEDIUM / LOW presets). A real closure sits well above 0.60; the previous 0.85
  demanded openness below 0.15, which dim light and glasses routinely fail, so
  closed eyes went undetected while partial lids still alarmed.
- **Open** frame: `P ≤ openThreshold` (0.40, i.e. average openness at least
  0.60) — the band between is *uncertain* hysteresis: it is not closure and it
  breaks an accumulated run, so hovering or squinting can never accumulate
  toward an alert.
- **Alert** fires after `closedDurationMs` (default 2 000 ms) of continuously
  closed eyes — never from a single frame. Reduced from the classic 3-second
  rule: 2 s keeps a ≥4× margin over the longest voluntary blink (~0.5 s)
  while halving alert latency; closures of ~1–2 s are treated as microsleeps
  in the PERCLOS-lineage drowsiness literature.
- **Release hysteresis** — drowsiness/alert clears only once no confidently
  closed frame has been seen for `releaseDurationMs` (700 ms, time-based, not
  frames), so blinking while drowsy never clears the state, while squinting or
  looking around does release it (a permanently latched alert would also block
  every later alert).
- **Face-loss grace** — a missing face *freezes* all evidence for
  `faceLostGraceMs` (2 s) instead of resetting it; only after 5 s of sustained
  loss is the driver considered gone (and any active alert silenced).
- **Cooldown** of 8 s between alert firings; `AlertEngine` escalates the level
  across episodes and resets after 5 clean minutes.
- **No face** never contributes to drowsiness; sustained loss resets evidence.
- *Uncertain* frames neither accumulate nor extend evidence.

## Alert system

`AlertEngine` maps episodes to `AlertLevel` 1→3 with cooldown suppression.
`AlertPlayer` renders each event: escalating vibration waveforms on the alarm
channel, and an alarm-tone playback (`RingtoneManager.TYPE_ALARM`, optional)
requested with a proper `AudioFocusRequest` (USAGE_ALARM). Both repeat for as
long as the alert stays latched, are silenced the moment the eyes are seen
open, and are re-armed if the eyes close again inside the same episode. Documented
limitation: in silent/DND mode the platform may mute the alarm stream —
vibration still runs; the app never bypasses DND.

## Privacy architecture

- The merged release manifest contains **no INTERNET or ACCESS_NETWORK_STATE
  permission** — camera data cannot leave the device even accidentally. ML Kit
  pulls `INTERNET`/`ACCESS_NETWORK_STATE` in through
  `com.google.android.datatransport:transport-backend-cct`; both are stripped
  with `tools:node="remove"` because the face model is bundled and nothing in
  the app requests the network. No cloud inference, no uploads, no analytics,
  no ads, no login, and no in-app update checks.
- Removing those permissions is safe for face detection: the bundled models
  (`assets/models_bundled/blazeface.tfl`, `fssd_*`, `contours.tfl`) are inside
  the APK, so nothing is downloaded at runtime. The only shipped code that
  touches `ConnectivityManager` is DataTransport telemetry
  (`CctTransportBackend.decorate`), which runs inside
  `SafeLoggingExecutor` — a missing permission is caught and logged, the
  telemetry event is dropped, and detection is unaffected. Same configuration
  observed working on a device in
  [googlesamples/mlkit#1076](https://github.com/googlesamples/mlkit/issues/1076).
- Camera frames exist only in process memory; nothing is written to disk.
- Stored data is limited to session metrics; users can delete individual
  sessions or clear all history. See the in-app Privacy page and the website
  privacy section.

## Performance methodology

- Face detection and the per-eye openness signal come from one bundled ML Kit
  pipeline on a dedicated single-thread analyzer executor — never the main
  thread. There is no second model to load or run per frame.
- `STRATEGY_KEEP_ONLY_LATEST` backpressure: under load, stale frames are
  dropped; no queue growth.
- Allocation-free steady state: the only per-frame allocation is the NV21
  array required by ML Kit.
- Per-frame analysis latency is recorded per session (`analysisMs`); no FPS
  claim is made — figures vary with device, lighting and face size.

## Testing

| Suite | Location | Count | Result |
|---|---|---|---|
| Unit (JVM) | `app/src/test` | 65 | ✅ all pass |
| Instrumented (device) | `app/src/androidTest` | 11 | ✅ all pass on emulator |

Coverage includes: temporal thresholds, hysteresis boundaries, alert fire
timing, cooldown, recovery, face-loss semantics, reset; alert escalation and
suppression; sensitivity presets; agreement-aware eye combination; formatting;
end-to-end synthetic frame flows (sustained closure →
alert emission, intermittent closure → no alert, no-face → no alert, recovery
flow) and launch/recreation smoke tests. `MonitoringViewModelLifecycleTest`
(Robolectric) pins two session-lifecycle regressions, and
`ScreenshotCaptureTest` renders every screen headlessly (Robolectric native
graphics) — a rendering smoke test and the source of the website screenshots:
the alert player is recreated for every session after `stop()` releases it, and
a finished session is still persisted when the ViewModel is cleared immediately
after `stop()`.

## Build instructions

```bash
# requirements: JDK 17+, Android SDK (compileSdk 37 / android-37.0),
# platform 36 emulator for instrumented tests
./gradlew :app:assembleDebug            # debug APK
./gradlew :app:testDebugUnitTest        # JVM unit tests (also writes screenshots)
./gradlew :app:lintDebug                # Android Lint (0 errors)
./gradlew :app:assembleRelease          # release APK (signed when DG_* vars are set)
./gradlew :app:connectedDebugAndroidTest  # instrumented tests (device/emulator required)
```

Regenerate screenshots:

```bash
./gradlew :app:testDebugUnitTest --tests '*ScreenshotCaptureTest'
# outputs in app/build/screenshots/; copy the eight chosen shots to website/screenshots/:
#   03-home-dark.png   → home-dark.png
#   01-onboarding.png  → onboarding.png
#   04-precheck.png    → precheck.png
#   05-driving.png     → driving.png
#   06-driving-alert.png → driving-alert.png
#   07-summary.png     → summary.png
#   08-history.png     → history.png
#   10-settings-dark.png → settings-dark.png
```

Regenerate website icons/favicons (requires Pillow):

```bash
python3 tools/generate_brand_assets.py
```

## Release & signing instructions

Signing credentials are read **only** from environment variables (local) or
GitHub Secrets (CI) and are never committed:

| Variable | Meaning |
|---|---|
| `DG_STORE_FILE` | path to the keystore file |
| `DG_STORE_PASSWORD` | keystore password |
| `DG_KEY_ALIAS` | key alias |
| `DG_KEY_PASSWORD` | key password |

```bash
./scripts/create-release-keystore.sh      # generates a 4096-bit key, prints the vars + secrets
export DG_STORE_FILE="$HOME/keys/driveguard-release.jks"
export DG_STORE_PASSWORD=…  export DG_KEY_ALIAS=…  export DG_KEY_PASSWORD=…
./gradlew :app:assembleRelease            # → app/build/outputs/apk/release/app-release.apk
$ANDROID_HOME/build-tools/37.0.0/apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
```

Without a complete set of these variables the local release build produces an
unsigned artifact; a partial set logs exactly which variable is missing instead
of failing inside AGP.

### Releasing via GitHub Actions

Push a version tag (for example `v1.0.0`). `.github/workflows/release.yml`
then:

1. **Fails immediately if any signing secret is missing.**
2. Decodes the keystore, runs unit tests and lint.
3. Builds a **signed** release APK with `DG_*` environment variables.
4. Verifies the signature with `apksigner` (rejects the debug key), pins the
   APK signer certificate SHA-256 fingerprint, and runs
   `scripts/check-release-permissions.sh` against the APK — the no-network gate
   still applies; the app never adds `INTERNET` or update checks.
5. Checks that the pushed tag matches `versionName` in `app/build.gradle.kts`
   and that `versionCode` is greater than the highest existing `v*` tag.
6. Renames the APK to `DriveGuard.apk`, computes `DriveGuard.apk.sha256`, and
   attaches both to a GitHub Release.

Add these **repository secrets** (Settings → Secrets and variables → Actions):

| Secret | Value |
|---|---|
| `DG_KEYSTORE_BASE64` | base64 of the keystore file: `base64 -w0 driveguard-release.jks` (macOS: `base64 -i driveguard-release.jks \| tr -d '\n'`) |
| `DG_STORE_PASSWORD` | keystore password |
| `DG_KEY_ALIAS` | key alias (default `driveguard-release`) |
| `DG_KEY_PASSWORD` | key password |

Keep the keystore file and passwords backed up. Losing the key means new
releases cannot update an existing install. Never commit the keystore:
`.gitignore` excludes `*.jks`, `*.keystore` and `keystore.properties`.

### R8 / shrinking notes

`proguard-rules.pro` disables renaming of ML Kit's internals (its Dagger graph
resolves reflectively at startup; renaming breaks `MlKitInitProvider`).

## CI and website

- `.github/workflows/android.yml` runs unit tests, lint, the unsigned release
  build and the release gate on every push to `main` and pull request.
- `.github/workflows/release.yml` builds and publishes the signed APK on
  version tags.
- `.github/workflows/pages.yml` deploys `website/` to GitHub Pages on pushes to
  `main` that touch the site, on manual dispatch, and when a release is
  published. At deploy time it fills in the app version from
  `app/build.gradle.kts` and the SHA-256 of the latest release's
  `DriveGuard.apk.sha256` asset. Enable Pages in the repository settings with
  **Source: GitHub Actions**.

The release gate (`scripts/check-release-permissions.sh`) reads the merged
release manifest and the built release APK, plus the release AAB when one is
present. It fails if `INTERNET` or `ACCESS_NETWORK_STATE` reappears in any of
them, and checks that every 64-bit native library in the APK (and any AAB) has
`PT_LOAD` segments aligned to at least 16384 bytes (16 KB pages). 32-bit
libraries are printed for review but not failed. CI builds only the APK; the
AAB is no longer built because nothing publishes it.

Release artifacts ship `arm64-v8a` and `armeabi-v7a` only; debug builds keep
every ABI so x86_64 emulators still install.

## Remaining owner actions

- generate and back up the production release keystore
  (`scripts/create-release-keystore.sh`) and add the four secrets above;
- install the signed APK on a real phone for a camera/alert/PiP pass — the
  instrumented suite needs a device, which this environment does not have.

## Limitations

- No accuracy/sensitivity/specificity is claimed or implied; validate behaviour
  in your own conditions.
- Performance depends on lighting, camera angle, glasses/sunglasses and face
  visibility; small or off-center faces degrade to "move closer" guidance.
- Alert sound may be suppressed by silent mode / DND (vibration unaffected).
- The app monitors eye closure only; it does not detect microsleeps with open
  eyes, distraction, or impairment.
- Not a medical device; not certified as automotive safety equipment.

## Screenshots

Every screen is rendered from the shipped Compose UI at 1080×1920 by
`ScreenshotCaptureTest` (Robolectric native graphics, no emulator). The driving
screen's camera area is a neutral gradient — a headless render has no camera and
no simulated face is drawn. The website set is in `website/screenshots/`; the
full set is in `tools/`.

| Home (dark) | Home (light) | Onboarding |
|---|---|---|
| ![Home dark](tools/03-home-dark.png) | ![Home light](tools/02-home.png) | ![Onboarding](tools/01-onboarding.png) |

| Pre-check | Driving (live) | Driving (alert) |
|---|---|---|
| ![Pre-check](tools/04-precheck.png) | ![Driving](tools/05-driving.png) | ![Driving alert](tools/06-driving-alert.png) |

| Summary | History | Settings (dark) |
|---|---|---|
| ![Summary](tools/07-summary.png) | ![History](tools/08-history.png) | ![Settings dark](tools/10-settings-dark.png) |

## License

Project source is provided for portfolio/educational use; see
[`LICENSE`](LICENSE).

## Licenses

- Inter typeface: SIL Open Font License 1.1 — full text shipped in
  `app/src/main/res/raw/inter_ofl.txt` and `tools/fonts/OFL.txt`.
