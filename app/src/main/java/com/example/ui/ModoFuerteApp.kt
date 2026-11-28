package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.ModoFuerteUiState
import com.example.ui.components.AndroidStatusBar
import com.example.ui.components.CompanionPanel
import com.example.ui.components.NotificationShadeOverlay
import com.example.ui.components.PhoneMainContent
import com.example.ui.theme.ModoFuerteTheme
import com.example.viewmodel.ModoFuerteViewModel

private enum class CompactDestination {
    MODO_FUERTE,
    PRUEBAS_REGISTRO
}

@Composable
fun ModoFuerteApp(
    viewModel: ModoFuerteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDestination by rememberSaveable { mutableStateOf(CompactDestination.MODO_FUERTE) }

    // Close notification shade cleanly on system Back gesture
    BackHandler(enabled = uiState.isShadeOpen) {
        viewModel.setShadeOpen(false)
    }

    // Return to primary tab on system Back when on secondary tab
    BackHandler(enabled = !uiState.isShadeOpen && selectedDestination != CompactDestination.MODO_FUERTE) {
        selectedDestination = CompactDestination.MODO_FUERTE
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedLayout = maxWidth >= 840.dp

        if (isExpandedLayout) {
            ExpandedTwoPaneLayout(
                uiState = uiState,
                viewModel = viewModel
            )
        } else {
            CompactPhoneLayout(
                uiState = uiState,
                selectedDestination = selectedDestination,
                onSelectDestination = { selectedDestination = it },
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun CompactPhoneLayout(
    uiState: ModoFuerteUiState,
    selectedDestination: CompactDestination,
    onSelectDestination: (CompactDestination) -> Unit,
    viewModel: ModoFuerteViewModel
) {
    val ext = ModoFuerteTheme.extendedColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                AndroidStatusBar(
                    clockTime = uiState.currentClockTime,
                    ringerMode = uiState.ringerMode,
                    volumePercent = uiState.currentVolumePercent,
                    batteryPercent = uiState.batteryPercent,
                    warningActive = uiState.warningActive,
                    applySystemStatusBarPadding = true,
                    onOpenShade = { viewModel.setShadeOpen(true) }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = selectedDestination == CompactDestination.MODO_FUERTE,
                        onClick = { onSelectDestination(CompactDestination.MODO_FUERTE) },
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.nav_modo_fuerte)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_modo_fuerte),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_modo_fuerte")
                    )

                    NavigationBarItem(
                        selected = selectedDestination == CompactDestination.PRUEBAS_REGISTRO,
                        onClick = { onSelectDestination(CompactDestination.PRUEBAS_REGISTRO) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.activityLogs.isNotEmpty()) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(text = uiState.activityLogs.size.coerceAtMost(99).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selectedDestination == CompactDestination.PRUEBAS_REGISTRO) {
                                        Icons.Rounded.Science
                                    } else {
                                        Icons.Outlined.Science
                                    },
                                    contentDescription = stringResource(R.string.nav_pruebas_registro)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_pruebas_registro),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_pruebas_registro")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(
                    targetState = selectedDestination,
                    animationSpec = tween(200),
                    label = "compact_tab_crossfade"
                ) { destination ->
                    when (destination) {
                        CompactDestination.MODO_FUERTE -> {
                            PhoneMainContent(
                                uiState = uiState,
                                onSimulateVibrate = viewModel::simulateVibrateMode,
                                onActivateManual = viewModel::activateModoFuerteManually,
                                onSkipWait = viewModel::skipWaitToWarning,
                                onToggleAutoMode = viewModel::setAutoAfterVibrateEnabled,
                                onSelectWaitDuration = viewModel::setWaitDuration,
                                onToggleDailySchedule = viewModel::setDailyScheduleEnabled,
                                onScheduleTimeSelected = viewModel::setScheduleTime,
                                onSimulateScheduleTime = viewModel::simulateDailyScheduleNow,
                                onTargetVolumeChange = viewModel::setTargetVolume,
                                onTestOneMinuteWarningNow = viewModel::testOneMinuteWarningNow
                            )
                        }

                        CompactDestination.PRUEBAS_REGISTRO -> {
                            CompanionPanel(
                                uiState = uiState,
                                darkSlateStyle = false,
                                onToggleTestSound = viewModel::toggleTestSound,
                                onToggleCountdownSpeed = viewModel::toggleCountdownSpeed,
                                onScenarioVibrate = viewModel::simulateVibrateMode,
                                onScenarioWarning = viewModel::testOneMinuteWarningNow,
                                onScenarioSchedule = viewModel::simulateDailyScheduleNow,
                                onToggleShade = viewModel::toggleShade,
                                onClearLogs = viewModel::clearActivityLogs
                            )
                        }
                    }
                }
            }
        }

        // Pull-down Notification Shade overlaying the entire phone viewport
        NotificationShadeOverlay(
            uiState = uiState,
            applySystemInsets = true,
            onActivateNow = viewModel::activateNowFromNotification,
            onCancelWarning = viewModel::cancelFromNotification,
            onCloseShade = { viewModel.setShadeOpen(false) }
        )
    }
}

@Composable
private fun ExpandedTwoPaneLayout(
    uiState: ModoFuerteUiState,
    viewModel: ModoFuerteViewModel
) {
    val ext = ModoFuerteTheme.extendedColors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ext.slateBackdrop)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Pane: Realistic Android Smartphone Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(42.dp),
                    color = ext.slateChrome,
                    border = BorderStroke(3.dp, ext.slateChromeBorder),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(vertical = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        // Subtle punch-hole camera cutout strip above status bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ext.slateChrome)
                                .padding(top = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ext.slateBackdrop)
                            )
                        }

                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                AndroidStatusBar(
                                    clockTime = uiState.currentClockTime,
                                    ringerMode = uiState.ringerMode,
                                    volumePercent = uiState.currentVolumePercent,
                                    batteryPercent = uiState.batteryPercent,
                                    warningActive = uiState.warningActive,
                                    applySystemStatusBarPadding = false,
                                    onOpenShade = { viewModel.setShadeOpen(true) }
                                )

                                Box(modifier = Modifier.weight(1f)) {
                                    PhoneMainContent(
                                        uiState = uiState,
                                        onSimulateVibrate = viewModel::simulateVibrateMode,
                                        onActivateManual = viewModel::activateModoFuerteManually,
                                        onSkipWait = viewModel::skipWaitToWarning,
                                        onToggleAutoMode = viewModel::setAutoAfterVibrateEnabled,
                                        onSelectWaitDuration = viewModel::setWaitDuration,
                                        onToggleDailySchedule = viewModel::setDailyScheduleEnabled,
                                        onScheduleTimeSelected = viewModel::setScheduleTime,
                                        onSimulateScheduleTime = viewModel::simulateDailyScheduleNow,
                                        onTargetVolumeChange = viewModel::setTargetVolume,
                                        onTestOneMinuteWarningNow = viewModel::testOneMinuteWarningNow
                                    )
                                }

                                // Gesture pill inside phone bezel
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(108.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(ext.slateChromeBorder.copy(alpha = 0.45f))
                                    )
                                }
                            }

                            NotificationShadeOverlay(
                                uiState = uiState,
                                applySystemInsets = false,
                                onActivateNow = viewModel::activateNowFromNotification,
                                onCancelWarning = viewModel::cancelFromNotification,
                                onCloseShade = { viewModel.setShadeOpen(false) }
                            )
                        }
                    }
                }
            }

            // Right Pane: Companion Testing Controls & Live Activity Log
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ext.slateChrome,
                border = BorderStroke(1.dp, ext.slateChromeBorder),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                CompanionPanel(
                    uiState = uiState,
                    darkSlateStyle = true,
                    onToggleTestSound = viewModel::toggleTestSound,
                    onToggleCountdownSpeed = viewModel::toggleCountdownSpeed,
                    onScenarioVibrate = viewModel::simulateVibrateMode,
                    onScenarioWarning = viewModel::testOneMinuteWarningNow,
                    onScenarioSchedule = viewModel::simulateDailyScheduleNow,
                    onToggleShade = viewModel::toggleShade,
                    onClearLogs = viewModel::clearActivityLogs
                )
            }
        }
    }
}
