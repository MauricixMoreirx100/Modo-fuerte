package com.example.model

import java.util.Locale

enum class RingerMode {
    NORMAL,
    VIBRATE
}

enum class WaitDuration(
    val key: String,
    val durationSeconds: Int
) {
    TEST_10S(key = "10s", durationSeconds = 10),
    MIN_30(key = "30m", durationSeconds = 30 * 60),
    HOUR_1(key = "1h", durationSeconds = 60 * 60),
    HOUR_2(key = "2h", durationSeconds = 2 * 60 * 60);

    companion object {
        fun fromKey(key: String?): WaitDuration {
            return entries.firstOrNull { it.key == key } ?: TEST_10S
        }
    }
}

enum class WarningSource {
    AUTO_VIBRATE,
    DAILY_SCHEDULE,
    MANUAL_TEST
}

enum class ActivityLogType {
    VIBRATE,
    TIMER,
    WARNING,
    ACTIVATED,
    CANCELLED,
    INFO
}

data class ActivityLogEntry(
    val id: Long,
    val timeLabel: String,
    val message: String,
    val type: ActivityLogType
)

data class ModoFuerteUiState(
    val ringerMode: RingerMode = RingerMode.NORMAL,
    val currentVolumePercent: Int = 90,
    val targetVolumePercent: Int = 90,
    val autoAfterVibrateEnabled: Boolean = true,
    val selectedWaitDuration: WaitDuration = WaitDuration.TEST_10S,
    val dailyScheduleEnabled: Boolean = true,
    val scheduleHour: Int = 18,
    val scheduleMinute: Int = 0,
    val waitSecondsRemaining: Int? = null,
    val waitTotalSeconds: Int = WaitDuration.TEST_10S.durationSeconds,
    val warningActive: Boolean = false,
    val warningSecondsRemaining: Int = 60,
    val warningSource: WarningSource? = null,
    val isShadeOpen: Boolean = false,
    val testSoundEnabled: Boolean = true,
    val fastCountdownEnabled: Boolean = false,
    val vibrateAnimationTrigger: Int = 0,
    val currentClockTime: String = "08:00",
    val currentDateLabel: String = "sáb, 28 nov",
    val batteryPercent: Int = 87,
    val activityLogs: List<ActivityLogEntry> = emptyList()
)

object ModoFuerteTimeFormatter {
    fun formatClock(hour: Int, minute: Int): String {
        val h = ((hour % 24) + 24) % 24
        val m = ((minute % 60) + 60) % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun calculatePreWarningTime(hour: Int, minute: Int): Pair<Int, Int> {
        val totalMinutes = ((((hour % 24) + 24) % 24) * 60) + (((minute % 60) + 60) % 60)
        val preMinutes = (totalMinutes - 1 + 24 * 60) % (24 * 60)
        return (preMinutes / 60) to (preMinutes % 60)
    }

    fun formatCountdown(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }
}
