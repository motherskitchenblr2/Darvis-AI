package com.jarvis.ai.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.ai.api.ApiProfile
import com.jarvis.ai.auditor.AuditSuitability
import com.jarvis.ai.auditor.HardwareAuditReport
import com.jarvis.ai.auditor.ModelAuditVerdict
import com.jarvis.ai.ollama_hf.HuggingFaceModelCard
import com.jarvis.ai.ollama_hf.OllamaHealth
import com.jarvis.ai.ollama_hf.OllamaModel
import com.jarvis.ai.theme.*
import com.jarvis.ai.voice.AccentCatalog
import com.jarvis.ai.voice.VoiceModelPreset

enum class AdminTab(val title: String) {
    ACCENTS("Accents & Speech"),
    API_GATEWAY("Voice LLM API"),
    OLLAMA("Ollama Bridge"),
    AUDITOR("Hardware Auditor"),
    ASSETS("Asset Ledger")
}

/**
 * Cyber-HUD Admin Panel accessible inside the Settings / Config tab.
 * Built with native Compose; adheres to Ponytail zero-bloat principles.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    currentProfile: ApiProfile,
    onSaveProfile: (ApiProfile) -> Unit,
    selectedVoice: VoiceModelPreset,
    onSelectVoice: (VoiceModelPreset) -> Unit,
    auditReport: HardwareAuditReport?,
    onRefreshAudit: () -> Unit,
    ollamaHealth: OllamaHealth?,
    ollamaModels: List<OllamaModel>,
    onTestOllama: (String) -> Unit,
    installedFiles: List<Pair<String, Long>>,
    onDeleteFile: (String) -> Unit,
    onDownloadModel: (HuggingFaceModelCard) -> Unit,
    downloadProgress: Float,
    isDownloading: Boolean,
    onClose: () -> Unit
) {
    var activeTab by remember { mutableStateOf(AdminTab.ACCENTS) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "JARVIS CORE ADMIN",
                            color = CyberCyanPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "Quantum Neural Hub & Diagnostics",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Text(text = "✕", color = CyberCyanPrimary, fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CyberDarkBg
                )
            )
        },
        containerColor = CyberDarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Horizontal Tab Bar
            ScrollableTabRow(
                selectedTabIndex = activeTab.ordinal,
                containerColor = CyberSurface,
                contentColor = CyberCyanPrimary,
                edgePadding = 12.dp
            ) {
                AdminTab.values().forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = {
                            Text(
                                text = tab.title,
                                color = if (activeTab == tab) CyberCyanPrimary else TextSecondary,
                                fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
            ) {
                when (activeTab) {
                    AdminTab.ACCENTS -> AccentsStudioView(
                        selectedVoice = selectedVoice,
                        onSelectVoice = onSelectVoice
                    )
                    AdminTab.API_GATEWAY -> ApiGatewayConfigView(
                        currentProfile = currentProfile,
                        onSaveProfile = onSaveProfile
                    )
                    AdminTab.OLLAMA -> OllamaBridgeView(
                        health = ollamaHealth,
                        models = ollamaModels,
                        onTestConnection = onTestOllama
                    )
                    AdminTab.AUDITOR -> HardwareAuditorView(
                        report = auditReport,
                        onRefresh = onRefreshAudit,
                        onDownload = onDownloadModel,
                        downloadProgress = downloadProgress,
                        isDownloading = isDownloading
                    )
                    AdminTab.ASSETS -> AssetLedgerView(
                        files = installedFiles,
                        onDelete = onDeleteFile
                    )
                }
            }
        }
    }
}

@Composable
fun AccentsStudioView(
    selectedVoice: VoiceModelPreset,
    onSelectVoice: (VoiceModelPreset) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .cyberGlass()
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = "Native Accent Synthesis Engine",
                        color = CyberCyanPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Real-time AI4Bharat IndicTTS (Indian accents) & Piper (US English) running offline via Sherpa-ONNX.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        items(AccentCatalog.SUPPORTED_VOICES) { voice ->
            val isSelected = voice.id == selectedVoice.id
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .cyberGlass(borderAlpha = if (isSelected) 0.9f else 0.25f)
                    .clickable { onSelectVoice(voice) }
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = voice.name,
                                color = if (isSelected) CyberCyanPrimary else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = CyberSurfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = voice.languageCode,
                                    color = CyberVioletAccent,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = voice.accentDescription,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${voice.gender} • ${voice.engineBackend} • ~${voice.approximateSizeMb} MB",
                            color = TextTertiary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (isSelected) {
                        Text(
                            text = "ACTIVE",
                            color = StatusListening,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ApiGatewayConfigView(
    currentProfile: ApiProfile,
    onSaveProfile: (ApiProfile) -> Unit
) {
    var baseUrl by remember { mutableStateOf(currentProfile.baseUrl) }
    var apiKey by remember { mutableStateOf(currentProfile.apiKey) }
    var modelId by remember { mutableStateOf(currentProfile.modelId) }
    var temperature by remember { mutableStateOf(currentProfile.temperature) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .cyberGlass()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Multi-Modal Voice LLM Gateway",
            color = CyberCyanPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        // Presets
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    baseUrl = ApiProfile.PRESET_GROQ.baseUrl
                    modelId = ApiProfile.PRESET_GROQ.modelId
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "Groq Low-Latency", fontSize = 11.sp, color = CyberCyanPrimary)
            }
            Button(
                onClick = {
                    baseUrl = ApiProfile.PRESET_OPENAI.baseUrl
                    modelId = ApiProfile.PRESET_OPENAI.modelId
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = "OpenAI Audio", fontSize = 11.sp, color = CyberVioletAccent)
            }
        }

        OutlinedTextField(
            value = baseUrl,
            onValueChange = { baseUrl = it },
            label = { Text("API Base URL") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyanPrimary,
                unfocusedBorderColor = CyberBorderMuted,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        var isApiKeyVisible by remember { mutableStateOf(false) }

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("API Key (Stored in Secure Preferences)") },
            visualTransformation = if (isApiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                    Text(
                        text = if (isApiKeyVisible) "HIDE" else "SHOW",
                        color = CyberCyanPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyanPrimary,
                unfocusedBorderColor = CyberBorderMuted,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = modelId,
            onValueChange = { modelId = it },
            label = { Text("Model ID (e.g. llama-3.3-70b-versatile)") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyanPrimary,
                unfocusedBorderColor = CyberBorderMuted,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSaveProfile(
                    currentProfile.copy(
                        baseUrl = baseUrl,
                        apiKey = apiKey,
                        modelId = modelId,
                        temperature = temperature
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "APPLY PROFILE", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OllamaBridgeView(
    health: OllamaHealth?,
    models: List<OllamaModel>,
    onTestConnection: (String) -> Unit
) {
    var hostUrl by remember { mutableStateOf("http://127.0.0.1:11434") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .cyberGlass()
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ollama Local Network Bridge",
                    color = CyberCyanPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Zero-quota offline inference over Termux localhost or local Wi-Fi IP.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = hostUrl,
                        onValueChange = { hostUrl = it },
                        label = { Text("Ollama Host") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyanPrimary,
                            unfocusedBorderColor = CyberBorderMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Button(
                        onClick = { onTestConnection(hostUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCobaltSecondary)
                    ) {
                        Text(text = "PING")
                    }
                }

                health?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (it.isOnline) StatusListening else StatusError)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (it.isOnline) "ONLINE • v${it.version} (${it.latencyMs}ms)" else "OFFLINE: ${it.errorMessage}",
                            color = if (it.isOnline) StatusListening else StatusError,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Text(
            text = "Installed Local Models (${models.size})",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(models) { m ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .cyberGlass()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = m.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "Params: ${m.parameterSize} • Quant: ${m.quantizationLevel}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = String.format("%.2f GB", m.sizeGb),
                            color = CyberCyanPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HardwareAuditorView(
    report: HardwareAuditReport?,
    onRefresh: () -> Unit,
    onDownload: (HuggingFaceModelCard) -> Unit,
    downloadProgress: Float,
    isDownloading: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            report?.let { rep ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .cyberGlass()
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "DEVICE HARDWARE AUDIT",
                                color = CyberCyanPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = rep.performanceTier,
                                color = StatusListening,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Divider(color = CyberBorderMuted, modifier = Modifier.padding(vertical = 4.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Physical RAM: ${String.format("%.1f", rep.totalRamGb)} GB (${String.format("%.1f", rep.availRamGb)} GB free)", color = TextSecondary, fontSize = 12.sp)
                            Text(text = "${rep.cpuCores} Cores (${rep.primaryAbi})", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(text = "Available Storage: ${String.format("%.1f", rep.freeStorageGb)} GB", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        if (isDownloading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().cyberGlass().padding(14.dp)) {
                    Column {
                        Text(text = "Downloading Model Payload: ${String.format("%.1f", downloadProgress)}%", color = CyberCyanPrimary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = downloadProgress / 100f,
                            color = CyberCyanPrimary,
                            trackColor = CyberBorderMuted,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Auditor Recommended Models",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        report?.recommendations?.let { verdicts ->
            items(verdicts) { verdict ->
                ModelVerdictCard(verdict = verdict, onDownload = onDownload)
            }
        }
    }
}

@Composable
fun ModelVerdictCard(
    verdict: ModelAuditVerdict,
    onDownload: (HuggingFaceModelCard) -> Unit
) {
    val statusColor = when (verdict.suitability) {
        AuditSuitability.OPTIMAL_FIT -> StatusListening
        AuditSuitability.COMPATIBLE -> CyberCyanPrimary
        AuditSuitability.HIGH_RISK_OOM -> StatusThinking
        AuditSuitability.INCOMPATIBLE -> StatusError
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .cyberGlass()
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = verdict.model.modelName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Surface(color = statusColor.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = verdict.suitability.name.replace("_", " "),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(text = verdict.model.description, color = TextSecondary, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Size: ${String.format("%.1f", verdict.model.sizeMb)} MB", color = TextTertiary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text(text = "Est. Speed: ~${verdict.estimatedTokensPerSec} tok/s", color = CyberVioletAccent, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Text(text = verdict.rationale, color = statusColor, fontSize = 11.sp)
            Button(
                onClick = { onDownload(verdict.model) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "DOWNLOAD FROM HUGGINGFACE", color = CyberCyanPrimary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AssetLedgerView(
    files: List<Pair<String, Long>>,
    onDelete: (String) -> Unit
) {
    val totalSizeMb = files.sumOf { it.second } / (1024f * 1024f)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().cyberGlass().padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Total Offline Model Assets: ${files.size}", color = TextPrimary, fontSize = 13.sp)
                Text(text = String.format("%.1f MB Occupied", totalSizeMb), color = CyberCyanPrimary, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(files) { (filename, sizeBytes) ->
                Box(modifier = Modifier.fillMaxWidth().cyberGlass().padding(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(text = filename, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "${String.format("%.1f", sizeBytes / (1024f * 1024f))} MB", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        IconButton(onClick = { onDelete(filename) }) {
                            Text(text = "🗑", color = StatusError, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
