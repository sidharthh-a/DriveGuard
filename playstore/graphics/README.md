# Play Store graphics

| File | Size | Use |
|---|---|---|
| `icon-512.png` | 512×512 | Play Console → Store listing → App icon |
| `feature-graphic-1024x500.png` | 1024×500 | Play Console → Store listing → Feature graphic |
| `adaptive-icon-preview.png` | 432×432 | Preview of the launcher icon inside the round mask |
| `phoneScreenshots/01…08-*.png` | 1080×1920 (9:16) | Play Console → Phone screenshots (min 2, max 8) |

Screenshots show the real Compose UI (rendered by `ScreenshotCaptureTest`);
`05-driving.png` uses a neutral gradient where the camera preview would be.

Regenerate:

```bash
python3 tools/generate_brand_assets.py          # icon, feature graphic, preview
./gradlew :app:testDebugUnitTest --tests '*ScreenshotCaptureTest'
```

Icon geometry lives in `app/src/main/res/drawable/ic_launcher_foreground.xml`;
the script draws the same shield-eye paths so the store icon, adaptive icon and
splash mark stay identical.
