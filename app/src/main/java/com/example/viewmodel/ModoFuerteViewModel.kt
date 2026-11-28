package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.DeviceFeedbackController
import com.example.data.ModoFuertePreferences
import com.example.model.ActivityLogEntry
import com.example.model.ActivityLogType
import com.example.model.ModoFuerteTimeFormatter
import com.example.model.ModoFuerteUiState
import com.example.model.RingerMode
import com.example.model.WaitDuration
import com.example.model.WarningSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class ModoFuerteViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = ModoFuertePreferences(appContext)
    private val feedbackController = DeviceFeedbackController(appContext)

    private val spanishLocale = Locale.Builder().setLanguage("es").setRegion("MX").build()
    private val clockFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val logTimeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    private val dateFormat = SimpleDateFormat("EEE, d MMM", spanishLocale)

    private val _uiState = MutableStateFlow(
        ModoFuerteUiState(
            currentClockTime = formatNowClock(),
            currentDateLabel = formatNowDate(),
            batteryPercent = feedbackController.readBatteryPercent()
        )
    )
    val uiState: StateFlow<ModoFuerteUiState> = _uiState.asStateFlow()

    private var waitTimerJob: Job? = null
    private var warningCountdownJob: Job? = null
    private var clockJob: Job? = null
    private var nextLogId: Long = 1L
    private var lastAutoScheduleKey: String? = null

    init {
        loadSavedSettings()
        appendLog(
            message = appContext.getString(R.string.log_app_ready),
            type = ActivityLogType.INFO
        )
        startClockLoop()
    }

    private fun loadSavedSettings() {
        viewModelScope.launch {
            val saved = preferences.settingsFlow.first()
            _uiState.update { current ->
                current.copy(
                    autoAfterVibrateEnabled = saved.autoAfterVibrateEnabled,
                    selectedWaitDuration = saved.waitDuration,
                    dailyScheduleEnabled = saved.dailyScheduleEnabled,
                    scheduleHour = saved.scheduleHour,
                    scheduleMinute = saved.scheduleMinute,
                    targetVolumePercent = saved.targetVolumePercent,
                    currentVolumePercent = if (current.ringerMode == RingerMode.NORMAL) {
                        saved.targetVolumePercent
                    } else {
                        current.currentVolumePercent
                    },
                    waitTotalSeconds = saved.waitDuration.durationSeconds,
                    testSoundEnabled = saved.testSoundEnabled,
                    fastCountdownEnabled = saved.fastCountdownEnabled
                )
            }
        }
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (isActive) {
                val nowCal = Calendar.getInstance()
                val clockText = clockFormat.format(nowCal.time)
                val dateText = dateFormat.format(nowCal.time).replace(".", "")
                val battery = feedbackController.readBatteryPercent()

                _uiState.update { state ->
                    state.copy(
                        currentClockTime = clockText,
                        currentDateLabel = dateText,
                        batteryPercent = battery
                    )
                }

                checkNaturalDailySchedule(nowCal)
                delay(1000L)
            }
        }
    }

    private fun checkNaturalDailySchedule(nowCal: Calendar) {
        val state = _uiState.value
        if (!state.dailyScheduleEnabled || state.ringerMode != RingerMode.VIBRATE || state.warningActive) {
            return
        }
        val (preHour, preMin) = ModoFuerteTimeFormatter.calculatePreWarningTime(
            state.scheduleHour,
            state.scheduleMinute
        )
        val currentHour = nowCal.get(Calendar.HOUR_OF_DAY)
        val currentMinute = nowCal.get(Calendar.MINUTE)
        if (currentHour == preHour && currentMinute == preMin) {
            val key = "${nowCal.get(Calendar.DAY_OF_YEAR)}-$currentHour-$currentMinute"
            if (lastAutoScheduleKey != key) {
                lastAutoScheduleKey = key
                triggerOneMinuteWarningInternal(
                    source = WarningSource.DAILY_SCHEDULE,
                    logCustomMessage = appContext.getString(
                        R.string.log_schedule_simulated,
                        ModoFuerteTimeFormatter.formatClock(state.scheduleHour, state.scheduleMinute),
                        ModoFuerteTimeFormatter.formatClock(preHour, preMin)
                    )
                )
            }
        }
    }

    fun simulateVibrateMode() {
        cancelAllCountdowns()
        feedbackController.triggerVibratePulse()

        val currentState = _uiState.value
        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.VIBRATE,
                warningActive = false,
                warningSecondsRemaining = 60,
                warningSource = null,
                waitSecondsRemaining = null,
                vibrateAnimationTrigger = state.vibrateAnimationTrigger + 1
            )
        }

        appendLog(
            message = appContext.getString(R.string.log_vibrate_enabled),
            type = ActivityLogType.VIBRATE
        )

        if (currentState.autoAfterVibrateEnabled) {
            startWaitCountdown(currentState.selectedWaitDuration)
        }
    }

    fun activateModoFuerteManually() {
        cancelAllCountdowns()
        val targetVol = _uiState.value.targetVolumePercent
        val playSound = _uiState.value.testSoundEnabled

        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.NORMAL,
                currentVolumePercent = targetVol,
                waitSecondsRemaining = null,
                warningActive = false,
                warningSecondsRemaining = 60,
                warningSource = null
            )
        }

        if (playSound) {
            feedbackController.playConfirmationChime(targetVol)
        }

        appendLog(
            message = appContext.getString(R.string.log_activated_manual, targetVol),
            type = ActivityLogType.ACTIVATED
        )
    }

    fun skipWaitToWarning() {
        if (_uiState.value.waitSecondsRemaining == null) return
        waitTimerJob?.cancel()
        waitTimerJob = null
        _uiState.update { it.copy(waitSecondsRemaining = null) }
        appendLog(
            message = appContext.getString(R.string.log_wait_skipped),
            type = ActivityLogType.TIMER
        )
        triggerOneMinuteWarningInternal(source = WarningSource.AUTO_VIBRATE)
    }

    fun testOneMinuteWarningNow() {
        triggerOneMinuteWarningInternal(source = WarningSource.MANUAL_TEST)
    }

    fun simulateDailyScheduleNow() {
        val state = _uiState.value
        val scheduled = ModoFuerteTimeFormatter.formatClock(state.scheduleHour, state.scheduleMinute)
        val (preHour, preMin) = ModoFuerteTimeFormatter.calculatePreWarningTime(
            state.scheduleHour,
            state.scheduleMinute
        )
        val preFormatted = ModoFuerteTimeFormatter.formatClock(preHour, preMin)
        triggerOneMinuteWarningInternal(
            source = WarningSource.DAILY_SCHEDULE,
            logCustomMessage = appContext.getString(
                R.string.log_schedule_simulated,
                scheduled,
                preFormatted
            )
        )
    }

    private fun triggerOneMinuteWarningInternal(
        source: WarningSource,
        logCustomMessage: String? = null
    ) {
        cancelAllCountdowns()
        val wasNormal = _uiState.value.ringerMode == RingerMode.NORMAL

        if (wasNormal) {
            feedbackController.triggerVibratePulse()
        }

        // Strict UX rule: Never open popups, toasts, or force-open the shade.
        // Only activate the discreet notification icon in the top Android status bar.
        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.VIBRATE,
                waitSecondsRemaining = null,
                warningActive = true,
                warningSecondsRemaining = 60,
                warningSource = source,
                vibrateAnimationTrigger = if (wasNormal) {
                    state.vibrateAnimationTrigger + 1
                } else {
                    state.vibrateAnimationTrigger
                }
            )
        }

        if (wasNormal) {
            appendLog(
                message = appContext.getString(R.string.log_vibrate_enabled),
                type = ActivityLogType.VIBRATE
            )
        }

        appendLog(
            message = logCustomMessage ?: appContext.getString(R.string.log_warning_sent),
            type = ActivityLogType.WARNING
        )

        startWarningCountdown()
    }

    private fun startWaitCountdown(duration: WaitDuration) {
        waitTimerJob?.cancel()
        val total = duration.durationSeconds
        _uiState.update { state ->
            state.copy(
                waitTotalSeconds = total,
                waitSecondsRemaining = total
            )
        }

        appendLog(
            message = appContext.getString(
                R.string.log_timer_armed,
                durationLabel(duration)
            ),
            type = ActivityLogType.TIMER
        )

        waitTimerJob = viewModelScope.launch {
            var remaining = total
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining -= 1
                _uiState.update { state ->
                    if (state.ringerMode == RingerMode.VIBRATE && !state.warningActive) {
                        state.copy(waitSecondsRemaining = remaining)
                    } else {
                        state
                    }
                }
            }
            if (isActive && _uiState.value.ringerMode == RingerMode.VIBRATE) {
                _uiState.update { it.copy(waitSecondsRemaining = null) }
                triggerOneMinuteWarningInternal(source = WarningSource.AUTO_VIBRATE)
            }
        }
    }

    private fun startWarningCountdown() {
        warningCountdownJob?.cancel()
        warningCountdownJob = viewModelScope.launch {
            var remaining = 60
            while (remaining > 0 && isActive) {
                val tickDelayMs = if (_uiState.value.fastCountdownEnabled) 100L else 1000L
                delay(tickDelayMs)
                remaining -= 1
                _uiState.update { state ->
                    if (state.warningActive) {
                        state.copy(warningSecondsRemaining = remaining)
                    } else {
                        state
                    }
                }
            }
            if (isActive && _uiState.value.warningActive) {
                completeAutoActivationOnTimeout()
            }
        }
    }

    private fun completeAutoActivationOnTimeout() {
        cancelAllCountdowns()
        val targetVol = _uiState.value.targetVolumePercent
        val playSound = _uiState.value.testSoundEnabled

        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.NORMAL,
                currentVolumePercent = targetVol,
                warningActive = false,
                warningSecondsRemaining = 60,
                warningSource = null,
                waitSecondsRemaining = null
            )
        }

        if (playSound) {
            feedbackController.playConfirmationChime(targetVol)
        }

        appendLog(
            message = appContext.getString(R.string.log_activated_auto, targetVol),
            type = ActivityLogType.ACTIVATED
        )
    }

    fun activateNowFromNotification() {
        cancelAllCountdowns()
        val targetVol = _uiState.value.targetVolumePercent
        val playSound = _uiState.value.testSoundEnabled

        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.NORMAL,
                currentVolumePercent = targetVol,
                warningActive = false,
                warningSecondsRemaining = 60,
                warningSource = null,
                waitSecondsRemaining = null,
                isShadeOpen = false
            )
        }

        if (playSound) {
            feedbackController.playConfirmationChime(targetVol)
        }

        appendLog(
            message = appContext.getString(R.string.log_activated_notification, targetVol),
            type = ActivityLogType.ACTIVATED
        )
    }

    fun cancelFromNotification() {
        cancelAllCountdowns()
        _uiState.update { state ->
            state.copy(
                ringerMode = RingerMode.VIBRATE,
                warningActive = false,
                warningSecondsRemaining = 60,
                warningSource = null,
                waitSecondsRemaining = null,
                isShadeOpen = false
            )
        }

        appendLog(
            message = appContext.getString(R.string.log_warning_cancelled),
            type = ActivityLogType.CANCELLED
        )
    }

    fun setShadeOpen(open: Boolean) {
        _uiState.update { it.copy(isShadeOpen = open) }
    }

    fun toggleShade() {
        _uiState.update { it.copy(isShadeOpen = !it.isShadeOpen) }
    }

    fun setAutoAfterVibrateEnabled(enabled: Boolean) {
        _uiState.update { it.copy(autoAfterVibrateEnabled = enabled) }
        viewModelScope.launch { preferences.setAutoEnabled(enabled) }

        val current = _uiState.value
        if (enabled) {
            appendLog(
                message = appContext.getString(
                    R.string.log_auto_toggled_on,
                    durationLabel(current.selectedWaitDuration)
                ),
                type = ActivityLogType.INFO
            )
            if (current.ringerMode == RingerMode.VIBRATE && !current.warningActive && current.waitSecondsRemaining == null) {
                startWaitCountdown(current.selectedWaitDuration)
            }
        } else {
            waitTimerJob?.cancel()
            waitTimerJob = null
            _uiState.update { it.copy(waitSecondsRemaining = null) }
            appendLog(
                message = appContext.getString(R.string.log_auto_toggled_off),
                type = ActivityLogType.INFO
            )
        }
    }

    fun setWaitDuration(duration: WaitDuration) {
        _uiState.update {
            it.copy(
                selectedWaitDuration = duration,
                waitTotalSeconds = duration.durationSeconds
            )
        }
        viewModelScope.launch { preferences.setWaitDuration(duration) }

        val current = _uiState.value
        if (current.ringerMode == RingerMode.VIBRATE && current.autoAfterVibrateEnabled && !current.warningActive) {
            startWaitCountdown(duration)
        }
    }

    fun setDailyScheduleEnabled(enabled: Boolean) {
        _uiState.update { it.copy(dailyScheduleEnabled = enabled) }
        viewModelScope.launch { preferences.setDailyScheduleEnabled(enabled) }

        val current = _uiState.value
        if (enabled) {
            val formatted = ModoFuerteTimeFormatter.formatClock(current.scheduleHour, current.scheduleMinute)
            val (preH, preM) = ModoFuerteTimeFormatter.calculatePreWarningTime(
                current.scheduleHour,
                current.scheduleMinute
            )
            appendLog(
                message = appContext.getString(
                    R.string.log_schedule_updated,
                    formatted,
                    ModoFuerteTimeFormatter.formatClock(preH, preM)
                ),
                type = ActivityLogType.INFO
            )
        } else {
            appendLog(
                message = appContext.getString(R.string.log_schedule_toggled_off),
                type = ActivityLogType.INFO
            )
        }
    }

    fun setScheduleTime(hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        _uiState.update {
            it.copy(
                scheduleHour = safeHour,
                scheduleMinute = safeMinute,
                dailyScheduleEnabled = true
            )
        }
        viewModelScope.launch {
            preferences.setScheduleTime(safeHour, safeMinute)
            preferences.setDailyScheduleEnabled(true)
        }

        val formatted = ModoFuerteTimeFormatter.formatClock(safeHour, safeMinute)
        val (preH, preM) = ModoFuerteTimeFormatter.calculatePreWarningTime(safeHour, safeMinute)
        appendLog(
            message = appContext.getString(
                R.string.log_schedule_updated,
                formatted,
                ModoFuerteTimeFormatter.formatClock(preH, preM)
            ),
            type = ActivityLogType.INFO
        )
    }

    fun setTargetVolume(rawPercent: Float) {
        val snapped = ((rawPercent / 5f).roundToInt() * 5).coerceIn(30, 100)
        if (snapped == _uiState.value.targetVolumePercent) return
        _uiState.update { state ->
            state.copy(
                targetVolumePercent = snapped,
                currentVolumePercent = if (state.ringerMode == RingerMode.NORMAL) {
                    snapped
                } else {
                    state.currentVolumePercent
                }
            )
        }
        viewModelScope.launch { preferences.setTargetVolume(snapped) }
    }

    fun toggleTestSound() {
        val next = !_uiState.value.testSoundEnabled
        _uiState.update { it.copy(testSoundEnabled = next) }
        viewModelScope.launch { preferences.setTestSoundEnabled(next) }
        val stateWord = appContext.getString(
            if (next) R.string.state_enabled_word else R.string.state_disabled_word
        )
        appendLog(
            message = appContext.getString(R.string.log_sound_changed, stateWord),
            type = ActivityLogType.INFO
        )
        if (next) {
            feedbackController.playConfirmationChime(_uiState.value.targetVolumePercent)
        }
    }

    fun toggleCountdownSpeed() {
        val next = !_uiState.value.fastCountdownEnabled
        _uiState.update { it.copy(fastCountdownEnabled = next) }
        viewModelScope.launch { preferences.setFastCountdownEnabled(next) }
        val label = if (next) "10x (6s)" else "1x (60s)"
        appendLog(
            message = appContext.getString(R.string.log_speed_changed, label),
            type = ActivityLogType.INFO
        )
    }

    fun clearActivityLogs() {
        _uiState.update { it.copy(activityLogs = emptyList()) }
    }

    private fun cancelAllCountdowns() {
        waitTimerJob?.cancel()
        waitTimerJob = null
        warningCountdownJob?.cancel()
        warningCountdownJob = null
    }

    private fun appendLog(message: String, type: ActivityLogType) {
        val entry = ActivityLogEntry(
            id = nextLogId++,
            timeLabel = logTimeFormat.format(Date()),
            message = message,
            type = type
        )
        _uiState.update { state ->
            state.copy(activityLogs = listOf(entry) + state.activityLogs.take(49))
        }
    }

    private fun durationLabel(duration: WaitDuration): String = when (duration) {
        WaitDuration.TEST_10S -> appContext.getString(R.string.duration_10s)
        WaitDuration.MIN_30 -> appContext.getString(R.string.duration_30m)
        WaitDuration.HOUR_1 -> appContext.getString(R.string.duration_1h)
        WaitDuration.HOUR_2 -> appContext.getString(R.string.duration_2h)
    }

    private fun formatNowClock(): String = clockFormat.format(Date())

    private fun formatNowDate(): String = dateFormat.format(Date()).replace(".", "")

    override fun onCleared() {
        cancelAllCountdowns()
        clockJob?.cancel()
        super.onCleared()
    }
}
