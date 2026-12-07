package com.fengfeng.notebook.ui.voice

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavRecorder(private val context: Context) {
    private var recorder: AudioRecord? = null
    private var thread: Thread? = null
    private var output: File? = null
    @Volatile private var running = false

    /** 最近一帧的音量（0~1），声浪用它做真实起伏 */
    @Volatile var amplitude: Float = 0f
        private set

    /** 实时识别用：每读一段 PCM 回调一次 */
    @Volatile var onChunk: ((ByteArray) -> Unit)? = null

    fun start(): File {
        stop()
        runCatching {
            context.cacheDir.listFiles { file ->
                file.name.startsWith("voice-") && file.name.endsWith(".wav")
            }?.forEach { runCatching { it.delete() } }
        }
        val rate = 16000
        val channel = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBuffer = AudioRecord.getMinBufferSize(rate, channel, encoding)
        val bufferSize = maxOf(minBuffer, rate / 2)
        val rec = AudioRecord(MediaRecorder.AudioSource.MIC, rate, channel, encoding, bufferSize)
        val file = File(context.cacheDir, "voice-${System.currentTimeMillis()}.wav")
        rec.startRecording()
        recorder = rec
        output = file
        running = true
        thread = Thread {
            val buffer = ByteArray(bufferSize)
            file.outputStream().use { out ->
                out.write(ByteArray(44))
                while (running) {
                    val read = rec.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        out.write(buffer, 0, read)
                        amplitude = rmsOf(buffer, read)
                        onChunk?.invoke(buffer.copyOf(read))
                    }
                }
            }
        }.also { it.start() }
        return file
    }

    /** PCM16 的均方根，压到 0~1，再做个平方让小声也不会太扁 */
    private fun rmsOf(buffer: ByteArray, length: Int): Float {
        var sum = 0.0
        var count = 0
        var i = 0
        while (i + 1 < length) {
            val sample = ((buffer[i + 1].toInt() shl 8) or (buffer[i].toInt() and 0xFF)).toShort()
            val normalized = sample / 32768.0
            sum += normalized * normalized
            count++
            i += 2
        }
        if (count == 0) return 0f
        val rms = kotlin.math.sqrt(sum / count)
        return (rms * 4.0).coerceIn(0.0, 1.0).toFloat()
    }

    fun stop(): File? {
        if (!running) return null
        running = false
        try {
            thread?.join(1000)
        } catch (_: InterruptedException) {
        }
        recorder?.runCatching {
            stop()
            release()
        }
        recorder = null
        thread = null
        val file = output ?: return null
        output = null
        runCatching { writeWavHeader(file) }
        return file
    }

    private fun writeWavHeader(file: File) {
        val dataSize = (file.length() - 44).coerceAtLeast(0)
        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write("RIFF".toByteArray(Charsets.US_ASCII))
            raf.write(intLE((36 + dataSize).toInt()))
            raf.write("WAVE".toByteArray(Charsets.US_ASCII))
            raf.write("fmt ".toByteArray(Charsets.US_ASCII))
            raf.write(intLE(16))
            raf.write(shortLE(1))
            raf.write(shortLE(1))
            raf.write(intLE(16000))
            raf.write(intLE(32000))
            raf.write(shortLE(2))
            raf.write(shortLE(16))
            raf.write("data".toByteArray(Charsets.US_ASCII))
            raf.write(intLE(dataSize.toInt()))
        }
    }

    private fun intLE(value: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    private fun shortLE(value: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value.toShort()).array()
}
