package com.example.audio

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.util.Base64
import com.example.permissions.PermissionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

data class VoiceCommsState(
    val isCapturing: Boolean = false,
    val isMuted: Boolean = true,
    val micLevel: Float = 0f,
    val isSpeakerphone: Boolean = true,
    val audioError: String? = null,
)

class VoiceCommsController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(VoiceCommsState())
    val state: StateFlow<VoiceCommsState> = _state.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var captureJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    fun setSpeakerphone(enabled: Boolean) {
        runCatching {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val targetType = if (enabled) {
                    android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                } else {
                    android.media.AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                }
                val device = audioManager.availableCommunicationDevices.firstOrNull { it.type == targetType }
                if (device != null) {
                    audioManager.setCommunicationDevice(device)
                }
            } else {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = enabled
            }
        }
        _state.value = _state.value.copy(isSpeakerphone = enabled)
    }

    @SuppressLint("MissingPermission")
    fun startTransmit(
        onVoiceFrame: (level: Float, base64Pcm: String) -> Unit,
    ) {
        if (!PermissionManager.hasMicrophonePermission(context)) {
            _state.value = _state.value.copy(
                isCapturing = false,
                isMuted = true,
                micLevel = 0f,
                audioError = "Microphone permission is required for voice chat.",
            )
            return
        }
        if (captureJob?.isActive == true) return

        requestCommunicationAudioFocus()
        setSpeakerphone(_state.value.isSpeakerphone)

        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            .coerceAtLeast(2048)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                sampleRate,
                channelConfig,
                audioFormat,
                minBuf * 2,
            )
        } catch (e: SecurityException) {
            _state.value = _state.value.copy(
                audioError = "Microphone permission denied by OS.",
            )
            return
        } catch (e: IllegalArgumentException) {
            _state.value = _state.value.copy(
                audioError = "Audio input hardware unavailable.",
            )
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            _state.value = _state.value.copy(
                isCapturing = false,
                isMuted = true,
                audioError = "Microphone hardware failed to initialize on this device.",
            )
            return
        }

        audioRecord = recorder
        recorder.startRecording()
        _state.value = _state.value.copy(
            isCapturing = true,
            isMuted = false,
            audioError = null,
        )

        captureJob = scope.launch {
            val shortBuffer = ShortArray(640) // 40ms frame at 16kHz
            val byteBuffer = ByteArray(shortBuffer.size * 2)
            while (isActive) {
                val readCount = recorder.read(shortBuffer, 0, shortBuffer.size)
                if (readCount > 0) {
                    var sumSquares = 0.0
                    for (i in 0 until readCount) {
                        val s = shortBuffer[i].toDouble()
                        sumSquares += s * s
                        byteBuffer[i * 2] = (shortBuffer[i].toInt() and 0xFF).toByte()
                        byteBuffer[i * 2 + 1] = ((shortBuffer[i].toInt() shr 8) and 0xFF).toByte()
                    }
                    val rms = sqrt(sumSquares / readCount)
                    val normalizedLevel = (rms / 6500.0).toFloat().coerceIn(0f, 1f)
                    _state.value = _state.value.copy(micLevel = normalizedLevel)

                    val encoded = Base64.encodeToString(byteBuffer, 0, readCount * 2, Base64.NO_WRAP)
                    onVoiceFrame(normalizedLevel, encoded)
                }
            }
        }
    }

    fun stopTransmit() {
        captureJob?.cancel()
        captureJob = null
        runCatching {
            audioRecord?.stop()
            audioRecord?.release()
        }
        audioRecord = null
        abandonAudioFocus()
        _state.value = _state.value.copy(
            isCapturing = false,
            isMuted = true,
            micLevel = 0f,
        )
    }

    private fun requestCommunicationAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_VOICE_CALL,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
            )
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }

    fun release() {
        stopTransmit()
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            }
            audioManager.mode = AudioManager.MODE_NORMAL
        }
    }
}
