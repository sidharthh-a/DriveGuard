package com.driveguard.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.driveguard.app.data.AppSettings
import com.driveguard.app.data.AppearanceMode
import com.driveguard.app.detection.Sensitivity
import com.driveguard.app.ui.components.ConfirmDialog
import com.driveguard.app.ui.components.ListRow
import com.driveguard.app.ui.components.PageHeader
import com.driveguard.app.ui.components.RowDivider
import com.driveguard.app.ui.components.Section
import com.driveguard.app.ui.components.SectionCard
import com.driveguard.app.ui.components.SectionLabel
import com.driveguard.app.ui.components.ToggleRow

/** "MEDIUM" → "Medium": the enum names are the labels. */
private val Enum<*>.displayName: String
    get() = name.lowercase().replaceFirstChar { it.uppercase() }

/** Settings: monitoring, alerts, appearance, data, privacy. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSensitivityChange: (Sensitivity) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onAppearanceChange: (AppearanceMode) -> Unit,
    onShowPrecheckChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        PageHeader(title = "Settings", onBack = onBack)
        Spacer(Modifier.height(8.dp))

        Section("Monitoring") {
            Column(Modifier.selectableGroup()) {
                Sensitivity.entries.forEachIndexed { index, level ->
                    if (index > 0) {
                        RowDivider(Modifier.padding(vertical = 4.dp))
                    }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = settings.sensitivityName == level.name,
                                role = Role.RadioButton,
                                onClick = { onSensitivityChange(level) },
                            )
                            .padding(vertical = 8.dp)
                            .semantics(mergeDescendants = true) {},
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = settings.sensitivityName == level.name,
                            onClick = null,
                        )
                        Column(Modifier.padding(start = 10.dp)) {
                            Text(
                                level.displayName,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                level.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            ToggleRow(
                label = "Pre-drive checklist",
                checked = !settings.precheckDismissed,
                onChange = onShowPrecheckChange,
                subtitle = "Show the setup checklist before a drive",
            )
        }

        Spacer(Modifier.height(24.dp))
        Section("Alerts") {
            ToggleRow("Sound", settings.soundEnabled, onSoundChange)
            RowDivider()
            ToggleRow("Vibration", settings.vibrationEnabled, onVibrationChange)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "In silent or Do-Not-Disturb mode the alarm may be muted by your " +
                "device; vibration still runs if enabled.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        SectionLabel("Appearance")
        Spacer(Modifier.height(8.dp))
        val modes = AppearanceMode.entries
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = settings.appearance == mode,
                    onClick = { onAppearanceChange(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                ) {
                    Text(mode.displayName, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Section("Data") {
            ListRow(
                icon = Icons.Rounded.DeleteOutline,
                title = "Clear session history",
                subtitle = "Removes every stored session from this device",
                destructive = true,
                onClick = { confirmClear = true },
            )
        }

        Spacer(Modifier.height(24.dp))
        Section("About") {
            ListRow(
                icon = Icons.Rounded.Shield,
                title = "Privacy & data",
                subtitle = "What is processed and what is stored",
                onClick = onOpenPrivacy,
            )
            RowDivider()
            ListRow(
                icon = Icons.Rounded.Info,
                title = "About DriveGuard",
                subtitle = "Version, detection and limitations",
                onClick = onOpenAbout,
            )
        }
        Spacer(Modifier.height(32.dp))
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Clear session history?",
            body = "Every stored session will be deleted from this device. " +
                "This cannot be undone.",
            confirmLabel = "Clear",
            onConfirm = {
                confirmClear = false
                onClearHistory()
            },
            onDismiss = { confirmClear = false },
        )
    }
}
