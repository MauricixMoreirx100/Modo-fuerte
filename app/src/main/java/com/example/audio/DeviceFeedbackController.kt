package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class DeviceFeedbackController(private val context: Context) {

    private val audioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playConfirmationChime(volumePercent: Int) {
        val gain = (volumePercent.coerceIn(30, 100) / 100f) * 0.72f
        audioScope.launch {
            runCatching {
                val sampleRate = 44100
                val durationSeconds = 0.56
                val totalSamples = (sampleRate * durationSeconds).toInt()
                val pcmBuffer = ShortArray(totalSamples)

                // Pleasant ascending Material chime: E5 -> G#5 -> B5
                val notes = listOf(
                    ChimeNote(freqHz = 659.25, startSec = 0.00, lengthSec = 0.24, weight = 0.85),
                    ChimeNote(freqHz = 830.61, startSec = 0.11, lengthSec = 0.28, weight = 0.90),
                    ChimeNote(freqHz = 987.77, startSec = 0.22, lengthSec = 0.34, weight = 1.00)
                )

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0
                    for (note in notes) {
                        val localT = t - note.startSec
                        if (localT >= 0.0 && localT <= note.lengthSec) {
                            val attack = (localT / 0.012).coerceAtMost(1.0)
                            val decay = exp(-localT * 8.5)
                            val envelope = attack * decay
                            val fundamental = sin(2.0 * PI * note.freqHz * localT)
                            val harmonic = 0.25 * sin(2.0 * PI * (note.freqHz * 2.0) * localT)
                            sample += (fundamental + harmonic) * envelope * note.weight
                        }
                    }
                    val scaled = (sample * gain * 0.55).coerceIn(-1.0, 1.0)
                    pcmBuffer[i] = (scaled * Short.MAX_VALUE).toInt().toShort()
                }

                val byteCount = pcmBuffer.size * 2
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                try {
                    audioTrack.write(pcmBuffer, 0, pcmBuffer.size)
                    audioTrack.play()
                    Thread.sleep((durationSeconds * 1000).toLong() + 80L)
                } finally {
                    runCatching { audioTrack.stop() }
                    runCatching { audioTrack.release() }
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    fun triggerVibratePulse() {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator == null || !vibrator.hasVibrator()) return

            val timings = longArrayOf(0L, 55L, 45L, 70L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitudes = intArrayOf(0, 180, 0, 220)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                vibrator.vibrate(timings, -1)
            }
        }
    }

    fun readBatteryPercent(): Int {
        return runCatching {
            val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            if (level in 1..100) level else 87
        }.getOrDefault(87)
    }

    private data class ChimeNote(
        val freqHz: Double,
        val startSec: Double,
        val lengthSec: Double,
        val weight: Double
    )
}
