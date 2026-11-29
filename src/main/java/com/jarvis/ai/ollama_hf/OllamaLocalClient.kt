package com.jarvis.ai.ollama_hf

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class OllamaModel(
    val name: String,
    val sizeBytes: Long,
    val parameterSize: String,
    val quantizationLevel: String,
    val modifiedAt: String
) {
    val sizeGb: Float
        get() = (sizeBytes / (1024f * 1024f * 1024f))
}

data class OllamaHealth(
    val isOnline: Boolean,
    val version: String,
    val latencyMs: Long,
    val errorMessage: String? = null
)

/**
 * Local and LAN Ollama Client.
 * Connects to Ollama running locally (Termux) or over LAN without API keys.
 */
class OllamaLocalClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun checkHealth(baseUrl: String): OllamaHealth = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trimEnd('/')
        val start = System.currentTimeMillis()
        try {
            val request = Request.Builder()
                .url("$cleanUrl/api/version")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val elapsed = System.currentTimeMillis() - start
                if (response.isSuccessful) {
                    val bodyStr = response.body?.string() ?: "{}"
                    val ver = JSONObject(bodyStr).optString("version", "unknown")
                    OllamaHealth(isOnline = true, version = ver, latencyMs = elapsed)
                } else {
                    OllamaHealth(
                        isOnline = false,
                        version = "",
                        latencyMs = elapsed,
                        errorMessage = "HTTP ${response.code}"
                    )
                }
            }
        } catch (e: Exception) {
            OllamaHealth(
                isOnline = false,
                version = "",
                latencyMs = System.currentTimeMillis() - start,
                errorMessage = e.localizedMessage ?: "Connection refused"
            )
        }
    }

    suspend fun listLocalModels(baseUrl: String): List<OllamaModel> = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trimEnd('/')
        try {
            val request = Request.Builder()
                .url("$cleanUrl/api/tags")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val bodyStr = response.body?.string() ?: return@withContext emptyList()
                val json = JSONObject(bodyStr)
                val modelsArray = json.optJSONArray("models") ?: return@withContext emptyList()

                val result = mutableListOf<OllamaModel>()
                for (i in 0 until modelsArray.length()) {
                    val m = modelsArray.getJSONObject(i)
                    val details = m.optJSONObject("details")
                    result.add(
                        OllamaModel(
                            name = m.optString("name", "unknown"),
                            sizeBytes = m.optLong("size", 0L),
                            parameterSize = details?.optString("parameter_size", "unknown") ?: "unknown",
                            quantizationLevel = details?.optString("quantization_level", "unknown") ?: "unknown",
                            modifiedAt = m.optString("modified_at", "")
                        )
                    )
                }
                result
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
