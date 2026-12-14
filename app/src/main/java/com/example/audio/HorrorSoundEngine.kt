package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class HorrorSoundEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    var hapticsEnabled: Boolean = true
    var calmJumpscareAudio: Boolean = false
    var disableVoiceSfx: Boolean = false

    fun triggerHaptic(durationMs: Long = 35L, amplitude: Int = 140) {
        if (!hapticsEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    fun playCameraSwitchBlip() {
        triggerHaptic(18L, 80)
        playToneBurst(freqHz = 920.0, durationMs = 45, addStatic = true, volume = 0.14f)
    }

    fun playDoorSlam() {
        triggerHaptic(60L, 210)
        playToneBurst(freqHz = 95.0, durationMs = 110, addStatic = true, volume = 0.28f)
    }

    fun playAlertPing() {
        if (disableVoiceSfx) return
        triggerHaptic(80L, 220)
        playToneBurst(freqHz = 660.0, durationMs = 130, addStatic = false, volume = 0.22f)
    }

    fun playShockZap() {
        triggerHaptic(95L, 230)
        playToneBurst(freqHz = 420.0, durationMs = 140, addStatic = true, volume = 0.26f)
    }

    fun playJumpscareStinger() {
        if (calmJumpscareAudio) {
            triggerHaptic(75L, 120)
            playToneBurst(freqHz = 330.0, durationMs = 180, addStatic = false, volume = 0.16f)
        } else {
            triggerHaptic(220L, 255)
            playToneBurst(freqHz = 190.0, durationMs = 260, addStatic = true, volume = 0.35f)
        }
    }

    private fun playToneBurst(
        freqHz: Double,
        durationMs: Int,
        addStatic: Boolean,
        volume: Float,
    ) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val sampleCount = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(sampleCount)
                for (i in 0 until sampleCount) {
                    val env = 1.0 - (i.toDouble() / sampleCount)
                    val sine = sin(2.0 * PI * freqHz * i / sampleRate)
                    val noise = if (addStatic) (Random.nextDouble() * 2.0 - 1.0) * 0.45 else 0.0
                    val sample = ((sine * 0.7 + noise) * env * volume * Short.MAX_VALUE).toInt()
                    buffer[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 40L)
                track.release()
            }
        }
    }
}
