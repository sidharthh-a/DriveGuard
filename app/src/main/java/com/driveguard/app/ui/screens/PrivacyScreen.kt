package com.driveguard.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.driveguard.app.ui.components.PageHeader
import com.driveguard.app.ui.components.SectionCard
import com.driveguard.app.ui.components.SectionLabel

/**
 * Privacy page. Every claim here is enforced by the implementation:
 * no INTERNET permission exists in the manifest, so nothing can leave the
 * device even accidentally.
 */
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        PageHeader(title = "Privacy", onBack = onBack)
        Spacer(Modifier.height(8.dp))
        Text(
            "No account, no network permission, no analytics. Last updated " +
                "3 December 2026.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        SectionLabel("Camera")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "DriveGuard uses the front camera only while monitoring is " +
                    "active. Frames are analysed in memory in real time and are " +
                    "never saved, uploaded or shared.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("Processing")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "Face detection and eye-state classification run entirely on " +
                    "your device. The app has no network permission — it cannot " +
                    "send data anywhere even if it wanted to. The detection " +
                    "models ship inside the app, so monitoring works in " +
                    "airplane mode.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("What is stored")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "Only session records: start time, duration, number of alerts " +
                    "and monitoring interruptions, plus average per-frame " +
                    "analysis time. No images, no video, no location. You can " +
                    "delete any session or clear all history at any time from " +
                    "History or Settings.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("Permissions")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "Camera — live eye-state monitoring.\n" +
                    "Vibrate — drowsiness alerts.\n" +
                    "Notifications — the required “monitoring active” " +
                    "foreground-service notice.\n" +
                    "Wake lock — keeps a session consistent while driving.\n\n" +
                    "No location, microphone, contacts or storage access is " +
                    "ever requested.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionLabel("No accounts, no tracking")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text(
                "DriveGuard requires no login, contains no ads and no " +
                    "analytics, and does not sell or share data. It works " +
                    "fully offline and is not directed at children.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}
