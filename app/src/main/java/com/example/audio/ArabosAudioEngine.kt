package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.AudioPlaybackSource
import com.example.model.AudioPlayerState
import com.example.model.AudioSettings
import com.example.model.VoiceCharacter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale

private const val TAG = "ArabosAudioEngine"
private const val AI_TTS_TIMEOUT_MS = 12_000L
private const val MAX_CHUNK_CHARS = 185

class ArabosAudioEngine(private val context: Context) {

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private var currentSettings: AudioSettings = AudioSettings()
    private var chunks: List<String> = emptyList()
    private var currentTitle: String = ""
    private var currentCharacter: VoiceCharacter = VoiceCharacter.ZAID
    private var currentChunkIndex: Int = 0
    private var playbackJob: Job? = null
    private var prefetchJob: Job? = null

    private var mediaPlayer: MediaPlayer? = null
    private var localTts: TextToSpeech? = null
    private var isLocalTtsReady: Boolean = false
    private var ttsDeferred: CompletableDeferred<Boolean>? = null
    private var utteranceDeferred: CompletableDeferred<Unit>? = null

    private val cacheDir: File by lazy {
        File(context.cacheDir, "arabos_tts_cache").apply { mkdirs() }
    }

    // Lazily initialized Firebase AI Logic TTS model (gemini-3.1-flash-tts-preview)
    private val aiTtsModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
            }
        )
    }

    init {
        initLocalTts()
    }

    private fun initLocalTts() {
        val ready = CompletableDeferred<Boolean>()
        ttsDeferred = ready
        localTts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val tts = localTts
                val arSa = Locale("ar", "SA")
                val arGeneric = Locale("ar")
                val resSa = tts?.setLanguage(arSa) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (resSa == TextToSpeech.LANG_MISSING_DATA || resSa == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(arGeneric)
                }
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) {
                        utteranceDeferred?.complete(Unit)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        utteranceDeferred?.complete(Unit)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        utteranceDeferred?.complete(Unit)
                    }
                })
                isLocalTtsReady = true
                ready.complete(true)
            } else {
                Log.w(TAG, "Local Android TTS initialization failed with status=$status")
                isLocalTtsReady = false
                ready.complete(false)
            }
        }
    }

    fun updateSettings(settings: AudioSettings) {
        currentSettings = settings
        _state.update { it.copy(speed = settings.speechSpeed) }
        applyLiveSpeed(settings.speechSpeed)
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.4f)
        currentSettings = currentSettings.copy(speechSpeed = clamped)
        _state.update { it.copy(speed = clamped) }
        applyLiveSpeed(clamped)
    }

    private fun applyLiveSpeed(speed: Float) {
        try {
            val mp = mediaPlayer
            if (mp != null && mp.isPlaying) {
                mp.playbackParams = PlaybackParams().setSpeed(speed)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to update live MediaPlayer speed", e)
        }
    }

    fun speak(text: String, character: VoiceCharacter, title: String = character.arabicName) {
        val cleaned = normalizeArabicForSpeech(text)
        if (cleaned.isBlank()) return

        stopInternal(resetUi = false)

        chunks = splitArabicIntoStableChunks(cleaned)
        currentCharacter = character
        currentTitle = title
        currentChunkIndex = 0

        _state.value = AudioPlayerState(
            isPlaying = true,
            isPaused = false,
            isLoading = false,
            activeCharacter = character,
            activeTitle = title,
            currentChunkIndex = 0,
            totalChunks = chunks.size,
            source = AudioPlaybackSource.NONE,
            speed = currentSettings.speechSpeed,
            statusNote = null
        )

        startQueueFrom(0)
    }

    fun pause() {
        val current = _state.value
        if (!current.isPlaying || current.isPaused) return

        val mp = mediaPlayer
        if (mp != null && mp.isPlaying) {
            try {
                mp.pause()
                _state.update { it.copy(isPaused = true, isPlaying = false) }
                return
            } catch (e: Exception) {
                Log.w(TAG, "MediaPlayer pause failed; stopping chunk cleanly", e)
            }
        }

        // For local TTS, stop current chunk cleanly so resume restarts from currentChunkIndex
        playbackJob?.cancel()
        prefetchJob?.cancel()
        localTts?.stop()
        utteranceDeferred?.complete(Unit)
        _state.update { it.copy(isPaused = true, isPlaying = false, isLoading = false) }
    }

    fun resume() {
        val current = _state.value
        if (!current.isPaused || chunks.isEmpty()) return

        val mp = mediaPlayer
        if (mp != null && !mp.isPlaying) {
            try {
                mp.playbackParams = PlaybackParams().setSpeed(currentSettings.speechSpeed)
                mp.start()
                _state.update { it.copy(isPaused = false, isPlaying = true) }
                return
            } catch (e: Exception) {
                Log.w(TAG, "MediaPlayer resume failed; restarting from chunk $currentChunkIndex", e)
                releaseMediaPlayer()
            }
        }

        _state.update { it.copy(isPaused = false, isPlaying = true) }
        startQueueFrom(currentChunkIndex.coerceIn(0, chunks.lastIndex))
    }

    fun togglePlayPause() {
        val current = _state.value
        when {
            current.isPlaying -> pause()
            current.isPaused -> resume()
            chunks.isNotEmpty() -> {
                _state.update { it.copy(isPlaying = true, isPaused = false) }
                startQueueFrom(0)
            }
        }
    }

    fun stop() {
        stopInternal(resetUi = true)
    }

    fun clearAudioCache(): Int {
        val files = cacheDir.listFiles().orEmpty()
        var deleted = 0
        files.forEach { if (it.delete()) deleted++ }
        return deleted
    }

    fun cachedFileCount(): Int = cacheDir.listFiles()?.size ?: 0

    private fun stopInternal(resetUi: Boolean) {
        playbackJob?.cancel()
        playbackJob = null
        prefetchJob?.cancel()
        prefetchJob = null
        releaseMediaPlayer()
        localTts?.stop()
        utteranceDeferred?.complete(Unit)
        utteranceDeferred = null

        if (resetUi) {
            _state.update {
                AudioPlayerState(
                    isPlaying = false,
                    isPaused = false,
                    isLoading = false,
                    activeCharacter = it.activeCharacter,
                    activeTitle = "",
                    currentChunkIndex = 0,
                    totalChunks = 0,
                    source = AudioPlaybackSource.NONE,
                    speed = currentSettings.speechSpeed,
                    statusNote = null
                )
            }
        }
    }

    private fun startQueueFrom(startIndex: Int) {
        playbackJob?.cancel()
        playbackJob = engineScope.launch {
            try {
                for (index in startIndex until chunks.size) {
                    if (!isActive) break
                    currentChunkIndex = index
                    val chunkText = chunks[index]
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isPaused = false,
                            currentChunkIndex = index,
                            totalChunks = chunks.size
                        )
                    }

                    // Prefetch the next chunk in parallel when AI voices are active & online
                    if (index + 1 < chunks.size && currentSettings.useAiVoicesWhenOnline && isOnline()) {
                        prefetchChunk(chunks[index + 1], currentCharacter)
                    }

                    val cacheFile = cacheFileFor(currentCharacter, chunkText)
                    val playedWithAi = when {
                        cacheFile.exists() && cacheFile.length() > 100L -> {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    source = AudioPlaybackSource.AI_CACHED,
                                    statusNote = null
                                )
                            }
                            playAudioFile(cacheFile)
                        }
                        currentSettings.useAiVoicesWhenOnline && isOnline() -> {
                            _state.update { it.copy(isLoading = true) }
                            val synthesized = synthesizeWithAiAndCache(chunkText, currentCharacter, cacheFile)
                            _state.update { it.copy(isLoading = false) }
                            if (synthesized != null) {
                                _state.update {
                                    it.copy(
                                        source = AudioPlaybackSource.AI_LIVE,
                                        statusNote = null
                                    )
                                }
                                playAudioFile(synthesized)
                            } else {
                                false
                            }
                        }
                        else -> false
                    }

                    if (!playedWithAi && isActive) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                source = AudioPlaybackSource.LOCAL_TTS,
                                statusNote = if (!isOnline()) "وضع عدم الاتصال: قراءة محلية فورية" else null
                            )
                        }
                        speakChunkLocally(chunkText, currentCharacter)
                    }
                }

                // Completed all chunks naturally
                if (isActive && !_state.value.isPaused) {
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isPaused = false,
                            isLoading = false,
                            currentChunkIndex = chunks.size
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Playback queue error", e)
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isPaused = false,
                        isLoading = false,
                        statusNote = "تعذّر تشغيل الصوت مؤقتاً"
                    )
                }
            }
        }
    }

    private fun prefetchChunk(chunkText: String, character: VoiceCharacter) {
        prefetchJob?.cancel()
        prefetchJob = engineScope.launch(Dispatchers.IO) {
            val file = cacheFileFor(character, chunkText)
            if (!file.exists() || file.length() <= 100L) {
                synthesizeWithAiAndCache(chunkText, character, file)
            }
        }
    }

    private suspend fun synthesizeWithAiAndCache(
        chunkText: String,
        character: VoiceCharacter,
        targetFile: File
    ): File? = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append(character.aiVoiceDirection)
                append(" Read the following Arabic text clearly and faithfully with every diacritic and natural punctuation pause, without adding any extra words:\n")
                append(chunkText)
            }
            val response = withTimeout(AI_TTS_TIMEOUT_MS) {
                aiTtsModel.generateContent(prompt)
            }
            val audioPart = response.candidates
                .firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull { it.mimeType.startsWith("audio/", ignoreCase = true) }
                ?: return@withContext null

            val rawBytes = audioPart.inlineData
            if (rawBytes.isEmpty()) return@withContext null

            val playableBytes = ensurePlayableAudioContainer(rawBytes, audioPart.mimeType)
            val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            FileOutputStream(tmpFile).use { it.write(playableBytes) }
            if (tmpFile.renameTo(targetFile)) targetFile else tmpFile
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "AI TTS timed out; falling back to instant local Arabic TTS")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AI TTS unavailable (${e.message}); falling back to local Arabic TTS")
            null
        }
    }

    private suspend fun playAudioFile(file: File): Boolean {
        val done = CompletableDeferred<Boolean>()
        releaseMediaPlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { player ->
                    try {
                        player.playbackParams = PlaybackParams().setSpeed(currentSettings.speechSpeed)
                    } catch (e: Exception) {
                        Log.w(TAG, "Speed param skipped", e)
                    }
                    player.start()
                }
                setOnCompletionListener {
                    done.complete(true)
                }
                setOnErrorListener { _, _, _ ->
                    done.complete(false)
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
            return done.await()
        } catch (e: CancellationException) {
            releaseMediaPlayer()
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "MediaPlayer failed for cached file", e)
            releaseMediaPlayer()
            return false
        } finally {
            releaseMediaPlayer()
        }
    }

    private suspend fun speakChunkLocally(chunkText: String, character: VoiceCharacter) {
        if (!isLocalTtsReady) {
            val initialized = withTimeoutOrNullSafe(2500L) { ttsDeferred?.await() } ?: false
            if (!initialized) return
        }
        val tts = localTts ?: return

        configureLocalTtsForCharacter(tts, character)

        val done = CompletableDeferred<Unit>()
        utteranceDeferred = done
        val utteranceId = "arabos_${System.nanoTime()}"
        val res = tts.speak(chunkText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            done.complete(Unit)
            return
        }
        try {
            done.await()
        } catch (e: CancellationException) {
            tts.stop()
            throw e
        }
    }

    private fun configureLocalTtsForCharacter(tts: TextToSpeech, character: VoiceCharacter) {
        try {
            val arabicVoices = tts.voices
                ?.filter { it.locale?.language.equals("ar", ignoreCase = true) && !it.isNetworkConnectionRequired }
                .orEmpty()
                .ifEmpty {
                    tts.voices?.filter { it.locale?.language.equals("ar", ignoreCase = true) }.orEmpty()
                }

            if (arabicVoices.isNotEmpty()) {
                val chosen = if (character.preferFemaleVoice) {
                    arabicVoices.firstOrNull { voice ->
                        val n = voice.name.lowercase(Locale.ROOT)
                        n.contains("female") || n.contains("ar-xa-x-arz") || n.contains("ar-xa-x-arc") || n.contains("f00")
                    } ?: arabicVoices.first()
                } else {
                    arabicVoices.firstOrNull { voice ->
                        val n = voice.name.lowercase(Locale.ROOT)
                        n.contains("male") || n.contains("ar-xa-x-ard") || n.contains("ar-xa-x-are") || n.contains("m00")
                    } ?: arabicVoices.last()
                }
                tts.voice = chosen
            }
        } catch (e: Exception) {
            Log.w(TAG, "Voice selection skipped", e)
        }

        tts.setPitch(character.localPitch)
        val effectiveRate = (currentSettings.speechSpeed * character.localRateFactor).coerceIn(0.65f, 1.55f)
        tts.setSpeechRate(effectiveRate)
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    private fun cacheFileFor(character: VoiceCharacter, text: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${character.id}|$text".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(cacheDir, "${character.id}_$digest.wav")
    }

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun ensurePlayableAudioContainer(bytes: ByteArray, mimeType: String): ByteArray {
        val isAlreadyContainer = bytes.size >= 4 && (
            (bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() && bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte()) ||
                (bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) ||
                (bytes[0] == 'O'.code.toByte() && bytes[1] == 'g'.code.toByte() && bytes[2] == 'g'.code.toByte()) ||
                ((bytes[0].toInt() and 0xFF) == 0xFF && (bytes[1].toInt() and 0xE0) == 0xE0)
            )
        if (isAlreadyContainer) return bytes

        // Wrap raw L16 PCM from Gemini TTS into a standard RIFF/WAV header
        val sampleRate = Regex("rate=(\\d+)").find(mimeType)?.groupValues?.get(1)?.toIntOrNull() ?: 24_000
        return wrapPcmAsWav(pcmData = bytes, sampleRate = sampleRate, channels = 1, bitsPerSample = 16)
    }

    private fun wrapPcmAsWav(
        pcmData: ByteArray,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val chunkSize = 36 + dataSize

        val out = ByteArrayOutputStream(44 + dataSize)
        fun writeAscii(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
            out.write((v shr 16) and 0xFF)
            out.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            out.write(v and 0xFF)
            out.write((v shr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLE(chunkSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(channels)
        writeIntLE(sampleRate)
        writeIntLE(byteRate)
        writeShortLE(blockAlign)
        writeShortLE(bitsPerSample)
        writeAscii("data")
        writeIntLE(dataSize)
        out.write(pcmData)
        return out.toByteArray()
    }

    private suspend fun <T> withTimeoutOrNullSafe(timeMillis: Long, block: suspend () -> T): T? =
        try {
            withTimeout(timeMillis) { block() }
        } catch (_: TimeoutCancellationException) {
            null
        }

    fun release() {
        stopInternal(resetUi = false)
        localTts?.shutdown()
        localTts = null
        engineScope.cancel()
    }

    companion object {
        fun normalizeArabicForSpeech(input: String): String {
            return input
                .replace("ـ", "") // Strip decorative tatweel so TTS reads words cleanly
                .replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun splitArabicIntoStableChunks(text: String): List<String> {
            val rawSentences = text
                .split(Regex("(?<=[.!؟؛:\\n])\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val result = mutableListOf<String>()
            for (sentence in rawSentences) {
                if (sentence.length <= MAX_CHUNK_CHARS) {
                    result.add(sentence)
                } else {
                    // Sub-split long sentences gently at Arabic commas so playback never truncates
                    val subParts = sentence.split(Regex("(?<=،)\\s+"))
                    val buffer = StringBuilder()
                    for (part in subParts) {
                        if (buffer.isNotEmpty() && buffer.length + part.length + 1 > MAX_CHUNK_CHARS) {
                            result.add(buffer.toString().trim())
                            buffer.clear()
                        }
                        if (buffer.isNotEmpty()) buffer.append(' ')
                        buffer.append(part)
                    }
                    if (buffer.isNotEmpty()) {
                        result.add(buffer.toString().trim())
                    }
                }
            }
            return result.ifEmpty { listOf(text) }
        }
    }
}
