package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ModoFuerteTimeFormatter
import com.example.model.ModoFuerteUiState
import com.example.model.RingerMode
import com.example.model.WaitDuration
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ModoFuerteTheme
import kotlin.math.roundToInt

@Composable
fun PhoneMainContent(
    uiState: ModoFuerteUiState,
    onSimulateVibrate: () -> Unit,
    onActivateManual: () -> Unit,
    onSkipWait: () -> Unit,
    onToggleAutoMode: (Boolean) -> Unit,
    onSelectWaitDuration: (WaitDuration) -> Unit,
    onToggleDailySchedule: (Boolean) -> Unit,
    onScheduleTimeSelected: (Int, Int) -> Unit,
    onSimulateScheduleTime: () -> Unit,
    onTargetVolumeChange: (Float) -> Unit,
    onTestOneMinuteWarningNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTimePickerDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header
        item {
            AppBrandHeader()
        }

        // 1. Live Phone Status Card
        item {
            LivePhoneStatusCard(
                ringerMode = uiState.ringerMode,
                currentVolumePercent = uiState.currentVolumePercent,
                waitSecondsRemaining = uiState.waitSecondsRemaining,
                waitTotalSeconds = uiState.waitTotalSeconds,
                vibrateAnimationTrigger = uiState.vibrateAnimationTrigger,
                onSimulateVibrate = onSimulateVibrate,
                onActivateManual = onActivateManual,
                onSkipWait = onSkipWait
            )
        }

        // 2. Automatic Mode After Vibrate
        item {
            AutomaticModeCard(
                enabled = uiState.autoAfterVibrateEnabled,
                selectedDuration = uiState.selectedWaitDuration,
                onToggleEnabled = onToggleAutoMode,
                onSelectDuration = onSelectWaitDuration
            )
        }

        // 3. Fixed Daily Schedule
        item {
            FixedDailyScheduleCard(
                enabled = uiState.dailyScheduleEnabled,
                scheduleHour = uiState.scheduleHour,
                scheduleMinute = uiState.scheduleMinute,
                onToggleEnabled = onToggleDailySchedule,
                onOpenTimePicker = { showTimePickerDialog = true },
                onSimulateScheduleTime = onSimulateScheduleTime
            )
        }

        // 4. Target Volume Control
        item {
            TargetVolumeCard(
                targetVolumePercent = uiState.targetVolumePercent,
                onVolumeChange = onTargetVolumeChange
            )
        }

        // 5. Instant 1-Minute Warning Test Card
        item {
            InstantTestCard(
                onTestNow = onTestOneMinuteWarningNow
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showTimePickerDialog) {
        ScheduleTimePickerDialog(
            initialHour = uiState.scheduleHour,
            initialMinute = uiState.scheduleMinute,
            onDismiss = { showTimePickerDialog = false },
            onConfirm = { hour, minute ->
                showTimePickerDialog = false
                onScheduleTimeSelected(hour, minute)
            }
        )
    }
}

@Composable
private fun AppBrandHeader() {
    val ext = ModoFuerteTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ext.slateChrome,
                            MaterialTheme.colorScheme.primary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Column {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LivePhoneStatusCard(
    ringerMode: RingerMode,
    currentVolumePercent: Int,
    waitSecondsRemaining: Int?,
    waitTotalSeconds: Int,
    vibrateAnimationTrigger: Int,
    onSimulateVibrate: () -> Unit,
    onActivateManual: () -> Unit,
    onSkipWait: () -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors
    val isNormal = ringerMode == RingerMode.NORMAL

    // Brief horizontal shake animation whenever entering vibrate mode
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(vibrateAnimationTrigger) {
        if (vibrateAnimationTrigger > 0) {
            val pattern = listOf(-12f, 12f, -10f, 10f, -6f, 6f, 0f)
            for (target in pattern) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 42))
            }
        }
    }

    val accentColor by animateColorAsState(
        targetValue = if (isNormal) ext.emeraldPrimary else ext.amberPrimary,
        animationSpec = tween(260),
        label = "status_accent"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (isNormal) ext.emeraldContainer else ext.amberContainer,
        animationSpec = tween(260),
        label = "status_badge_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isNormal) ext.emeraldBright.copy(alpha = 0.35f) else ext.amberBright.copy(alpha = 0.45f),
        animationSpec = tween(260),
        label = "status_border"
    )

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_phone_status_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isNormal) Icons.Rounded.NotificationsActive else Icons.Rounded.Vibration,
                        contentDescription = stringResource(R.string.cd_phone_state_icon),
                        tint = accentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isNormal) {
                            stringResource(R.string.status_card_normal_title)
                        } else {
                            stringResource(R.string.status_card_vibrate_title)
                        },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("status_card_title")
                    )
                    Text(
                        text = if (isNormal) {
                            stringResource(R.string.status_card_normal_subtitle, currentVolumePercent)
                        } else {
                            stringResource(R.string.status_card_vibrate_subtitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Subtle live countdown bar whenever the automatic vibrate wait timer is armed
            AnimatedVisibility(
                visible = waitSecondsRemaining != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val remaining = waitSecondsRemaining ?: 0
                val progress = if (waitTotalSeconds > 0) {
                    (remaining.toFloat() / waitTotalSeconds.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = ext.amberSubtle,
                    border = BorderStroke(1.dp, ext.amberContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wait_timer_bar")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccessTime,
                                    contentDescription = null,
                                    tint = ext.amberPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(
                                        R.string.status_card_timer_label,
                                        ModoFuerteTimeFormatter.formatCountdown(remaining)
                                    ),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.5.sp
                                    ),
                                    color = ext.onAmberContainer
                                )
                            }

                            TextButton(
                                onClick = onSkipWait,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("skip_wait_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FastForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.status_card_skip_wait),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = ext.amberBright,
                            trackColor = ext.amberContainer,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            // Primary action button
            Button(
                onClick = if (isNormal) onSimulateVibrate else onActivateManual,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNormal) ext.amberPrimary else ext.emeraldPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag(if (isNormal) "simulate_vibrate_button" else "activate_manual_button")
            ) {
                Icon(
                    imageVector = if (isNormal) Icons.Rounded.Vibration else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isNormal) {
                        stringResource(R.string.btn_simulate_vibrate)
                    } else {
                        stringResource(R.string.btn_activate_manual)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AutomaticModeCard(
    enabled: Boolean,
    selectedDuration: WaitDuration,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectDuration: (WaitDuration) -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_mode_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.auto_mode_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("auto_mode_switch")
                )
            }

            Text(
                text = stringResource(R.string.auto_mode_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.auto_mode_wait_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WaitDuration.entries.forEach { duration ->
                        val isSelected = duration == selectedDuration
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectDuration(duration) },
                            enabled = enabled,
                            label = {
                                Text(
                                    text = waitDurationString(duration),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("wait_chip_${duration.key}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FixedDailyScheduleCard(
    enabled: Boolean,
    scheduleHour: Int,
    scheduleMinute: Int,
    onToggleEnabled: (Boolean) -> Unit,
    onOpenTimePicker: () -> Unit,
    onSimulateScheduleTime: () -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors
    val formattedSchedule = ModoFuerteTimeFormatter.formatClock(scheduleHour, scheduleMinute)
    val (preHour, preMinute) = ModoFuerteTimeFormatter.calculatePreWarningTime(scheduleHour, scheduleMinute)
    val formattedPreWarning = ModoFuerteTimeFormatter.formatClock(preHour, preMinute)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_schedule_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.schedule_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("daily_schedule_switch")
                )
            }

            // Clickable Time Picker Display
            Surface(
                onClick = onOpenTimePicker,
                shape = MaterialTheme.shapes.small,
                color = if (enabled) ext.blueSoft else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else ext.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("schedule_time_picker_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (enabled) {
                                stringResource(
                                    R.string.schedule_summary_format,
                                    formattedSchedule,
                                    formattedPreWarning
                                )
                            } else {
                                stringResource(R.string.schedule_disabled_hint)
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (enabled) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = stringResource(R.string.schedule_tap_change),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = formattedSchedule,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            FilledTonalButton(
                onClick = onSimulateScheduleTime,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("simulate_schedule_time_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_simulate_schedule_time),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun TargetVolumeCard(
    targetVolumePercent: Int,
    onVolumeChange: (Float) -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("target_volume_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.emeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = ext.emeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.volume_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = stringResource(R.string.volume_percent_format, targetVolumePercent),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("volume_percentage_label")
                    )
                }
            }

            Text(
                text = stringResource(R.string.volume_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 30% to 100% in 5% steps -> 14 intervals -> steps = 13
            Slider(
                value = targetVolumePercent.toFloat(),
                onValueChange = onVolumeChange,
                valueRange = 30f..100f,
                steps = 13,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("target_volume_slider")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "30%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "65%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "100%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InstantTestCard(
    onTestNow: () -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors

    Surface(
        shape = MaterialTheme.shapes.large,
        color = ext.blueSoft,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("instant_test_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onTestNow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("test_one_min_warning_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsPaused,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_test_one_min_now),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Text(
                text = stringResource(R.string.test_one_min_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_pick_time_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = timePickerState)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("time_picker_confirm_button")
            ) {
                Text(stringResource(R.string.dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("time_picker_cancel_button")
            ) {
                Text(stringResource(R.string.dialog_cancel))
            }
        }
    )
}

@Composable
private fun waitDurationString(duration: WaitDuration): String = when (duration) {
    WaitDuration.TEST_10S -> stringResource(R.string.duration_10s)
    WaitDuration.MIN_30 -> stringResource(R.string.duration_30m)
    WaitDuration.HOUR_1 -> stringResource(R.string.duration_1h)
    WaitDuration.HOUR_2 -> stringResource(R.string.duration_2h)
}
