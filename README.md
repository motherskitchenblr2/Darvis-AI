# Darvis-AI

Next-generation Android voice assistant built with Jetpack Compose, on-device neural speech synthesis, multi-modal streaming API integration, and hardware profiling.

## Releases

- **v1.0 Release**: `release/Darvis-v1.0.apk` (tracked via Git LFS).

## Architecture

- **UI & Visualization**: Jetpack Compose Canvas audio visualizer responding dynamically to microphone RMS levels.
- **Speech Synthesis**: On-device Sherpa-ONNX speech engines with exact regional accent models (US English, Hindi, Bengali, and Indian regional languages).
- **Multi-Modal APIs**: Streaming SSE client for cloud models (Groq, OpenAI Audio, Gemini) with real-time token delivery.
- **Local & Quantized Models**: Hugging Face Hub GGUF downloader and Ollama local LAN discovery.
- **Hardware Auditor**: On-device RAM, CPU, and storage profiler to assess model compatibility.
- **Admin Configuration**: Settings panel to manage providers, API keys, audio accents, and local models.

## Security

- Path traversal containment for downloaded weights and models.
- Credential masking in settings interface.
- Safe runtime secret handling.

## License

Apache License 2.0. See `LICENSE` for details.
