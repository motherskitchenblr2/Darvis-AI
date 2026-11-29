package com.darvis.ai.api

enum class ApiProvider {
    OPENAI_COMPATIBLE,
    GROQ_ULTRA_LOW_LATENCY,
    GEMINI_MULTIMODAL_LIVE,
    LOCAL_OLLAMA,
    CUSTOM_PROXY
}

data class ApiProfile(
    val id: String,
    val name: String,
    val provider: ApiProvider,
    val baseUrl: String,
    val apiKey: String = "",
    val modelId: String,
    val systemPrompt: String = "You are DARVIS, an ultra-intelligent, concise on-device AI assistant. Respond crisply without fluff.",
    val temperature: Float = 0.7f,
    val maxTokens: Int = 1024,
    val isStreamingEnabled: Boolean = true,
    val isVoiceDirectOutput: Boolean = true
) {
    companion object {
        val PRESET_GROQ = ApiProfile(
            id = "groq_default",
            name = "Groq Cloud (Sub-200ms Voice LLM)",
            provider = ApiProvider.GROQ_ULTRA_LOW_LATENCY,
            baseUrl = "https://api.groq.com/openai/v1",
            modelId = "llama-3.3-70b-versatile"
        )

        val PRESET_OPENAI = ApiProfile(
            id = "openai_audio",
            name = "OpenAI Audio Preview",
            provider = ApiProvider.OPENAI_COMPATIBLE,
            baseUrl = "https://api.openai.com/v1",
            modelId = "gpt-4o-mini"
        )

        val PRESET_GEMINI = ApiProfile(
            id = "gemini_flash",
            name = "Google Gemini 2.0 Flash Live",
            provider = ApiProvider.GEMINI_MULTIMODAL_LIVE,
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            modelId = "gemini-2.0-flash-exp"
        )

        val PRESET_LOCAL_OLLAMA = ApiProfile(
            id = "local_ollama",
            name = "Local Ollama Instance",
            provider = ApiProvider.LOCAL_OLLAMA,
            baseUrl = "http://127.0.0.1:11434/v1",
            modelId = "llama3.2:3b"
        )
    }
}
