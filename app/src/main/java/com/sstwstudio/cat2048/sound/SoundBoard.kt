package com.sstwstudio.cat2048.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Short tones synthesized at runtime. Nothing is fetched from the network.
 */
class SoundBoard(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val ready = mutableSetOf<Int>()
    private var slideId = 0
    private var unlockId = 0
    private var winId = 0
    private val mergeIds = mutableMapOf<Int, Int>()

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) ready += sampleId
        }
        val dir = File(context.cacheDir, "cat2048-sfx").apply { mkdirs() }
        slideId = load(dir, "slide.wav", tone(280.0, 55, 0.18, harmonic = 0.05))
        unlockId = load(dir, "unlock.wav", sequence(listOf(659.25 to 80, 880.0 to 80, 1174.66 to 140), 0.30))
        winId = load(
            dir,
            "win.wav",
            sequence(listOf(523.25 to 110, 659.25 to 110, 783.99 to 110, 1046.50 to 180), 0.34),
        )
        MERGE_NOTES.forEach { (value, freq) ->
            val chime = sequence(listOf(freq to 70, freq * 1.5 to 120), 0.30)
            mergeIds[value] = load(dir, "merge-$value.wav", chime)
        }
    }

    fun playSlide() = play(slideId)

    fun playMerge(value: Int) {
        val key = MERGE_NOTES.keys.filter { it <= value }.maxOrNull() ?: return
        play(mergeIds[key] ?: return)
    }

    fun playUnlock() = play(unlockId)

    fun playWin() = play(winId)

    fun release() {
        pool.release()
    }

    private fun play(id: Int) {
        if (id == 0 || id !in ready) return
        pool.play(id, 0.85f, 0.85f, 1, 0, 1f)
    }

    private fun load(dir: File, name: String, samples: ShortArray): Int {
        return try {
            val file = File(dir, name)
            file.writeBytes(wav(samples))
            pool.load(file.absolutePath, 1)
        } catch (_: Exception) {
            0
        }
    }

    private companion object {
        const val SAMPLE_RATE = 22050

        val MERGE_NOTES = linkedMapOf(
            4 to 523.25,
            8 to 587.33,
            16 to 659.25,
            32 to 739.99,
            64 to 830.61,
            128 to 932.33,
            256 to 1046.50,
            512 to 1174.66,
            1024 to 1318.51,
            2048 to 1567.98,
        )

        fun sequence(notes: List<Pair<Double, Int>>, volume: Double): ShortArray {
            val parts = notes.map { (freq, ms) -> tone(freq, ms, volume) }
            val total = parts.sumOf { it.size }
            val out = ShortArray(total)
            var offset = 0
            for (part in parts) {
                part.copyInto(out, offset)
                offset += part.size
            }
            return out
        }

        fun tone(freq: Double, durationMs: Int, volume: Double, harmonic: Double = 0.16): ShortArray {
            val count = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
            val samples = ShortArray(count)
            for (index in 0 until count) {
                val time = index.toDouble() / SAMPLE_RATE
                val attack = (index / (SAMPLE_RATE * 0.008)).coerceAtMost(1.0)
                val decay = exp(-4.4 * index / count)
                val raw = sin(2.0 * PI * freq * time) + harmonic * sin(2.0 * PI * freq * 2.0 * time)
                val mixed = raw / (1.0 + harmonic)
                val value = (mixed * attack * decay * volume).coerceIn(-1.0, 1.0)
                samples[index] = (value * 32767.0).toInt().toShort()
            }
            return samples
        }

        fun wav(samples: ShortArray): ByteArray {
            val dataBytes = samples.size * 2
            val buffer = ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
            buffer.put(byteArrayOf('R'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 'F'.code.toByte()))
            buffer.putInt(36 + dataBytes)
            buffer.put(byteArrayOf('W'.code.toByte(), 'A'.code.toByte(), 'V'.code.toByte(), 'E'.code.toByte()))
            buffer.put(byteArrayOf('f'.code.toByte(), 'm'.code.toByte(), 't'.code.toByte(), ' '.code.toByte()))
            buffer.putInt(16)
            buffer.putShort(1)
            buffer.putShort(1)
            buffer.putInt(SAMPLE_RATE)
            buffer.putInt(SAMPLE_RATE * 2)
            buffer.putShort(2)
            buffer.putShort(16)
            buffer.put(byteArrayOf('d'.code.toByte(), 'a'.code.toByte(), 't'.code.toByte(), 'a'.code.toByte()))
            buffer.putInt(dataBytes)
            for (sample in samples) buffer.putShort(sample)
            return buffer.array()
        }
    }
}
