package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.model.AgeTier
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundAndSpeechManager(context: Context) {

    private val appContext = context.applicationContext
    private val soundExecutor = Executors.newSingleThreadExecutor()
    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    @Volatile
    var isMuted: Boolean = false

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val indonesian = Locale.Builder().setLanguage("id").setRegion("ID").build()
                    val result = tts?.setLanguage(indonesian)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.setLanguage(Locale.forLanguageTag("id"))
                    }
                    tts?.setPitch(1.08f)
                    ttsReady = true
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "TTS initialization unavailable: ${e.message}")
        }
    }

    fun speak(text: String, ageTier: AgeTier = AgeTier.TUNAS) {
        speakInLanguage(text = text, localeTag = "id-ID", ageTier = ageTier)
    }

    fun speakInLanguage(text: String, localeTag: String, ageTier: AgeTier = AgeTier.TUNAS) {
        if (isMuted || text.isBlank() || !ttsReady) return
        try {
            val targetLocale = Locale.forLanguageTag(localeTag)
            val status = tts?.setLanguage(targetLocale)
            if (status == TextToSpeech.LANG_MISSING_DATA || status == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.forLanguageTag("id-ID"))
            }
            tts?.setSpeechRate(if (ageTier == AgeTier.TUNAS) 0.85f else 0.96f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ali_dila_syifa_tts")
        } catch (e: Exception) {
            Log.w(TAG, "TTS speak failed: ${e.message}")
        }
    }

    fun stopSpeech() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun playClick() = playSequence(listOf(ToneNote(520.0, 55, 0.25)))

    fun playPop() = playSequence(
        listOf(
            ToneNote(390.0, 45, 0.30),
            ToneNote(780.0, 75, 0.28)
        )
    )

    fun playCorrect() = playSequence(
        listOf(
            ToneNote(523.25, 95, 0.32),
            ToneNote(659.25, 95, 0.32),
            ToneNote(783.99, 170, 0.35)
        )
    )

    fun playWrong() = playSequence(
        listOf(
            ToneNote(260.0, 120, 0.22),
            ToneNote(210.0, 170, 0.20)
        )
    )

    fun playFanfare() = playSequence(
        listOf(
            ToneNote(523.25, 110, 0.30),
            ToneNote(659.25, 110, 0.30),
            ToneNote(783.99, 110, 0.32),
            ToneNote(1046.50, 260, 0.36)
        )
    )

    private fun playSequence(notes: List<ToneNote>) {
        if (isMuted) return
        soundExecutor.execute {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@execute
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (i / 120.0).coerceAtMost(1.0)
                        val decay = exp(-3.5 * progress)
                        val wave = sin(2.0 * PI * note.freqHz * t) * 0.75 +
                            sin(4.0 * PI * note.freqHz * t) * 0.25
                        val sample = (wave * attack * decay * note.volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = notes.sumOf { it.durationMs }.toLong() + 40L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            } catch (e: Exception) {
                Log.w(TAG, "AudioTrack playback skipped: ${e.message}")
            }
        }
    }

    fun release() {
        stopSpeech()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        soundExecutor.shutdownNow()
    }

    private data class ToneNote(val freqHz: Double, val durationMs: Int, val volume: Double)

    private companion object {
        const val TAG = "SoundAndSpeech"
    }
}
