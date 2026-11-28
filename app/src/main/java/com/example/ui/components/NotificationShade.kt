package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ModoFuerteTimeFormatter
import com.example.model.ModoFuerteUiState
import com.example.model.RingerMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ModoFuerteTheme

@Composable
fun NotificationShadeOverlay(
    uiState: ModoFuerteUiState,
    applySystemInsets: Boolean,
    onActivateNow: () -> Unit,
    onCancelWarning: () -> Unit,
    onCloseShade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ModoFuerteTheme.extendedColors
    var swipeUpDistance by remember { mutableFloatStateOf(0f) }

    AnimatedVisibility(
        visible = uiState.isShadeOpen,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
            slideInVertically(
                initialOffsetY = { -it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
            slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
        modifier = modifier
            .fillMaxSize()
            .testTag("notification_shade_overlay")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ext.slateBackdrop.copy(alpha = 0.98f),
                            ext.slateChrome.copy(alpha = 0.96f),
                            ext.slateBackdrop.copy(alpha = 0.92f)
                        )
                    )
                )
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { swipeUpDistance = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            swipeUpDistance += dragAmount
                            if (swipeUpDistance < -56f) {
                                swipeUpDistance = 0f
                                onCloseShade()
                            }
                        },
                        onDragEnd = { swipeUpDistance = 0f },
                        onDragCancel = { swipeUpDistance = 0f }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (applySystemInsets) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Shade Header: Clock, Date, Status pills
                    ShadeHeader(uiState = uiState)

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.shade_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ext.slateOnChromeMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Active 1-minute Warning Notification Card
                    AnimatedVisibility(
                        visible = uiState.warningActive,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        OneMinuteWarningNotificationCard(
                            targetVolumePercent = uiState.targetVolumePercent,
                            secondsRemaining = uiState.warningSecondsRemaining,
                            onActivateNow = onActivateNow,
                            onCancel = onCancelWarning
                        )
                    }

                    // Quiet persistent background service card
                    PersistentServiceNotificationCard()

                    // Tappable backdrop spacer area to dismiss shade comfortably
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                                onClick = onCloseShade
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom close handle button (▲ Subir cortina de notificaciones)
                val closeCd = stringResource(R.string.cd_shade_close)
                Surface(
                    onClick = onCloseShade,
                    shape = RoundedCornerShape(50),
                    color = ext.slateChromeElevated,
                    border = BorderStroke(1.dp, ext.slateChromeBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .semantics { contentDescription = closeCd }
                        .testTag("shade_close_button")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.shade_close_handle),
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.slateOnChrome
                        )
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(ext.slateOnChromeMuted.copy(alpha = 0.6f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShadeHeader(uiState: ModoFuerteUiState) {
    val ext = ModoFuerteTheme.extendedColors
    val isNormal = uiState.ringerMode == RingerMode.NORMAL

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = uiState.currentClockTime,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = ext.slateOnChrome
            )
            Text(
                text = uiState.currentDateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.slateOnChromeMuted
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.BatteryStd,
                    contentDescription = stringResource(R.string.cd_battery_level),
                    tint = ext.slateOnChromeMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(R.string.status_battery_format, uiState.batteryPercent),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = ext.slateOnChrome
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isNormal) ext.emeraldBright.copy(alpha = 0.2f)
                        else ext.amberBright.copy(alpha = 0.2f)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isNormal) Icons.Rounded.NotificationsActive else Icons.Rounded.Vibration,
                    contentDescription = stringResource(R.string.cd_ringer_status),
                    tint = if (isNormal) ext.emeraldSoftGlow else ext.amberSoftGlow,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (isNormal) {
                        stringResource(R.string.status_normal_badge, uiState.currentVolumePercent)
                    } else {
                        stringResource(R.string.status_vibrate_badge)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isNormal) ext.emeraldSoftGlow else ext.amberSoftGlow
                )
            }
        }
    }
}

@Composable
private fun OneMinuteWarningNotificationCard(
    targetVolumePercent: Int,
    secondsRemaining: Int,
    onActivateNow: () -> Unit,
    onCancel: () -> Unit
) {
    val ext = ModoFuerteTheme.extendedColors
    val countdownText = ModoFuerteTimeFormatter.formatCountdown(secondsRemaining)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = ext.slateChromeElevated,
        border = BorderStroke(1.2.dp, ext.amberBright.copy(alpha = 0.65f)),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shade_warning_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: App badge + Modo Fuerte • Silenciosa + ticking countdown pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(ext.amberBright.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = ext.amberSoftGlow,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.shade_warning_header),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.slateOnChromeMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .testTag("shade_warning_countdown")
                        .clip(RoundedCornerShape(50))
                        .background(ext.amberBright.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = countdownText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = ext.amberSoftGlow
                    )
                }
            }

            // Title
            Text(
                text = stringResource(R.string.shade_warning_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ext.slateOnChrome
            )

            // Body
            Text(
                text = stringResource(R.string.shade_warning_body, targetVolumePercent),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.slateOnChrome.copy(alpha = 0.84f)
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Action Buttons: Activar ahora / Cancelar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onActivateNow,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.emeraldBright,
                        contentColor = ext.slateBackdrop
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("shade_activate_now_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.shade_action_activate_now),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onCancel,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.slateChromeBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ext.slateOnChrome
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("shade_cancel_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.shade_action_cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun PersistentServiceNotificationCard() {
    val ext = ModoFuerteTheme.extendedColors

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = ext.slateChromeElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, ext.slateChromeBorder.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shade_persistent_service_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.shade_service_header),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = ext.slateOnChrome
                )
                Text(
                    text = stringResource(R.string.shade_service_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.slateOnChromeMuted
                )
            }
        }
    }
}
