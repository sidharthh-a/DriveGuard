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
  *Face detected / Temporarily lost / Not detected*.
- **Picture-in-picture** — Back or Home while monitoring shrinks the session
  into a floating mini window (9:16, status + timer, stop remote action);
  detection keeps running and tapping the window returns to full screen.
- **Session records** — duration, alert count, monitoring interruptions and
  measured average inference latency, stored locally (Room), viewable and
  deletable.
- **Polished UX** — onboarding, pre-drive checklist, glanceable driving screen,
  session summary, history, settings (sensitivity / alerts / appearance),
  privacy page; a GitHub-inspired light and dark theme in bundled Inter;
  TalkBack labels throughout.

## Design system

The interface was rebuilt around a quiet, GitHub-style visual language:

- **Palette** — neutral canvases (`#FFFFFF` / `#0D1117`), one hairline border,
  a single blue accent (`#0969DA` / `#1F6FEB`) for actions, and green / amber /
  red reserved for state (monitoring, caution, alert) so colour always means
  something. Theme tokens live in `ui/theme/Color.kt` and adapt per mode via
  the `ColorScheme.success` / `successContainer` / `attentionContainer`
  extensions rather than reading the system setting, so the in-app appearance
  override is exact.
- **Type** — Inter (Regular / Medium / SemiBold / Bold) is bundled in
  `res/font`, so rendering is identical offline and on devices without
  Play Services. No downloadable fonts, no network.
- **Surfaces** — one card style (surface, 1dp border, 12dp radius, no shadow),
  one button geometry, one 56dp page header with a visible back control.
- **Dark and light** — every screen uses Material 3 roles; status-bar and
  navigation-bar icon appearance follows the selected mode, and the splash
  screen has light and night variants.
- **Icon** — a shield enclosing a watchful eye (blue shield, knocked-out pupil)
  replaces the previous plain eye. Adaptive icon, themed monochrome variant,
  and the same geometry in the splash mark and Play assets.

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
  no ads, no login.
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
  sessions or clear all history. See the in-app Privacy page.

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
| Unit (JVM) | `app/src/test` | 64 | ✅ all pass |
| Instrumented (device) | `app/src/androidTest` | 11 | ✅ all pass on emulator |

Coverage includes: temporal thresholds, hysteresis boundaries, alert fire
timing, cooldown, recovery, face-loss semantics, reset; alert escalation and
suppression; sensitivity presets; agreement-aware eye combination; formatting;
end-to-end synthetic frame flows (sustained closure →
alert emission, intermittent closure → no alert, no-face → no alert, recovery
flow) and launch/recreation smoke tests. `MonitoringViewModelLifecycleTest`
(Robolectric) pins two session-lifecycle regressions, and
`ScreenshotCaptureTest` renders every screen headlessly (Robolectric native
graphics) — a rendering smoke test and the source of the store screenshots: the alert player is
recreated for every session after `stop()` releases it, and a finished session
is still persisted when the ViewModel is cleared immediately after `stop()`.

## Build instructions

```bash
# requirements: JDK 17+, Android SDK (compileSdk 37 / android-37), platform 36 emulator for tests
./gradlew :app:assembleDebug            # debug APK
./gradlew :app:testDebugUnitTest        # JVM unit tests
./gradlew :app:lintDebug                # Android Lint (0 errors)
./gradlew :app:assembleRelease :app:bundleRelease   # release APK + AAB (see signing)
./gradlew :app:connectedDebugAndroidTest  # instrumented tests (device/emulator required)
```

## Release & signing instructions

Signing credentials are read **only** from environment variables and are never
committed:

| Variable | Meaning |
|---|---|
| `DG_STORE_FILE` | path to the keystore file |
| `DG_STORE_PASSWORD` | keystore password |
| `DG_KEY_ALIAS` | key alias |
| `DG_KEY_PASSWORD` | key password |

```bash
./scripts/create-upload-keystore.sh       # generates a 4096-bit key, prints the vars
export DG_STORE_FILE="$HOME/keys/driveguard-upload.jks"
export DG_STORE_PASSWORD=…  export DG_KEY_ALIAS=…  export DG_KEY_PASSWORD=…
./gradlew :app:bundleRelease   # → app/build/outputs/bundle/release/app-release.aab
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
```

Without a complete set of these variables the release build produces unsigned
artifacts; a partial set logs exactly which variable is missing instead of
failing inside AGP.
For local smoke-testing you may point `DG_STORE_FILE` at the debug keystore
(`~/.android/debug.keystore`, password `android`, alias `androiddebugkey`) —
**never upload debug-signed builds to Play**.

### R8 / shrinking notes

`proguard-rules.pro` disables renaming of ML Kit's internals (its Dagger graph
resolves reflectively at startup; renaming breaks `MlKitInitProvider`).

## Release readiness

Gate status for the current tree (JDK 17, Android SDK 37):

| Gate | Command | Result |
|---|---|---|
| JVM unit tests | `./gradlew :app:testDebugUnitTest` | 64 tests pass (incl. 12 screen renders) |
| Android Lint (release) | `./gradlew :app:lintRelease` | 0 errors |
| R8 + resource shrinking | `./gradlew :app:assembleRelease` | succeeds |
| Release bundle | `./gradlew :app:bundleRelease` | `app/build/outputs/bundle/release/app-release.aab` |
| 16 KB page alignment | `zipalign -c -P 16 -v 4 <apk>` + `./scripts/check-release-permissions.sh` (libraries in the AAB) | pass (APK and AAB) |
| No network permission | `./scripts/check-release-permissions.sh` | pass (manifest, APK and AAB) |
| Signed bundle | `DG_*` variables + `:app:bundleRelease` | signed; certificate verified with `keytool` |

Release artifacts ship `arm64-v8a` and `armeabi-v7a` only, the ABIs every phone
uses, to keep the bundle small; debug builds keep every ABI so x86_64 emulators
still install.

`.github/workflows/android.yml` runs the unit tests, lint, the unsigned release
build and the release gate on every push and pull request. The gate
(`scripts/check-release-permissions.sh`) reads the merged release manifest, the
built release APK and the release AAB (the artifact uploaded to Play), fails if
`INTERNET` or `ACCESS_NETWORK_STATE` reappears in any of them, and prints the
permission list the APK actually ships — so a dependency bump cannot silently
break the no-network promise.

The same gate parses the ELF program headers of every native library inside the
release AAB and fails if a 64-bit library has a `PT_LOAD` segment aligned below
16384 bytes: Play builds the 16 KB-page variant from the AAB, so an unaligned
library there is just as fatal as one in the APK. 32-bit libraries are printed
for review but not failed — 32-bit devices use 4 KB pages, and 32-bit native
libraries are legitimately aligned to 0x1000.

Remaining owner actions before upload:

- generate and back up the production upload keystore
  (`scripts/create-upload-keystore.sh`) and keep the `DG_*` variables in a
  secret store — signing was verified with a locally generated key, but that
  key is not yours to upload;
- replace the contact placeholder in the privacy policy and host
  `playstore/privacy-policy.html` on a public HTTPS URL;
- install the signed APK on a real phone for a camera/alert/PiP pass — the
  instrumented suite needs a device, which this environment does not have.

## Play Store preparation

- Primary artifact: **signed AAB** (`app-release.aab`).
- Publishing walkthrough: [`playstore/PUBLISHING.md`](playstore/PUBLISHING.md).
- Store listing, data-safety answers and permission justifications:
  [`playstore/`](playstore/).
- Ready-to-upload graphics — 512×512 icon, 1024×500 feature graphic and eight
  1080×1920 phone screenshots: [`playstore/graphics/`](playstore/graphics/).
- Privacy policy source and publishable HTML:
  [`playstore/PRIVACY_POLICY.md`](playstore/PRIVACY_POLICY.md),
  [`playstore/privacy-policy.html`](playstore/privacy-policy.html).
- Launcher icon: adaptive shield-eye icon in `res/mipmap-anydpi-v26/` with a
  themed monochrome variant; matching splash mark in `ic_splash_logo.xml`
  (light and night).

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
no simulated face is drawn. The eight Play-ready shots are in
`playstore/graphics/phoneScreenshots/`; the full set, including the alert state
and dark settings, is in `tools/`.

| Home | Home (dark) | Onboarding |
|---|---|---|
| ![Home](tools/02-home.png) | ![Home dark](tools/03-home-dark.png) | ![Onboarding](tools/01-onboarding.png) |

| Pre-check | Driving (live) | Driving (alert) |
|---|---|---|
| ![Pre-check](tools/04-precheck.png) | ![Driving](tools/05-driving.png) | ![Driving alert](tools/06-driving-alert.png) |

| Summary | History | Settings |
|---|---|---|
| ![Summary](tools/07-summary.png) | ![History](tools/08-history.png) | ![Settings](tools/09-settings.png) |

## License

Project source is provided for portfolio/educational use; see
[`LICENSE`](LICENSE).

## Licenses

- Inter typeface: SIL Open Font License 1.1 — full text shipped in
  `app/src/main/res/raw/inter_ofl.txt` and `tools/fonts/OFL.txt`.
