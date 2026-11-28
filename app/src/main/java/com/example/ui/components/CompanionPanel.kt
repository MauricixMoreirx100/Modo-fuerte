package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActivityLogEntry
import com.example.model.ActivityLogType
import com.example.model.ModoFuerteUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ModoFuerteTheme

@Composable
fun CompanionPanel(
    uiState: ModoFuerteUiState,
    darkSlateStyle: Boolean,
    onToggleTestSound: () -> Unit,
    onToggleCountdownSpeed: () -> Unit,
    onScenarioVibrate: () -> Unit,
    onScenarioWarning: () -> Unit,
    onScenarioSchedule: () -> Unit,
    onToggleShade: () -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ModoFuerteTheme.extendedColors
    val panelBg = if (darkSlateStyle) ext.slateChrome else MaterialTheme.colorScheme.background
    val cardBg = if (darkSlateStyle) ext.slateChromeElevated else MaterialTheme.colorScheme.surface
    val cardBorder = if (darkSlateStyle) ext.slateChromeBorder else ext.cardBorder
    val titleColor = if (darkSlateStyle) ext.slateOnChrome else MaterialTheme.colorScheme.onBackground
    val subtitleColor = if (darkSlateStyle) ext.slateOnChromeMuted else MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(panelBg)
            .testTag("companion_panel"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Panel Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.companion_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = titleColor
                )
                Text(
                    text = stringResource(R.string.companion_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor
                )
            }
        }

        // Header Controls: Sound toggle + Countdown Speed toggle
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ToggleControlButton(
                            active = uiState.testSoundEnabled,
                            icon = if (uiState.testSoundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            label = stringResource(
                                if (uiState.testSoundEnabled) R.string.toggle_test_sound_on
                                else R.string.toggle_test_sound_off
                            ),
                            darkSlateStyle = darkSlateStyle,
                            onClick = onToggleTestSound,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_test_sound_button")
                        )

                        ToggleControlButton(
                            active = uiState.fastCountdownEnabled,
                            icon = if (uiState.fastCountdownEnabled) Icons.Rounded.Bolt else Icons.Rounded.Speed,
                            label = stringResource(
                                if (uiState.fastCountdownEnabled) R.string.toggle_speed_10x
                                else R.string.toggle_speed_1x
                            ),
                            darkSlateStyle = darkSlateStyle,
                            onClick = onToggleCountdownSpeed,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_speed_button")
                        )
                    }
                }
            }
        }

        // Quick Scenario Buttons
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.scenarios_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = titleColor
                    )

                    ScenarioActionButton(
                        icon = Icons.Rounded.Vibration,
                        label = stringResource(R.string.scenario_1_vibrate),
                        darkSlateStyle = darkSlateStyle,
                        accentTint = ext.amberPrimary,
                        onClick = onScenarioVibrate,
                        testTag = "scenario_vibrate_button"
                    )

                    ScenarioActionButton(
                        icon = Icons.Rounded.NotificationsPaused,
                        label = stringResource(R.string.scenario_2_warning),
                        darkSlateStyle = darkSlateStyle,
                        accentTint = MaterialTheme.colorScheme.primary,
                        onClick = onScenarioWarning,
                        testTag = "scenario_warning_button"
                    )

                    ScenarioActionButton(
                        icon = Icons.Rounded.Schedule,
                        label = stringResource(R.string.scenario_3_schedule),
                        darkSlateStyle = darkSlateStyle,
                        accentTint = ext.emeraldPrimary,
                        onClick = onScenarioSchedule,
                        testTag = "scenario_schedule_button"
                    )

                    HorizontalDivider(
                        color = cardBorder,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )

                    FilledTonalButton(
                        onClick = onToggleShade,
                        shape = RoundedCornerShape(14.dp),
                        colors = if (darkSlateStyle) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                                contentColor = ext.slateOnChrome
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("scenario_toggle_shade_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isShadeOpen) {
                                Icons.Rounded.ExpandLess
                            } else {
                                Icons.Rounded.ExpandMore
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (uiState.isShadeOpen) R.string.scenario_close_shade
                                else R.string.scenario_open_shade
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        // Live Activity Log Header + Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_log_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.log_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = titleColor
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (darkSlateStyle) ext.slateChromeBorder
                                        else MaterialTheme.colorScheme.primaryContainer
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${uiState.activityLogs.size}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (darkSlateStyle) ext.slateOnChrome else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        TextButton(
                            onClick = onClearLogs,
                            enabled = uiState.activityLogs.isNotEmpty(),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("clear_logs_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.log_clear),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    if (uiState.activityLogs.isEmpty()) {
                        EmptyActivityLogState(
                            titleColor = titleColor,
                            subtitleColor = subtitleColor
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.activityLogs.forEach { entry ->
                                ActivityLogRow(
                                    entry = entry,
                                    darkSlateStyle = darkSlateStyle
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ToggleControlButton(
    active: Boolean,
    icon: ImageVector,
    label: String,
    darkSlateStyle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ModoFuerteTheme.extendedColors
    val containerColor = when {
        active && darkSlateStyle -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        active -> MaterialTheme.colorScheme.primaryContainer
        darkSlateStyle -> ext.slateChrome
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        active && darkSlateStyle -> ext.slateOnChrome
        active -> MaterialTheme.colorScheme.onPrimaryContainer
        darkSlateStyle -> ext.slateOnChromeMuted
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = when {
        active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
        darkSlateStyle -> ext.slateChromeBorder
        else -> ext.cardBorder
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.defaultMinSize(minHeight = 52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                color = contentColor,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun ScenarioActionButton(
    icon: ImageVector,
    label: String,
    darkSlateStyle: Boolean,
    accentTint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = ModoFuerteTheme.extendedColors
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (darkSlateStyle) ext.slateChromeBorder else ext.cardBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (darkSlateStyle) ext.slateChrome else MaterialTheme.colorScheme.surface,
            contentColor = if (darkSlateStyle) ext.slateOnChrome else MaterialTheme.colorScheme.onSurface
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentTint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ActivityLogRow(
    entry: ActivityLogEntry,
    darkSlateStyle: Boolean
) {
    val ext = ModoFuerteTheme.extendedColors
    val dotColor = when (entry.type) {
        ActivityLogType.VIBRATE -> ext.amberBright
        ActivityLogType.TIMER -> MaterialTheme.colorScheme.primary
        ActivityLogType.WARNING -> ext.amberSoftGlow
        ActivityLogType.ACTIVATED -> ext.emeraldBright
        ActivityLogType.CANCELLED -> ext.roseAccent
        ActivityLogType.INFO -> ext.slateOnChromeMuted
    }
    val rowBg = if (darkSlateStyle) ext.slateChrome else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val textColor = if (darkSlateStyle) ext.slateOnChrome else MaterialTheme.colorScheme.onSurface
    val timeColor = if (darkSlateStyle) ext.slateOnChromeMuted else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.timeLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = timeColor
            )
            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = textColor
            )
        }
    }
}

@Composable
private fun EmptyActivityLogState(
    titleColor: androidx.compose.ui.graphics.Color,
    subtitleColor: androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = subtitleColor.copy(alpha = 0.65f),
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = stringResource(R.string.log_empty_title),
            style = MaterialTheme.typography.titleSmall,
            color = titleColor
        )
        Text(
            text = stringResource(R.string.log_empty_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = subtitleColor,
            textAlign = TextAlign.Center
        )
    }
}
