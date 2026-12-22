package com.driveguard.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.driveguard.app.alerts.AlertLevel
import com.driveguard.app.detection.DrowsinessDetector
import com.driveguard.app.ui.theme.AttentionSubtleDark
import com.driveguard.app.ui.theme.AttentionTextDark
import com.driveguard.app.ui.theme.CanvasDark
import com.driveguard.app.ui.theme.DangerSubtleDark
import com.driveguard.app.ui.theme.DangerTextDark
import com.driveguard.app.ui.theme.InkDark
import com.driveguard.app.ui.theme.InkFaintDark
import com.driveguard.app.ui.theme.SuccessTextDark
import com.driveguard.app.util.TimeFormat

// Overlay palette: everything sits on top of the live camera, so it is the
// dark canvas with one state accent, whatever appearance the app is in. The
// values come from the theme so there is no second copy of the palette here.
private val Glass = CanvasDark.copy(alpha = 0.88f)
private val GlassSoft = CanvasDark.copy(alpha = 0.62f)
private val OnGlass = InkDark
private val OnGlassSoft = InkFaintDark

private val Calm = SuccessTextDark
private val Caution = AttentionTextDark
private val Alarm = DangerTextDark
private val AlarmContainer = DangerSubtleDark.copy(alpha = 0.94f)
private val CautionContainer = AttentionSubtleDark.copy(alpha = 0.90f)

/**
 * The active-monitoring overlay: current state, the eye reading, the timer and
 * one stop control. The camera preview is composed *behind* this by the
 * navigation route.
 *
 * Calm styling is quiet, but alerts are deliberately loud: the status pill,
 * head-line and alert card switch to a bold, high-contrast alert surface that
 * grows with the alert level (Level 3 is the strongest).
 */
@Composable
fun DrivingScreen(
    monitoringState: MonitoringUiState,
    onStop: () -> Unit,
) {
    val alerting = monitoringState.state == DrowsinessDetector.State.DROWSY_ALERT
    val level = monitoringState.alertLevel
    val accent by animateColorAsState(
        targetValue = when (monitoringState.state) {
            DrowsinessDetector.State.AWAKE -> Calm
            DrowsinessDetector.State.EYES_CLOSING -> Caution
            DrowsinessDetector.State.DROWSY_ALERT -> Alarm
            DrowsinessDetector.State.RECOVERING -> Calm
        },
        animationSpec = tween(300),
        label = "accent",
    )
    val statusText = when (monitoringState.state) {
        DrowsinessDetector.State.AWAKE -> "Monitoring"
        DrowsinessDetector.State.EYES_CLOSING -> "Stay alert"
        DrowsinessDetector.State.DROWSY_ALERT -> level.message
        DrowsinessDetector.State.RECOVERING -> "Recovering"
    }
    val attentionText = when (monitoringState.faceState) {
        FaceState.FACE_OK -> monitoringState.eyeStateLabel
        FaceState.FACE_TEMPORARILY_LOST -> "Face temporarily lost"
        FaceState.NO_FACE -> "Face not detected"
        FaceState.FACE_TOO_SMALL -> "Move phone closer"
    }

    if (monitoringState.inPipMode) {
        PipMonitoringContent(monitoringState, statusText, accent, attentionText, alerting)
        return
    }

    val statusContainer = when {
        alerting -> AlarmContainer
        monitoringState.state == DrowsinessDetector.State.EYES_CLOSING -> CautionContainer
        else -> Glass
    }
    val statusStyle = if (alerting) {
        MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
    } else {
        MaterialTheme.typography.labelLarge
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // Stacked, not side by side: both labels can be long in a narrow
            // window, and a row clipped "Face temporarily lost" mid-word.
            Column {
                Surface(
                    shape = CircleShape,
                    color = statusContainer,
                    border = if (alerting) BorderStroke(1.5.dp, Alarm) else null,
                    modifier = Modifier.semantics {
                        contentDescription = "Monitoring status: $statusText"
                    },
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(if (alerting) 9.dp else 7.dp)
                                .background(accent, CircleShape),
                        )
                        Spacer(Modifier.size(9.dp))
                        Text(
                            statusText,
                            style = statusStyle,
                            color = if (alerting) Alarm else OnGlass,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = CircleShape,
                    color = GlassSoft,
                    modifier = Modifier.semantics {
                        contentDescription = "Face status: $attentionText"
                    },
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (monitoringState.faceState == FaceState.FACE_OK) {
                                Icons.Rounded.Visibility
                            } else {
                                Icons.Rounded.WarningAmber
                            },
                            contentDescription = null,
                            tint = OnGlassSoft,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.size(7.dp))
                        Text(
                            attentionText,
                            style = MaterialTheme.typography.labelLarge,
                            color = OnGlassSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (alerting) {
                val level3 = level == AlertLevel.LEVEL_3
                Surface(
                    shape = RoundedCornerShape(if (level3) 22.dp else 18.dp),
                    color = AlarmContainer,
                    border = BorderStroke(if (level3) 2.5.dp else 2.dp, Alarm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(if (level3) 24.dp else 20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = Alarm,
                                modifier = Modifier.size(if (level3) 30.dp else 26.dp),
                            )
                            Spacer(Modifier.size(10.dp))
                            Text(
                                level.message,
                                style = if (level3) {
                                    MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold)
                                } else {
                                    MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                },
                                color = Alarm,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Eyes have been closed for too long.",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = OnGlass,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Open your eyes to silence the alarm. If this keeps " +
                                "happening, pull over and rest.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnGlassSoft,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        TimeFormat.duration(monitoringState.elapsedMs),
                        style = MaterialTheme.typography.displayMedium,
                        color = OnGlass,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "ELAPSED",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnGlassSoft,
                        )
                        if (monitoringState.lastAnalysisMs > 0) {
                            Spacer(Modifier.size(8.dp))
                            Box(
                                Modifier
                                    .size(3.dp)
                                    .background(OnGlassSoft, CircleShape),
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                "${monitoringState.lastAnalysisMs} ms/frame",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnGlassSoft,
                            )
                        }
                    }
                }
                Button(
                    onClick = onStop,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OnGlass,
                        contentColor = CanvasDark,
                    ),
                    elevation = null,
                ) {
                    Text("Stop", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/**
 * Compact picture-in-picture layout: state and timer, readable at PiP size.
 * Interaction stays in the full-screen UI / remote actions.
 */
@Composable
private fun PipMonitoringContent(
    monitoringState: MonitoringUiState,
    statusText: String,
    accent: Color,
    attentionText: String,
    alerting: Boolean,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(if (alerting) AlarmContainer else GlassSoft),
    ) {
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = if (alerting) AlarmContainer else Glass,
                border = if (alerting) BorderStroke(1.5.dp, Alarm) else null,
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(6.dp).background(accent, CircleShape))
                    Spacer(Modifier.size(7.dp))
                    Text(
                        statusText,
                        style = if (alerting) {
                            MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        color = if (alerting) Alarm else OnGlass,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${TimeFormat.duration(monitoringState.elapsedMs)} · $attentionText",
                style = MaterialTheme.typography.labelMedium,
                color = OnGlass,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .background(if (alerting) AlarmContainer else Glass, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

/**
 * Face tracking status for the UI, mapped 1:1 onto the detector's
 * [com.driveguard.app.detection.FaceTrackStatus]:
 *  - FACE_OK: face tracked (+ eye state)
 *  - FACE_TEMPORARILY_LOST: grace window active, evidence frozen
 *  - NO_FACE: grace expired or driver gone
 */
enum class FaceState { FACE_OK, FACE_TEMPORARILY_LOST, NO_FACE, FACE_TOO_SMALL }

data class MonitoringUiState(
    val state: DrowsinessDetector.State = DrowsinessDetector.State.AWAKE,
    val faceState: FaceState = FaceState.FACE_OK,
    val eyeStateLabel: String = "Eyes open",
    val elapsedMs: Long = 0,
    /** Wall-clock duration of the last analysis cycle, for the perf readout. */
    val lastAnalysisMs: Long = 0,
    /** True when the compact picture-in-picture variant should render. */
    val inPipMode: Boolean = false,
    /** Current escalating alert level, shown while an alert is active. */
    val alertLevel: AlertLevel = AlertLevel.LEVEL_1,
)
