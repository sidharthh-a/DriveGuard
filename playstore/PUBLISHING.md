# Publishing DriveGuard to Google Play

Everything in this folder is ready to upload except the two items marked
**Owner action** (a contact email and the production keystore). The build was
verified end-to-end with a locally generated upload key: signed release APK,
signed AAB, permission gate and 16 KB alignment gate all pass.

```
playstore/
├── PUBLISHING.md              ← this file
├── STORE_LISTING.md           ← title, descriptions, release notes
├── DATA_SAFETY.md             ← Data safety form answers
├── PRIVACY_POLICY.md          ← policy source (Markdown)
├── privacy-policy.html        ← the same policy, ready to host
└── graphics/
    ├── icon-512.png                    (512×512, Play app icon)
    ├── feature-graphic-1024x500.png    (1024×500, Play feature graphic)
    ├── adaptive-icon-preview.png       (round launcher preview)
    └── phoneScreenshots/               (1080×1920, 8 screenshots, 9:16)
```

## 1. Generate the upload keystore (once)

```bash
./scripts/create-upload-keystore.sh          # writes ~/keys/driveguard-upload.jks
```

The script generates a 4096-bit RSA key, prints the four `DG_*` variables, and
refuses to overwrite an existing keystore. Back the file and password up: with
Play App Signing enabled, this is your **upload key**; Google holds the app
signing key.

Never commit the keystore or its passwords. `.gitignore` already excludes
`*.jks`, `*.keystore` and `keystore.properties`.

## 2. Build the signed bundle

```bash
export DG_STORE_FILE="$HOME/keys/driveguard-upload.jks"
export DG_STORE_PASSWORD='…'
export DG_KEY_ALIAS='driveguard-upload'
export DG_KEY_PASSWORD='…'

./gradlew :app:clean :app:bundleRelease
./gradlew :app:assembleRelease          # optional: signed APK for sideloading
```

Artifacts:

| File | Purpose |
|---|---|
| `app/build/outputs/bundle/release/app-release.aab` | **Upload this to Play** |
| `app/build/outputs/apk/release/app-release.apk` | Signed APK for manual testing |

Verify before uploading:

```bash
keytool -printcert -jarfile app/build/outputs/bundle/release/app-release.aab
$ANDROID_HOME/build-tools/37.0.0/apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
./scripts/check-release-permissions.sh
```

The certificate owner must be your organisation, **not** `CN=Android Debug`.
The release gate checks that the uploaded AAB still requests no network
permission and that every 64-bit native library is 16 KB-page aligned.

## 3. Play Console setup

1. **Create app** → name `DriveGuard`, default language English (US), app,
   free.
2. **App content**
   - Privacy policy: the hosted `privacy-policy.html` URL.
   - Data safety: copy the answers from `DATA_SAFETY.md` (collects nothing;
     camera processed ephemerally on-device).
   - Ads: no ads. App access: all functionality available without an account.
   - Content rating: complete the questionnaire (utility/driver assistance, no
     user-generated content, no ads).
   - Target audience: 18+ recommended (driving context, no child appeal).
   - Permissions declaration: `CAMERA` is not a restricted permission; no
     declaration form needed. Foreground-service camera use is described in
     the listing and the in-app privacy page.
   - Government apps / financial features / health: none.
3. **Store listing** (`STORE_LISTING.md`)
   - Short and full description.
   - App icon: `graphics/icon-512.png`.
   - Feature graphic: `graphics/feature-graphic-1024x500.png`.
   - Phone screenshots: all eight in `graphics/phoneScreenshots/`.
4. **Release**
   - Play App Signing: accept (recommended).
   - Create release → upload `app-release.aab` → release notes from
     `STORE_LISTING.md`.
   - Review and roll out to internal testing first, then production.

## 4. Before the first production rollout

- [ ] **Owner action:** replace `[your contact email here]` in
      `PRIVACY_POLICY.md` and `privacy-policy.html`, then host the policy on a
      public HTTPS URL (GitHub Pages, Notion, your site) and paste that URL in
      Play Console.
- [ ] **Owner action:** build with your production upload keystore (step 1) and
      keep it backed up.
- [ ] Install the signed APK on a real phone and confirm: camera permission
      prompt, monitoring starts, PiP on Home/Back, alerts, session saved,
      light/dark switching follows Settings → Appearance.
- [ ] Re-run `./gradlew :app:testDebugUnitTest :app:lintDebug`.
- [ ] Optional: re-shoot screenshots on a device with a real camera preview
      (`tools/` shows the headless renders used here).

## 5. How the screenshots were produced

`app/src/test/.../ScreenshotCaptureTest.kt` renders the real Compose screens
with Robolectric native graphics at 1080×1920 (`w360dp-h640dp-xxhdpi`), writes
them to `app/build/screenshots`, and fails if any screen cannot compose. The
driving screen's camera area is replaced by a neutral gradient because a
headless render has no camera; no simulated face or scene is drawn. Re-generate:

```bash
./gradlew :app:testDebugUnitTest --tests '*ScreenshotCaptureTest'
cp app/build/screenshots/02-home.png playstore/graphics/phoneScreenshots/01-home.png
# …see the mapping in STORE_LISTING.md
```

Brand graphics (`icon-512.png`, `feature-graphic-1024x500.png`,
`adaptive-icon-preview.png`) are generated from the same shield-eye geometry as
the vector launcher icon:

```bash
python3 tools/generate_brand_assets.py     # requires Pillow + tools/fonts
```
