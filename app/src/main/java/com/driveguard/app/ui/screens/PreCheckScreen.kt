package com.driveguard.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.driveguard.app.ui.components.PageHeader
import com.driveguard.app.ui.components.PrimaryAction
import com.driveguard.app.ui.components.RowDivider
import com.driveguard.app.ui.components.SectionCard
import com.driveguard.app.ui.components.SectionLabel
import com.driveguard.app.ui.theme.success

private val CHECKLIST = listOf(
    "Mount your phone securely",
    "Keep the camera unobstructed",
    "Position your face clearly in view",
    "Keep your eyes on the road",
)

/** Pre-drive checklist. Re-enable it any time in Settings → Monitoring. */
@Composable
fun PreCheckScreen(
    onStartMonitoring: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
    ) {
        PageHeader(title = "Before you start", onBack = onCancel)
        Spacer(Modifier.height(8.dp))
        Text(
            "A few seconds of preparation keeps monitoring reliable.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        SectionLabel("Checklist")
        Spacer(Modifier.height(8.dp))
        SectionCard {
            CHECKLIST.forEachIndexed { index, item ->
                if (index > 0) RowDivider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.success,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.size(12.dp))
                    Text(item, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "This list appears before your first drive. You can turn it back " +
                "on in Settings → Monitoring.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(32.dp))
        PrimaryAction(text = "Start monitoring", onClick = onStartMonitoring)
    }
}
