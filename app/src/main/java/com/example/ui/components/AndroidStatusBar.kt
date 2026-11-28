package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RingerMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ModoFuerteTheme

@Composable
fun AndroidStatusBar(
    clockTime: String,
    ringerMode: RingerMode,
    volumePercent: Int,
    batteryPercent: Int,
    warningActive: Boolean,
    applySystemStatusBarPadding: Boolean,
    onOpenShade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ModoFuerteTheme.extendedColors
    val pullDesc = stringResource(R.string.cd_status_bar_pull)
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    Surface(
        color = ext.slateChrome,
        contentColor = ext.slateOnChrome,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = pullDesc }
            .testTag("android_status_bar")
            .clickable(onClick = onOpenShade)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
                        if (accumulatedDrag > 28f) {
                            accumulatedDrag = 0f
                            onOpenShade()
                        }
                    },
                    onDragEnd = { accumulatedDrag = 0f },
                    onDragCancel = { accumulatedDrag = 0f }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (applySystemStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left side: Live Clock + Discreet 1-minute Warning Icon ONLY when active
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = clockTime,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = ext.slateOnChrome,
                        modifier = Modifier.testTag("status_bar_clock")
                    )

                    AnimatedVisibility(
                        visible = warningActive,
                        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.7f, animationSpec = tween(220)),
                        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.7f, animationSpec = tween(180))
                    ) {
                        DiscreetWarningStatusIcon()
                    }
                }

                // Right side: Ringer badge + Wifi + Battery %
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RingerStatusChip(
                        ringerMode = ringerMode,
                        volumePercent = volumePercent
                    )

                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = stringResource(R.string.cd_wifi_signal),
                        tint = ext.slateOnChrome.copy(alpha = 0.78f),
                        modifier = Modifier.size(14.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BatteryStd,
                            contentDescription = stringResource(R.string.cd_battery_level),
                            tint = ext.slateOnChrome.copy(alpha = 0.86f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stringResource(R.string.status_battery_format, batteryPercent),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = ext.slateOnChrome.copy(alpha = 0.9f),
                            modifier = Modifier.testTag("status_bar_battery")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Subtle pull handle inviting swipe down to open the notification shade
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(34.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (warningActive) ext.amberSoftGlow.copy(alpha = 0.75f)
                        else ext.slateOnChromeMuted.copy(alpha = 0.4f)
                    )
            )
        }
    }
}

@Composable
private fun DiscreetWarningStatusIcon() {
    val ext = ModoFuerteTheme.extendedColors
    val infiniteTransition = rememberInfiniteTransition(label = "warning_dot_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = Modifier
            .testTag("status_bar_warning_icon")
            .clip(RoundedCornerShape(8.dp))
            .background(ext.amberBright.copy(alpha = 0.16f))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = stringResource(R.string.cd_warning_status_icon),
                tint = ext.amberSoftGlow,
                modifier = Modifier.size(14.dp)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(pulseAlpha)
                    .clip(CircleShape)
                    .background(ext.amberSoftGlow)
            )
        }
    }
}

@Composable
private fun RingerStatusChip(
    ringerMode: RingerMode,
    volumePercent: Int
) {
    val ext = ModoFuerteTheme.extendedColors
    val isNormal = ringerMode == RingerMode.NORMAL
    val chipBg = if (isNormal) {
        ext.emeraldBright.copy(alpha = 0.20f)
    } else {
        ext.amberBright.copy(alpha = 0.22f)
    }
    val chipFg = if (isNormal) ext.emeraldSoftGlow else ext.amberSoftGlow
    val icon = if (isNormal) Icons.Rounded.NotificationsActive else Icons.Rounded.Vibration
    val label = if (isNormal) {
        stringResource(R.string.status_normal_badge, volumePercent)
    } else {
        stringResource(R.string.status_vibrate_badge)
    }

    Row(
        modifier = Modifier
            .testTag("status_bar_ringer_badge")
            .clip(RoundedCornerShape(50))
            .background(chipBg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(R.string.cd_ringer_status),
            tint = chipFg,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            color = chipFg
        )
    }
}
