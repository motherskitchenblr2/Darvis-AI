package com.jarvis.ai.voice

/**
 * Open-Source Exact Accent & Regional Dialect Registry.
 * References validated AI4Bharat (Indic) and Piper/Kokoro (US) ONNX models
 * running natively on mobile via Sherpa-ONNX.
 */
enum class VoiceGender {
    FEMALE,
    MALE,
    NEUTRAL
}

enum class AccentRegion {
    NORTH_AMERICA_US,
    INDIA_HINDI_BELT,
    INDIA_BENGAL,
    INDIA_TAMIL_NADU,
    INDIA_ANDHRA_TELANGANA,
    INDIA_MAHARASHTRA,
    INDIA_GUJARAT,
    INDIA_KARNATAKA,
    INDIA_KERALA,
    INDIA_PUNJAB,
    INDIA_ODISHA,
    INDIA_ENGLISH_ACCENT
}

data class VoiceModelPreset(
    val id: String,
    val name: String,
    val languageCode: String,
    val region: AccentRegion,
    val accentDescription: String,
    val gender: VoiceGender,
    val engineBackend: String = "Sherpa-ONNX / VITS",
    val modelFilename: String,
    val tokensFilename: String,
    val downloadUrl: String,
    val sampleRate: Int = 22050,
    val approximateSizeMb: Float
)

object AccentCatalog {

    val SUPPORTED_VOICES: List<VoiceModelPreset> = listOf(
        // ==========================================
        // USA English Exact Accents (Piper & Kokoro)
        // ==========================================
        VoiceModelPreset(
            id = "en_us_lessac_high",
            name = "Lessac (US General / Media)",
            languageCode = "en-US",
            region = AccentRegion.NORTH_AMERICA_US,
            accentDescription = "Authentic General American accent, crisp studio broadcasting cadence",
            gender = VoiceGender.FEMALE,
            modelFilename = "en_US-lessac-high.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/lessac/high/en_US-lessac-high.onnx",
            sampleRate = 22050,
            approximateSizeMb = 34.2f
        ),
        VoiceModelPreset(
            id = "en_us_ryan_high",
            name = "Ryan (US Tech / Conversational)",
            languageCode = "en-US",
            region = AccentRegion.NORTH_AMERICA_US,
            accentDescription = "Natural US West-Coast conversational male accent with warm timbre",
            gender = VoiceGender.MALE,
            modelFilename = "en_US-ryan-high.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/ryan/high/en_US-ryan-high.onnx",
            sampleRate = 22050,
            approximateSizeMb = 32.8f
        ),
        VoiceModelPreset(
            id = "en_us_amy_medium",
            name = "Amy (US Natural Assistant)",
            languageCode = "en-US",
            region = AccentRegion.NORTH_AMERICA_US,
            accentDescription = "Contemporary neutral American female voice with expressive dynamics",
            gender = VoiceGender.FEMALE,
            modelFilename = "en_US-amy-medium.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/amy/medium/en_US-amy-medium.onnx",
            sampleRate = 22050,
            approximateSizeMb = 18.5f
        ),

        // ==========================================
        // Indian Languages & Exact Regional Accents
        // AI4Bharat IndicTTS (IIT Madras)
        // ==========================================
        VoiceModelPreset(
            id = "hi_in_indic_female",
            name = "Ananya (Hindi Standard)",
            languageCode = "hi-IN",
            region = AccentRegion.INDIA_HINDI_BELT,
            accentDescription = "Native Delhi/NCR Khari Boli Hindi accent with authentic phoneme aspiration",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-hi-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/hi/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.6f
        ),
        VoiceModelPreset(
            id = "hi_in_indic_male",
            name = "Kabir (Hindi Standard)",
            languageCode = "hi-IN",
            region = AccentRegion.INDIA_HINDI_BELT,
            accentDescription = "Deep resonant native Hindi male accent, standard Hindi broadcasting style",
            gender = VoiceGender.MALE,
            modelFilename = "vits-indic-tts-hi-male.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/hi_male/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.6f
        ),
        VoiceModelPreset(
            id = "bn_in_indic_female",
            name = "Debjani (Bengali Kolkata)",
            languageCode = "bn-IN",
            region = AccentRegion.INDIA_BENGAL,
            accentDescription = "Authentic West Bengal (Rarh / Kolkata) standard Bengali intonation",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-bn-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/bn/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 27.9f
        ),
        VoiceModelPreset(
            id = "ta_in_indic_female",
            name = "Revathi (Tamil Chennai)",
            languageCode = "ta-IN",
            region = AccentRegion.INDIA_TAMIL_NADU,
            accentDescription = "Authentic Tamil Nadu standard Dravidian prosody and retroflex consonants",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-ta-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-dravidian/resolve/main/ta/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 29.1f
        ),
        VoiceModelPreset(
            id = "te_in_indic_female",
            name = "Sujatha (Telugu Andhra)",
            languageCode = "te-IN",
            region = AccentRegion.INDIA_ANDHRA_TELANGANA,
            accentDescription = "Native Coastal Andhra / Hyderabad standard Telugu vocal lilt",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-te-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-dravidian/resolve/main/te/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.4f
        ),
        VoiceModelPreset(
            id = "mr_in_indic_female",
            name = "Gauri (Marathi Pune)",
            languageCode = "mr-IN",
            region = AccentRegion.INDIA_MAHARASHTRA,
            accentDescription = "Standard Pune/Deshastha Marathi accent with distinct nasalization and cadence",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-mr-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/mr/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.0f
        ),
        VoiceModelPreset(
            id = "en_in_indic_female",
            name = "Maya (Indian English)",
            languageCode = "en-IN",
            region = AccentRegion.INDIA_ENGLISH_ACCENT,
            accentDescription = "Contemporary urban Indian English accent, natural subcontinental cadence",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-en-in-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/en/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 29.5f
        ),
        VoiceModelPreset(
            id = "gu_in_indic_female",
            name = "Hetvi (Gujarati Standard)",
            languageCode = "gu-IN",
            region = AccentRegion.INDIA_GUJARAT,
            accentDescription = "Native Ahmedabad/Central Gujarat melodious prosody and aspirated stops",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-gu-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/gu/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 27.5f
        ),
        VoiceModelPreset(
            id = "kn_in_indic_female",
            name = "Bhavana (Kannada Bengaluru)",
            languageCode = "kn-IN",
            region = AccentRegion.INDIA_KARNATAKA,
            accentDescription = "Old Mysore / Bengaluru standard Kannada rhythmic flow",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-kn-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-dravidian/resolve/main/kn/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.8f
        ),
        VoiceModelPreset(
            id = "ml_in_indic_female",
            name = "Kavya (Malayalam Central)",
            languageCode = "ml-IN",
            region = AccentRegion.INDIA_KERALA,
            accentDescription = "Authentic Kochi/Travancore Malayalam articulation and chillu-letter nuances",
            gender = VoiceGender.FEMALE,
            modelFilename = "vits-indic-tts-ml-female.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-dravidian/resolve/main/ml/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 29.3f
        ),
        VoiceModelPreset(
            id = "pa_in_indic_male",
            name = "Harpreet (Punjabi Majhi)",
            languageCode = "pa-IN",
            region = AccentRegion.INDIA_PUNJAB,
            accentDescription = "Vibrant Majhi Punjabi tonal accent with authentic high-falling pitch",
            gender = VoiceGender.MALE,
            modelFilename = "vits-indic-tts-pa-male.onnx",
            tokensFilename = "tokens.txt",
            downloadUrl = "https://huggingface.co/ai4bharat/indic-tts-coqui-indo-aryan/resolve/main/pa/model.onnx",
            sampleRate = 22050,
            approximateSizeMb = 28.2f
        )
    )

    fun getVoiceById(id: String): VoiceModelPreset? = SUPPORTED_VOICES.find { it.id == id }

    fun getVoicesByLanguage(lang: String): List<VoiceModelPreset> =
        SUPPORTED_VOICES.filter { it.languageCode.startsWith(lang, ignoreCase = true) }
}
