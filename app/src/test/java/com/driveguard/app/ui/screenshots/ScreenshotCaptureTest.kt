package com.driveguard.app.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.driveguard.app.data.AppSettings
import com.driveguard.app.data.AppearanceMode
import com.driveguard.app.data.SessionSummary
import com.driveguard.app.detection.DrowsinessDetector
import com.driveguard.app.ui.screens.AboutScreen
import com.driveguard.app.ui.screens.DrivingScreen
import com.driveguard.app.ui.screens.FaceState
import com.driveguard.app.ui.screens.HistoryScreen
import com.driveguard.app.ui.screens.HomeScreen
import com.driveguard.app.ui.screens.MonitoringUiState
import com.driveguard.app.ui.screens.OnboardingScreen
import com.driveguard.app.ui.screens.PreCheckScreen
import com.driveguard.app.ui.screens.PrivacyScreen
import com.driveguard.app.ui.screens.SettingsScreen
import com.driveguard.app.ui.screens.SummaryScreen
import com.driveguard.app.ui.theme.DriveGuardTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the real Compose screens off-device and writes PNGs to
 * `app/build/screenshots`. This is both a rendering smoke test (every screen
 * must compose and lay out) and the source of the Play Store screenshots.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xxhdpi")
class ScreenshotCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val outDir: File = File("build/screenshots").apply { mkdirs() }

    private fun capture(
        name: String,
        mode: AppearanceMode = AppearanceMode.LIGHT,
        // The driving overlay normally sits on the camera preview, which a
        // headless render cannot show. A neutral gradient stands in for it so
        // the overlay is legible; no simulated face or scene is drawn.
        cameraBackdrop: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        rule.setContent {
            DriveGuardTheme(appearanceMode = mode) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            if (cameraBackdrop) {
                                Brush.verticalGradient(
                                    listOf(Color(0xFF26313D), Color(0xFF101720)),
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background,
                                        MaterialTheme.colorScheme.background,
                                    ),
                                )
                            },
                        )
                        .padding(top = 24.dp),
                ) {
                    Box(Modifier.fillMaxSize().align(Alignment.TopCenter)) { content() }
                }
            }
        }
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        val file = File(outDir, "$name.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        assertTrue("screenshot $name was not written", file.length() > 0L)
    }

    @Test
    fun onboarding() = capture("01-onboarding") {
        OnboardingScreen(onFinished = {})
    }

    @Test
    fun home() = capture("02-home") {
        HomeScreen(
            latestSession = SESSION,
            onStartDriving = {},
            onOpenHistory = {},
            onOpenSettings = {},
            onOpenAbout = {},
        )
    }

    @Test
    fun homeDark() = capture("03-home-dark", AppearanceMode.DARK) {
        HomeScreen(
            latestSession = SESSION,
            onStartDriving = {},
            onOpenHistory = {},
            onOpenSettings = {},
            onOpenAbout = {},
        )
    }

    @Test
    fun precheck() = capture("04-precheck") {
        PreCheckScreen(onStartMonitoring = {}, onCancel = {})
    }

    @Test
    fun driving() = capture("05-driving", AppearanceMode.DARK, cameraBackdrop = true) {
        DrivingScreen(
            monitoringState = MonitoringUiState(
                state = DrowsinessDetector.State.AWAKE,
                faceState = FaceState.FACE_OK,
                eyeStateLabel = "Eyes open",
                elapsedMs = 18 * 60_000L + 24_000L,
                lastAnalysisMs = 19,
            ),
            onStop = {},
        )
    }

    @Test
    fun drivingAlert() = capture("06-driving-alert", AppearanceMode.DARK, cameraBackdrop = true) {
        DrivingScreen(
            monitoringState = MonitoringUiState(
                state = DrowsinessDetector.State.DROWSY_ALERT,
                faceState = FaceState.FACE_OK,
                eyeStateLabel = "Eyes closed",
                elapsedMs = 32 * 60_000L + 10_000L,
                lastAnalysisMs = 21,
            ),
            onStop = {},
        )
    }

    @Test
    fun summary() = capture("07-summary") {
        SummaryScreen(session = SESSION, onDone = {})
    }

    @Test
    fun history() = capture("08-history") {
        HistoryScreen(
            sessions = listOf(SESSION, SESSION.copy(id = 2, startedAtMs = SESSION.startedAtMs - 86_400_000L, alertCount = 0)),
            onBack = {},
            onDelete = {},
            onClearAll = {},
        )
    }

    @Test
    fun settings() = capture("09-settings") {
        SettingsScreen(
            settings = AppSettings(onboardingCompleted = true, precheckDismissed = true),
            onBack = {},
            onSensitivityChange = {},
            onSoundChange = {},
            onVibrationChange = {},
            onAppearanceChange = {},
            onShowPrecheckChange = {},
            onClearHistory = {},
            onOpenPrivacy = {},
            onOpenAbout = {},
        )
    }

    @Test
    fun settingsDark() = capture("10-settings-dark", AppearanceMode.DARK) {
        SettingsScreen(
            settings = AppSettings(onboardingCompleted = true, precheckDismissed = true),
            onBack = {},
            onSensitivityChange = {},
            onSoundChange = {},
            onVibrationChange = {},
            onAppearanceChange = {},
            onShowPrecheckChange = {},
            onClearHistory = {},
            onOpenPrivacy = {},
            onOpenAbout = {},
        )
    }

    /** Taller viewport so the whole Settings screen (incl. appearance and data)
     *  is visible for layout review; not used as a store screenshot. */
    @Test
    @Config(sdk = [35], qualifiers = "w360dp-h880dp-xxhdpi")
    fun settingsFull() = capture("09-settings-full") {
        SettingsScreen(
            settings = AppSettings(onboardingCompleted = true, precheckDismissed = true),
            onBack = {},
            onSensitivityChange = {},
            onSoundChange = {},
            onVibrationChange = {},
            onAppearanceChange = {},
            onShowPrecheckChange = {},
            onClearHistory = {},
            onOpenPrivacy = {},
            onOpenAbout = {},
        )
    }

    @Test
    fun privacy() = capture("11-privacy") {
        PrivacyScreen(onBack = {})
    }

    @Test
    fun about() = capture("12-about") {
        AboutScreen(appVersion = "1.0.0", onBack = {})
    }

    private companion object {
        // Fixed timestamp so the generated screenshots are reproducible.
        val SESSION = SessionSummary(
            id = 1,
            startedAtMs = 1_766_000_400_000L,
            durationMs = 41 * 60_000L + 12_000L,
            alertCount = 2,
            monitoringInterruptions = 1,
            avgInferenceMs = 18.4f,
        )
    }
}
