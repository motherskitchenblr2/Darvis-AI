package com.darvis.ai.api

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class StreamingEvent {
    data class Token(val text: String) : StreamingEvent()
    data class Completed(val fullText: String) : StreamingEvent()
    data class Error(val throwable: Throwable) : StreamingEvent()
}

/**
 * Multi-Modal Streaming Gateway for Voice LLMs.
 * Connects to OpenAI Audio, Gemini Live, Groq, Ollama, and custom endpoints.
 * Leverages already-bundled OkHttp3 SSE (Ponytail compliant).
 */
class MultiModalApiGateway(
    private val scope: CoroutineScope
) {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val sseFactory = EventSources.createFactory(okHttpClient)

    private val _activeProfile = MutableStateFlow(ApiProfile.PRESET_GROQ)
    val activeProfile: StateFlow<ApiProfile> = _activeProfile.asStateFlow()

    fun updateProfile(profile: ApiProfile) {
        _activeProfile.value = profile
    }

    /**
     * Send user prompt and stream back tokens.
     */
    fun streamChatCompletion(
        userPrompt: String,
        conversationHistory: List<Pair<String, String>> = emptyList(),
        onToken: ((String) -> Unit)? = null
    ): Flow<StreamingEvent> = callbackFlow {
        val profile = _activeProfile.value
        val fullAccumulated = StringBuilder()

        val jsonBody = JSONObject().apply {
            put("model", profile.modelId)
            put("temperature", profile.temperature)
            put("max_tokens", profile.maxTokens)
            put("stream", true)

            val messages = JSONArray()
            // System instruction
            messages.put(JSONObject().apply {
                put("role", "system")
                put("content", profile.systemPrompt)
            })
            // History
            for ((role, content) in conversationHistory) {
                messages.put(JSONObject().apply {
                    put("role", role)
                    put("content", content)
                })
            }
            // User current message
            messages.put(JSONObject().apply {
                put("role", "user")
                put("content", userPrompt)
            })
            put("messages", messages)
        }

        val endpointUrl = if (profile.baseUrl.endsWith("/chat/completions")) {
            profile.baseUrl
        } else {
            "${profile.baseUrl.trimEnd('/')}/chat/completions"
        }

        val requestBuilder = Request.Builder()
            .url(endpointUrl)
            .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .addHeader("Accept", "text/event-stream")

        if (profile.apiKey.isNotBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer ${profile.apiKey}")
        }

        val eventSource = sseFactory.newEventSource(
            requestBuilder.build(),
            object : EventSourceListener() {
                override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                    if (data == "[DONE]") {
                        trySend(StreamingEvent.Completed(fullAccumulated.toString()))
                        close()
                        return
                    }
                    try {
                        val json = JSONObject(data)
                        val choices = json.optJSONArray("choices")
                        if (choices != null && choices.length() > 0) {
                            val delta = choices.getJSONObject(0).optJSONObject("delta")
                            val content = delta?.optString("content", "") ?: ""
                            if (content.isNotEmpty()) {
                                fullAccumulated.append(content)
                                onToken?.invoke(content)
                                trySend(StreamingEvent.Token(content))
                            }
                        }
                    } catch (e: Exception) {
                        // ignore malformed ping or comment lines
                    }
                }

                override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) {
                    val err = t ?: RuntimeException("HTTP ${response?.code}: ${response?.message}")
                    trySend(StreamingEvent.Error(err))
                    close(err)
                }

                override fun onClosed(eventSource: EventSource) {
                    if (fullAccumulated.isNotEmpty()) {
                        trySend(StreamingEvent.Completed(fullAccumulated.toString()))
                    }
                    close()
                }
            }
        )

        awaitClose {
            eventSource.cancel()
        }
    }
}
