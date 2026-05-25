package com.dualframe.pro.core.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.log10

@Singleton
class AudioMonitor @Inject constructor() {
    private val _levelDb = MutableStateFlow(-60f)
    val levelDb: StateFlow<Float> = _levelDb.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var isMonitoring = false

    fun startMonitoring() {
        if (isMonitoring) return
        try {
            val sampleRate = 44100
            val bufferSize = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
            audioRecord?.startRecording()
            isMonitoring = true

            Thread {
                val buffer = ShortArray(bufferSize)
                while (isMonitoring) {
                    val read = audioRecord?.read(buffer, 0, bufferSize) ?: break
                    if (read > 0) {
                        val amplitude = buffer.take(read).map { abs(it.toInt()) }.average()
                        val db = if (amplitude > 0) 20 * log10(amplitude / 32768.0).toFloat() else -60f
                        _levelDb.value = db.coerceIn(-60f, 0f)
                    }
                }
            }.start()
        } catch (e: Exception) {
            Timber.e(e, "Audio monitor start failed")
        }
    }

    fun stopMonitoring() {
        isMonitoring = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        _levelDb.value = -60f
    }
}
