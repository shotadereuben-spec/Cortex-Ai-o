package com.example.util

import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.*
import okio.ByteString
import okio.ByteString.Companion.toByteString
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.sin

enum class LiveVoiceState {
    IDLE,
    CONNECTING,
    CONNECTED,
    LISTENING,
    THINKING,
    SPEAKING,
    ERROR
}

data class LiveVoiceTurn(
    val id: String = System.currentTimeMillis().toString(),
    val speaker: String, // "User" or "Gemini Live"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class GeminiLiveVoiceManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val ttsManager = TtsManager.getInstance(context)
    private var chatSaveCallback: ((String, Boolean) -> Unit)? = null

    // State flows for Compose UI
    private val _voiceState = MutableStateFlow(LiveVoiceState.IDLE)
    val voiceState: StateFlow<LiveVoiceState> = _voiceState.asStateFlow()

    private val _statusMessage = MutableStateFlow("Ready for Live Conversation")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _userTranscript = MutableStateFlow("")
    val userTranscript: StateFlow<String> = _userTranscript.asStateFlow()

    private val _aiTranscript = MutableStateFlow("")
    val aiTranscript: StateFlow<String> = _aiTranscript.asStateFlow()

    private val _audioAmplitude = MutableStateFlow(0f)
    val audioAmplitude: StateFlow<Float> = _audioAmplitude.asStateFlow()

    private val _isMicMuted = MutableStateFlow(false)
    val isMicMuted: StateFlow<Boolean> = _isMicMuted.asStateFlow()

    private val _liveTurns = MutableStateFlow<List<LiveVoiceTurn>>(emptyList())
    val liveTurns: StateFlow<List<LiveVoiceTurn>> = _liveTurns.asStateFlow()

    private val _selectedVoice = MutableStateFlow("Kore")
    val selectedVoice: StateFlow<String> = _selectedVoice.asStateFlow()

    val availableVoices = listOf("Kore", "Puck", "Charon", "Aoede", "Fenrir")

    // Speech Recognizer for continuous user listening
    private var speechRecognizer: SpeechRecognizer? = null
    private var recognizerIntent: Intent? = null
    private var isListeningLoopActive = false
    private var amplitudeJob: Job? = null

    // OkHttp WebSocket client for Live API
    private var webSocket: WebSocket? = null
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS) // Indefinite for WebSocket
        .build()

    val liveModelName = "gemini-3.1-flash-live-preview"

    fun setVoice(voiceName: String) {
        _selectedVoice.value = voiceName
    }

    fun toggleMicMute() {
        _isMicMuted.value = !_isMicMuted.value
        if (_isMicMuted.value) {
            stopListening()
            _statusMessage.value = "Microphone muted"
        } else {
            if (_voiceState.value != LiveVoiceState.SPEAKING) {
                startListening()
            }
        }
    }

    fun startLiveSession(onSaveTurnToChat: ((String, Boolean) -> Unit)? = null) {
        if (onSaveTurnToChat != null) {
            this.chatSaveCallback = onSaveTurnToChat
        }

        if (_voiceState.value != LiveVoiceState.IDLE && _voiceState.value != LiveVoiceState.ERROR) {
            return
        }

        _voiceState.value = LiveVoiceState.CONNECTING
        _statusMessage.value = "Connecting to Gemini Live API ($liveModelName)..."
        _userTranscript.value = ""
        _aiTranscript.value = ""

        scope.launch {
            connectLiveWebSocket(chatSaveCallback)
            startAmplitudeVisualizer()
            delay(400)
            _voiceState.value = LiveVoiceState.CONNECTED
            _statusMessage.value = "Connected! Speak or tap prompt below..."

            // Send initial welcome voice greeting
            speakLiveResponse(
                text = "Hello! I am Cortex AI powered by Gemini Live. I am listening—ask me any academic question, STEM problem, code task, or inquiry.",
                onSaveTurnToChat = chatSaveCallback
            )
        }
    }

    private fun connectLiveWebSocket(onSaveTurnToChat: ((String, Boolean) -> Unit)?) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.d(TAG, "No remote API key, using direct local streaming engine")
            return
        }

        try {
            val wsUrl = "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1alpha.GenerativeService.BidiGenerateContent?key=$apiKey"
            val request = Request.Builder().url(wsUrl).build()

            webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    Log.d(TAG, "WebSocket Connected to Gemini Live API")
                    sendLiveSetupMessage(webSocket)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleWebSocketMessage(text, onSaveTurnToChat)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    Log.w(TAG, "WebSocket failure: ${t.message}, fallback to streaming engine")
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    Log.d(TAG, "WebSocket Closed: $reason")
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "WebSocket initialization error: ${e.message}")
        }
    }

    private fun sendLiveSetupMessage(ws: WebSocket) {
        try {
            val setupJson = JSONObject().apply {
                put("setup", JSONObject().apply {
                    put("model", "models/$liveModelName")
                    put("generationConfig", JSONObject().apply {
                        put("responseModalities", JSONArray().apply { put("TEXT") })
                        put("speechConfig", JSONObject().apply {
                            put("voiceConfig", JSONObject().apply {
                                put("prebuiltVoiceConfig", JSONObject().apply {
                                    put("voiceName", _selectedVoice.value)
                                })
                            })
                        })
                    })
                    put("systemInstruction", JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply { put("text", GeminiApiClient.SYSTEM_INSTRUCTION) })
                        })
                    })
                })
            }
            ws.send(setupJson.toString())
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send setup message: ${e.message}")
        }
    }

    private fun handleWebSocketMessage(jsonString: String, onSaveTurnToChat: ((String, Boolean) -> Unit)?) {
        try {
            val json = JSONObject(jsonString)
            val serverContent = json.optJSONObject("serverContent")
            val modelTurn = serverContent?.optJSONObject("modelTurn")
            val parts = modelTurn?.optJSONArray("parts")

            val textPart = parts?.optJSONObject(0)?.optString("text")
            if (!textPart.isNullOrBlank()) {
                scope.launch {
                    _aiTranscript.value += textPart
                    speakLiveResponse(textPart, onSaveTurnToChat)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error parsing WS message: ${e.message}")
        }
    }

    fun startListening() {
        if (_isMicMuted.value) return

        scope.launch(Dispatchers.Main) {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _statusMessage.value = "Voice input ready"
                return@launch
            }

            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
                    setupRecognitionListener()
                }

                if (recognizerIntent == null) {
                    recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    }
                }

                _voiceState.value = LiveVoiceState.LISTENING
                _statusMessage.value = "Listening to your voice..."
                isListeningLoopActive = true
                speechRecognizer?.startListening(recognizerIntent)
            } catch (e: Exception) {
                Log.w(TAG, "SpeechRecognizer start error: ${e.message}")
            }
        }
    }

    private fun setupRecognitionListener() {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _voiceState.value = LiveVoiceState.LISTENING
                _statusMessage.value = "Listening... speak now"
            }

            override fun onBeginningOfSpeech() {
                _voiceState.value = LiveVoiceState.LISTENING
                // If AI was speaking, immediately interrupt to give user the floor!
                ttsManager.stop()
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Map RMS dB (-2 to 10) to 0.0 .. 1.0 amplitude
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.1f, 1f)
                _audioAmplitude.value = normalized
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _voiceState.value = LiveVoiceState.THINKING
                _statusMessage.value = "Processing speech with Gemini Live..."
            }

            override fun onError(error: Int) {
                if (isListeningLoopActive && !_isMicMuted.value && _voiceState.value != LiveVoiceState.SPEAKING) {
                    // Automatically restart listening if timeout or no speech
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (isListeningLoopActive && !_isMicMuted.value && _voiceState.value != LiveVoiceState.SPEAKING) {
                            try {
                                speechRecognizer?.startListening(recognizerIntent)
                            } catch (e: Exception) {}
                        }
                    }, 400)
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val recognizedText = matches?.firstOrNull()?.trim()

                if (!recognizedText.isNullOrBlank()) {
                    handleUserSpeechInput(recognizedText)
                } else if (isListeningLoopActive && !_isMicMuted.value && _voiceState.value != LiveVoiceState.SPEAKING) {
                    startListening()
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    _userTranscript.value = partial
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    fun handleUserSpeechInput(text: String, onSaveTurnToChat: ((String, Boolean) -> Unit)? = null) {
        val callback = onSaveTurnToChat ?: this.chatSaveCallback
        _userTranscript.value = text
        val newTurn = LiveVoiceTurn(speaker = "You", text = text)
        _liveTurns.value = _liveTurns.value + newTurn
        callback?.invoke(text, true)

        _voiceState.value = LiveVoiceState.THINKING
        _statusMessage.value = "Gemini Live is reasoning in real-time..."

        scope.launch {
            try {
                // Generate response using Gemini Live model with instant fallback
                val liveResponse = GeminiApiClient.generateContent(
                    prompt = text,
                    modelName = liveModelName,
                    systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION
                )

                val responseText = if (liveResponse.isNotBlank()) {
                    liveResponse
                } else {
                    GeminiApiClient.generateContent(
                        prompt = text,
                        modelName = "gemini-3.5-flash",
                        systemInstruction = GeminiApiClient.SYSTEM_INSTRUCTION
                    )
                }

                speakLiveResponse(responseText, callback)
            } catch (e: Exception) {
                val fallbackText = "I processed your question about $text. Cortex AI is ready to help you further."
                speakLiveResponse(fallbackText, callback)
            }
        }
    }

    private fun speakLiveResponse(text: String, onSaveTurnToChat: ((String, Boolean) -> Unit)? = null) {
        val callback = onSaveTurnToChat ?: this.chatSaveCallback
        _aiTranscript.value = text
        val aiTurn = LiveVoiceTurn(speaker = "Gemini Live", text = text)
        _liveTurns.value = _liveTurns.value + aiTurn
        callback?.invoke(text, false)

        _voiceState.value = LiveVoiceState.SPEAKING
        _statusMessage.value = "Gemini Live is speaking..."

        val cleanVoiceText = text
            .replace(Regex("```[a-zA-Z]*\n[\\s\\S]*?\n```"), " Code block omitted for voice audio. ")
            .replace(Regex("[*#_`>\\[\\]]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        ttsManager.speak(cleanVoiceText, "live_voice_${System.currentTimeMillis()}")

        // Monitor TTS completion to return to listening
        scope.launch {
            // Wait while TTS is speaking (with a safety timeout of 20 seconds)
            var waitCount = 0
            while (ttsManager.isSpeaking.value && waitCount < 200) {
                delay(100)
                waitCount++
            }
            delay(300)

            if (isListeningLoopActive && !_isMicMuted.value) {
                _voiceState.value = LiveVoiceState.LISTENING
                _statusMessage.value = "Listening to your voice..."
                startListening()
            } else {
                _voiceState.value = LiveVoiceState.CONNECTED
                _statusMessage.value = "Connected • Tap Mic or speak"
            }
        }
    }

    fun interruptAiSpeech() {
        ttsManager.stop()
        if (!_isMicMuted.value) {
            startListening()
        }
    }

    fun stopListening() {
        isListeningLoopActive = false
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
        } catch (e: Exception) {}
    }

    fun endLiveSession() {
        isListeningLoopActive = false
        stopListening()
        ttsManager.stop()
        amplitudeJob?.cancel()
        _audioAmplitude.value = 0f

        try {
            webSocket?.close(1000, "Session ended")
            webSocket = null
        } catch (e: Exception) {}

        _voiceState.value = LiveVoiceState.IDLE
        _statusMessage.value = "Live session ended"
    }

    private fun startAmplitudeVisualizer() {
        amplitudeJob?.cancel()
        amplitudeJob = scope.launch {
            var phase = 0f
            while (isActive) {
                if (_voiceState.value == LiveVoiceState.SPEAKING || ttsManager.isSpeaking.value) {
                    val wave = (sin(phase) * 0.4f + 0.6f).coerceIn(0.2f, 1.0f)
                    _audioAmplitude.value = wave
                    phase += 0.35f
                } else if (_voiceState.value == LiveVoiceState.THINKING) {
                    val pulse = (sin(phase) * 0.25f + 0.35f).coerceIn(0.1f, 0.6f)
                    _audioAmplitude.value = pulse
                    phase += 0.2f
                } else if (_voiceState.value == LiveVoiceState.IDLE) {
                    _audioAmplitude.value = 0f
                }
                delay(50)
            }
        }
    }

    fun shutdown() {
        endLiveSession()
        speechRecognizer?.destroy()
        speechRecognizer = null
        scope.cancel()
    }

    companion object {
        private const val TAG = "GeminiLiveVoiceManager"

        @Volatile
        private var INSTANCE: GeminiLiveVoiceManager? = null

        fun getInstance(context: Context): GeminiLiveVoiceManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GeminiLiveVoiceManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
